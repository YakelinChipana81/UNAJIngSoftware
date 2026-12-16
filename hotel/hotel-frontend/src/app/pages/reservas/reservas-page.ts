import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe, TitleCasePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Icon } from '../../ui/icon';
import { Modal } from '../../ui/modal';
import { ConfirmService, ToastService } from '../../ui/ui.services';
import { ReservaService } from '../../core/hotel.services';
import { Cuenta, EstadoReserva, METODOS, MetodoPago, Reserva } from '../../core/models';
import { colorAvatar, hoyISO, iniciales, normalizar } from '../../core/util';

type Filtro = 'ACTIVAS' | EstadoReserva | 'TODAS';

@Component({
  selector: 'app-reservas-page',
  imports: [Icon, Modal, FormsModule, RouterLink, DatePipe, DecimalPipe, TitleCasePipe],
  templateUrl: './reservas-page.html',
  styleUrl: './reservas-page.css'
})
export class ReservasPage implements OnInit {
  private readonly service = inject(ReservaService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  protected readonly metodos = METODOS;
  protected readonly iniciales = iniciales;
  protected readonly colorAvatar = colorAvatar;
  protected readonly hoy = hoyISO();
  protected readonly filtros: { valor: Filtro; texto: string }[] = [
    { valor: 'ACTIVAS', texto: 'Activas' },
    { valor: 'RESERVADA', texto: 'Por llegar' },
    { valor: 'HOSPEDADO', texto: 'Hospedados' },
    { valor: 'FINALIZADA', texto: 'Finalizadas' },
    { valor: 'CANCELADA', texto: 'Canceladas' },
    { valor: 'TODAS', texto: 'Todas' }
  ];

  protected readonly reservas = signal<Reserva[]>([]);
  protected readonly cargado = signal(false);
  protected readonly filtro = signal<Filtro>('ACTIVAS');
  protected readonly busqueda = signal('');

  protected readonly cuenta = signal<Cuenta | null>(null);
  protected readonly metodo = signal<MetodoPago>('EFECTIVO');
  protected readonly procesando = signal(false);

  protected readonly conteo = computed(() => {
    const c: Record<string, number> = { TODAS: this.reservas().length, ACTIVAS: 0 };
    for (const r of this.reservas()) {
      c[r.estado] = (c[r.estado] ?? 0) + 1;
      if (r.estado === 'RESERVADA' || r.estado === 'HOSPEDADO') {
        c['ACTIVAS']++;
      }
    }
    return c;
  });

  protected readonly filtradas = computed(() => {
    const f = this.filtro();
    const q = normalizar(this.busqueda().trim());
    return this.reservas().filter(r =>
      (f === 'TODAS' || (f === 'ACTIVAS' ? r.estado === 'RESERVADA' || r.estado === 'HOSPEDADO' : r.estado === f)) &&
      (!q || normalizar(`${r.codigo} ${r.huespedNombre} ${r.huespedDocumento} ${r.habitacionNumero}`).includes(q)));
  });

  ngOnInit(): void {
    this.cargar();
    const id = Number(this.route.snapshot.queryParamMap.get('checkout'));
    if (id) {
      this.verCuenta(id);
      this.router.navigate([], { queryParams: {}, replaceUrl: true });
    }
  }

  cargar(): void {
    this.service.listar().subscribe({
      next: r => { this.reservas.set(r); this.cargado.set(true); },
      error: () => this.cargado.set(true)
    });
  }

  pagadoPct(r: Reserva): number {
    const total = r.totalHospedaje + (r.totalConsumos ?? 0);
    return total ? Math.min(100, Math.round((r.totalPagado * 100) / total)) : 0;
  }

  async checkin(r: Reserva): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: `Check-in de ${r.huespedNombre}`,
      mensaje: `Se entregará la habitación ${r.habitacionNumero} (${r.tipoHabitacion}) y quedará ocupada.`,
      aceptar: 'Hacer check-in'
    });
    if (!ok) {
      return;
    }
    this.service.checkin(r.id).subscribe({
      next: () => {
        this.toast.exito('¡Check-in realizado!', `${r.huespedNombre} ya está en la habitación ${r.habitacionNumero}`);
        this.cargar();
      },
      error: () => {}
    });
  }

  verCuenta(id: number): void {
    this.metodo.set('EFECTIVO');
    this.service.cuenta(id).subscribe({ next: c => this.cuenta.set(c), error: () => {} });
  }

  checkout(): void {
    const c = this.cuenta();
    if (!c) {
      return;
    }
    this.procesando.set(true);
    this.service.checkout(c.reserva.id, this.metodo()).subscribe({
      next: () => {
        this.procesando.set(false);
        this.toast.exito('Check-out completado',
          c.saldo > 0 ? `Se cobró S/ ${c.saldo.toFixed(2)}. La habitación ${c.reserva.habitacionNumero} pasa a limpieza.`
                      : `Cuenta saldada. La habitación ${c.reserva.habitacionNumero} pasa a limpieza.`);
        this.cuenta.set(null);
        this.cargar();
      },
      error: () => this.procesando.set(false)
    });
  }

  async cancelar(r: Reserva): Promise<void> {
    const ok = await this.confirm.preguntar({
      titulo: `¿Cancelar la reserva ${r.codigo}?`,
      mensaje: r.totalPagado > 0
        ? `El adelanto de S/ ${r.totalPagado.toFixed(2)} no es reembolsable. La habitación quedará libre para esas fechas.`
        : 'La habitación quedará libre para esas fechas.',
      aceptar: 'Sí, cancelar', peligro: true
    });
    if (!ok) {
      return;
    }
    this.service.cancelar(r.id).subscribe({
      next: () => { this.toast.info('Reserva cancelada', r.codigo); this.cargar(); },
      error: () => {}
    });
  }
}
