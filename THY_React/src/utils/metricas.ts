/**
 * utils/metricas.ts - Funciones de cálculo y agregación para métricas administrativas
 */
import type { TransaccionAdmin } from '../data/adminData';
import type { Territorio } from '../data/territorios';

export interface MetricasCalculadas {
  territoriosVendidos: number;
  territoriosActivos: number;
  usuariosRegistrados: string;
  ingresosDelMes: string;
}

/**
 * Calcula las métricas del panel de administración a partir de las órdenes,
 * catálogo de territorios y usuarios reales obtenidos desde Spring Boot.
 */
export function calcularMetricasAdmin(
  transacciones: TransaccionAdmin[] = [],
  territorios: Territorio[] = [],
  usuariosCount = 0
): MetricasCalculadas {
  const ordenesValidas = transacciones.filter(
    (tx) => tx.estado !== 'Cancelado'
  );

  const territoriosVendidos = ordenesValidas.reduce((acc, tx) => {
    if (tx.detalles && tx.detalles.length > 0) {
      return acc + tx.detalles.reduce((sum, d) => sum + d.cantidad, 0);
    }
    return acc + 1;
  }, 0);

  const territoriosActivos = territorios.length;

  const totalIngresos = ordenesValidas.reduce((acc, tx) => {
    const num = Number(tx.monto.replace(/[^0-9]/g, ''));
    return acc + (Number.isNaN(num) ? 0 : num);
  }, 0);

  const ingresosDelMes =
    totalIngresos >= 1_000_000
      ? `$${(totalIngresos / 1_000_000).toFixed(1)}M`
      : `$${totalIngresos.toLocaleString('en-US')}`;

  return {
    territoriosVendidos,
    territoriosActivos,
    usuariosRegistrados: usuariosCount.toLocaleString('en-US'),
    ingresosDelMes
  };
}
