import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe, TitleCasePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Icon } from '../../ui/icon';
import { PagoService } from '../../core/hotel.services';
import { METODOS, MetodoPago, Pago, ResumenPago } from '../../core/models';
import { colorAvatar, iniciales, normalizar } from '../../core/util';

@Component({
  selector: 'app-pagos-page',
  imports: [Icon, FormsModule, DatePipe, DecimalPipe, TitleCasePipe],
  templateUrl: './pagos-page.html',
  styleUrl: './pagos-page.css'
})
export class PagosPage implements OnInit {
  private readonly service = inject(PagoService);

  protected readonly metodos = METODOS;
  protected readonly iniciales = iniciales;
  protected readonly colorAvatar = colorAvatar;
  protected readonly pagos = signal<Pago[]>([]);
  protected readonly resumen = signal<ResumenPago | null>(null);
  protected readonly cargado = signal(false);
  protected readonly metodo = signal<MetodoPago | 'TODOS'>('TODOS');
  protected readonly busqueda = signal('');

  protected readonly filtrados = computed(() => {
    const q = normalizar(this.busqueda().trim());
    return this.pagos().filter(p =>
      (this.metodo() === 'TODOS' || p.metodo === this.metodo()) &&
      (!q || normalizar(`${p.codigoReserva} ${p.huespedNombre}`).includes(q)));
  });
  protected readonly totalFiltrado = computed(() => this.filtrados().reduce((s, p) => s + p.monto, 0));

  ngOnInit(): void {
    this.service.listar().subscribe({
      next: p => { this.pagos.set(p); this.cargado.set(true); },
      error: () => this.cargado.set(true)
    });
    this.service.resumen().subscribe({ next: r => this.resumen.set(r), error: () => {} });
  }

  montoMetodo(m: MetodoPago): number {
    return this.resumen()?.porMetodo[m] ?? 0;
  }
}
