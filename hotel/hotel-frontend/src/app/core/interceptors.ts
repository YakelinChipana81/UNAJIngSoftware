import { HttpErrorResponse, HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, finalize, tap, throwError } from 'rxjs';
import { LoadingService, ToastService } from '../ui/ui.services';

/** Guía 4: agrega X-Request-Id y X-Client, y lee el header X-Gateway de la respuesta. */
export const headersInterceptor: HttpInterceptorFn = (req, next) => {
  const requestId = crypto.randomUUID();
  const peticion = req.clone({
    setHeaders: {
      'Content-Type': 'application/json',
      'X-Request-Id': requestId,
      'X-Client': 'hotel-frontend'
    }
  });
  return next(peticion).pipe(
    tap(evento => {
      if (evento instanceof HttpResponse) {
        console.log(`[${requestId}] ${req.method} ${req.url} -> ${evento.status}`,
          `X-Gateway: ${evento.headers.get('X-Gateway')}`);
      }
    })
  );
};

/** Muestra la barra de carga mientras haya peticiones en curso. */
export const loadingInterceptor: HttpInterceptorFn = (req, next) => {
  const loading = inject(LoadingService);
  loading.iniciar();
  return next(req).pipe(finalize(() => loading.terminar()));
};

/** Convierte cualquier error HTTP en un aviso entendible (usa el {"mensaje"} de los microservicios). */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toast = inject(ToastService);
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const del = error.error?.mensaje;
      if (typeof del === 'string' && del) {
        toast.error(error.status >= 500 ? 'Servicio no disponible' : 'No se pudo completar', del);
      } else if (error.status === 0) {
        toast.error('Sin conexión', 'No hay respuesta del Gateway (puerto 8080) o fue bloqueado por CORS');
      } else if (error.status === 503) {
        toast.error('Servicio no disponible', 'Intente nuevamente en unos segundos');
      } else {
        toast.error('Error ' + error.status, 'Ocurrió un problema en el servidor');
      }
      console.error(`${req.method} ${req.url} -> ${error.status}`, error);
      return throwError(() => error);
    })
  );
};
