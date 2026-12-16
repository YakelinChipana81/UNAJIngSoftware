import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Icon } from '../../ui/icon';
import { Modal } from '../../ui/modal';
import { ConfirmService, ToastService } from '../../ui/ui.services';
import { HuespedService } from '../../core/hotel.services';
import { Huesped } from '../../core/models';
import { colorAvatar, iniciales, normalizar } from '../../core/util';

@Component({
  selector: 'app-huespedes-page',
  imports: [Icon, Modal, FormsModule],
  templateUrl: './huespedes-page.html',
  styleUrl: './huespedes-page.css'
})
export class HuespedesPage implements OnInit {
  private readonly service = inject(HuespedService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  protected readonly iniciales = iniciales;
  protected readonly colorAvatar = colorAvatar;
  protected readonly huespedes = signal<Huesped[]>([]);
  protected readonly cargado = signal(false);
  protected readonly busqueda = signal('');
  protected readonly modal = signal(false);
  protected readonly editId = signal<number | null>(null);
  protected form: Huesped = this.vacio();

  protected readonly filtrados = computed(() => {
    const q = normalizar(this.busqueda().trim());
    return this.huespedes().filter(h =>
      !q || normalizar(`${h.nombres} ${h.apellidos} ${h.documento} ${h.procedencia ?? ''} ${h.email ?? ''}`).includes(q));
  });
  protected readonly extranjeros = computed(() =>
    this.huespedes().filter(h => h.documento && !/^\d{8}$/.test(h.documento)).length);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.service.listar().subscribe({
      next: h => { this.huespedes.set(h); this.cargado.set(true); },
      error: () => this.cargado.set(true)
    });
  }

  nuevo(): void {
    this.form = this.vacio();
    this.editId.set(null);
    this.modal.set(true);
  }

  editar(h: Huesped): void {
    this.form = { ...h };
    this.editId.set(h.id ?? null);
    this.modal.set(true);
  }

  guardar(): void {
    const id = this.editId();
    (id ? this.service.actualizar(id, this.form) : this.service.guardar(this.form)).subscribe({
      next: h => {
        this.toast.exito(id ? 'Datos actualizados' : 'Huésped registrado', `${h.nombres} ${h.apellidos}`);
        this.modal.set(false);
        this.cargar();
      },
      error: () => {}
    });
  }

  async eliminar(h: Huesped): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: `¿Eliminar a ${h.nombres} ${h.apellidos}?`,
      mensaje: 'Sus reservas anteriores se conservan con su nombre.', aceptar: 'Eliminar', peligro: true
    });
    if (ok) {
      this.service.eliminar(h.id!).subscribe({
        next: () => { this.toast.exito('Huésped eliminado'); this.cargar(); },
        error: () => {}
      });
    }
  }

  private vacio(): Huesped {
    return { documento: '', nombres: '', apellidos: '', telefono: '', email: '', procedencia: '' };
  }
}
