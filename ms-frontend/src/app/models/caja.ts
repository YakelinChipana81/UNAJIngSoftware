export interface MovimientoCaja {
  id?: number;
  fecha?: string;
  tipo: 'INGRESO' | 'EGRESO';
  concepto: string;
  monto: number;
  referencia?: string;
}

export interface Saldo {
  ingresos: number;
  egresos: number;
  saldo: number;
}
