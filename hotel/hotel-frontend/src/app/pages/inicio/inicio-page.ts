import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe, TitleCasePipe } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { Icon } from '../../ui/icon';
import { ToastService } from '../../ui/ui.services';
import { HabitacionService, InventarioService, PagoService, ReservaService } from '../../core/hotel.services';
import { EstadoHabitacion, Habitacion, Insumo, Reserva, ResumenPago, ESTADOS_HABITACION, METODOS } from '../../core/models';
import { colorAvatar, hoyISO, iniciales } from '../../core/util';

@Component({
  selector: 'app-inicio-page',
  imports: [Icon, RouterLink, DecimalPipe, DatePipe, TitleCasePipe],
  templateUrl: './inicio-page.html',
  styleUrl: './inicio-page.css'
})
export class InicioPage implements OnInit {
  private readonly habitacionService = inject(HabitacionService);
  private readonly reservaService = inject(ReservaService);
  private readonly pagoService = inject(PagoService);
  private readonly inventarioService = inject(InventarioService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  protected readonly estados = ESTADOS_HABITACION;
  protected readonly iniciales = iniciales;
  protected readonly colorAvatar = colorAvatar;
  protected readonly hoy = hoyISO();
  protected readonly saludo = this.calcularSaludo();

  protected readonly habitaciones = signal<Habitacion[]>([]);
  protected readonly reservas = signal<Reserva[]>([]);
  protected readonly resumenPago = signal<ResumenPago | null>(null);
  protected readonly cargado = signal(false);
  protected readonly porReponer = signal<Insumo[]>([]);

  protected readonly conteo = computed(() => {
    const c: Record<EstadoHabitacion, number> = { DISPONIBLE: 0, OCUPADA: 0, LIMPIEZA: 0, MANTENIMIENTO: 0 };
    this.habitaciones().forEach(h => c[h.estado]++);
    return c;
  });
  protected readonly ocupacion = computed(() => {
    const total = this.habitaciones().length;
    return total ? Math.round((this.conteo().OCUPADA * 100) / total) : 0;
  });
  protected readonly pisos = computed(() => {
    const mapa = new Map<number, Habitacion[]>();
    for (const h of this.habitaciones()) {
      mapa.set(h.piso, [...(mapa.get(h.piso) ?? []), h]);
    }
    return [...mapa.entries()].sort((a, b) => b[0] - a[0]).map(([piso, habs]) => ({ piso, habs }));
  });
  protected readonly hospedados = computed(() => this.reservas().filter(r => r.estado === 'HOSPEDADO'));
  protected readonly llegadas = computed(() =>
    this.reservas().filter(r => r.estado === 'RESERVADA' && r.fechaIngreso <= this.hoy));
  protected readonly proximas = computed(() =>
    this.reservas().filter(r => r.estado === 'RESERVADA' && r.fechaIngreso > this.hoy).slice(0, 4));
  protected readonly salidas = computed(() =>
    this.hospedados().filter(r => r.fechaSalida <= this.hoy));
  protected readonly maxDia = computed(() =>
    Math.max(1, ...(this.resumenPago()?.ultimos7Dias ?? []).map(d => d.total)));
  protected readonly metodos = computed(() => {
    const r = this.resumenPago();
    if (!r) {
      return [];
    }
    const total = Object.values(r.porMetodo).reduce((a, b) => a + b, 0) || 1;
    return METODOS.map(m => ({ ...m, monto: r.porMetodo[m.valor] ?? 0, pct: Math.round(((r.porMetodo[m.valor] ?? 0) * 100) / total) }));
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.habitacionService.listar().subscribe({
      next: h => { this.habitaciones.set(h); this.cargado.set(true); },
      error: () => this.cargado.set(true)
    });
    this.reservaService.listar().subscribe({ next: r => this.reservas.set(r), error: () => {} });
    this.pagoService.resumen().subscribe({ next: r => this.resumenPago.set(r), error: () => {} });
    this.inventarioService.bajoStock().subscribe({ next: i => this.porReponer.set(i), error: () => this.porReponer.set([]) });
  }

  huespedEn(h: Habitacion): Reserva | undefined {
    return this.hospedados().find(r => r.habitacionId === h.id);
  }

  checkin(r: Reserva): void {
    this.reservaService.checkin(r.id).subscribe({
      next: () => {
        this.toast.exito('¡Bienvenido!', `${r.huespedNombre} ingresó a la habitación ${r.habitacionNumero}`);
        this.cargar();
      },
      error: () => {}
    });
  }

  checkout(r: Reserva): void {
    this.router.navigate(['/reservas'], { queryParams: { checkout: r.id } });
  }

  private calcularSaludo(): string {
    const h = new Date().getHours();
    return h < 12 ? 'Buenos días' : h < 19 ? 'Buenas tardes' : 'Buenas noches';
  }
}
