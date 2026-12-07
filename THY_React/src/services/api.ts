/**
 * services/api.ts - Cliente HTTP centralizado para comunicarse con el backend Spring Boot.
 * Todas las consultas a PostgreSQL y operaciones protegidas con JWT pasan por este archivo.
 */
import type { Territorio } from '../data/territorios';
import type { TransaccionAdmin } from '../data/adminData';
import type { ArticuloBlog } from '../data/blogData';
import type { CarouselSlide } from '../data/carouselData';

// URL base de la API REST del backend (puerto 4040 segun configuracion del servidor)
export const API_BASE_URL =
  import.meta.env.VITE_API_URL || 'http://localhost:4040/api';

const AUTH_STORAGE_KEY = 'twy_auth';

export interface AuthSession {
  token: string;
  nombre: string;
  apellido?: string;
  correo: string;
  roles: string[];
}

export interface RegisterPayload {
  nombre: string;
  apellido: string;
  rut: string;
  correo: string;
  telefono: string;
  password: string;
}

export interface ContactPayload {
  nombre: string;
  email: string;
  telefono: string;
  asunto: string;
  mensaje: string;
}

export interface AdminMetricas {
  territoriosActivos: number;
  territoriosVendidos: number;
  totalTransacciones: number;
  usuariosRegistrados: number;
  ingresosDelMes: string;
}

/** Recupera la sesion JWT guardada en localStorage (si existe) */
export function getStoredAuth(): AuthSession | null {
  try {
    const raw = localStorage.getItem(AUTH_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as AuthSession;
    if (parsed && parsed.token && parsed.correo) return parsed;
  } catch {
    // ignore
  }
  return null;
}

/** Guarda el token JWT y datos basicos del usuario en localStorage */
export function setStoredAuth(session: AuthSession): void {
  try {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session));
  } catch {
    // ignore
  }
}

/** Elimina la sesion JWT de localStorage al cerrar sesion */
export function clearStoredAuth(): void {
  try {
    localStorage.removeItem(AUTH_STORAGE_KEY);
  } catch {
    // ignore
  }
}

/** Construye los headers HTTP incluyendo Authorization: Bearer <token> si hay sesion */
function getAuthHeaders(includeJson = true): HeadersInit {
  const headers: Record<string, string> = {};
  if (includeJson) {
    headers['Content-Type'] = 'application/json';
  }
  const auth = getStoredAuth();
  if (auth?.token) {
    headers['Authorization'] = `Bearer ${auth.token}`;
  }
  return headers;
}

/** Extrae el mensaje de error JSON devuelto por GlobalExceptionHandler o SecurityConfig */
async function parseErrorMessage(res: Response, fallback: string): Promise<string> {
  try {
    const data = await res.json();
    if (data && typeof data.message === 'string' && data.message.trim()) {
      return data.message;
    }
    if (data && typeof data.error === 'string' && data.error.trim()) {
      return data.error;
    }
  } catch {
    // ignore json parse error
  }
  if (res.status === 401) return 'No autorizado. Verifica tus credenciales o inicia sesion nuevamente.';
  if (res.status === 403) return 'Acceso denegado. Se requiere rol de administrador (ROLE_ADMIN).';
  if (res.status === 404) return 'Recurso no encontrado en la base de datos.';
  return fallback;
}

/* ============================================================
   1. AUTENTICACION JWT (/api/auth)
   ============================================================ */

/** [BACKEND] POST /api/auth/login -> Valida credenciales en PostgreSQL y guarda JWT */
export async function apiLogin(correo: string, password: string): Promise<AuthSession> {
  const res = await fetch(`${API_BASE_URL}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ correo, password })
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al iniciar sesion.'));
  }
  const data = (await res.json()) as AuthSession;
  setStoredAuth(data);
  return data;
}

/** [BACKEND] POST /api/auth/register -> Registra cliente con ROLE_CLIENTE y guarda JWT */
export async function apiRegister(payload: RegisterPayload): Promise<AuthSession> {
  const res = await fetch(`${API_BASE_URL}/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al registrar usuario.'));
  }
  const data = (await res.json()) as AuthSession;
  setStoredAuth(data);
  return data;
}

/* ============================================================
   2. CARRUSEL PRINCIPAL (/api/carrusel)
   ============================================================ */

/** [BACKEND] GET /api/carrusel -> Obtiene las diapositivas del banner principal desde PostgreSQL */
export async function apiFetchCarrusel(): Promise<CarouselSlide[]> {
  const res = await fetch(`${API_BASE_URL}/carrusel`);
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'No se pudieron cargar las diapositivas del carrusel.'));
  }
  return (await res.json()) as CarouselSlide[];
}

/* ============================================================
   3. TERRITORIOS (/api/territorios)
   ============================================================ */

/** [BACKEND] GET /api/territorios -> Consulta todos los territorios en PostgreSQL */
export async function apiFetchTerritorios(): Promise<Territorio[]> {
  const res = await fetch(`${API_BASE_URL}/territorios`);
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'No se pudieron cargar los territorios.'));
  }
  return (await res.json()) as Territorio[];
}

