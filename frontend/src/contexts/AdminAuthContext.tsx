import React, { createContext, useContext, useState, useEffect } from 'react';
import { adminService } from '../services/adminService';
import { AdminSession } from '../types/admin';

interface AdminAuthContextType {
  session: AdminSession | null;
  token: string | null;
  isAuthenticated: boolean;
  role: string | null;
  isSuperAdmin: boolean;
  isAdmin: boolean;
  isAuditor: boolean;
  login: (passwordOrKey: string, username?: string) => Promise<boolean>;
  logout: () => Promise<void>;
  isLoginModalOpen: boolean;
  openLoginModal: () => void;
  closeLoginModal: () => void;
}

const AdminAuthContext = createContext<AdminAuthContextType | undefined>(undefined);

export const AdminAuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [session, setSession] = useState<AdminSession | null>(() => {
    const saved = sessionStorage.getItem('ss_admin_session');
    return saved ? JSON.parse(saved) : null;
  });

  const [isLoginModalOpen, setIsLoginModalOpen] = useState<boolean>(false);

  const token = session?.token || null;
  const isAuthenticated = !!session?.authenticated;
  const role = session?.role || null;
  const isSuperAdmin = role === 'SUPER_ADMIN';
  const isAdmin = role === 'SUPER_ADMIN' || role === 'ADMIN';
  const isAuditor = role === 'AUDITOR';

  const login = async (passwordOrKey: string, username: string = 'admin'): Promise<boolean> => {
    try {
      const res = await adminService.login({ username, password: passwordOrKey });
      if (res && res.token) {
        setSession(res);
        sessionStorage.setItem('ss_admin_session', JSON.stringify(res));
        setIsLoginModalOpen(false);
        return true;
      }
      return false;
    } catch (err) {
      return false;
    }
  };

  const logout = async () => {
    if (token) {
      try {
        await adminService.logout(token);
      } catch {}
    }
    setSession(null);
    sessionStorage.removeItem('ss_admin_session');
    setIsLoginModalOpen(true);
  };

  useEffect(() => {
    if (token) {
      adminService
        .checkStatus(token)
        .then((res) => {
          if (!res.authenticated) {
            logout();
          }
        })
        .catch(() => {
          logout();
        });
    }
  }, []);

  return (
    <AdminAuthContext.Provider
      value={{
        session,
        token,
        isAuthenticated,
        role,
        isSuperAdmin,
        isAdmin,
        isAuditor,
        login,
        logout,
        isLoginModalOpen,
        openLoginModal: () => setIsLoginModalOpen(true),
        closeLoginModal: () => setIsLoginModalOpen(false),
      }}
    >
      {children}
    </AdminAuthContext.Provider>
  );
};

export const useAdminAuth = (): AdminAuthContextType => {
  const context = useContext(AdminAuthContext);
  if (!context) {
    throw new Error('useAdminAuth must be used within an AdminAuthProvider');
  }
  return context;
};
