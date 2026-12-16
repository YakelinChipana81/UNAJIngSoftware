import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MovimientoCaja, Saldo } from '../../models/caja';
import { CajaService } from '../../services/caja.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-caja-page',
  imports: [ReactiveFormsModule, DecimalPipe, DatePipe],
  templateUrl: './caja-page.html'
})
export class CajaPage implements OnInit {
  private readonly service = inject(CajaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);

  readonly saldo = signal<Saldo | null>(null);
  readonly movimientos = signal<MovimientoCaja[]>([]);
  readonly form = this.fb.nonNullable.group({
    tipo: ['INGRESO' as 'INGRESO' | 'EGRESO'],
    monto: [0, [Validators.required, Validators.min(0.01)]],
    concepto: ['Apertura de caja', [Validators.required, Validators.maxLength(150)]]
  });

  ngOnInit(): void {
    this.listar();
  }

  listar(): void {
    this.service.saldo().subscribe({ next: s => this.saldo.set(s), error: () => this.saldo.set(null) });
    this.service.listar().subscribe({ next: d => this.movimientos.set(d), error: () => this.movimientos.set([]) });
  }

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const movimiento: MovimientoCaja = { tipo: v.tipo, monto: v.monto, concepto: v.concepto, referencia: 'MANUAL' };
    const peticion = v.tipo === 'INGRESO' ? this.service.ingreso(movimiento) : this.service.egreso(movimiento);
    peticion.subscribe({
      next: () => {
        this.notificacion.exito(v.tipo === 'INGRESO' ? 'Ingreso registrado' : 'Egreso registrado');
        this.form.reset({ tipo: 'INGRESO', monto: 0, concepto: '' });
        this.listar();
      },
      error: () => {}
    });
  }
}
