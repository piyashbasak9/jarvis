import { create } from 'zustand';
import * as SecureStore from 'expo-secure-store';
import { api, registerAuthFailureHandler } from '../api/client';
import type { JarvisUser, TokenResponse } from '../api/types';

type AuthState = {
  user: JarvisUser | null;
  ready: boolean;
  setSession: (tokens: TokenResponse) => Promise<void>;
  restore: () => Promise<void>;
  logout: () => Promise<void>;
};

export const useAuthStore = create<AuthState>((set, get) => ({
  user: null,
  ready: false,

  setSession: async (tokens) => {
    await SecureStore.setItemAsync('jarvis.accessToken', tokens.accessToken);
    await SecureStore.setItemAsync('jarvis.refreshToken', tokens.refreshToken);
    set({ user: tokens.user, ready: true });
  },

  restore: async () => {
    registerAuthFailureHandler(() => {
      void get().logout();
    });

    const token = await SecureStore.getItemAsync('jarvis.accessToken');
    if (!token) {
      set({ ready: true });
      return;
    }

    try {
      const response = await api.get<JarvisUser>('/me');
      set({ user: response.data, ready: true });
    } catch {
      await get().logout();
    }
  },

  logout: async () => {
    const refreshToken = await SecureStore.getItemAsync('jarvis.refreshToken');
    if (refreshToken) {
      try {
        await api.post('/auth/logout', { refreshToken });
      } catch {
        /* local logout still completes */
      }
    }

    await SecureStore.deleteItemAsync('jarvis.accessToken');
    await SecureStore.deleteItemAsync('jarvis.refreshToken');
    set({ user: null, ready: true });
  },
}));
