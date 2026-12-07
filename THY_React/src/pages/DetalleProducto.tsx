/**
 * pages/DetalleProducto.tsx - Vista de detalle de un territorio especifico (/detalle/:id).
 * Si el territorio no esta aun en memoria, lo consulta directamente al backend con GET /api/territorios/{id}.
 * Al confirmar la compra en el modal, envia POST /api/transacciones al backend.
 */
import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import Button from '../components/Button';
import PurchaseModal from '../components/PurchaseModal';
import type { Territorio } from '../data/territorios';
import type { TransaccionPayload } from '../hooks/useAppData';
import { apiFetchTerritorioById } from '../services/api';

export interface DetalleProductoProps {
  territorios?: Territorio[];
  territorio?: Territorio;
  loading?: boolean;
  onNavigateToProducts?: () => void;
  onNavigateToContact?: () => void;
  onAddTransaccion?: (tx: TransaccionPayload) => Promise<void> | void;
}

export const DetalleProducto: React.FC<DetalleProductoProps> = ({
  territorios = [],
  territorio: explicitTerritorio,
  loading = false,
  onNavigateToProducts,
  onNavigateToContact,
  onAddTransaccion
}) => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [showPurchaseModal, setShowPurchaseModal] = useState(false);
  const [fetchedTerritorio, setFetchedTerritorio] = useState<Territorio | null>(null);
  const [resolvedId, setResolvedId] = useState<number | null>(null);

  const numericId = Number(id);
  const fromList = territorios.find((t) => t.id === numericId);
  const territorio = explicitTerritorio || fromList || (resolvedId === numericId ? fetchedTerritorio : null);
  const fetchingById = Boolean(!explicitTerritorio && !fromList && numericId && !isNaN(numericId) && resolvedId !== numericId);

  // [BACKEND] Si se entra directo por URL /detalle/:id y no esta en la lista, consultamos GET /api/territorios/{id}
  useEffect(() => {
    if (explicitTerritorio || fromList || !numericId || isNaN(numericId)) return;

    let active = true;
    apiFetchTerritorioById(numericId)
      .then((data) => {
        if (active) {
          setFetchedTerritorio(data);
          setResolvedId(numericId);
        }
      })
      .catch(() => {
        if (active) {
          setFetchedTerritorio(null);
          setResolvedId(numericId);
        }
      });

    return () => {
      active = false;
    };
  }, [explicitTerritorio, fromList, numericId]);

  const handleGoContact = onNavigateToContact || (() => navigate('/contacto'));

  if ((loading || fetchingById) && !territorio) {
    return (
      <main className="py-5 text-center">
        <div className="container">
          <div className="spinner-border text-success" role="status">
            <span className="visually-hidden">Cargando detalle...</span>
          </div>
          <p className="text-muted mt-3">Consultando territorio en PostgreSQL...</p>
        </div>
      </main>
    );
  }

  if (!territorio) {
    return (
      <main className="py-5 text-center">
        <div className="container">
          <h2>Territorio no encontrado</h2>
          <p className="text-muted">El territorio solicitado no existe en la base de datos.</p>
          <Link to="/productos" className="btn btn-success mt-3">
            Volver al catalogo
          </Link>
        </div>
      </main>
    );
  }

  return (
    <main className="py-5">
      <div className="container">
        {/* Breadcrumb / Migas de pan */}
        <nav aria-label="breadcrumb" className="mb-4">
          <ol className="breadcrumb">
            <li className="breadcrumb-item">
              {onNavigateToProducts ? (
                <a
                  href="#productos"
                  onClick={(e) => {
                    e.preventDefault();
                    onNavigateToProducts();
                  }}
                  className="text-success text-decoration-none"
                >
                  Productos
                </a>
              ) : (
                <Link to="/productos" className="text-success text-decoration-none">
                  Productos
                </Link>
              )}
            </li>
            <li className="breadcrumb-item active" aria-current="page">
              {territorio.nombre}
            </li>
          </ol>
        </nav>

        <div className="row gx-5 align-items-center">
          {/* Imagen del producto */}
          <div className="col-lg-6 mb-4 mb-lg-0">
            <div
              className="border rounded-3 overflow-hidden shadow-sm"
              style={{ maxHeight: '480px' }}
            >
              <img
                src={territorio.imagen}
                alt={territorio.nombre}
                className="img-fluid w-100 h-100 object-fit-cover"
                style={{ maxHeight: '480px', objectFit: 'cover' }}
                onError={(e) => {
                  const target = e.target as HTMLImageElement;
                  target.src = '/img/world.png';
                }}
              />
            </div>
          </div>

          {/* Informacion del producto */}
          <div className="col-lg-6">
            <h1
              className="display-6 fw-bold mb-2"
              style={{ color: 'var(--color-primary)' }}
            >
              {territorio.nombre}
            </h1>

            <h2 className="h4 text-muted mb-3">{territorio.precio} USD</h2>

            <div className="mb-4 d-flex flex-wrap gap-2">
              <span className="badge bg-success fs-6">
                📏 {territorio.superficie}
              </span>
              <span className="badge bg-success fs-6">
                👥 {territorio.poblacion}
              </span>
              <span className="badge bg-success fs-6">
                🏷️ {territorio.atributo || territorio.categoria}
              </span>
            </div>

            <p
              className="lead mb-4"
              style={{ fontSize: '1.05rem', lineHeight: '1.7' }}
            >
              {territorio.descripcion}
            </p>

            {territorio.caracteristicas &&
              territorio.caracteristicas.length > 0 && (
                <>
                  <h5
                    className="fw-bold mb-3"
                    style={{ color: 'var(--color-text)' }}
                  >
                    Caracteristicas principales:
                  </h5>
                  <ul className="mb-4 ps-3" style={{ lineHeight: '1.8' }}>
                    {territorio.caracteristicas.map((item, idx) => (
                      <li key={idx} className="mb-1 text-muted">
                        {item}
                      </li>
                    ))}
                  </ul>
                </>
              )}

            <div className="d-grid gap-2 d-md-flex justify-content-md-start">
              <Button
                variant="success"
                size="lg"
                className="px-4 me-md-2"
                onClick={() => setShowPurchaseModal(true)}
              >
                Comprar Territorio
              </Button>
              <Button
                variant="outline-secondary"
                size="lg"
                className="px-4"
                onClick={handleGoContact}
              >
                Solicitar Asesoria
              </Button>
            </div>
          </div>
        </div>

        {/* Modal interactivo que registra la solicitud mediante POST /api/transacciones */}
        <PurchaseModal
          isOpen={showPurchaseModal}
          onClose={() => setShowPurchaseModal(false)}
          onSubmit={onAddTransaccion}
          territorio={territorio}
        />
      </div>
    </main>
  );
};

export default DetalleProducto;
