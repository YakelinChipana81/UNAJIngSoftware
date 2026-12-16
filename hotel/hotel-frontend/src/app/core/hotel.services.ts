import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Consumo, Cuenta, Habitacion, Huesped, MetodoPago, Pago, Reserva, ReservaRequest,
  ResumenPago, ResumenReserva, ServicioExtra, TipoHabitacion, EstadoHabitacion,
  Insumo, MovimientoInsumo, ResumenInventario
} from './models';

const API = environment.apiUrl;

@Injectable({ providedIn: 'root' })
export class HabitacionService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Habitacion[]> {
    return this.http.get<Habitacion[]>(`${API}/habitacion`);
  }
  guardar(h: Habitacion): Observable<Habitacion> {
    return this.http.post<Habitacion>(`${API}/habitacion`, h);
  }
  actualizar(id: number, h: Habitacion): Observable<Habitacion> {
    return this.http.put<Habitacion>(`${API}/habitacion/${id}`, h);
  }
  cambiarEstado(id: number, estado: EstadoHabitacion): Observable<Habitacion> {
    return this.http.put<Habitacion>(`${API}/habitacion/${id}/estado`, { estado });
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/habitacion/${id}`);
  }
  listarTipos(): Observable<TipoHabitacion[]> {
    return this.http.get<TipoHabitacion[]>(`${API}/tipo-habitacion`);
  }
  guardarTipo(t: TipoHabitacion): Observable<TipoHabitacion> {
    return this.http.post<TipoHabitacion>(`${API}/tipo-habitacion`, t);
  }
  actualizarTipo(id: number, t: TipoHabitacion): Observable<TipoHabitacion> {
    return this.http.put<TipoHabitacion>(`${API}/tipo-habitacion/${id}`, t);
  }
  eliminarTipo(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/tipo-habitacion/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class HuespedService {
  private readonly http = inject(HttpClient);

  listar(buscar = ''): Observable<Huesped[]> {
    const params = buscar ? new HttpParams().set('buscar', buscar) : undefined;
    return this.http.get<Huesped[]>(`${API}/huesped`, { params });
  }
  guardar(h: Huesped): Observable<Huesped> {
    return this.http.post<Huesped>(`${API}/huesped`, h);
  }
  actualizar(id: number, h: Huesped): Observable<Huesped> {
    return this.http.put<Huesped>(`${API}/huesped/${id}`, h);
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/huesped/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class ReservaService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Reserva[]> {
    return this.http.get<Reserva[]>(`${API}/reserva`);
  }
  resumen(): Observable<ResumenReserva> {
    return this.http.get<ResumenReserva>(`${API}/reserva/resumen`);
  }
  disponibles(ingreso: string, salida: string): Observable<Habitacion[]> {
    const params = new HttpParams().set('ingreso', ingreso).set('salida', salida);
    return this.http.get<Habitacion[]>(`${API}/reserva/disponibles`, { params });
  }
  crear(r: ReservaRequest): Observable<Reserva> {
    return this.http.post<Reserva>(`${API}/reserva`, r);
  }
  checkin(id: number): Observable<Reserva> {
    return this.http.post<Reserva>(`${API}/reserva/${id}/checkin`, {});
  }
  cuenta(id: number): Observable<Cuenta> {
    return this.http.get<Cuenta>(`${API}/reserva/${id}/cuenta`);
  }
  checkout(id: number, metodoPago: MetodoPago): Observable<Reserva> {
    return this.http.post<Reserva>(`${API}/reserva/${id}/checkout`, { metodoPago });
  }
  cancelar(id: number): Observable<Reserva> {
    return this.http.post<Reserva>(`${API}/reserva/${id}/cancelar`, {});
  }
}

@Injectable({ providedIn: 'root' })
export class ConsumoService {
  private readonly http = inject(HttpClient);

  servicios(): Observable<ServicioExtra[]> {
    return this.http.get<ServicioExtra[]>(`${API}/servicio`);
  }
  guardarServicio(s: ServicioExtra): Observable<ServicioExtra> {
    return this.http.post<ServicioExtra>(`${API}/servicio`, s);
  }
  actualizarServicio(id: number, s: ServicioExtra): Observable<ServicioExtra> {
    return this.http.put<ServicioExtra>(`${API}/servicio/${id}`, s);
  }
  eliminarServicio(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/servicio/${id}`);
  }
  porReserva(reservaId: number): Observable<Consumo[]> {
    return this.http.get<Consumo[]>(`${API}/consumo/reserva/${reservaId}`);
  }
  registrar(reservaId: number, servicioId: number, cantidad: number): Observable<Consumo> {
    return this.http.post<Consumo>(`${API}/consumo`, { reservaId, servicioId, cantidad });
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/consumo/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class PagoService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Pago[]> {
    return this.http.get<Pago[]>(`${API}/pago`);
  }
  resumen(): Observable<ResumenPago> {
    return this.http.get<ResumenPago>(`${API}/pago/resumen`);
  }
}

@Injectable({ providedIn: 'root' })
export class InventarioService {
  private readonly http = inject(HttpClient);

  listar(): Observable<Insumo[]> {
    return this.http.get<Insumo[]>(`${API}/insumo`);
  }
  resumen(): Observable<ResumenInventario> {
    return this.http.get<ResumenInventario>(`${API}/insumo/resumen`);
  }
  bajoStock(): Observable<Insumo[]> {
    return this.http.get<Insumo[]>(`${API}/insumo/bajo-stock`);
  }
  movimientos(): Observable<MovimientoInsumo[]> {
    return this.http.get<MovimientoInsumo[]>(`${API}/insumo/movimientos`);
  }
  guardar(i: Insumo): Observable<Insumo> {
    return this.http.post<Insumo>(`${API}/insumo`, i);
  }
  actualizar(id: number, i: Insumo): Observable<Insumo> {
    return this.http.put<Insumo>(`${API}/insumo/${id}`, i);
  }
  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/insumo/${id}`);
  }
  entrada(insumoId: number, cantidad: number, motivo: string): Observable<MovimientoInsumo> {
    return this.http.post<MovimientoInsumo>(`${API}/insumo/entrada`, { insumoId, cantidad, referencia: 'REPOSICION', motivo });
  }
}
