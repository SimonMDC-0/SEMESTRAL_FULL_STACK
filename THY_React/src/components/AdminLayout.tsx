import React, { useEffect, useState } from 'react';
import { Outlet, useLocation, Link } from 'react-router-dom';
import AdminHeader from './AdminHeader';
import AdminFooter from './AdminFooter';
import Button from './Button';
import { useAuth } from '../context/useAuth';

export interface AdminLayoutProps {
  onAdminAuthenticated?: () => void;
}

export const AdminLayout: React.FC<AdminLayoutProps> = ({
  onAdminAuthenticated
}) => {
  const location = useLocation();
  const { isAdmin, isAuthenticated, login, logout } = useAuth();
  const [correo, setCorreo] = useState('');
  const [password, setPassword] = useState('');
  const [errorMsg, setErrorMsg] = useState('');
  const [loading, setLoading] = useState(false);

  // Desplazar la vista al tope al cambiar de ruta
  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }, [location.pathname]);

  useEffect(() => {
    if (isAdmin && onAdminAuthenticated) {
      onAdminAuthenticated();
    }
  }, [isAdmin, onAdminAuthenticated]);

  const handleAdminLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg('');
    setLoading(true);
    try {
      const auth = await login(correo, password);
      if (!auth.roles?.includes('ROLE_ADMIN')) {
        setErrorMsg('Tu cuenta no posee permisos de administrador (ROLE_ADMIN).');
        logout();
        return;
      }
      onAdminAuthenticated?.();
    } catch (err) {
      setErrorMsg(
        err instanceof Error ? err.message : 'No se pudo iniciar sesion.'
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <AdminHeader />
      <div className="flex-grow-1">
        {isAdmin ? (
          <Outlet />
        ) : (
          <main className="py-5">
            <div className="container">
              <div className="register-container">
                <div className="form-banner">Acceso Administrativo (JWT)</div>
                <p className="text-muted mb-4" style={{ fontSize: '0.92rem' }}>
                  {isAuthenticated
                    ? 'La sesion actual corresponde a un cliente. Inicia sesion con una cuenta ROLE_ADMIN para gestionar territorios y transacciones.'
                    : 'Inicia sesion con tu cuenta de administrador para acceder al panel de control.'}
                </p>

                {errorMsg && (
                  <div className="alert alert-danger py-2" role="alert">
                    {errorMsg}
                  </div>
                )}

                <form onSubmit={handleAdminLogin} noValidate>
                  <div className="mb-3">
                    <label htmlFor="admin-correo" className="form-label-custom">
                      Correo Administrador
                    </label>
                    <input
                      type="email"
                      id="admin-correo"
                      className="form-control form-control-custom"
                      placeholder="admin@twy.cl"
                      value={correo}
                      onChange={(e) => setCorreo(e.target.value)}
                      required
                    />
                  </div>
                  <div className="mb-4">
                    <label htmlFor="admin-password" className="form-label-custom">
                      Contrasena
                    </label>
                    <input
                      type="password"
                      id="admin-password"
                      className="form-control form-control-custom"
                      placeholder="••••••••"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      required
                    />
                  </div>
                  <div className="d-grid mb-3">
                    <Button type="submit" variant="register" disabled={loading}>
                      {loading ? 'Verificando...' : 'Ingresar al Panel'}
                    </Button>
                  </div>
                  <p className="text-center mb-0" style={{ fontSize: '0.88rem' }}>
                    <Link
                      to="/"
                      style={{ color: 'var(--color-primary)', textDecoration: 'none' }}
                    >
                      ← Volver al sitio publico
                    </Link>
                  </p>
                </form>
              </div>
            </div>
          </main>
        )}
      </div>
      <AdminFooter />
    </div>
  );
};

export default AdminLayout;
