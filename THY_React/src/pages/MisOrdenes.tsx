import React from 'react';
import { Link } from 'react-router-dom';
import type { TransaccionAdmin } from '../data/adminData';
import { useAuth } from '../context/AuthContext';

export interface MisOrdenesProps {
  transacciones: TransaccionAdmin[];
}

export const MisOrdenes: React.FC<MisOrdenesProps> = ({ transacciones }) => {
  const { session } = useAuth();

  return (
    <main className="py-5">
      <div className="container">
        <div className="d-flex justify-content-between align-items-center mb-4 flex-wrap gap-2">
          <div>
            <h1 className="form-banner mb-1">Mis Órdenes de Compra</h1>
            {session && (
              <p className="text-muted mb-0 small">
                Historial registrado para <strong>{session.nombre}</strong> ({session.correo})
              </p>
            )}
          </div>
          <Link to="/productos" className="btn btn-success btn-sm">
            Explorar Territorios
          </Link>
        </div>

        <div className="table-responsive rounded-3 admin-table-container">
          <table className="table mb-0 admin-table">
            <thead>
              <tr>
                <th scope="col" className="py-3 px-3">Código</th>
                <th scope="col" className="py-3 px-3">Territorio(s)</th>
                <th scope="col" className="py-3 px-3">Método de Pago</th>
                <th scope="col" className="py-3 px-3">Fecha</th>
                <th scope="col" className="py-3 px-3">Monto Total</th>
                <th scope="col" className="py-3 px-3">Estado</th>
              </tr>
            </thead>
            <tbody>
              {transacciones.length === 0 ? (
                <tr>
                  <td colSpan={6} className="text-center py-5 text-muted">
                    Aún no has realizado solicitudes de adquisición territorial.
                  </td>
                </tr>
              ) : (
                transacciones.map((tx) => (
                  <tr key={tx.id}>
                    <td className="px-3 fw-bold territory-id">{tx.id}</td>
                    <td className="px-3 fw-semibold">{tx.territorio}</td>
                    <td className="px-3">{tx.metodoPago || 'Fiduciario'}</td>
                    <td className="px-3">{tx.fecha}</td>
                    <td className="px-3 fw-bold price">{tx.monto}</td>
                    <td className="px-3">
                      <span
                        className={
                          tx.estado === 'Completado'
                            ? 'badge-custom-success'
                            : tx.estado === 'Cancelado'
                            ? 'badge bg-danger'
                            : 'badge-custom-warning'
                        }
                      >
                        {tx.estado}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </main>
  );
};

export default MisOrdenes;
