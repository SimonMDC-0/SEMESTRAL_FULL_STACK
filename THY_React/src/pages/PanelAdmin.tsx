/**
 * pages/PanelAdmin.tsx - Dashboard principal del administrador.
 * Muestra metricas reales desde PostgreSQL (GET /api/admin/metricas) y
 * permite consultar o eliminar transacciones (GET /api/transacciones, DELETE /api/transacciones).
 */
import React from 'react';
import { Link } from 'react-router-dom';
import StatCard from '../components/StatCard';
import Button from '../components/Button';
import type { TransaccionAdmin } from '../data/adminData';
import type { Territorio } from '../data/territorios';
import type { AdminMetricas } from '../services/api';
import { calcularMetricasAdmin } from '../utils/metricas';

export interface PanelAdminProps {
  transacciones?: TransaccionAdmin[];
  territorios?: Territorio[];
  adminMetricas?: AdminMetricas | null;
  onNavigateAgregarProducto?: () => void;
  onNavigateEditarTerritorios?: () => void;
  onDeleteTransaccion?: (id: string) => Promise<void> | void;
  onClearTransacciones?: () => Promise<void> | void;
}

export const PanelAdmin: React.FC<PanelAdminProps> = ({
  transacciones = [],
  territorios = [],
  adminMetricas = null,
  onNavigateAgregarProducto,
  onNavigateEditarTerritorios,
  onDeleteTransaccion,
  onClearTransacciones
}) => {
  const {
    territoriosVendidos,
    territoriosActivos,
    usuariosRegistrados,
    ingresosDelMes
  } = calcularMetricasAdmin(transacciones, territorios, adminMetricas);

  const handleDelete = async (id: string, territorio: string) => {
    if (
      window.confirm(
        `¿Confirmas la eliminacion de la transaccion ${id} (${territorio})?`
      )
    ) {
      try {
        // [BACKEND] DELETE /api/transacciones/by-code -> Elimina transaccion en PostgreSQL
        await onDeleteTransaccion?.(id);
      } catch (err) {
        alert(err instanceof Error ? err.message : 'Error al eliminar la transaccion.');
      }
    }
  };

  const handleClearAll = async () => {
    if (
      window.confirm(
        '¿Estas seguro de que deseas eliminar todas las transacciones del historial? Esta accion no se puede deshacer.'
      )
    ) {
      try {
        // [BACKEND] DELETE /api/transacciones -> Vacia la tabla transacciones en PostgreSQL
        await onClearTransacciones?.();
      } catch (err) {
        alert(err instanceof Error ? err.message : 'Error al vaciar el historial.');
      }
    }
  };

  return (
    <main className="container py-4">
      <h1 className="form-banner mb-4">Resumen General</h1>

      {/* Tarjetas de metricas reales desde PostgreSQL */}
      <div className="row g-4 mb-5">
        <div className="col-md-3">
          <StatCard
            number={territoriosVendidos}
            label="Transacciones Registradas"
          />
        </div>
        <div className="col-md-3">
          <StatCard
            number={territoriosActivos}
            label="Territorios Activos"
          />
        </div>
        <div className="col-md-3">
          <StatCard
            number={usuariosRegistrados}
            label="Usuarios Registrados"
          />
        </div>
        <div className="col-md-3">
          <StatCard number={ingresosDelMes} label="Monto Acumulado" />
        </div>
      </div>

      {/* Encabezado tabla + acciones */}
      <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
        <h2 className="form-banner mb-0">Ultimas Transacciones</h2>
        <div className="d-flex gap-2 flex-wrap">
          {transacciones.length > 0 && onClearTransacciones && (
            <Button
              variant="outline-danger"
              size="sm"
              onClick={handleClearAll}
              title="Eliminar todas las transacciones registradas"
            >
              Vaciar Transacciones
            </Button>
          )}

          {onNavigateEditarTerritorios ? (
            <Button
              variant="outline-success"
              size="sm"
              onClick={onNavigateEditarTerritorios}
            >
              Gestionar Territorios
            </Button>
          ) : (
            <Link
              to="/editar-territorios"
              className="btn btn-outline-success btn-sm"
            >
              Gestionar Territorios
            </Link>
          )}

          {onNavigateAgregarProducto ? (
            <Button
              variant="register"
              size="sm"
              onClick={onNavigateAgregarProducto}
            >
              + Nuevo Territorio
            </Button>
          ) : (
            <Link to="/agregar-producto" className="btn btn-register btn-sm">
              + Nuevo Territorio
            </Link>
          )}
        </div>
      </div>

      {/* Tabla de administracion */}
      <div className="table-responsive rounded-3 admin-table-container">
        <table className="table mb-0 admin-table">
          <thead>
            <tr>
              <th scope="col" className="py-3 px-3">
                ID Trans.
              </th>
              <th scope="col" className="py-3 px-3">
                Territorio
              </th>
              <th scope="col" className="py-3 px-3">
                Comprador
              </th>
              <th scope="col" className="py-3 px-3">
                Fecha
              </th>
              <th scope="col" className="py-3 px-3">
                Monto
              </th>
              <th scope="col" className="py-3 px-3">
                Estado
              </th>
              <th scope="col" className="py-3 px-3 text-center">
                Acciones
              </th>
            </tr>
          </thead>
          <tbody>
            {transacciones.length === 0 ? (
              <tr>
                <td colSpan={7} className="text-center py-5 text-muted">
                  No hay transacciones registradas en este momento.
                </td>
              </tr>
            ) : (
              transacciones.map((tx) => (
                <tr key={tx.id}>
                  <td className="px-3 fw-bold territory-id">{tx.id}</td>
                  <td className="px-3 fw-semibold">{tx.territorio}</td>
                  <td className="px-3">{tx.comprador}</td>
                  <td className="px-3">{tx.fecha}</td>
                  <td className="px-3 fw-bold price">{tx.monto}</td>
                  <td className="px-3">
                    <span
                      className={
                        tx.estado === 'Completado'
                          ? 'badge-custom-success'
                          : 'badge-custom-warning'
                      }
                    >
                      {tx.estado}
                    </span>
                  </td>
                  <td className="px-3 text-center">
                    <div className="d-flex justify-content-center gap-2">
                      <Button
                        variant="outline-success"
                        size="sm"
                        onClick={() =>
                          alert(
                            `Detalles de ${tx.id}:\nTerritorio: ${tx.territorio}\nComprador: ${tx.comprador}\nMonto: ${tx.monto}\nEstado: ${tx.estado}`
                          )
                        }
                      >
                        Detalles
                      </Button>
                      <Button
                        variant="outline-danger"
                        size="sm"
                        onClick={() => handleDelete(tx.id, tx.territorio)}
                        title={`Eliminar transaccion ${tx.id}`}
                      >
                        Eliminar
                      </Button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </main>
  );
};

export default PanelAdmin;
