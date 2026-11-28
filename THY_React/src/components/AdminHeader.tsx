import React from 'react';
import { NavLink, Link, useNavigate } from 'react-router-dom';
import ThemeToggle from './ThemeToggle';
import { useAuth } from '../context/AuthContext';

export interface AdminHeaderProps {
  currentPage?: string;
  onNavigate?: (page: string) => void;
}

export const AdminHeader: React.FC<AdminHeaderProps> = () => {
  const { session, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <header className="d-flex flex-wrap align-items-center justify-content-between py-2 px-4 mb-4 border-bottom sticky-top">
      {/* Logo Admin */}
      <div className="col-md-3 mb-2 mb-md-0 d-flex align-items-center gap-2">
        <Link
          to="/panel-admin"
          className="d-inline-flex align-items-center gap-2 text-decoration-none"
        >
          <img
            src="/img/logo_twy.png"
            alt="Logo TWY"
            className="rounded-2"
            style={{ height: '50px', width: 'auto' }}
          />
          <span className="fs-5 fw-bold text-success">
            Admin
            <br />
            Panel
          </span>
        </Link>
      </div>

      {/* Menu de administracion */}
      <nav>
        <ul className="nav col-12 col-md-auto mb-2 justify-content-center mb-md-0">
          <li>
            <NavLink
              to="/panel-admin"
              className={({ isActive }) =>
                `nav-link px-2 ${isActive ? 'text-success fw-bold' : ''}`
              }
            >
              Dashboard
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/editar-territorios"
              className={({ isActive }) =>
                `nav-link px-2 ${isActive ? 'text-success fw-bold' : ''}`
              }
            >
              Territorios
            </NavLink>
          </li>
          <li>
            <NavLink
              to="/agregar-producto"
              className={({ isActive }) =>
                `nav-link px-2 ${isActive ? 'text-success fw-bold' : ''}`
              }
            >
              + Nuevo
            </NavLink>
          </li>
          <li>
            <Link to="/" className="nav-link px-2">
              Ver Sitio
            </Link>
          </li>
        </ul>
      </nav>

      {/* Selector de tema y cerrar sesion */}
      <div className="col-md-3 text-end d-flex align-items-center justify-content-end gap-2">
        {session && (
          <span
            className="small fw-semibold d-none d-lg-inline"
            style={{ color: 'var(--color-muted)' }}
          >
            {session.correo}
          </span>
        )}
        <ThemeToggle />
        <button
          type="button"
          onClick={handleLogout}
          className="btn btn-outline-danger btn-sm"
        >
          Cerrar Sesion
        </button>
      </div>
    </header>
  );
};

export default AdminHeader;
