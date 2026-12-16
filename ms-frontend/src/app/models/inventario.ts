export interface Stock {
  id?: number;
  productoId: number;
  productoNombre?: string;
  cantidad: number;
}

export interface MovimientoInventario {
  id: number;
  fecha: string;
  productoId: number;
  productoNombre: string;
  tipo: 'ENTRADA' | 'SALIDA';
  cantidad: number;
  stockResultante: number;
  referencia: string;
}
