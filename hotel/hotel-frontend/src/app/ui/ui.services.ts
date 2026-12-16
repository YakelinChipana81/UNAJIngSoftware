import { Injectable, computed, signal } from '@angular/core';

export interface Toast {
  id: number;
  tipo: 'exito' | 'error' | 'info';
  titulo: string;
  mensaje?: string;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly toasts = signal<Toast[]>([]);
  private seq = 0;

  exito(titulo: string, mensaje?: string): void {
    this.mostrar({ tipo: 'exito', titulo, mensaje });
  }
  error(titulo: string, mensaje?: string): void {
    this.mostrar({ tipo: 'error', titulo, mensaje });
  }
  info(titulo: string, mensaje?: string): void {
    this.mostrar({ tipo: 'info', titulo, mensaje });
  }
  cerrar(id: number): void {
    this.toasts.update(l => l.filter(t => t.id !== id));
  }
  private mostrar(t: Omit<Toast, 'id'>): void {
    const id = ++this.seq;
    this.toasts.update(l => [...l.slice(-3), { ...t, id }]);
    setTimeout(() => this.cerrar(id), t.tipo === 'error' ? 6500 : 4000);
  }
}

export interface Confirmacion {
  titulo: string;
  mensaje: string;
  aceptar?: string;
  peligro?: boolean;
}

@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly actual = signal<Confirmacion | null>(null);
  private resolver?: (v: boolean) => void;

  preguntar(c: Confirmacion): Promise<boolean> {
    this.resolver?.(false);
    this.actual.set(c);
    return new Promise(res => (this.resolver = res));
  }
  responder(valor: boolean): void {
    this.resolver?.(valor);
    this.resolver = undefined;
    this.actual.set(null);
  }
}

@Injectable({ providedIn: 'root' })
export class LoadingService {
  private readonly pendientes = signal(0);
  readonly cargando = computed(() => this.pendientes() > 0);

  iniciar(): void {
    this.pendientes.update(n => n + 1);
  }
  terminar(): void {
    this.pendientes.update(n => Math.max(0, n - 1));
  }
}
