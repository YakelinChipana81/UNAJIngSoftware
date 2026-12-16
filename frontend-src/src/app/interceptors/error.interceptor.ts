import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { NotificacionService } from '../services/notificacion.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notificacion = inject(NotificacionService);
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      notificacion.error(mensaje(error));
      console.error(`${req.method} ${req.url} -> ${error.status}`, error);
      return throwError(() => error);
    })
  );
};

function mensaje(error: HttpErrorResponse): string {
  // Los microservicios responden {"mensaje": "..."} con el motivo exacto (sin saldo, sin stock, etc.)
  const delServidor = error.error?.mensaje;
  if (typeof delServidor === 'string' && delServidor.length > 0) {
    return delServidor;
  }
  switch (error.status) {
    case 0:
      return 'Sin conexiÃ³n con el Gateway o bloqueado por CORS';
    case 400:
      return 'Datos invÃ¡lidos';
    case 404:
      return 'Registro no encontrado';
    case 409:
      return 'No se puede completar la operaciÃ³n';
    case 503:
      return 'Servicio no disponible, intente en unos segundos';
    default:
      return error.status >= 500 ? 'Error en el servidor' : `Error ${error.status}`;
  }
}
