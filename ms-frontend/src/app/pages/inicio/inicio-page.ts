import { Component, OnInit, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Saldo } from '../../models/caja';
import { CajaService } from '../../services/caja.service';
import { ProductoService } from '../../services/producto.service';
import { CompraService } from '../../services/compra.service';
import { VentaService } from '../../services/venta.service';

@Component({
  selector: 'app-inicio-page',
  imports: [DecimalPipe, RouterLink],
  templateUrl: './inicio-page.html'
})
export class InicioPage implements OnInit {
  private readonly caja = inject(CajaService);
  private readonly productos = inject(ProductoService);
  private readonly compras = inject(CompraService);
  private readonly ventas = inject(VentaService);

  readonly saldo = signal<Saldo | null>(null);
  readonly totalProductos = signal<number | null>(null);
  readonly totalCompras = signal<number | null>(null);
  readonly totalVentas = signal<number | null>(null);

  ngOnInit(): void {
    this.caja.saldo().subscribe({ next: s => this.saldo.set(s), error: () => {} });
    this.productos.listar().subscribe({ next: p => this.totalProductos.set(p.length), error: () => {} });
    this.compras.listar().subscribe({ next: c => this.totalCompras.set(c.length), error: () => {} });
    this.ventas.listar().subscribe({ next: v => this.totalVentas.set(v.length), error: () => {} });
  }
}
