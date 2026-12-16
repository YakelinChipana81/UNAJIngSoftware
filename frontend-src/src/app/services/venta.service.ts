import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Venta, VentaRequest } from '../models/venta';

@Injectable({ providedIn: 'root' })
export class VentaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/venta`;

  listar(): Observable<Venta[]> {
    return this.http.get<Venta[]>(this.url);
  }

  registrar(venta: VentaRequest): Observable<Venta> {
    return this.http.post<Venta>(this.url, venta);
  }
}
