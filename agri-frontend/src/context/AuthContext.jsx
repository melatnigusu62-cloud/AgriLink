import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { setUnauthorizedHandler } from '../api/httpClient';

const AuthContext = createContext(null);
const SESSION_KEY = 'agrilink_session_v1';

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => {
    try {
      const raw = sessionStorage.getItem(SESSION_KEY);
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  const saveSession = useCallback((authResponse) => {
    const next = { token: authResponse.token, expiresAt: authResponse.expiresAt, user: authResponse.user };
    setSession(next);
    try {
      sessionStorage.setItem(SESSION_KEY, JSON.stringify(next));
    } catch {
      // Fallback to in-memory only if sessionStorage is unavailable
    }
  }, []);

  const updateUser = useCallback((user) => {
    setSession((prev) => {
      if (!prev) return null;
      const next = { ...prev, user };
      try {
        sessionStorage.setItem(SESSION_KEY, JSON.stringify(next));
      } catch {}
      return next;
    });
  }, []);

  const logout = useCallback(() => {
    setSession(null);
    try {
      sessionStorage.removeItem(SESSION_KEY);
    } catch {}
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(logout);
    return () => setUnauthorizedHandler(null);
  }, [logout]);

  const value = {
    token: session?.token || null,
    user: session?.user || null,
    role: session?.user?.role || null,
    isAuthenticated: Boolean(session?.token && session?.user),
    saveSession,
    updateUser,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
