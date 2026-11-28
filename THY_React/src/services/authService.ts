import {
  apiFetch,
  clearStoredSession,
  getStoredSession,
  saveStoredSession,
  type AuthSession
} from './api';

export interface LoginPayload {
  correo: string;
  password: string;
}

export interface RegisterPayload {
  nombre: string;
  apellido?: string;
  correo: string;
  rut: string;
  telefono?: string;
  password: string;
}

export async function login(payload: LoginPayload): Promise<AuthSession> {
  const session = await apiFetch<AuthSession>('/auth/login', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
  saveStoredSession(session);
  return session;
}

export async function register(payload: RegisterPayload): Promise<AuthSession> {
  const session = await apiFetch<AuthSession>('/auth/register', {
    method: 'POST',
    body: JSON.stringify(payload)
  });
  saveStoredSession(session);
  return session;
}

export function logout(): void {
  clearStoredSession();
}

export function getSession(): AuthSession | null {
  return getStoredSession();
}

export function isAdminSession(session: AuthSession | null): boolean {
  return Boolean(session?.roles?.includes('ROLE_ADMIN'));
}
