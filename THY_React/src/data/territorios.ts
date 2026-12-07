/**
 * data/territorios.ts - Definicion de tipos para los territorios.
 * Los registros reales ahora se almacenan en PostgreSQL y se consultan desde
 * el backend Spring Boot mediante GET /api/territorios.
 */

export interface Territorio {
  id: number;
  nombre: string;
  superficie: string;
  superficieNum: number;
  poblacion: string;
  poblacionNum: number;
  precio: string;
  precioNum: number;
  categoria: string;
  atributo: string;
  imagen: string;
  descripcion: string;
  caracteristicas: string[];
  destacado?: boolean;
  oferta?: boolean;
}
