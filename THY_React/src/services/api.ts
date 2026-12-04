import type { Territorio } from '../data/territorios';
import type { TransaccionAdmin } from '../data/adminData';
import type { ArticuloBlog } from '../data/blogData';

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
  totalTransacciones: number;
  usuariosRegistrados: number;
}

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

export function setStoredAuth(session: AuthSession): void {
  try {
    localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session));
  } catch {
    // ignore
  }
}

export function clearStoredAuth(): void {
  try {
    localStorage.removeItem(AUTH_STORAGE_KEY);
  } catch {
    // ignore
  }
}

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
  if (res.status === 401) return 'No autorizado. Verifica tus credenciales.';
  if (res.status === 403) return 'Acceso denegado. Se requiere rol de administrador.';
  return fallback;
}

/* -- Autenticacion ---------------------------------------- */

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

/* -- Territorios ------------------------------------------ */

export async function apiFetchTerritorios(): Promise<Territorio[]> {
  const res = await fetch(`${API_BASE_URL}/territorios`);
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'No se pudieron cargar los territorios.'));
  }
  return (await res.json()) as Territorio[];
}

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

export async function apiDeleteTerritorio(id: number): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/territorios/${id}`, {
    method: 'DELETE',
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al eliminar el territorio.'));
  }
}

/* -- Transacciones ---------------------------------------- */

export async function apiFetchTransacciones(): Promise<TransaccionAdmin[]> {
  const res = await fetch(`${API_BASE_URL}/transacciones`, {
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'No se pudieron cargar las transacciones.'));
  }
  return (await res.json()) as TransaccionAdmin[];
}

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

export async function apiClearTransacciones(): Promise<void> {
  const res = await fetch(`${API_BASE_URL}/transacciones`, {
    method: 'DELETE',
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al vaciar las transacciones.'));
  }
}

/* -- Blog & Contacto -------------------------------------- */

export async function apiFetchBlog(): Promise<ArticuloBlog[]> {
  const res = await fetch(`${API_BASE_URL}/blog`);
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al cargar el blog.'));
  }
  return (await res.json()) as ArticuloBlog[];
}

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

export async function apiFetchAdminMetricas(): Promise<AdminMetricas> {
  const res = await fetch(`${API_BASE_URL}/admin/metricas`, {
    headers: getAuthHeaders(false)
  });
  if (!res.ok) {
    throw new Error(await parseErrorMessage(res, 'Error al cargar metricas.'));
  }
  return (await res.json()) as AdminMetricas;
}
