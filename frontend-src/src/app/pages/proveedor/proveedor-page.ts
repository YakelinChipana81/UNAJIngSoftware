import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Proveedor } from '../../models/proveedor';
import { ProveedorService } from '../../services/proveedor.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-proveedor-page',
  imports: [ReactiveFormsModule],
  templateUrl: './proveedor-page.html'
})
export class ProveedorPage implements OnInit {
  private readonly service = inject(ProveedorService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);

  readonly items = signal<Proveedor[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly form = this.fb.nonNullable.group({
    ruc: ['', [Validators.required, Validators.maxLength(150)]],
    razonSocial: ['', [Validators.required, Validators.maxLength(150)]],
    telefono: [''],
    direccion: ['']
  });

  ngOnInit(): void {
    this.listar();
  }

  listar(): void {
    this.service.listar().subscribe({
      next: data => this.items.set(data),
      error: () => this.items.set([])
    });
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const item: Proveedor = this.form.getRawValue();
    const id = this.editandoId();
    const peticion = id ? this.service.actualizar(id, item) : this.service.guardar(item);
    peticion.subscribe({
      next: () => {
        this.notificacion.exito(id ? 'Proveedor actualizado' : 'Proveedor registrado');
        this.cancelar();
        this.listar();
      },
      error: () => {}
    });
  }

  editar(item: Proveedor): void {
    this.editandoId.set(item.id ?? null);
    this.form.setValue({ ruc: item.ruc ?? '', razonSocial: item.razonSocial ?? '', telefono: item.telefono ?? '', direccion: item.direccion ?? '' });
  }

  eliminar(item: Proveedor): void {
    if (!item.id || !confirm(`Â¿Eliminar "${item.razonSocial}"?`)) {
      return;
    }
    this.service.eliminar(item.id).subscribe({
      next: () => {
        this.notificacion.exito('Proveedor eliminado');
        this.listar();
      },
      error: () => {}
    });
  }

  cancelar(): void {
    this.editandoId.set(null);
    this.form.reset();
  }
}
