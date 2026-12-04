import { useState, useEffect, useCallback } from 'react';
import { territoriosData, type Territorio } from '../data/territorios';
import { transaccionesIniciales, type TransaccionAdmin } from '../data/adminData';
import {
  apiClearTransacciones,
  apiCreateTerritorio,
  apiCreateTransaccion,
  apiDeleteTransaccion,
  apiFetchTerritorios,
  apiFetchTransacciones,
  apiUpdateTerritorio,
  getStoredAuth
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
  const [territorios, setTerritorios] = useState<Territorio[]>(() => {
    try {
      const saved = localStorage.getItem('twy_territorios');
      if (saved) {
        const parsed = JSON.parse(saved);
        if (Array.isArray(parsed) && parsed.length > 0) return parsed;
      }
    } catch {
      // ignore
    }
    return territoriosData;
  });

  const [transacciones, setTransacciones] = useState<TransaccionAdmin[]>(() => {
    try {
      const saved = localStorage.getItem('twy_transacciones');
      if (saved) {
        const parsed = JSON.parse(saved);
        if (Array.isArray(parsed)) return parsed;
      }
    } catch {
      // ignore
    }
    return transaccionesIniciales;
  });

  const refreshTerritorios = useCallback(async () => {
    try {
      const data = await apiFetchTerritorios();
      if (Array.isArray(data) && data.length > 0) {
        setTerritorios(data);
      }
    } catch {
      // Si el backend no esta levantado aun, mantiene los datos locales
    }
  }, []);

  const refreshTransacciones = useCallback(async () => {
    const auth = getStoredAuth();
    if (!auth?.roles?.includes('ROLE_ADMIN')) return;
    try {
      const data = await apiFetchTransacciones();
      if (Array.isArray(data)) {
        setTransacciones(data);
      }
    } catch {
      // Si el backend no responde, conserva estado local
    }
  }, []);

  useEffect(() => {
    let active = true;
    apiFetchTerritorios()
      .then((data) => {
        if (active && Array.isArray(data) && data.length > 0) {
          setTerritorios(data);
        }
      })
      .catch(() => {
        // Fallback local si backend no responde
      });

    const auth = getStoredAuth();
    if (auth?.roles?.includes('ROLE_ADMIN')) {
      apiFetchTransacciones()
        .then((data) => {
          if (active && Array.isArray(data)) {
            setTransacciones(data);
          }
        })
        .catch(() => {
          // Fallback local si backend no responde
        });
    }

    return () => {
      active = false;
    };
  }, []);

  // Guardar copia local de territorios
  useEffect(() => {
    try {
      localStorage.setItem('twy_territorios', JSON.stringify(territorios));
    } catch {
      // ignore
    }
  }, [territorios]);

  // Guardar copia local de transacciones
  useEffect(() => {
    try {
      localStorage.setItem('twy_transacciones', JSON.stringify(transacciones));
    } catch {
      // ignore
    }
  }, [transacciones]);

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

    try {
      const creado = await apiCreateTerritorio(payload);
      setTerritorios((prev) => [creado, ...prev]);
    } catch (err) {
      if (err instanceof TypeError) {
        setTerritorios((prev) => [nuevo, ...prev]);
        return;
      }
      throw err;
    }
  };

  const handleUpdateTerritorio = async (actualizado: Territorio) => {
    try {
      const guardado = await apiUpdateTerritorio(actualizado.id, actualizado);
      setTerritorios((prev) =>
        prev.map((item) => (item.id === guardado.id ? guardado : item))
      );
    } catch (err) {
      if (err instanceof TypeError) {
        setTerritorios((prev) =>
          prev.map((item) => (item.id === actualizado.id ? actualizado : item))
        );
        return;
      }
      throw err;
    }
  };

  const handleAddTransaccion = async (nuevaTx: TransaccionPayload) => {
    try {
      const creada = await apiCreateTransaccion(nuevaTx);
      setTransacciones((prev) => [creada, ...prev]);
    } catch {
      setTransacciones((prev) => [nuevaTx, ...prev]);
    }
  };

  const handleDeleteTransaccion = async (id: string) => {
    try {
      await apiDeleteTransaccion(id);
    } catch {
      // fallback local si backend no esta disponible
    }
    setTransacciones((prev) => prev.filter((tx) => tx.id !== id));
  };

  const handleClearTransacciones = async () => {
    try {
      await apiClearTransacciones();
    } catch {
      // fallback local
    }
    setTransacciones([]);
  };

  return {
    territorios,
    transacciones,
    refreshTerritorios,
    refreshTransacciones,
    handleAddTerritorio,
    handleUpdateTerritorio,
    handleAddTransaccion,
    handleDeleteTransaccion,
    handleClearTransacciones
  };
}

export default useAppData;
