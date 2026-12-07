/**
 * pages/Home.tsx - Pagina principal (Inicio).
 * Muestra el carrusel (GET /api/carrusel) y la grilla de territorios (GET /api/territorios) desde PostgreSQL.
 */
import React from 'react';
import Carousel from '../components/Carousel';
import ProductCard from '../components/ProductCard';
import type { Territorio } from '../data/territorios';
import type { CarouselSlide } from '../data/carouselData';

export interface HomeProps {
  territorios: Territorio[];
  slides?: CarouselSlide[];
  loading?: boolean;
  error?: string;
  onRetry?: () => void;
  onSelectTerritorio?: (id: number) => void;
  onNavigateToProducts?: () => void;
}

export const Home: React.FC<HomeProps> = ({
  territorios,
  slides,
  loading = false,
  error = '',
  onRetry,
  onSelectTerritorio,
  onNavigateToProducts
}) => {
  return (
    <main>
      {/* CARRUSEL PRINCIPAL (datos cargados desde PostgreSQL via GET /api/carrusel) */}
      <Carousel slides={slides} onNavigateToProducts={onNavigateToProducts} />

      {/* GRILLA DE PRODUCTOS (datos cargados desde PostgreSQL via GET /api/territorios) */}
      <section className="products-section py-5">
        <div className="container">
          <h2 className="products-section-title text-center mb-4">Territorios Disponibles</h2>

          {loading ? (
            <div className="text-center py-5">
              <div className="spinner-border text-success" role="status">
                <span className="visually-hidden">Cargando territorios...</span>
              </div>
              <p className="text-muted mt-3 mb-0">Consultando territorios desde el servidor...</p>
            </div>
          ) : error ? (
            <div className="alert alert-warning text-center" role="alert">
              <p className="mb-2">{error}</p>
              {onRetry && (
                <button type="button" className="btn btn-sm btn-outline-success" onClick={onRetry}>
                  Reintentar conexion
                </button>
              )}
            </div>
          ) : (
            <div className="row g-4">
              {territorios.map((territorio) => (
                <div key={territorio.id} className="col-6 col-md-3">
                  <ProductCard
                    territorio={territorio}
                    onSelect={onSelectTerritorio}
                  />
                </div>
              ))}
            </div>
          )}
        </div>
      </section>
    </main>
  );
};

export default Home;
