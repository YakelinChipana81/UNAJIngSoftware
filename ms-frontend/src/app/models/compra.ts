export interface DetalleCompra {
  id?: number;
  productoId: number;
  productoNombre?: string;
  cantidad: number;
  precioUnitario: number;
  subtotal?: number;
}

export interface Compra {
  id?: number;
  fecha?: string;
  proveedorId: number;
  proveedorNombre?: string;
  total?: number;
  detalles: DetalleCompra[];
}

export interface CompraRequest {
  proveedorId: number;
  detalles: { productoId: number; cantidad: number; precioUnitario: number }[];
}
