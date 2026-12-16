import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe, TitleCasePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Icon } from '../../ui/icon';
import { Modal } from '../../ui/modal';
import { ConfirmService, ToastService } from '../../ui/ui.services';
import { InventarioService } from '../../core/hotel.services';
import { CATEGORIAS_INSUMO, CategoriaInsumo, Insumo, MovimientoInsumo, ResumenInventario } from '../../core/models';
import { normalizar } from '../../core/util';

@Component({
  selector: 'app-inventario-page',
  imports: [Icon, Modal, FormsModule, DecimalPipe, DatePipe, TitleCasePipe],
  templateUrl: './inventario-page.html',
  styleUrl: './inventario-page.css'
})
export class InventarioPage implements OnInit {
  private readonly service = inject(InventarioService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  protected readonly categorias = CATEGORIAS_INSUMO;
  protected readonly vista = signal<'stock' | 'kardex'>('stock');
  protected readonly insumos = signal<Insumo[]>([]);
  protected readonly movimientos = signal<MovimientoInsumo[]>([]);
  protected readonly resumen = signal<ResumenInventario | null>(null);
  protected readonly cargado = signal(false);
  protected readonly categoria = signal<CategoriaInsumo | 'TODAS' | 'REPONER'>('TODAS');
  protected readonly busqueda = signal('');

  protected readonly filtrados = computed(() => {
    const q = normalizar(this.busqueda().trim());
    const c = this.categoria();
    return this.insumos().filter(i =>
      (c === 'TODAS' || (c === 'REPONER' ? i.stock <= i.stockMinimo : i.categoria === c)) &&
      (!q || normalizar(i.nombre).includes(q)));
  });

  // reponer
  protected readonly reponiendo = signal<Insumo | null>(null);
  protected cantidad = 12;
  protected motivo = 'Compra a proveedor';
  // crear / editar
  protected readonly modal = signal(false);
  protected readonly editId = signal<number | null>(null);
  protected form: Insumo = this.vacio();

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.service.listar().subscribe({
      next: i => { this.insumos.set(i); this.cargado.set(true); },
      error: () => this.cargado.set(true)
    });
    this.service.resumen().subscribe({ next: r => this.resumen.set(r), error: () => {} });
    this.service.movimientos().subscribe({ next: m => this.movimientos.set(m), error: () => {} });
  }

  nivel(i: Insumo): 'agotado' | 'bajo' | 'ok' {
    return i.stock === 0 ? 'agotado' : i.stock <= i.stockMinimo ? 'bajo' : 'ok';
  }

  porcentaje(i: Insumo): number {
    const tope = Math.max(i.stockMinimo * 3, i.stock, 1);
    return Math.round((i.stock * 100) / tope);
  }

  icono(cat: string): string {
    return this.categorias.find(c => c.valor === cat)?.icono ?? 'package';
  }

  abrirReponer(i: Insumo): void {
    this.cantidad = Math.max(i.stockMinimo * 2 - i.stock, 1);
    this.motivo = 'Compra a proveedor';
    this.reponiendo.set(i);
  }

  reponer(): void {
    const i = this.reponiendo();
    if (!i?.id) {
      return;
    }
    this.service.entrada(i.id, this.cantidad, this.motivo).subscribe({
      next: m => {
        this.toast.exito('Stock repuesto', `${i.nombre}: ahora hay ${m.stockResultante} ${i.unidad}`);
        this.reponiendo.set(null);
        this.cargar();
      },
      error: () => {}
    });
  }

  nuevo(): void {
    this.form = this.vacio();
    this.editId.set(null);
    this.modal.set(true);
  }

  editar(i: Insumo): void {
    this.form = { ...i };
    this.editId.set(i.id ?? null);
    this.modal.set(true);
  }

  guardar(): void {
    const id = this.editId();
    (id ? this.service.actualizar(id, this.form) : this.service.guardar(this.form)).subscribe({
      next: i => {
        this.toast.exito(id ? 'Insumo actualizado' : 'Insumo creado', i.nombre);
        this.modal.set(false);
        this.cargar();
      },
      error: () => {}
    });
  }

  async eliminar(i: Insumo): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: `¿Eliminar ${i.nombre}?`,
      mensaje: 'Si algún servicio del minibar lo usa, ese servicio dejará de descontar stock.',
      aceptar: 'Eliminar', peligro: true
    });
    if (ok) {
      this.service.eliminar(i.id!).subscribe({
        next: () => { this.toast.exito('Insumo eliminado'); this.cargar(); },
        error: () => {}
      });
    }
  }

  private vacio(): Insumo {
    return { nombre: '', categoria: 'MINIBAR', unidad: 'unidad', stock: 0, stockMinimo: 5, costoUnitario: 1 };
  }
}