/** [BACKEND] GET /api/territorios/{id} -> Consulta el detalle de un territorio por su ID */
export async function apiFetchTerritorioById(id: number): Promise<Territorio> {
  const res = await fetch(`${API_BASE_URL}/territorios/${id}`);
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Territorio no encontrado.'));
  }
  return (await res.json()) as Territorio;
}

/** [BACKEND] POST /api/territorios -> Crea un territorio en PostgreSQL (requiere JWT ROLE_ADMIN) */
export async function apiCreateTerritorio(
  territorio: Omit<Territorio, 'id'>
): Promise<Territorio> {
  const res = await fetch(`${API_BASE_URL}/territorios`, {
    method: 'POST',
    headers: getAuthHeaders(true),
    body: JSON.stringify(territorio)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al crear el territorio.'));
  }
  return (await res.json()) as Territorio;
}

/** [BACKEND] PUT /api/territorios/{id} -> Actualiza un territorio existente (requiere JWT ROLE_ADMIN) */
export async function apiUpdateTerritorio(
  id: number,
  territorio: Partial<Territorio>
): Promise<Territorio> {
  const res = await fetch(`${API_BASE_URL}/territorios/${id}`, {
    method: 'PUT',
    headers: getAuthHeaders(true),
    body: JSON.stringify(territorio)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al actualizar el territorio.'));
  }
  return (await res.json()) as Territorio;
}

/** [BACKEND] DELETE /api/territorios/{id} -> Elimina un territorio de PostgreSQL (requiere JWT ROLE_ADMIN) */
export async function apiDeleteTerritorio(id: number): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/territorios/${id}`, {
    method: 'DELETE',
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al eliminar el territorio.'));
  }
}

/* ============================================================
   4. TRANSACCIONES Y COMPRAS (/api/transacciones)
   ============================================================ */

/** [BACKEND] GET /api/transacciones -> Obtiene historial de transacciones (requiere JWT ROLE_ADMIN) */
export async function apiFetchTransacciones(): Promise<TransaccionAdmin[]> {
  const res = await fetch(`${API_BASE_URL}/transacciones`, {
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'No se pudieron cargar las transacciones.'));
  }
  return (await res.json()) as TransaccionAdmin[];
}

/** [BACKEND] POST /api/transacciones -> Registra solicitud de compra desde PurchaseModal */
export async function apiCreateTransaccion(
  tx: TransaccionAdmin & {
    territorioId?: number;
    compradorNombre?: string;
    compradorEmail?: string;
    compradorTelefono?: string;
    metodoPago?: string;
    montoNum?: number;
  }
): Promise<TransaccionAdmin> {
  const res = await fetch(`${API_BASE_URL}/transacciones`, {
    method: 'POST',
    headers: getAuthHeaders(true),
    body: JSON.stringify(tx)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al registrar la solicitud de compra.'));
  }
  return (await res.json()) as TransaccionAdmin;
}

/** [BACKEND] DELETE /api/transacciones/by-code -> Elimina una transaccion por codigo (requiere JWT ROLE_ADMIN) */
export async function apiDeleteTransaccion(codigo: string): Promise<void> {
  const res = await fetch(
    `${API_BASE_URL}/transacciones/by-code?codigo=${encodeURIComponent(codigo)}`,
    {
      method: 'DELETE',
      headers: getAuthHeaders(false)
    }
  );
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al eliminar la transaccion.'));
  }
}

/** [BACKEND] DELETE /api/transacciones -> Vacia todo el historial (requiere JWT ROLE_ADMIN) */
export async function apiClearTransacciones(): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/transacciones`, {
    method: 'DELETE',
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al vaciar las transacciones.'));
  }
}

/* ============================================================
   5. BLOG, CONTACTO Y METRICAS ADMIN
   ============================================================ */

/** [BACKEND] GET /api/blog -> Obtiene todos los articulos del blog desde PostgreSQL */
export async function apiFetchBlog(): Promise<ArticuloBlog[]> {
  const res = await fetch(`${API_BASE_URL}/blog`);
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al cargar los articulos del blog.'));
  }
  return (await res.json()) as ArticuloBlog[];
}

/** [BACKEND] POST /api/contacto -> Guarda un mensaje de contacto en PostgreSQL */
export async function apiSendContacto(payload: ContactPayload): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/contacto`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al enviar el mensaje de contacto.'));
  }
}

/** [BACKEND] GET /api/admin/metricas -> Obtiene las metricas calculadas en PostgreSQL (requiere JWT ROLE_ADMIN) */
export async function apiFetchAdminMetricas(): Promise<AdminMetricas> {
  const res = await fetch(`${API_BASE_URL}/admin/metricas`, {
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al cargar metricas del panel.'));
  }
  return (await res.json()) as AdminMetricas;
}
