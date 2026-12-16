import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Categoria } from '../../models/categoria';
import { CategoriaService } from '../../services/categoria.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-categoria-page',
  imports: [ReactiveFormsModule],
  templateUrl: './categoria-page.html'
})
export class CategoriaPage implements OnInit {
  private readonly service = inject(CategoriaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);

  readonly items = signal<Categoria[]>([]);
  readonly editandoId = signal<number | null>(null);
  readonly form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(150)]]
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
    const item: Categoria = this.form.getRawValue();
    const id = this.editandoId();
    const peticion = id ? this.service.actualizar(id, item) : this.service.guardar(item);
    peticion.subscribe({
      next: () => {
        this.notificacion.exito(id ? 'CategorÃ­a actualizada' : 'CategorÃ­a registrada');
        this.cancelar();
        this.listar();
      },
      error: () => {}
    });
  }

  editar(item: Categoria): void {
    this.editandoId.set(item.id ?? null);
    this.form.setValue({ nombre: item.nombre ?? '' });
  }

  eliminar(item: Categoria): void {
    if (!item.id || !confirm(`Â¿Eliminar "${item.nombre}"?`)) {
      return;
    }
    this.service.eliminar(item.id).subscribe({
      next: () => {
        this.notificacion.exito('CategorÃ­a eliminada');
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
