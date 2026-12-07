/**
 * pages/Blog.tsx - Seccion de noticias y articulos del Blog TWY.
 * Consulta los articulos directamente desde PostgreSQL mediante GET /api/blog.
 */
import React, { useState, useEffect } from 'react';
import Card from '../components/Card';
import CardImage from '../components/CardImage';
import type { ArticuloBlog } from '../data/blogData';
import { apiFetchBlog } from '../services/api';

export const Blog: React.FC = () => {
  const [articles, setArticles] = useState<ArticuloBlog[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string>('');
  const [selectedCategory, setSelectedCategory] = useState<string>('todos');
  const [searchQuery, setSearchQuery] = useState<string>('');

  const loadArticles = () => {
    setLoading(true);
    setError('');
    // [BACKEND] GET /api/blog -> Obtiene todos los articulos publicados en PostgreSQL
    apiFetchBlog()
      .then((data) => {
        setArticles(data);
      })
      .catch((err) => {
        setError(
          err instanceof Error
            ? err.message
            : 'No se pudieron cargar los articulos desde el backend.'
        );
      })
      .finally(() => {
        setLoading(false);
      });
  };

  useEffect(() => {
    let active = true;
    // [BACKEND] Carga inicial de articulos del blog desde PostgreSQL
    apiFetchBlog()
      .then((data) => {
        if (active) setArticles(data);
      })
      .catch((err) => {
        if (active) {
          setError(
            err instanceof Error
              ? err.message
              : 'No se pudieron cargar los articulos desde el backend.'
          );
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, []);

  const filteredArticles = articles.filter((art) => {
    const matchesCategory =
      selectedCategory === 'todos' || art.categoria === selectedCategory;
    const matchesSearch =
      art.titulo.toLowerCase().includes(searchQuery.toLowerCase()) ||
      art.resumen.toLowerCase().includes(searchQuery.toLowerCase());
    return matchesCategory && matchesSearch;
  });

  return (
    <main className="py-5">
      <div className="container">
        <h1 className="products-section-title text-center mb-2">Blog TWY</h1>
        <p className="text-center text-muted mb-5" style={{ fontSize: '0.95rem' }}>
          Noticias, analisis y tendencias del mercado territorial global.
        </p>

        {/* Barra de busqueda */}
        <div className="mb-4">
          <input
            type="search"
            className="form-control form-control-custom"
            placeholder="Buscar articulos por tema o palabra clave..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            aria-label="Buscar en el blog"
          />
        </div>

        {/* Filtros de categoria */}
        <div className="d-flex flex-wrap gap-2 mb-4">
          <button
            type="button"
            className={`btn btn-sm ${
              selectedCategory === 'todos' ? 'btn-success' : 'btn-outline-success'
            }`}
            onClick={() => setSelectedCategory('todos')}
          >
            Todos
          </button>
          <button
            type="button"
            className={`btn btn-sm ${
              selectedCategory === 'nuevo' ? 'btn-success' : 'btn-outline-success'
            }`}
            onClick={() => setSelectedCategory('nuevo')}
          >
            Nuevos Territorios
          </button>
          <button
            type="button"
            className={`btn btn-sm ${
              selectedCategory === 'oferta' ? 'btn-success' : 'btn-outline-success'
            }`}
            onClick={() => setSelectedCategory('oferta')}
          >
            Ofertas
          </button>
          <button
            type="button"
            className={`btn btn-sm ${
              selectedCategory === 'mercado' ? 'btn-success' : 'btn-outline-success'
            }`}
            onClick={() => setSelectedCategory('mercado')}
          >
            Mercado
          </button>
          <button
            type="button"
            className={`btn btn-sm ${
              selectedCategory === 'temporada' ? 'btn-success' : 'btn-outline-success'
            }`}
            onClick={() => setSelectedCategory('temporada')}
          >
            Temporada
          </button>
        </div>

        {loading ? (
          <div className="text-center py-5">
            <div className="spinner-border text-success" role="status">
              <span className="visually-hidden">Cargando articulos...</span>
            </div>
            <p className="text-muted mt-3 mb-0">Cargando articulos desde PostgreSQL...</p>
          </div>
        ) : error ? (
          <div className="alert alert-warning text-center" role="alert">
            <p className="mb-2">{error}</p>
            <button type="button" className="btn btn-sm btn-outline-success" onClick={loadArticles}>
              Reintentar
            </button>
          </div>
        ) : (
          <div className="row g-4">
            {filteredArticles.length > 0 ? (
              filteredArticles.map((art) => (
                <div key={art.id} className="col-md-6 col-lg-4">
                  <Card hoverable className="h-100">
                    <CardImage src={art.imagen} alt={art.titulo} />
                    <div className="product-info p-3">
                      <span className="product-badge-stat mb-2 d-inline-block">
                        {art.categoriaEtiqueta}
                      </span>
                      <h2 className="product-title mb-2" style={{ fontSize: '1rem' }}>
                        <a href="#blog" onClick={(e) => e.preventDefault()}>
                          {art.titulo}
                        </a>
                      </h2>
                      <p className="text-muted" style={{ fontSize: '0.88rem' }}>
                        {art.resumen}
                      </p>
                      <p className="attributes mb-0 mt-3">{art.fecha}</p>
                    </div>
                  </Card>
                </div>
              ))
            ) : (
              <div className="col-12 text-center py-5">
                <p className="text-muted">No se encontraron articulos con los filtros seleccionados.</p>
              </div>
            )}
          </div>
        )}
      </div>
    </main>
  );
};

export default Blog;
