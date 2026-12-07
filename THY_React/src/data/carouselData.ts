/**
 * data/carouselData.ts - Definicion de tipos para las diapositivas del carrusel principal.
 * Las diapositivas reales se obtienen desde PostgreSQL mediante GET /api/carrusel.
 */

export interface CarouselSlide {
  id: number;
  title: string;
  description: string;
  buttonText: string;
  image: string;
  imageAlt: string;
}
