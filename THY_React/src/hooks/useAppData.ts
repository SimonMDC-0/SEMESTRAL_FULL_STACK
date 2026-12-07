/**
 * hooks/useAppData.ts - Hook central de estado de la aplicacion.
 * Se encarga de consultar todos los datos dinamicos desde el backend Spring Boot (PostgreSQL)
 * y sincronizar las operaciones CRUD de territorios, carrusel, transacciones y metricas.
 */
import { useState, useEffect, useCallback } from 'react';
import type { Territorio } from '../data/territorios';
import type { TransaccionAdmin } from '../data/adminData';
import type { CarouselSlide } from '../data/carouselData';
import {
  apiClearTransacciones,
  apiCreateTerritorio,
  apiCreateTransaccion,
  apiDeleteTerritorio,
  apiDeleteTransaccion,
  apiFetchAdminMetricas,
  apiFetchCarrusel,
  apiFetchTerritorios,
  apiFetchTransacciones,
  apiUpdateTerritorio,
  getStoredAuth,
  type AdminMetricas
} from '../services/api';

export type TransaccionPayload = TransaccionAdmin & {
  territorioId?: number;
  compradorNombre?: string;
  compradorEmail?: string;
  compradorTelefono?: string;
  metodoPago?: string;
  montoNum?: number;
};

export function useAppData() {
  // Estados alimentados 100% desde la base de datos PostgreSQL
  const [territorios, setTerritorios] = useState<Territorio[]>([]);
  const [slides, setSlides] = useState<CarouselSlide[]>([]);
  const [transacciones, setTransacciones] = useState<TransaccionAdmin[]>([]);
  const [adminMetricas, setAdminMetricas] = useState<AdminMetricas | null>(null);

  const [loadingPublic, setLoadingPublic] = useState<boolean>(true);
  const [errorPublic, setErrorPublic] = useState<string>('');

  /** [BACKEND] Consulta territorios y diapositivas del carrusel desde PostgreSQL */
  const refreshPublicData = useCallback(async () => {
    setLoadingPublic(true);
    setErrorPublic('');
    try {
      const [terrData, slidesData] = await Promise.all([
        apiFetchTerritorios(),
        apiFetchCarrusel()
      ]);
      setTerritorios(terrData);
      setSlides(slidesData);
    } catch (err) {
      setErrorPublic(
        err instanceof Error
          ? err.message
          : 'No se pudo conectar con el servidor backend (puerto 4040).'
      );
    } finally {
      setLoadingPublic(false);
    }
  }, []);

  /** [BACKEND] Consulta transacciones y metricas reales si el usuario posee rol ROLE_ADMIN */
  const refreshAdminData = useCallback(async () => {
    const auth = getStoredAuth();
    if (!auth?.roles?.includes('ROLE_ADMIN')) return;
    try {
      const [txData, metricasData] = await Promise.all([
        apiFetchTransacciones(),
        apiFetchAdminMetricas()
      ]);
      setTransacciones(txData);
      setAdminMetricas(metricasData);
    } catch {
      // Si falla la carga admin, se conserva el estado actual
    }
  }, []);

  // Al montar la aplicacion, cargamos catalogo y carrusel desde PostgreSQL
  useEffect(() => {
    let active = true;

    async function loadInitial() {
      setLoadingPublic(true);
      setErrorPublic('');
      try {
        // [BACKEND] Llamada paralela a GET /api/territorios y GET /api/carrusel
        const [terrData, slidesData] = await Promise.all([
          apiFetchTerritorios(),
          apiFetchCarrusel()
        ]);
        if (active) {
          setTerritorios(terrData);
          setSlides(slidesData);
        }
      } catch (err) {
        if (active) {
          setErrorPublic(
            err instanceof Error
              ? err.message
              : 'No se pudo conectar con el backend en http://localhost:4040.'
          );
        }
      } finally {
        if (active) setLoadingPublic(false);
      }

      // [BACKEND] Si hay sesion ROLE_ADMIN, cargamos GET /api/transacciones y GET /api/admin/metricas
      const auth = getStoredAuth();
      if (auth?.roles?.includes('ROLE_ADMIN')) {
        try {
          const [txData, metricasData] = await Promise.all([
            apiFetchTransacciones(),
            apiFetchAdminMetricas()
          ]);
          if (active) {
            setTransacciones(txData);
            setAdminMetricas(metricasData);
          }
        } catch {
          // ignore
        }
      }
    }

    loadInitial();
    return () => {
      active = false;
    };
  }, []);

  /** [BACKEND] Crea un nuevo territorio mediante POST /api/territorios (requiere ROLE_ADMIN) */
  const handleAddTerritorio = async (nuevo: Territorio) => {
    const payload: Omit<Territorio, 'id'> = {
      nombre: nuevo.nombre,
      superficie: nuevo.superficie,
      superficieNum: nuevo.superficieNum,
      poblacion: nuevo.poblacion,
      poblacionNum: nuevo.poblacionNum,
      precio: nuevo.precio,
      precioNum: nuevo.precioNum,
      categoria: nuevo.categoria,
      atributo: nuevo.atributo,
      imagen: nuevo.imagen,
      descripcion: nuevo.descripcion,
      caracteristicas: nuevo.caracteristicas,
      destacado: nuevo.destacado,
      oferta: nuevo.oferta
    };

    const creado = await apiCreateTerritorio(payload);
    setTerritorios((prev) => [creado, ...prev]);
    await refreshAdminData();
  };

  /** [BACKEND] Modifica un territorio existente mediante PUT /api/territorios/{id} */
  const handleUpdateTerritorio = async (actualizado: Territorio) => {
    const guardado = await apiUpdateTerritorio(actualizado.id, actualizado);
    setTerritorios((prev) =>
      prev.map((item) => (item.id === guardado.id ? guardado : item))
    );
  };

  /** [BACKEND] Elimina un territorio mediante DELETE /api/territorios/{id} */
  const handleDeleteTerritorio = async (id: number) => {
    await apiDeleteTerritorio(id);
    setTerritorios((prev) => prev.filter((item) => item.id !== id));
    await refreshAdminData();
  };

  /** [BACKEND] Registra una solicitud de compra mediante POST /api/transacciones */
  const handleAddTransaccion = async (nuevaTx: TransaccionPayload) => {
    const creada = await apiCreateTransaccion(nuevaTx);
    setTransacciones((prev) => [creada, ...prev]);
    await refreshAdminData();
  };

  /** [BACKEND] Elimina una transaccion especifica mediante DELETE /api/transacciones/by-code */
  const handleDeleteTransaccion = async (id: string) => {
    await apiDeleteTransaccion(id);
    setTransacciones((prev) => prev.filter((tx) => tx.id !== id));
    await refreshAdminData();
  };

  /** [BACKEND] Vacia todas las transacciones mediante DELETE /api/transacciones */
  const handleClearTransacciones = async () => {
    await apiClearTransacciones();
    setTransacciones([]);
    await refreshAdminData();
  };

  return {
    territorios,
    slides,
    transacciones,
    adminMetricas,
    loadingPublic,
    errorPublic,
    refreshPublicData,
    refreshTransacciones: refreshAdminData,
    handleAddTerritorio,
    handleUpdateTerritorio,
    handleDeleteTerritorio,
    handleAddTransaccion,
    handleDeleteTransaccion,
    handleClearTransacciones
  };
}

export default useAppData;
