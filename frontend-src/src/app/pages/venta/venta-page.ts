import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Venta, DetalleVenta } from '../../models/venta';
import { Producto } from '../../models/producto';
import { Cliente } from '../../models/cliente';
import { VentaService } from '../../services/venta.service';
import { ProductoService } from '../../services/producto.service';
import { ClienteService } from '../../services/cliente.service';
import { InventarioService } from '../../services/inventario.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-venta-page',
  imports: [ReactiveFormsModule, DecimalPipe, DatePipe],
  templateUrl: './venta-page.html'
})
export class VentaPage implements OnInit {
  private readonly service = inject(VentaService);
  private readonly productoService = inject(ProductoService);
  private readonly clienteService = inject(ClienteService);
  private readonly inventarioService = inject(InventarioService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);

  readonly ventas = signal<Venta[]>([]);
  readonly clientes = signal<Cliente[]>([]);
  readonly productos = signal<Producto[]>([]);
  /** productoId -> cantidad disponible */
  readonly stock = signal<Record<number, number>>({});
  readonly lineas = signal<DetalleVenta[]>([]);
  readonly abierta = signal<number | null>(null);
  readonly total = computed(() =>
    this.lineas().reduce((s, l) => s + l.cantidad * l.precioUnitario, 0));

  readonly cabecera = this.fb.nonNullable.group({
    clienteId: [0, [Validators.min(1)]]
  });
  readonly item = this.fb.nonNullable.group({
    productoId: [0, [Validators.min(1)]],
    cantidad: [1, [Validators.required, Validators.min(1)]]
  });

  ngOnInit(): void {
    this.listar();
    this.clienteService.listar().subscribe({ next: d => this.clientes.set(d), error: () => {} });
    this.productoService.listar().subscribe({ next: d => this.productos.set(d), error: () => {} });
  }

  listar(): void {
    this.service.listar().subscribe({ next: d => this.ventas.set(d), error: () => this.ventas.set([]) });
    this.inventarioService.listarStock().subscribe({
      next: d => {
        const mapa: Record<number, number> = {};
        d.forEach(s => mapa[s.productoId] = s.cantidad);
        this.stock.set(mapa);
      },
      error: () => this.stock.set({})
    });
  }

  disponible(productoId?: number): number {
    return productoId ? this.stock()[productoId] ?? 0 : 0;
  }

  agregar(): void {
    if (this.item.invalid) {
      this.item.markAllAsTouched();
      return;
    }
    const v = this.item.getRawValue();
    const producto = this.productos().find(p => p.id === v.productoId);
    if (!producto) {
      return;
    }
    const yaAgregado = this.lineas()
      .filter(l => l.productoId === v.productoId)
      .reduce((s, l) => s + l.cantidad, 0);
    if (v.cantidad + yaAgregado > this.disponible(v.productoId)) {
      this.notificacion.error(`Stock insuficiente de ${producto.nombre}: hay ${this.disponible(v.productoId)}`);
      return;
    }
    this.lineas.update(ls => [...ls, {
      productoId: v.productoId,
      productoNombre: producto.nombre,
      cantidad: v.cantidad,
      precioUnitario: producto.precioVenta
    }]);
    this.item.reset();
  }

  quitar(indice: number): void {
    this.lineas.update(ls => ls.filter((_, i) => i !== indice));
  }

  registrar(): void {
    const clienteId = this.cabecera.getRawValue().clienteId;
    if (clienteId < 1) {
      this.notificacion.error('Seleccione un cliente');
      return;
    }
    if (this.lineas().length === 0) {
      this.notificacion.error('Agregue al menos un producto');
      return;
    }
    this.service.registrar({
      clienteId,
      detalles: this.lineas().map(l => ({ productoId: l.productoId, cantidad: l.cantidad }))
    }).subscribe({
      next: v => {
        this.notificacion.exito(`Venta NÂ° ${v.id} registrada: entrÃ³ S/ ${v.total?.toFixed(2)} a caja y bajÃ³ el stock`);
        this.lineas.set([]);
        this.cabecera.reset();
        this.listar();
      },
      error: () => this.listar()
    });
  }

  alternar(id?: number): void {
    this.abierta.set(this.abierta() === id ? null : id ?? null);
  }
}
