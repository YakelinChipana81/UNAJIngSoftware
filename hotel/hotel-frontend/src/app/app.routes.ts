import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: 'inicio', title: 'Panel · Hotel Titicaca', loadComponent: () => import('./pages/inicio/inicio-page').then(m => m.InicioPage) },
  { path: 'habitaciones', title: 'Habitaciones · Hotel Titicaca', loadComponent: () => import('./pages/habitaciones/habitaciones-page').then(m => m.HabitacionesPage) },
  { path: 'reservas', title: 'Reservas · Hotel Titicaca', loadComponent: () => import('./pages/reservas/reservas-page').then(m => m.ReservasPage) },
  { path: 'reservas/nueva', title: 'Nueva reserva · Hotel Titicaca', loadComponent: () => import('./pages/nueva-reserva/nueva-reserva-page').then(m => m.NuevaReservaPage) },
  { path: 'huespedes', title: 'Huéspedes · Hotel Titicaca', loadComponent: () => import('./pages/huespedes/huespedes-page').then(m => m.HuespedesPage) },
  { path: 'inventario', title: 'Inventario · Hotel Titicaca', loadComponent: () => import('./pages/inventario/inventario-page').then(m => m.InventarioPage) },
  { path: 'consumos', title: 'Consumos · Hotel Titicaca', loadComponent: () => import('./pages/consumos/consumos-page').then(m => m.ConsumosPage) },
  { path: 'pagos', title: 'Pagos · Hotel Titicaca', loadComponent: () => import('./pages/pagos/pagos-page').then(m => m.PagosPage) },
  { path: '', redirectTo: 'inicio', pathMatch: 'full' },
  { path: '**', redirectTo: 'inicio' }
];
