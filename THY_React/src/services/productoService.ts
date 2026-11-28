import { apiFetch } from './api';
import type { Territorio } from '../data/territorios';

export interface ProductoApiResponse {
  id: number;
  nombre: string;
  descripcion: string;
  precio: number;
  precioFormateado: string;
  superficieNum: number | null;
  superficie: string;
  poblacionNum: number | null;
  poblacion: string;
  categoria: string;
  atributo: string;
  urlImagen: string;
  altImagen: string;
  caracteristicas: string[];
  destacado: boolean;
  oferta: boolean;
  stock: number;
}

export interface ProductoApiRequest {
  nombre: string;
  descripcion: string;
  precio: number;
  superficieNum?: number;
  poblacionNum?: number;
  categoria?: string;
  atributo?: string;
  urlImagen: string;
  altImagen?: string;
  caracteristicas?: string[];
  destacado?: boolean;
  oferta?: boolean;
  stock?: number;
}

export function mapProductoToTerritorio(p: ProductoApiResponse): Territorio {
  return {
    id: p.id,
    nombre: p.nombre,
    superficie: p.superficie || 'N/A',
    superficieNum: p.superficieNum ?? 0,
    poblacion: p.poblacion || 'N/A',
    poblacionNum: p.poblacionNum ?? 0,
    precio: p.precioFormateado || `$${p.precio.toLocaleString('en-US')}`,
    precioNum: p.precio,
    categoria: p.categoria || 'Territorio Soberano',
    atributo: p.atributo || 'Exclusivo',
    imagen: p.urlImagen || '/img/world.png',
    descripcion: p.descripcion || '',
    caracteristicas: p.caracteristicas || [],
    destacado: Boolean(p.destacado),
    oferta: Boolean(p.oferta),
    stock: p.stock
  };
}

export function mapTerritorioToRequest(t: Territorio): ProductoApiRequest {
  return {
    nombre: t.nombre,
    descripcion: t.descripcion,
    precio: t.precioNum,
    superficieNum: t.superficieNum,
    poblacionNum: t.poblacionNum,
    categoria: t.categoria,
    atributo: t.atributo,
    urlImagen: t.imagen,
    altImagen: t.nombre,
    caracteristicas: t.caracteristicas,
    destacado: Boolean(t.destacado),
    oferta: Boolean(t.oferta),
    stock: t.stock ?? 10
  };
}

export async function getProductos(): Promise<Territorio[]> {
  const data = await apiFetch<ProductoApiResponse[]>('/productos');
  return data.map(mapProductoToTerritorio);
}

export async function getProductoById(id: number): Promise<Territorio> {
  const data = await apiFetch<ProductoApiResponse>(`/productos/${id}`);
  return mapProductoToTerritorio(data);
}

export async function createProducto(territorio: Territorio): Promise<Territorio> {
  const created = await apiFetch<ProductoApiResponse>('/productos', {
    method: 'POST',
    body: JSON.stringify(mapTerritorioToRequest(territorio))
  });
  return mapProductoToTerritorio(created);
}

export async function updateProducto(
  id: number,
  territorio: Territorio
): Promise<Territorio> {
  const updated = await apiFetch<ProductoApiResponse>(`/productos/${id}`, {
    method: 'PUT',
    body: JSON.stringify(mapTerritorioToRequest(territorio))
  });
  return mapProductoToTerritorio(updated);
}

export async function deleteProducto(id: number): Promise<void> {
  await apiFetch<void>(`/productos/${id}`, {
    method: 'DELETE'
  });
}
