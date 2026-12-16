import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Icon } from '../../ui/icon';
import { ToastService } from '../../ui/ui.services';
import { HuespedService, ReservaService } from '../../core/hotel.services';
import { Habitacion, Huesped, METODOS, MetodoPago, Reserva } from '../../core/models';
import { colorAvatar, hoyISO, iniciales, nochesEntre, normalizar, sumarDias } from '../../core/util';

@Component({
  selector: 'app-nueva-reserva-page',
  imports: [Icon, FormsModule, RouterLink, DecimalPipe, DatePipe],
  templateUrl: './nueva-reserva-page.html',
  styleUrl: './nueva-reserva-page.css'
})
export class NuevaReservaPage implements OnInit {
  private readonly reservaService = inject(ReservaService);
  private readonly huespedService = inject(HuespedService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  protected readonly metodos = METODOS;
  protected readonly iniciales = iniciales;
  protected readonly colorAvatar = colorAvatar;
  protected readonly hoy = hoyISO();
  protected readonly pasos = ['Fechas y habitación', 'Huésped', 'Pago y confirmación'];

  protected readonly paso = signal(1);
  // paso 1
  protected readonly ingreso = signal(this.hoy);
  protected readonly salida = signal(sumarDias(this.hoy, 1));
  protected readonly personas = signal(1);
  protected readonly disponibles = signal<Habitacion[] | null>(null);
  protected readonly buscando = signal(false);
  protected readonly habitacion = signal<Habitacion | null>(null);
  // paso 2
  protected readonly huespedes = signal<Huesped[]>([]);
  protected readonly filtroHuesped = signal('');
  protected readonly huesped = signal<Huesped | null>(null);
  protected readonly creandoHuesped = signal(false);
  protected nuevo: Huesped = this.huespedVacio();
  // paso 3
  protected readonly adelanto = signal(0);
  protected readonly metodo = signal<MetodoPago>('EFECTIVO');
  protected readonly observacion = signal('');
  protected readonly enviando = signal(false);
  protected readonly creada = signal<Reserva | null>(null);

  protected readonly noches = computed(() => nochesEntre(this.ingreso(), this.salida()));
  protected readonly total = computed(() => (this.habitacion()?.tipo.precioNoche ?? 0) * this.noches());
  protected readonly saldo = computed(() => Math.max(0, this.total() - this.adelanto()));
  protected readonly aptas = computed(() =>
    (this.disponibles() ?? []).filter(h => h.tipo.capacidad >= this.personas()));
  protected readonly huespedesFiltrados = computed(() => {
    const q = normalizar(this.filtroHuesped().trim());
    const lista = this.huespedes().filter(h =>
      !q || normalizar(`${h.nombres} ${h.apellidos} ${h.documento} ${h.procedencia ?? ''}`).includes(q));
    return lista.slice(0, 8);
  });

  ngOnInit(): void {
    this.buscar();
    this.huespedService.listar().subscribe({ next: h => this.huespedes.set(h), error: () => {} });
  }

  cambiarFechas(ingreso: string, salida: string): void {
    this.ingreso.set(ingreso);
    if (!salida || salida <= ingreso) {
      salida = sumarDias(ingreso, 1);
    }
    this.salida.set(salida);
    this.buscar();
  }

  buscar(): void {
    if (this.noches() < 1) {
      return;
    }
    this.buscando.set(true);
    this.reservaService.disponibles(this.ingreso(), this.salida()).subscribe({
      next: h => {
        this.disponibles.set(h);
        this.buscando.set(false);
        const sel = this.habitacion();
        if (sel && !h.some(x => x.id === sel.id)) {
          this.habitacion.set(null);
        }
      },
      error: () => { this.disponibles.set([]); this.buscando.set(false); }
    });
  }

  elegirHabitacion(h: Habitacion): void {
    this.habitacion.set(h);
    this.adelanto.set(0);
  }

  elegirHuesped(h: Huesped): void {
    this.huesped.set(h);
    this.creandoHuesped.set(false);
  }

  guardarHuesped(): void {
    this.huespedService.guardar(this.nuevo).subscribe({
      next: h => {
        this.toast.exito('Huésped registrado', `${h.nombres} ${h.apellidos}`);
        this.huespedes.update(l => [h, ...l]);
        this.huesped.set(h);
        this.creandoHuesped.set(false);
        this.nuevo = this.huespedVacio();
      },
      error: () => {}
    });
  }

  irA(paso: number): void {
    if (paso >= 2 && !this.habitacion()) {
      this.toast.info('Falta la habitación', 'Elija una habitación disponible para continuar');
      return;
    }
    if (paso >= 3 && !this.huesped()) {
      this.toast.info('Falta el huésped', 'Seleccione o registre al huésped');
      return;
    }
    this.paso.set(paso);
  }

  cambiarAdelanto(valor: number | string | null): void {
    const n = Number(valor);
    this.adelanto.set(Number.isFinite(n) && n > 0 ? n : 0);
  }

  fijarAdelanto(pct: number): void {
    this.adelanto.set(Math.round(this.total() * pct) / 100);
  }

  confirmar(): void {
    const hab = this.habitacion();
    const hue = this.huesped();
    if (!hab || !hue) {
      return;
    }
    this.enviando.set(true);
    this.reservaService.crear({
      huespedId: hue.id!, habitacionId: hab.id!, fechaIngreso: this.ingreso(), fechaSalida: this.salida(),
      adelanto: this.adelanto(), metodoPago: this.adelanto() > 0 ? this.metodo() : null, observacion: this.observacion()
    }).subscribe({
      next: r => {
        this.enviando.set(false);
        this.creada.set(r);
        this.toast.exito('¡Reserva confirmada!', `${r.codigo} · Habitación ${r.habitacionNumero}`);
      },
      error: () => this.enviando.set(false)
    });
  }

  checkinAhora(): void {
    const r = this.creada();
    if (!r) {
      return;
    }
    this.reservaService.checkin(r.id).subscribe({
      next: () => {
        this.toast.exito('¡Check-in realizado!', `${r.huespedNombre} ya está en la habitación ${r.habitacionNumero}`);
        this.router.navigate(['/inicio']);
      },
      error: () => {}
    });
  }

  otraReserva(): void {
    this.creada.set(null);
    this.habitacion.set(null);
    this.huesped.set(null);
    this.adelanto.set(0);
    this.observacion.set('');
    this.paso.set(1);
    this.buscar();
  }

  private huespedVacio(): Huesped {
    return { documento: '', nombres: '', apellidos: '', telefono: '', email: '', procedencia: '' };
  }
}
