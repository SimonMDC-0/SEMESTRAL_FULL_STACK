/**
 * utils/metricas.ts - Calculo de indicadores del panel administrativo
 * utilizando unicamente los datos reales obtenidos desde PostgreSQL.
 */
import type { TransaccionAdmin } from '../data/adminData';
import type { Territorio } from '../data/territorios';
import type { AdminMetricas } from '../services/api';

export interface MetricasCalculadas {
  territoriosVendidos: number;
  territoriosActivos: number;
  usuariosRegistrados: string;
  ingresosDelMes: string;
}

/**
 * Calcula las metricas del panel usando la respuesta de GET /api/admin/metricas
 * o derivandolas de las listas actuales de transacciones y territorios de la BD.
 */
export function calcularMetricasAdmin(
  transacciones: TransaccionAdmin[] = [],
  territorios: Territorio[] = [],
  backendMetricas?: AdminMetricas | null
): MetricasCalculadas {
  if (backendMetricas) {
    return {
      territoriosVendidos: backendMetricas.territoriosVendidos ?? transacciones.length,
      territoriosActivos: backendMetricas.territoriosActivos ?? territorios.length,
      usuariosRegistrados: String(backendMetricas.usuariosRegistrados ?? 0),
      ingresosDelMes: backendMetricas.ingresosDelMes || '$0.0M'
    };
  }

  const totalUsd = transacciones.reduce((acc, tx) => {
    const num = Number(tx.monto.replace(/[^0-9]/g, ''));
    return acc + (isNaN(num) ? 0 : num);
  }, 0);

  return {
    territoriosVendidos: transacciones.length,
    territoriosActivos: territorios.length,
    usuariosRegistrados: '—',
    ingresosDelMes: `$${(totalUsd / 1_000_000).toFixed(1)}M`
  };
}
