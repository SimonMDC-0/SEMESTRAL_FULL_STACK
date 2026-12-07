/**
 * App.tsx - Enrutador principal SPA de The World Is Yours (TWY).
 * Conecta el contexto JWT (AuthProvider) y el estado de PostgreSQL (useAppData)
 * con todas las vistas publicas y administrativas.
 */
import { HashRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import PublicLayout from './components/PublicLayout';
import AdminLayout from './components/AdminLayout';
import Home from './pages/Home';
import Productos from './pages/Productos';
import DetalleProducto from './pages/DetalleProducto';
import Nosotros from './pages/Nosotros';
import Blog from './pages/Blog';
import Contacto from './pages/Contacto';
import IniciarSesion from './pages/IniciarSesion';
import RegistrarUsuario from './pages/RegistrarUsuario';
import PanelAdmin from './pages/PanelAdmin';
import AgregarProducto from './pages/AgregarProducto';
import EditarTerritorios from './pages/EditarTerritorios';
import { useAppData } from './hooks/useAppData';

function AppRoutes() {
  // Hook que carga y sincroniza territorios, carrusel, transacciones y metricas desde Spring Boot
  const {
    territorios,
    slides,
    transacciones,
    adminMetricas,
    loadingPublic,
    errorPublic,
    refreshPublicData,
    refreshTransacciones,
    handleAddTerritorio,
    handleUpdateTerritorio,
    handleDeleteTerritorio,
    handleAddTransaccion,
    handleDeleteTransaccion,
    handleClearTransacciones
  } = useAppData();

  return (
    <HashRouter>
      <Routes>
        {/* Rutas Publicas (con Header y Footer de cliente) */}
        <Route element={<PublicLayout />}>
          <Route
            path="/"
            element={
              <Home
                territorios={territorios}
                slides={slides}
                loading={loadingPublic}
                error={errorPublic}
                onRetry={refreshPublicData}
              />
            }
          />
          <Route
            path="/productos"
            element={
              <Productos
                territorios={territorios}
                loading={loadingPublic}
                error={errorPublic}
                onRetry={refreshPublicData}
              />
            }
          />
          <Route
            path="/detalle/:id"
            element={
              <DetalleProducto
                territorios={territorios}
                loading={loadingPublic}
                onAddTransaccion={handleAddTransaccion}
              />
            }
          />
          <Route path="/nosotros" element={<Nosotros />} />
          <Route path="/blog" element={<Blog />} />
          <Route path="/contacto" element={<Contacto />} />
          <Route path="/iniciar-sesion" element={<IniciarSesion />} />
          <Route path="/registrar" element={<RegistrarUsuario />} />
        </Route>

        {/* Rutas Administrativas (protegidas con JWT ROLE_ADMIN) */}
        <Route element={<AdminLayout onAdminAuthenticated={refreshTransacciones} />}>
          <Route
            path="/panel-admin"
            element={
              <PanelAdmin
                transacciones={transacciones}
                territorios={territorios}
                adminMetricas={adminMetricas}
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

        {/* Redireccion para rutas no encontradas (404) */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </HashRouter>
  );
}

export function App() {
  return (
    <AuthProvider>
      <AppRoutes />
    </AuthProvider>
  );
}

export default App;
