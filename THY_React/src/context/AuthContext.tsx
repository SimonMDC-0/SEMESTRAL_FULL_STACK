import React, { useState } from 'react';
import {
  apiLogin,
  apiRegister,
  clearStoredAuth,
  getStoredAuth,
  type AuthSession,
  type RegisterPayload
} from '../services/api';
import { AuthContext } from './useAuth';

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [session, setSession] = useState<AuthSession | null>(() => getStoredAuth());

  const login = async (correo: string, password: string) => {
    const authData = await apiLogin(correo, password);
    setSession(authData);
    return authData;
  };

  const register = async (payload: RegisterPayload) => {
    const authData = await apiRegister(payload);
    setSession(authData);
    return authData;
  };

  const logout = () => {
    clearStoredAuth();
    setSession(null);
  };

  const isAuthenticated = Boolean(session?.token);
  const isAdmin = Boolean(session?.roles?.includes('ROLE_ADMIN'));

  return (
    <AuthContext.Provider
      value={{
        session,
        isAuthenticated,
        isAdmin,
        login,
        register,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};
