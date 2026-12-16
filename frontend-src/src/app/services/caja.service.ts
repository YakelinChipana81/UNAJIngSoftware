import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { MovimientoCaja, Saldo } from '../models/caja';

@Injectable({ providedIn: 'root' })
export class CajaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/caja`;

  listar(): Observable<MovimientoCaja[]> {
    return this.http.get<MovimientoCaja[]>(this.url);
  }

  saldo(): Observable<Saldo> {
    return this.http.get<Saldo>(`${this.url}/saldo`);
  }

  ingreso(m: MovimientoCaja): Observable<MovimientoCaja> {
    return this.http.post<MovimientoCaja>(`${this.url}/ingreso`, m);
  }

  egreso(m: MovimientoCaja): Observable<MovimientoCaja> {
    return this.http.post<MovimientoCaja>(`${this.url}/egreso`, m);
  }
}
