import { apiFetch } from './api';
import type { DetalleTransaccion, TransaccionAdmin } from '../data/adminData';

export type EstadoOrdenApi = 'PENDIENTE' | 'COMPLETADO' | 'CANCELADO';

export interface OrdenItemRequest {
  productoId: number;
  cantidad: number;
}

export interface OrdenApiRequest {
  items: OrdenItemRequest[];
  compradorNombre: string;
  compradorEmail: string;
  compradorTelefono?: string;
  metodoPago: string;
}

export interface OrdenApiResponse {
  id: number;
  codigo: string;
  usuarioId: number;
  compradorNombre: string;
  compradorEmail: string;
  compradorTelefono: string | null;
  metodoPago: string;
  fecha: string;
  total: number;
  totalFormateado: string;
  estado: EstadoOrdenApi;
  detalles: DetalleTransaccion[];
}

function mapEstadoToUi(
  estado: EstadoOrdenApi
): 'Completado' | 'Pendiente' | 'Cancelado' {
  switch (estado) {
    case 'COMPLETADO':
      return 'Completado';
    case 'CANCELADO':
      return 'Cancelado';
    default:
      return 'Pendiente';
  }
}

export function mapEstadoToApi(
  estado: 'Completado' | 'Pendiente' | 'Cancelado'
): EstadoOrdenApi {
  switch (estado) {
    case 'Completado':
      return 'COMPLETADO';
    case 'Cancelado':
      return 'CANCELADO';
    default:
      return 'PENDIENTE';
  }
}

function formatFecha(iso: string): string {
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return iso;
  const d = String(date.getDate()).padStart(2, '0');
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const y = date.getFullYear();
  return `${d}/${m}/${y}`;
}

export function mapOrdenToTransaccion(o: OrdenApiResponse): TransaccionAdmin {
  const territorioResumen =
    o.detalles.length > 0
      ? o.detalles.map((d) => d.productoNombre).join(', ')
      : 'Sin detalle';

  return {
    id: o.codigo,
    numericId: o.id,
    territorio: territorioResumen,
    comprador: `${o.compradorNombre} (${o.compradorEmail})`,
    fecha: formatFecha(o.fecha),
    monto: o.totalFormateado || `$${o.total.toLocaleString('en-US')}`,
    estado: mapEstadoToUi(o.estado),
    metodoPago: o.metodoPago,
    detalles: o.detalles
  };
}

export async function crearOrden(
  payload: OrdenApiRequest
): Promise<TransaccionAdmin> {
  const res = await apiFetch<OrdenApiResponse>('/ordenes', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
  return mapOrdenToTransaccion(res);
}

export async function getMisOrdenes(): Promise<TransaccionAdmin[]> {
  const data = await apiFetch<OrdenApiResponse[]>('/ordenes/mis-ordenes');
  return data.map(mapOrdenToTransaccion);
}

export async function getAllOrdenes(): Promise<TransaccionAdmin[]> {
  const data = await apiFetch<OrdenApiResponse[]>('/ordenes');
  return data.map(mapOrdenToTransaccion);
}

export async function actualizarEstadoOrden(
  id: number,
  estado: EstadoOrdenApi
): Promise<TransaccionAdmin> {
  const res = await apiFetch<OrdenApiResponse>(`/ordenes/${id}/estado`, {
    method: 'PATCH',
    body: JSON.stringify({ estado })
  });
  return mapOrdenToTransaccion(res);
}

export async function eliminarOrden(id: number): Promise<void> {
  await apiFetch<void>(`/ordenes/${id}`, {
    method: 'DELETE'
  });
}
