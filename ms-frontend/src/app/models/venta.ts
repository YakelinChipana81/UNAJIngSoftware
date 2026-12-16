export interface DetalleVenta {
  id?: number;
  productoId: number;
  productoNombre?: string;
  cantidad: number;
  precioUnitario: number;
  subtotal?: number;
}

export interface Venta {
  id?: number;
  fecha?: string;
  clienteId: number;
  clienteNombre?: string;
  total?: number;
  detalles: DetalleVenta[];
}

export interface VentaRequest {
  clienteId: number;
  detalles: { productoId: number; cantidad: number }[];
}
