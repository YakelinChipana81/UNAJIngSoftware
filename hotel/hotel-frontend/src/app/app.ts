import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Icon } from './ui/icon';
import { ConfirmService, LoadingService, ToastService } from './ui/ui.services';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, DatePipe, Icon],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly loading = inject(LoadingService);
  protected readonly toast = inject(ToastService);
  protected readonly confirm = inject(ConfirmService);
  protected readonly menuAbierto = signal(false);
  protected readonly ahora = signal(new Date());
  protected readonly turno = computed(() => {
    const h = this.ahora().getHours();
    return h < 14 ? 'mañana' : h < 22 ? 'tarde' : 'noche';
  });

  protected readonly menu = [
    { ruta: '/inicio', texto: 'Panel', icono: 'dashboard' },
    { ruta: '/reservas', texto: 'Reservas', icono: 'calendar' },
    { ruta: '/habitaciones', texto: 'Habitaciones', icono: 'bed' },
    { ruta: '/huespedes', texto: 'Huéspedes', icono: 'users' },
    { ruta: '/consumos', texto: 'Consumos', icono: 'coffee' },
    { ruta: '/inventario', texto: 'Inventario', icono: 'package' },
    { ruta: '/pagos', texto: 'Pagos', icono: 'wallet' }
  ];

  constructor() {
    const reloj = setInterval(() => this.ahora.set(new Date()), 30000);
    inject(DestroyRef).onDestroy(() => clearInterval(reloj));
  }
}
