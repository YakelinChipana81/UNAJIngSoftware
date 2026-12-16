import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Compra, CompraRequest } from '../models/compra';

@Injectable({ providedIn: 'root' })
export class CompraService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/compra`;

  listar(): Observable<Compra[]> {
    return this.http.get<Compra[]>(this.url);
  }

  registrar(compra: CompraRequest): Observable<Compra> {
    return this.http.post<Compra>(this.url, compra);
  }
}
