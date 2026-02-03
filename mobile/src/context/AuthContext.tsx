import React, { createContext, useContext, useState, useCallback, useEffect } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';

const TOKEN_KEY = '@hostelsphere_token';
const REFRESH_KEY = '@hostelsphere_refresh';

type AuthContextType = {
  token: string | null;
  refreshToken: string | null;
  userId: string | null;
  email: string | null;
  fullName: string | null;
  roles: string[];
  loading: boolean;
  login: (access: string, refresh: string, user: { userId: string; email: string; fullName: string; roles: string[] }) => Promise<void>;
  logout: () => Promise<void>;
  setUser: (user: { userId: string; email: string; fullName: string; roles: string[] }) => void;
};

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [token, setToken] = useState<string | null>(null);
  const [refreshToken, setRefreshToken] = useState<string | null>(null);
  const [userId, setUserId] = useState<string | null>(null);
  const [email, setEmail] = useState<string | null>(null);
  const [fullName, setFullName] = useState<string | null>(null);
  const [roles, setRoles] = useState<string[]>([]);
  const [loading, setLoading] = useState(true);

  const login = useCallback(async (access: string, refresh: string, user: { userId: string; email: string; fullName: string; roles: string[] }) => {
    await AsyncStorage.setItem(TOKEN_KEY, access);
    await AsyncStorage.setItem(REFRESH_KEY, refresh);
    await AsyncStorage.setItem('@hostelsphere_user', JSON.stringify(user));
    setToken(access);
    setRefreshToken(refresh);
    setUserId(user.userId);
    setEmail(user.email);
    setFullName(user.fullName);
    setRoles(user.roles || []);
  }, []);

  const logout = useCallback(async () => {
    await AsyncStorage.multiRemove([TOKEN_KEY, REFRESH_KEY, '@hostelsphere_user']);
    setToken(null);
    setRefreshToken(null);
    setUserId(null);
    setEmail(null);
    setFullName(null);
    setRoles([]);
  }, []);

  const setUser = useCallback((user: { userId: string; email: string; fullName: string; roles: string[] }) => {
    setUserId(user.userId);
    setEmail(user.email);
    setFullName(user.fullName);
    setRoles(user.roles || []);
  }, []);

  useEffect(() => {
    (async () => {
      const t = await AsyncStorage.getItem(TOKEN_KEY);
      const u = await AsyncStorage.getItem('@hostelsphere_user');
      if (t) setToken(t);
      if (u) {
        try {
          const parsed = JSON.parse(u);
          setUserId(parsed.userId);
          setEmail(parsed.email);
          setFullName(parsed.fullName);
          setRoles(parsed.roles || []);
        } catch (_) {}
      }
      const r = await AsyncStorage.getItem(REFRESH_KEY);
      if (r) setRefreshToken(r);
      setLoading(false);
    })();
  }, []);

  return (
    <AuthContext.Provider value={{ token, refreshToken, userId, email, fullName, roles, loading, login, logout, setUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
