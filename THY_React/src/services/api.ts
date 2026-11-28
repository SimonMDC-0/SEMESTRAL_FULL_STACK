export const API_BASE_URL =
  import.meta.env.VITE_API_URL || 'http://localhost:4040/api';

export const AUTH_STORAGE_KEY = 'thy_auth_session';

export interface AuthSession {
  token: string;
  id: number;
  nombre: string;
  correo: string;
  roles: string[];
}

export class ApiError extends Error {
  status: number;
  details?: Record<string, string>;

  constructor(status: number, message: string, details?: Record<string, string>) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.details = details;
  }
}

export function getStoredSession(): AuthSession | null {
  try {
    const raw = localStorage.getItem(AUTH_STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as AuthSession;
    if (parsed && typeof parsed.token === 'string' && parsed.token.length > 0) {
      return parsed;
    }
    return null;
  } catch {
    return null;
  }
}

export function saveStoredSession(session: AuthSession): void {
  localStorage.setItem(AUTH_STORAGE_KEY, JSON.stringify(session));
}

export function clearStoredSession(): void {
  localStorage.removeItem(AUTH_STORAGE_KEY);
}

export async function apiFetch<T>(
  endpoint: string,
  options: RequestInit = {}
): Promise<T> {
  const session = getStoredSession();
  const headers = new Headers(options.headers);

  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  if (session?.token && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${session.token}`);
  }

  let response: Response;
  try {
    response = await fetch(`${API_BASE_URL}${endpoint}`, {
      ...options,
      headers
    });
  } catch {
    throw new ApiError(
      0,
      'No se pudo conectar con el servidor backend (http://localhost:4040). Verifica que THY_React_API esté ejecutándose.'
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  let data: unknown = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    const errObj =
      typeof data === 'object' && data !== null
        ? (data as { message?: string; error?: string; details?: Record<string, string> })
        : {};
    const message =
      errObj.message ||
      errObj.error ||
      `Error HTTP ${response.status}`;

    if (response.status === 401 && !endpoint.startsWith('/auth/')) {
      clearStoredSession();
    }

    throw new ApiError(response.status, message, errObj.details);
  }

  return data as T;
}
