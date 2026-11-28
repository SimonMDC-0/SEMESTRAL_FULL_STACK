import { useState, useEffect, useCallback } from 'react';
import { territoriosData, type Territorio } from '../data/territorios';
import type { TransaccionAdmin } from '../data/adminData';
import * as productoService from '../services/productoService';
import * as ordenService from '../services/ordenService';
import * as usuarioService from '../services/usuarioService';
import type { OrdenApiRequest } from '../services/ordenService';
import type { UsuarioApiResponse } from '../services/usuarioService';
import { ApiError } from '../services/api';

export function useAppData(isAuthenticated: boolean, isAdmin: boolean) {
  const [territorios, setTerritorios] = useState<Territorio[]>([]);
  const [transacciones, setTransacciones] = useState<TransaccionAdmin[]>([]);
  const [usuarios, setUsuarios] = useState<UsuarioApiResponse[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [apiError, setApiError] = useState<string | null>(null);

  const loadProductos = useCallback(async () => {
    try {
      const data = await productoService.getProductos();
      setTerritorios(data);
      setApiError(null);
    } catch (err) {
      if (err instanceof ApiError && err.status === 0) {
        setApiError(err.message);
        setTerritorios((prev) => (prev.length > 0 ? prev : territoriosData));
      } else {
        setApiError(
          err instanceof Error ? err.message : 'Error al cargar productos.'
        );
      }
    }
  }, []);

  useEffect(() => {
    let active = true;

    const loadAll = async () => {
      try {
        const prods = await productoService.getProductos();
        if (active) {
          setTerritorios(prods);
          setApiError(null);
        }
      } catch (err) {
        if (active) {
          if (err instanceof ApiError && err.status === 0) {
            setApiError(err.message);
            setTerritorios((prev) => (prev.length > 0 ? prev : territoriosData));
          } else {
            setApiError(
              err instanceof Error ? err.message : 'Error al cargar productos.'
            );
          }
        }
      }

      if (isAdmin) {
        try {
          const [ordenes, users] = await Promise.all([
            ordenService.getAllOrdenes(),
            usuarioService.getAllUsuarios()
          ]);
          if (active) {
            setTransacciones(ordenes);
            setUsuarios(users);
          }
        } catch {
          if (active) {
            setTransacciones([]);
            setUsuarios([]);
          }
        }
      } else if (isAuthenticated) {
        try {
          const misOrdenes = await ordenService.getMisOrdenes();
          if (active) {
            setTransacciones(misOrdenes);
            setUsuarios([]);
          }
        } catch {
          if (active) {
            setTransacciones([]);
            setUsuarios([]);
          }
        }
      } else if (active) {
        setTransacciones([]);
        setUsuarios([]);
      }

      if (active) {
        setLoading(false);
      }
    };

    void loadAll();

    return () => {
      active = false;
    };
  }, [isAuthenticated, isAdmin]);

  const handleAddTerritorio = async (nuevo: Territorio): Promise<Territorio> => {
    const creado = await productoService.createProducto(nuevo);
    setTerritorios((prev) => [creado, ...prev]);
    return creado;
  };

  const handleUpdateTerritorio = async (
    actualizado: Territorio
  ): Promise<Territorio> => {
    const updated = await productoService.updateProducto(
      actualizado.id,
      actualizado
    );
    setTerritorios((prev) =>
      prev.map((item) => (item.id === updated.id ? updated : item))
    );
    return updated;
  };

  const handleDeleteTerritorio = async (id: number): Promise<void> => {
    await productoService.deleteProducto(id);
    setTerritorios((prev) => prev.filter((item) => item.id !== id));
  };

  const handleCreateOrden = async (
    payload: OrdenApiRequest
  ): Promise<TransaccionAdmin> => {
    const creada = await ordenService.crearOrden(payload);
    setTransacciones((prev) => [creada, ...prev]);
    await loadProductos();
    return creada;
  };

  const handleUpdateEstadoOrden = async (
    numericId: number,
    nuevoEstado: 'Completado' | 'Pendiente' | 'Cancelado'
  ): Promise<void> => {
    const actualizada = await ordenService.actualizarEstadoOrden(
      numericId,
      ordenService.mapEstadoToApi(nuevoEstado)
    );
    setTransacciones((prev) =>
      prev.map((tx) => (tx.numericId === numericId ? actualizada : tx))
    );
    await loadProductos();
  };

  const handleDeleteTransaccion = async (id: string): Promise<void> => {
    const target = transacciones.find((tx) => tx.id === id);
    if (target?.numericId !== undefined) {
      await ordenService.eliminarOrden(target.numericId);
    }
    setTransacciones((prev) => prev.filter((tx) => tx.id !== id));
  };

  const handleClearTransacciones = async (): Promise<void> => {
    const ids = transacciones
      .map((tx) => tx.numericId)
      .filter((id): id is number => id !== undefined);
    await Promise.all(ids.map((id) => ordenService.eliminarOrden(id)));
    setTransacciones([]);
  };

  return {
    territorios,
    transacciones,
    usuarios,
    loading,
    apiError,
    handleAddTerritorio,
    handleUpdateTerritorio,
    handleDeleteTerritorio,
    handleCreateOrden,
    handleUpdateEstadoOrden,
    handleDeleteTransaccion,
    handleClearTransacciones
  };
}

export default useAppData;
