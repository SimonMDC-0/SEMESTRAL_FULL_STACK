/**
 * data/blogData.ts - Definicion de tipos para los articulos del Blog TWY.
 * Los articulos reales se obtienen desde PostgreSQL mediante GET /api/blog.
 */

export interface ArticuloBlog {
  id: number;
  titulo: string;
  resumen: string;
  categoria: 'todos' | 'nuevo' | 'oferta' | 'mercado' | 'temporada';
  categoriaEtiqueta: string;
  fecha: string;
  imagen: string;
}
