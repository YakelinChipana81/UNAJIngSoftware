import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DecimalPipe, TitleCasePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Icon } from '../../ui/icon';
import { Modal } from '../../ui/modal';
import { ConfirmService, ToastService } from '../../ui/ui.services';
import { HabitacionService } from '../../core/hotel.services';
import { ESTADOS_HABITACION, EstadoHabitacion, Habitacion, TipoHabitacion } from '../../core/models';

@Component({
  selector: 'app-habitaciones-page',
  imports: [Icon, Modal, FormsModule, DecimalPipe, TitleCasePipe],
  templateUrl: './habitaciones-page.html',
  styleUrl: './habitaciones-page.css'
})
export class HabitacionesPage implements OnInit {
  private readonly service = inject(HabitacionService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  protected readonly estados = ESTADOS_HABITACION;
  protected readonly vista = signal<'habitaciones' | 'tipos'>('habitaciones');
  protected readonly habitaciones = signal<Habitacion[]>([]);
  protected readonly tipos = signal<TipoHabitacion[]>([]);
  protected readonly cargado = signal(false);
  protected readonly filtro = signal<EstadoHabitacion | 'TODAS'>('TODAS');
  protected readonly busqueda = signal('');

  protected readonly conteo = computed(() => {
    const c: Record<string, number> = { TODAS: this.habitaciones().length };
    this.habitaciones().forEach(h => (c[h.estado] = (c[h.estado] ?? 0) + 1));
    return c;
  });
  protected readonly filtradas = computed(() => {
    const q = this.busqueda().trim().toLowerCase();
    return this.habitaciones().filter(h =>
      (this.filtro() === 'TODAS' || h.estado === this.filtro()) &&
      (!q || h.numero.toLowerCase().includes(q) || h.tipo.nombre.toLowerCase().includes(q)));
  });

  // formulario de habitación
  protected readonly modalHab = signal(false);
  protected readonly editHabId = signal<number | null>(null);
  protected formHab = { numero: '', piso: 1, tipoId: 0 };

  // formulario de tipo
  protected readonly modalTipo = signal(false);
  protected readonly editTipoId = signal<number | null>(null);
  protected formTipo: TipoHabitacion = { nombre: '', descripcion: '', capacidad: 2, precioNoche: 100 };

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.service.listar().subscribe({
      next: h => { this.habitaciones.set(h); this.cargado.set(true); },
      error: () => this.cargado.set(true)
    });
    this.service.listarTipos().subscribe({ next: t => this.tipos.set(t), error: () => {} });
  }

  cambiarEstado(h: Habitacion, estado: EstadoHabitacion): void {
    this.service.cambiarEstado(h.id!, estado).subscribe({
      next: () => {
        const texto = this.estados.find(e => e.valor === estado)?.texto ?? estado;
        this.toast.exito(`Habitación ${h.numero}`, `Ahora está: ${texto}`);
        this.cargar();
      },
      error: () => {}
    });
  }

  nuevaHab(): void {
    this.formHab = { numero: '', piso: 1, tipoId: this.tipos()[0]?.id ?? 0 };
    this.editHabId.set(null);
    this.modalHab.set(true);
  }

  editarHab(h: Habitacion): void {
    this.formHab = { numero: h.numero, piso: h.piso, tipoId: h.tipo.id ?? 0 };
    this.editHabId.set(h.id ?? null);
    this.modalHab.set(true);
  }

  guardarHab(): void {
    const datos = {
      numero: this.formHab.numero, piso: this.formHab.piso, estado: 'DISPONIBLE',
      tipo: { id: this.formHab.tipoId } as TipoHabitacion
    } as Habitacion;
    const id = this.editHabId();
    (id ? this.service.actualizar(id, datos) : this.service.guardar(datos)).subscribe({
      next: h => {
        this.toast.exito(id ? 'Habitación actualizada' : 'Habitación creada', `Habitación ${h.numero} · ${h.tipo.nombre}`);
        this.modalHab.set(false);
        this.cargar();
      },
      error: () => {}
    });
  }

  async eliminarHab(h: Habitacion): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: `¿Eliminar la habitación ${h.numero}?`,
      mensaje: 'Dejará de aparecer para nuevas reservas.', aceptar: 'Sí, eliminar', peligro: true
    });
    if (ok) {
      this.service.eliminar(h.id!).subscribe({
        next: () => { this.toast.exito('Habitación eliminada'); this.cargar(); },
        error: () => {}
      });
    }
  }

  nuevoTipo(): void {
    this.formTipo = { nombre: '', descripcion: '', capacidad: 2, precioNoche: 100 };
    this.editTipoId.set(null);
    this.modalTipo.set(true);
  }

  editarTipo(t: TipoHabitacion): void {
    this.formTipo = { ...t };
    this.editTipoId.set(t.id ?? null);
    this.modalTipo.set(true);
  }

  guardarTipo(): void {
    const id = this.editTipoId();
    (id ? this.service.actualizarTipo(id, this.formTipo) : this.service.guardarTipo(this.formTipo)).subscribe({
      next: t => {
        this.toast.exito(id ? 'Tarifa actualizada' : 'Tipo creado', `${t.nombre} · S/ ${t.precioNoche} por noche`);
        this.modalTipo.set(false);
        this.cargar();
      },
      error: () => {}
    });
  }

  async eliminarTipo(t: TipoHabitacion): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: `¿Eliminar el tipo ${t.nombre}?`, mensaje: 'Solo se puede si no tiene habitaciones.',
      aceptar: 'Eliminar', peligro: true
    });
    if (ok) {
      this.service.eliminarTipo(t.id!).subscribe({
        next: () => { this.toast.exito('Tipo eliminado'); this.cargar(); },
        error: () => {}
      });
    }
  }

  habitacionesDeTipo(t: TipoHabitacion): number {
    return this.habitaciones().filter(h => h.tipo.id === t.id).length;
  }
}
