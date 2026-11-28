import React, { createContext, useContext, useState } from 'react';
import type { AuthSession } from '../services/api';
import * as authService from '../services/authService';
import type { LoginPayload, RegisterPayload } from '../services/authService';

interface AuthContextValue {
  session: AuthSession | null;
  isAuthenticated: boolean;
  isAdmin: boolean;
  login: (payload: LoginPayload) => Promise<AuthSession>;
  register: (payload: RegisterPayload) => Promise<AuthSession>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({
  children
}) => {
  const [session, setSession] = useState<AuthSession | null>(() =>
    authService.getSession()
  );

  const login = async (payload: LoginPayload) => {
    const newSession = await authService.login(payload);
    setSession(newSession);
    return newSession;
  };

  const register = async (payload: RegisterPayload) => {
    const newSession = await authService.register(payload);
    setSession(newSession);
    return newSession;
  };

  const logout = () => {
    authService.logout();
    setSession(null);
  };

  return (
    <AuthContext.Provider
      value={{
        session,
        isAuthenticated: Boolean(session?.token),
        isAdmin: authService.isAdminSession(session),
        login,
        register,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth debe utilizarse dentro de un AuthProvider');
  }
  return ctx;
}
