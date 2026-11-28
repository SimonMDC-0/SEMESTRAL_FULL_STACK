import { HashRouter, Routes, Route, Navigate } from 'react-router-dom';
import PublicLayout from './components/PublicLayout';
import AdminLayout from './components/AdminLayout';
import ProtectedRoute from './components/ProtectedRoute';
import Home from './pages/Home';
import Productos from './pages/Productos';
import DetalleProducto from './pages/DetalleProducto';
import Nosotros from './pages/Nosotros';
import Blog from './pages/Blog';
import Contacto from './pages/Contacto';
import IniciarSesion from './pages/IniciarSesion';
import RegistrarUsuario from './pages/RegistrarUsuario';
import MisOrdenes from './pages/MisOrdenes';
import PanelAdmin from './pages/PanelAdmin';
import AgregarProducto from './pages/AgregarProducto';
import EditarTerritorios from './pages/EditarTerritorios';
import { AuthProvider, useAuth } from './context/AuthContext';
import { useAppData } from './hooks/useAppData';

function AppRoutes() {
  const { isAuthenticated, isAdmin } = useAuth();
  const {
    territorios,
    transacciones,
    usuarios,
    apiError,
    handleAddTerritorio,
    handleUpdateTerritorio,
    handleDeleteTerritorio,
    handleCreateOrden,
    handleUpdateEstadoOrden,
    handleDeleteTransaccion,
    handleClearTransacciones
  } = useAppData(isAuthenticated, isAdmin);

  return (
    <>
      {apiError && (
        <div
          className="alert alert-warning text-center rounded-0 mb-0 py-2 small"
          role="alert"
        >
          ⚠️ {apiError} (Mostrando datos locales de respaldo)
        </div>
      )}
      <Routes>
        {/* Rutas Públicas (con Header y Footer de cliente) */}
        <Route element={<PublicLayout />}>
          <Route path="/" element={<Home territorios={territorios} />} />
          <Route
            path="/productos"
            element={<Productos territorios={territorios} />}
          />
          <Route
            path="/detalle/:id"
            element={
              <DetalleProducto
                territorios={territorios}
                onCreateOrden={handleCreateOrden}
              />
            }
          />
          <Route path="/nosotros" element={<Nosotros />} />
          <Route path="/blog" element={<Blog />} />
          <Route path="/contacto" element={<Contacto />} />
          <Route path="/iniciar-sesion" element={<IniciarSesion />} />
          <Route path="/registrar" element={<RegistrarUsuario />} />
          <Route
            path="/mis-ordenes"
            element={
              <ProtectedRoute>
                <MisOrdenes transacciones={transacciones} />
              </ProtectedRoute>
            }
          />
        </Route>

        {/* Rutas Administrativas protegidas (requieren ROLE_ADMIN) */}
        <Route
          element={
            <ProtectedRoute requireAdmin>
              <AdminLayout />
            </ProtectedRoute>
          }
        >
          <Route
            path="/panel-admin"
            element={
              <PanelAdmin
                transacciones={transacciones}
                territorios={territorios}
                usuarios={usuarios}
                onUpdateEstadoOrden={handleUpdateEstadoOrden}
                onDeleteTransaccion={handleDeleteTransaccion}
                onClearTransacciones={handleClearTransacciones}
              />
            }
          />
          <Route
            path="/agregar-producto"
            element={<AgregarProducto onAddTerritorio={handleAddTerritorio} />}
          />
          <Route
            path="/editar-territorios"
            element={
              <EditarTerritorios
                territorios={territorios}
                onUpdateTerritorio={handleUpdateTerritorio}
                onDeleteTerritorio={handleDeleteTerritorio}
              />
            }
          />
        </Route>

        {/* Redirección para rutas no encontradas (404) */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </>
  );
}

export function App() {
  return (
    <AuthProvider>
      <HashRouter>
        <AppRoutes />
      </HashRouter>
    </AuthProvider>
  );
}

export default App;
