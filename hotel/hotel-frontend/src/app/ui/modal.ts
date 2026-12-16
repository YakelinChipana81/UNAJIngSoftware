import { Component, input, output } from '@angular/core';
import { Icon } from './icon';

@Component({
  selector: 'app-modal',
  imports: [Icon],
  template: `
    @if (abierto()) {
      <div class="modal-fondo" (click)="cerrar.emit()">
        <div class="modal" [class.modal-ancho]="ancho()" (click)="$event.stopPropagation()" role="dialog" aria-modal="true">
          <header class="modal-cab">
            <div>
              <h3>{{ titulo() }}</h3>
              @if (subtitulo()) {
                <p>{{ subtitulo() }}</p>
              }
            </div>
            <button type="button" class="btn-icono" (click)="cerrar.emit()" aria-label="Cerrar">
              <app-icon name="x" />
            </button>
          </header>
          <div class="modal-cuerpo">
            <ng-content />
          </div>
          <footer class="modal-pie">
            <ng-content select="[pie]" />
          </footer>
        </div>
      </div>
    }
  `,
  host: { '(document:keydown.escape)': 'abierto() && cerrar.emit()' }
})
export class Modal {
  readonly abierto = input(false);
  readonly titulo = input('');
  readonly subtitulo = input('');
  readonly ancho = input(false);
  readonly cerrar = output<void>();
}
