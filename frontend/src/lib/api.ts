import axios, { AxiosError, InternalAxiosRequestConfig } from "axios";
import type { ApiEnvelope, AuthResponse } from "./types";

export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8081/api/v1";

// SECURITY NOTE: tokens live in localStorage for simplicity. That is readable by any
// script on the page, so an XSS bug would expose them. For production, move the refresh
// token into an httpOnly cookie set by the backend (and keep the access token in memory).
const ACCESS = "eh_access";
const REFRESH = "eh_refresh";
const USER = "eh_user";

export const tokens = {
  access: () => (typeof window === "undefined" ? null : localStorage.getItem(ACCESS)),
  refresh: () => (typeof window === "undefined" ? null : localStorage.getItem(REFRESH)),
  save(r: AuthResponse) {
    localStorage.setItem(ACCESS, r.accessToken);
    localStorage.setItem(REFRESH, r.refreshToken);
    localStorage.setItem(USER, JSON.stringify({ userId: r.userId, fullName: r.fullName, email: r.email, roles: r.roles }));
  },
  clear() {
    [ACCESS, REFRESH, USER].forEach((k) => localStorage.removeItem(k));
  },
  user: () => {
    if (typeof window === "undefined") return null;
    try { return JSON.parse(localStorage.getItem(USER) ?? "null"); } catch { return null; }
  },
};

export const api = axios.create({ baseURL: API_URL });

api.interceptors.request.use((config) => {
  const t = tokens.access();
  if (t) config.headers.Authorization = `Bearer ${t}`;
  return config;
});

let refreshing: Promise<string | null> | null = null;

async function refreshAccessToken(): Promise<string | null> {
  const refreshToken = tokens.refresh();
  if (!refreshToken) return null;
  try {
    const res = await axios.post<ApiEnvelope<AuthResponse>>(`${API_URL}/auth/refresh`, { refreshToken });
    tokens.save(res.data.data);
    return res.data.data.accessToken;
  } catch {
    tokens.clear();
    return null;
  }
}

api.interceptors.response.use(
  (r) => r,
  async (error: AxiosError) => {
    const original = error.config as (InternalAxiosRequestConfig & { _retried?: boolean }) | undefined;
    if (error.response?.status === 401 && original && !original._retried && tokens.refresh()) {
      original._retried = true;
      refreshing = refreshing ?? refreshAccessToken().finally(() => (refreshing = null));
      const fresh = await refreshing;
      if (fresh) {
        original.headers.Authorization = `Bearer ${fresh}`;
        return api(original);
      }
      if (typeof window !== "undefined") window.location.href = "/login";
    }
    return Promise.reject(error);
  }
);

/** Unwraps the { success, message, data } envelope every endpoint returns. */
export async function get<T>(url: string, params?: Record<string, unknown>): Promise<T> {
  const res = await api.get<ApiEnvelope<T>>(url, { params });
  return res.data.data;
}
export async function post<T>(url: string, body?: unknown): Promise<T> {
  const res = await api.post<ApiEnvelope<T>>(url, body);
  return res.data.data;
}
export async function put<T>(url: string, body?: unknown): Promise<T> {
  const res = await api.put<ApiEnvelope<T>>(url, body);
  return res.data.data;
}
export async function patch<T>(url: string, body?: unknown): Promise<T> {
  const res = await api.patch<ApiEnvelope<T>>(url, body);
  return res.data.data;
}
export async function del<T = void>(url: string): Promise<T> {
  const res = await api.delete<ApiEnvelope<T>>(url);
  return res.data.data;
}

/** Turns any thrown error into a message a person can act on. */
export function errorMessage(e: unknown): string {
  const err = e as AxiosError<ApiEnvelope<unknown>>;
  if (err.response?.status === 429) return "Too many attempts. Wait a minute and try again.";
  if (err.response?.data?.message) return err.response.data.message;
  if (err.code === "ERR_NETWORK") return "Can't reach the server. Check that the backend is running.";
  if (e instanceof Error && !err.response) return e.message;
  return "Something went wrong. Please try again.";
}

/** Some list endpoints return a plain array, others a Spring Page; accept both. */
export function asList<T>(d: unknown): T[] {
  if (Array.isArray(d)) return d as T[];
  const c = (d as { content?: T[] } | null)?.content;
  return Array.isArray(c) ? c : [];
}
