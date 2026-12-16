import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Cliente } from '../../models/cliente';
import { ClienteService } from '../../services/cliente.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-cliente-page',
  imports: [ReactiveFormsModule],
  templateUrl: './cliente-page.html'
})
export class ClientePage implements OnInit {
  private readonly service = inject(ClienteService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);

  readonly items = signal<Cliente[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly form = this.fb.nonNullable.group({
    documento: ['', [Validators.required, Validators.maxLength(150)]],
    nombre: ['', [Validators.required, Validators.maxLength(150)]],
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
    const item: Cliente = this.form.getRawValue();
    const id = this.editandoId();
    const peticion = id ? this.service.actualizar(id, item) : this.service.guardar(item);
    peticion.subscribe({
      next: () => {
        this.notificacion.exito(id ? 'Cliente actualizado' : 'Cliente registrado');
        this.cancelar();
        this.listar();
      },
      error: () => {}
    });
  }

  editar(item: Cliente): void {
    this.editandoId.set(item.id ?? null);
    this.form.setValue({ documento: item.documento ?? '', nombre: item.nombre ?? '', telefono: item.telefono ?? '', direccion: item.direccion ?? '' });
  }

  eliminar(item: Cliente): void {
    if (!item.id || !confirm(`Â¿Eliminar "${item.nombre}"?`)) {
      return;
    }
    this.service.eliminar(item.id).subscribe({
      next: () => {
        this.notificacion.exito('Cliente eliminado');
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
