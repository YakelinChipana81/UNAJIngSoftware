export interface Producto {
  id?: number;
  nombre: string;
  precioVenta: number;
  categoria: { id: number; nombre?: string };
}
