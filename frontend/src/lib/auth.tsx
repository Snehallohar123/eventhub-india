"use client";
import { createContext, useCallback, useContext, useEffect, useMemo, useState, ReactNode } from "react";
import { post, tokens } from "./api";
import type { AuthResponse, AuthUser } from "./types";

interface RegisterData { fullName: string; email: string; phone: string; password: string; role: "CUSTOMER" | "VENDOR" }

interface AuthCtx {
  user: AuthUser | null;
  ready: boolean;
  login: (email: string, password: string) => Promise<AuthUser>;
  register: (data: RegisterData) => Promise<AuthUser>;
  logout: () => Promise<void>;
  hasRole: (...roles: string[]) => boolean;
}

const Ctx = createContext<AuthCtx | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null);
  const [ready, setReady] = useState(false);

  useEffect(() => {
    setUser(tokens.user());
    setReady(true);
  }, []);

  const finish = (r: AuthResponse): AuthUser => {
    tokens.save(r);
    const u = { userId: r.userId, fullName: r.fullName, email: r.email, roles: r.roles };
    setUser(u);
    return u;
  };

  const login = useCallback(async (email: string, password: string) => finish(await post<AuthResponse>("/auth/login", { email, password })), []);
  const register = useCallback(async (data: RegisterData) => finish(await post<AuthResponse>("/auth/register", data)), []);
  const logout = useCallback(async () => {
    const refreshToken = tokens.refresh();
    try { if (refreshToken) await post("/auth/logout", { refreshToken }); } catch { /* token may already be expired */ }
    tokens.clear();
    setUser(null);
  }, []);
  const hasRole = useCallback((...roles: string[]) => !!user && roles.some((r) => user.roles.includes(r)), [user]);

  const value = useMemo(() => ({ user, ready, login, register, logout, hasRole }), [user, ready, login, register, logout, hasRole]);
  return <Ctx.Provider value={value}>{children}</Ctx.Provider>;
}

export function useAuth() {
  const c = useContext(Ctx);
  if (!c) throw new Error("useAuth must be used inside AuthProvider");
  return c;
}

/** Where each role lands after signing in. */
export function homeFor(user: AuthUser): string {
  if (user.roles.includes("SUPER_ADMIN") || user.roles.includes("ADMIN")) return "/admin";
  if (user.roles.includes("VENDOR")) return "/vendor-dashboard";
  return "/dashboard";
}
