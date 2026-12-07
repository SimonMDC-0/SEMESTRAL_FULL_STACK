/**
 * data/adminData.ts - Definicion de tipos para las transacciones del panel admin.
 * Las transacciones y metricas reales se consultan desde PostgreSQL
 * mediante GET /api/transacciones y GET /api/admin/metricas.
 */

export interface TransaccionAdmin {
  id: string;
  territorio: string;
  comprador: string;
  fecha: string;
  monto: string;
  estado: 'Completado' | 'Pendiente' | 'Cancelado';
}
