import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Icon } from '../../ui/icon';
import { Modal } from '../../ui/modal';
import { ConfirmService, ToastService } from '../../ui/ui.services';
import { ConsumoService, InventarioService, ReservaService } from '../../core/hotel.services';
import { CATEGORIAS, CategoriaServicio, Consumo, Insumo, Reserva, ServicioExtra } from '../../core/models';
import { colorAvatar, iniciales } from '../../core/util';

@Component({
  selector: 'app-consumos-page',
  imports: [Icon, Modal, FormsModule, RouterLink, DecimalPipe, DatePipe],
  templateUrl: './consumos-page.html',
  styleUrl: './consumos-page.css'
})
export class ConsumosPage implements OnInit {
  private readonly consumoService = inject(ConsumoService);
  private readonly reservaService = inject(ReservaService);
  private readonly inventarioService = inject(InventarioService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  protected readonly categorias = CATEGORIAS;
  protected readonly iniciales = iniciales;
  protected readonly colorAvatar = colorAvatar;
  protected readonly vista = signal<'cuentas' | 'servicios'>('cuentas');
  protected readonly hospedados = signal<Reserva[]>([]);
  protected readonly cargado = signal(false);
  protected readonly seleccionada = signal<Reserva | null>(null);
  protected readonly consumos = signal<Consumo[]>([]);
  protected readonly servicios = signal<ServicioExtra[]>([]);
  protected readonly categoria = signal<CategoriaServicio | 'TODAS'>('TODAS');
  protected readonly cantidades = signal<Record<number, number>>({});
  protected readonly insumos = signal<Insumo[]>([]);

  protected readonly totalConsumos = computed(() => this.consumos().reduce((s, c) => s + c.subtotal, 0));
  protected readonly serviciosVisibles = computed(() =>
    this.servicios().filter(s => s.activo && (this.categoria() === 'TODAS' || s.categoria === this.categoria())));

  protected readonly modal = signal(false);
  protected readonly editId = signal<number | null>(null);
  protected form: ServicioExtra = { nombre: '', categoria: 'ALIMENTOS', precio: 10, activo: true };

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.reservaService.listar().subscribe({
      next: r => {
        const lista = r.filter(x => x.estado === 'HOSPEDADO');
        this.hospedados.set(lista);
        this.cargado.set(true);
        const sel = this.seleccionada();
        if (!sel && lista.length) {
          this.seleccionar(lista[0]);
        } else if (sel && !lista.some(x => x.id === sel.id)) {
          this.seleccionada.set(null);
          this.consumos.set([]);
        }
      },
      error: () => this.cargado.set(true)
    });
    this.consumoService.servicios().subscribe({ next: s => this.servicios.set(s), error: () => {} });
    this.inventarioService.listar().subscribe({ next: i => this.insumos.set(i), error: () => this.insumos.set([]) });
  }

  insumoDe(s: ServicioExtra): Insumo | undefined {
    return s.insumoId ? this.insumos().find(i => i.id === s.insumoId) : undefined;
  }

  seleccionar(r: Reserva): void {
    this.seleccionada.set(r);
    this.consumoService.porReserva(r.id).subscribe({ next: c => this.consumos.set(c), error: () => this.consumos.set([]) });
  }

  icono(cat: string): string {
    return this.categorias.find(c => c.valor === cat)?.icono ?? 'tag';
  }

  cantidad(s: ServicioExtra): number {
    return this.cantidades()[s.id!] ?? 1;
  }

  cambiarCantidad(s: ServicioExtra, delta: number): void {
    this.cantidades.update(c => ({ ...c, [s.id!]: Math.max(1, Math.min(20, (c[s.id!] ?? 1) + delta)) }));
  }

  agregar(s: ServicioExtra): void {
    const r = this.seleccionada();
    if (!r) {
      return;
    }
    const cant = this.cantidad(s);
    this.consumoService.registrar(r.id, s.id!, cant).subscribe({
      next: () => {
        this.toast.exito('Cargado a la habitación ' + r.habitacionNumero, `${cant} × ${s.nombre}`);
        this.cantidades.update(c => ({ ...c, [s.id!]: 1 }));
        this.seleccionar(r);
        this.inventarioService.listar().subscribe({ next: i => this.insumos.set(i), error: () => {} });
      },
      error: () => {}
    });
  }

  async quitar(c: Consumo): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: 'Quitar consumo', mensaje: `${c.cantidad} × ${c.servicioNombre} (S/ ${c.subtotal.toFixed(2)})`,
      aceptar: 'Quitar', peligro: true
    });
    if (ok) {
      this.consumoService.eliminar(c.id).subscribe({
        next: () => {
          this.toast.info('Consumo quitado', 'Si era del minibar, el stock volvió al inventario');
          this.seleccionar(this.seleccionada()!);
          this.inventarioService.listar().subscribe({ next: i => this.insumos.set(i), error: () => {} });
        },
        error: () => {}
      });
    }
  }

  nuevoServicio(): void {
    this.form = { nombre: '', categoria: 'ALIMENTOS', precio: 10, activo: true, insumoId: null };
    this.editId.set(null);
    this.modal.set(true);
  }

  editarServicio(s: ServicioExtra): void {
    this.form = { ...s };
    this.editId.set(s.id ?? null);
    this.modal.set(true);
  }

  guardarServicio(): void {
    const id = this.editId();
    (id ? this.consumoService.actualizarServicio(id, this.form) : this.consumoService.guardarServicio(this.form)).subscribe({
      next: s => {
        this.toast.exito(id ? 'Servicio actualizado' : 'Servicio creado', `${s.nombre} · S/ ${s.precio}`);
        this.modal.set(false);
        this.cargar();
      },
      error: () => {}
    });
  }

  async eliminarServicio(s: ServicioExtra): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: `¿Eliminar ${s.nombre}?`, mensaje: 'Los consumos ya cargados se mantienen.', aceptar: 'Eliminar', peligro: true
    });
    if (ok) {
      this.consumoService.eliminarServicio(s.id!).subscribe({
        next: () => { this.toast.exito('Servicio eliminado'); this.cargar(); },
        error: () => {}
      });
    }
  }
}
