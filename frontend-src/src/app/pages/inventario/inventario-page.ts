import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { MovimientoInventario, Stock } from '../../models/inventario';
import { InventarioService } from '../../services/inventario.service';

@Component({
  selector: 'app-inventario-page',
  imports: [DatePipe],
  templateUrl: './inventario-page.html'
})
export class InventarioPage implements OnInit {
  private readonly service = inject(InventarioService);

  readonly stock = signal<Stock[]>([]);
  readonly movimientos = signal<MovimientoInventario[]>([]);

  ngOnInit(): void {
    this.service.listarStock().subscribe({ next: d => this.stock.set(d), error: () => this.stock.set([]) });
    this.service.movimientos().subscribe({ next: d => this.movimientos.set(d), error: () => this.movimientos.set([]) });
  }
}
