export type EstadoHabitacion = 'DISPONIBLE' | 'OCUPADA' | 'LIMPIEZA' | 'MANTENIMIENTO';
export type EstadoReserva = 'RESERVADA' | 'HOSPEDADO' | 'FINALIZADA' | 'CANCELADA';
export type MetodoPago = 'EFECTIVO' | 'TARJETA' | 'YAPE' | 'PLIN';
export type CategoriaServicio = 'ALIMENTOS' | 'MINIBAR' | 'TOURS' | 'LAVANDERIA' | 'TRASLADOS' | 'OTROS';
export type CategoriaInsumo = 'MINIBAR' | 'AMENITIES' | 'LIMPIEZA' | 'ALIMENTOS';

export interface TipoHabitacion {
  id?: number;
  nombre: string;
  descripcion: string;
  capacidad: number;
  precioNoche: number;
}

export interface Habitacion {
  id?: number;
  numero: string;
  piso: number;
  estado: EstadoHabitacion;
  tipo: TipoHabitacion;
}

export interface Huesped {
  id?: number;
  documento: string;
  nombres: string;
  apellidos: string;
  telefono: string;
  email: string;
  procedencia: string;
}

export interface Reserva {
  id: number;
  codigo: string;
  huespedId: number;
  huespedNombre: string;
  huespedDocumento: string;
  habitacionId: number;
  habitacionNumero: string;
  tipoHabitacion: string;
  fechaIngreso: string;
  fechaSalida: string;
  noches: number;
  precioNoche: number;
  totalHospedaje: number;
  totalConsumos: number;
  totalPagado: number;
  estado: EstadoReserva;
  observacion?: string;
  fechaRegistro: string;
  fechaCheckin?: string;
  fechaCheckout?: string;
}

export interface ReservaRequest {
  huespedId: number;
  habitacionId: number;
  fechaIngreso: string;
  fechaSalida: string;
  adelanto: number;
  metodoPago: MetodoPago | null;
  observacion: string;
}

export interface Consumo {
  id: number;
  reservaId: number;
  servicioId: number;
  servicioNombre: string;
  categoria: CategoriaServicio;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
  fecha: string;
}

export interface Cuenta {
  reserva: Reserva;
  consumos: Consumo[];
  totalHospedaje: number;
  totalConsumos: number;
  total: number;
  pagado: number;
  saldo: number;
}

export interface ResumenReserva {
  reservadas: number;
  hospedados: number;
  llegadasHoy: number;
  salidasHoy: number;
  finalizadas: number;
}

export interface ServicioExtra {
  id?: number;
  nombre: string;
  categoria: CategoriaServicio;
  precio: number;
  activo: boolean;
  insumoId?: number | null;
}

export interface Pago {
  id: number;
  reservaId: number;
  codigoReserva: string;
  huespedNombre: string;
  concepto: 'ADELANTO' | 'SALDO';
  metodo: MetodoPago;
  monto: number;
  fecha: string;
}

export interface ResumenPago {
  totalHoy: number;
  totalGeneral: number;
  cantidadHoy: number;
  porMetodo: Record<string, number>;
  ultimos7Dias: { fecha: string; total: number }[];
}

export const METODOS: { valor: MetodoPago; texto: string; icono: string }[] = [
  { valor: 'EFECTIVO', texto: 'Efectivo', icono: 'cash' },
  { valor: 'TARJETA', texto: 'Tarjeta', icono: 'card' },
  { valor: 'YAPE', texto: 'Yape', icono: 'phone' },
  { valor: 'PLIN', texto: 'Plin', icono: 'phone' }
];

export const ESTADOS_HABITACION: { valor: EstadoHabitacion; texto: string; icono: string }[] = [
  { valor: 'DISPONIBLE', texto: 'Disponible', icono: 'check' },
  { valor: 'OCUPADA', texto: 'Ocupada', icono: 'user' },
  { valor: 'LIMPIEZA', texto: 'Limpieza', icono: 'sparkles' },
  { valor: 'MANTENIMIENTO', texto: 'Mantenimiento', icono: 'wrench' }
];

export const CATEGORIAS: { valor: CategoriaServicio; texto: string; icono: string }[] = [
  { valor: 'ALIMENTOS', texto: 'Alimentos', icono: 'coffee' },
  { valor: 'MINIBAR', texto: 'Minibar', icono: 'bottle' },
  { valor: 'TOURS', texto: 'Tours', icono: 'map' },
  { valor: 'LAVANDERIA', texto: 'Lavandería', icono: 'shirt' },
  { valor: 'TRASLADOS', texto: 'Traslados', icono: 'car' },
  { valor: 'OTROS', texto: 'Otros', icono: 'tag' }
];

export interface Insumo {
  id?: number;
  nombre: string;
  categoria: CategoriaInsumo;
  unidad: string;
  stock: number;
  stockMinimo: number;
  costoUnitario: number;
}

export interface MovimientoInsumo {
  id: number;
  fecha: string;
  insumoId: number;
  insumoNombre: string;
  tipo: 'ENTRADA' | 'SALIDA';
  cantidad: number;
  stockResultante: number;
  referencia: string;
  motivo?: string;
}

export interface ResumenInventario {
  insumos: number;
  bajoStock: number;
  agotados: number;
  valorTotal: number;
}

export const CATEGORIAS_INSUMO: { valor: CategoriaInsumo; texto: string; icono: string }[] = [
  { valor: 'MINIBAR', texto: 'Minibar', icono: 'bottle' },
  { valor: 'AMENITIES', texto: 'Amenities', icono: 'sparkles' },
  { valor: 'LIMPIEZA', texto: 'Limpieza', icono: 'shirt' },
  { valor: 'ALIMENTOS', texto: 'Alimentos', icono: 'coffee' }
];
