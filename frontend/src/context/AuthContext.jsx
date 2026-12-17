import { createContext, useContext, useEffect, useState } from 'react';
import axiosClient from '../api/axiosClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchCurrentUser = async () => {
    const token = localStorage.getItem('flexfit_token') || sessionStorage.getItem('flexfit_token');
    if (!token) {
      setLoading(false);
      return;
    }
    try {
      const res = await axiosClient.get('/auth/me');
      setUser(res.data.data);
    } catch {
      localStorage.removeItem('flexfit_token');
      sessionStorage.removeItem('flexfit_token');
      setUser(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCurrentUser();
  }, []);

  const login = async (email, password, rememberMe = true) => {
    const res = await axiosClient.post('/auth/login', { email, password });
    const { token, user: userData } = res.data.data;
    if (rememberMe) {
      localStorage.setItem('flexfit_token', token);
    } else {
      sessionStorage.setItem('flexfit_token', token);
    }
    setUser(userData);
    return userData;
  };

  const logout = () => {
    localStorage.removeItem('flexfit_token');
    sessionStorage.removeItem('flexfit_token');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, logout, refreshUser: fetchCurrentUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
