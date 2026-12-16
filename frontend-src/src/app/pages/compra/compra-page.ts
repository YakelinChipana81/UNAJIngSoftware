import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Compra, DetalleCompra } from '../../models/compra';
import { Producto } from '../../models/producto';
import { Proveedor } from '../../models/proveedor';
import { Saldo } from '../../models/caja';
import { CompraService } from '../../services/compra.service';
import { ProductoService } from '../../services/producto.service';
import { ProveedorService } from '../../services/proveedor.service';
import { CajaService } from '../../services/caja.service';
import { NotificacionService } from '../../services/notificacion.service';

@Component({
  selector: 'app-compra-page',
  imports: [ReactiveFormsModule, DecimalPipe, DatePipe],
  templateUrl: './compra-page.html'
})
export class CompraPage implements OnInit {
  private readonly service = inject(CompraService);
  private readonly productoService = inject(ProductoService);
  private readonly proveedorService = inject(ProveedorService);
  private readonly cajaService = inject(CajaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly fb = inject(FormBuilder);

  readonly compras = signal<Compra[]>([]);
  readonly proveedores = signal<Proveedor[]>([]);
  readonly productos = signal<Producto[]>([]);
  readonly saldo = signal<Saldo | null>(null);
  readonly lineas = signal<DetalleCompra[]>([]);
  readonly abierta = signal<number | null>(null);
  readonly total = computed(() =>
    this.lineas().reduce((s, l) => s + l.cantidad * l.precioUnitario, 0));

  readonly cabecera = this.fb.nonNullable.group({
    proveedorId: [0, [Validators.min(1)]]
  });
  readonly item = this.fb.nonNullable.group({
    productoId: [0, [Validators.min(1)]],
    cantidad: [1, [Validators.required, Validators.min(1)]],
    precioUnitario: [0, [Validators.required, Validators.min(0.01)]]
  });

  ngOnInit(): void {
    this.listar();
    this.proveedorService.listar().subscribe({ next: d => this.proveedores.set(d), error: () => {} });
    this.productoService.listar().subscribe({ next: d => this.productos.set(d), error: () => {} });
  }

  listar(): void {
    this.service.listar().subscribe({ next: d => this.compras.set(d), error: () => this.compras.set([]) });
    this.cajaService.saldo().subscribe({ next: s => this.saldo.set(s), error: () => this.saldo.set(null) });
  }

  agregar(): void {
    if (this.item.invalid) {
      this.item.markAllAsTouched();
      return;
    }
    const v = this.item.getRawValue();
    const producto = this.productos().find(p => p.id === v.productoId);
    this.lineas.update(ls => [...ls, {
      productoId: v.productoId,
      productoNombre: producto?.nombre,
      cantidad: v.cantidad,
      precioUnitario: v.precioUnitario
    }]);
    this.item.reset();
  }

  quitar(indice: number): void {
    this.lineas.update(ls => ls.filter((_, i) => i !== indice));
  }

  registrar(): void {
    const proveedorId = this.cabecera.getRawValue().proveedorId;
    if (proveedorId < 1) {
      this.notificacion.error('Seleccione un proveedor');
      return;
    }
    if (this.lineas().length === 0) {
      this.notificacion.error('Agregue al menos un producto');
      return;
    }
    this.service.registrar({
      proveedorId,
      detalles: this.lineas().map(l => ({
        productoId: l.productoId, cantidad: l.cantidad, precioUnitario: l.precioUnitario
      }))
    }).subscribe({
      next: c => {
        this.notificacion.exito(`Compra NÂ° ${c.id} registrada: saliÃ³ S/ ${c.total?.toFixed(2)} de caja y subiÃ³ el stock`);
        this.lineas.set([]);
        this.cabecera.reset();
        this.listar();
      },
      error: () => {}
    });
  }

  alternar(id?: number): void {
    this.abierta.set(this.abierta() === id ? null : id ?? null);
  }
}
