import { apiClient } from './client';
import { AuthResponse, LoginRequest, RegisterRequest, TokenRefreshResponse } from '../types/auth';

export const authApi = {
  login: async (data: LoginRequest): Promise<AuthResponse> => {
    const res = await apiClient.post<AuthResponse>('/api/v1/auth/login', data);
    return res.data;
  },

  register: async (data: RegisterRequest): Promise<AuthResponse> => {
    const res = await apiClient.post<AuthResponse>('/api/v1/auth/register', data);
    return res.data;
  },

  refresh: async (refreshToken: string): Promise<TokenRefreshResponse> => {
    const res = await apiClient.post<TokenRefreshResponse>('/api/v1/auth/refresh', { refreshToken });
    return res.data;
  },
};
