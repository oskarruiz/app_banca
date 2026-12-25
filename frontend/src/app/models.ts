export interface Producto {
  id?: number;
  codigo: string;
  nombre: string;
  tipo: string;
  descripcion?: string;
  tasaInteresAnual: number;
  montoMinimo: number;
  moneda: 'COP' | 'USD';
  estado: 'ACTIVO' | 'INACTIVO';
  fechaCreacion?: string;
  fechaActualizacion?: string;
}

export interface Solicitud {
  id?: number;
  numeroDocumento: string;
  codigoProducto: string;
  montoInicial: number;
  moneda: 'COP' | 'USD';
  estado: 'PENDIENTE' | 'APROBADA' | 'RECHAZADA';
  motivoRechazo?: string;
  fechaCreacion?: string;
  fechaAprobacion?: string;
}

export interface SolicitudRequest {
  numeroDocumento: string;
  codigoProducto: string;
  montoInicial: number;
  moneda: 'COP' | 'USD';
}

export interface ProductoRequest {
  codigo: string;
  nombre: string;
  tipo: string;
  descripcion?: string;
  tasaInteresAnual: number;
  montoMinimo: number;
  moneda: 'COP' | 'USD';
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  number: number;
  size: number;
  totalPages: number;
}

export const TIPOS = [
  'CUENTA_AHORROS',
  'CUENTA_CORRIENTE',
  'CDT',
  'TARJETA_CREDITO',
  'CREDITO_CONSUMO'
] as const;
