import axios, { type InternalAxiosRequestConfig } from 'axios';
import * as SecureStore from 'expo-secure-store';
import type { TokenResponse } from './types';

const baseURL = process.env.EXPO_PUBLIC_API_URL ?? 'http://localhost:8080/api/v1';

export const api = axios.create({
  baseURL,
  timeout: 30_000,
  headers: { 'Content-Type': 'application/json' },
});

let refreshing: Promise<string | null> | null = null;
let onAuthFailure: (() => void) | undefined;

export const registerAuthFailureHandler = (handler: () => void) => {
  onAuthFailure = handler;
};

api.interceptors.request.use(async (config: InternalAxiosRequestConfig) => {
  const token = await SecureStore.getItemAsync('jarvis.accessToken');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const original = error.config as
      | (InternalAxiosRequestConfig & { _retried?: boolean })
      | undefined;

    if (
      error.response?.status !== 401 ||
      !original ||
      original._retried ||
      original.url?.includes('/auth/')
    ) {
      throw error;
    }

    original._retried = true;

    if (!refreshing) {
      refreshing = (async () => {
        const refreshToken = await SecureStore.getItemAsync('jarvis.refreshToken');
        if (!refreshToken) return null;

        try {
          const response = await axios.post<TokenResponse>(`${baseURL}/auth/refresh`, {
            refreshToken,
            deviceInfo: 'mobile',
          });
          await SecureStore.setItemAsync('jarvis.accessToken', response.data.accessToken);
          await SecureStore.setItemAsync('jarvis.refreshToken', response.data.refreshToken);
          return response.data.accessToken;
        } catch {
          return null;
        } finally {
          refreshing = null;
        }
      })();
    }

    const token = await refreshing;
    if (!token) {
      onAuthFailure?.();
      throw error;
    }

    original.headers.Authorization = `Bearer ${token}`;
    return api(original);
  },
);
