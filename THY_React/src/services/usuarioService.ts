import { apiFetch } from './api';

export interface UsuarioApiResponse {
  id: number;
  nombre: string;
  apellido: string | null;
  correo: string;
  rut: string;
  telefono: string | null;
  fechaRegistro: string;
  roles: string[];
}

export interface UsuarioUpdatePayload {
  nombre?: string;
  apellido?: string;
  telefono?: string;
  password?: string;
}

export async function getMiPerfil(): Promise<UsuarioApiResponse> {
  return apiFetch<UsuarioApiResponse>('/usuarios/me');
}

export async function actualizarMiPerfil(
  payload: UsuarioUpdatePayload
): Promise<UsuarioApiResponse> {
  return apiFetch<UsuarioApiResponse>('/usuarios/me', {
    method: 'PUT',
    body: JSON.stringify(payload)
  });
}

export async function getAllUsuarios(): Promise<UsuarioApiResponse[]> {
  return apiFetch<UsuarioApiResponse[]>('/usuarios');
}

export async function eliminarUsuario(id: number): Promise<void> {
  await apiFetch<void>(`/usuarios/${id}`, {
    method: 'DELETE'
  });
}
