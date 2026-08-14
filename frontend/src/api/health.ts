import { apiClient } from './client';

export interface HealthResponse {
  status: string;
  components?: Record<string, { status: string }>;
}

export const healthApi = {
  checkHealth: async (): Promise<HealthResponse> => {
    const res = await apiClient.get<HealthResponse>('/actuator/health');
    return res.data;
  },
};
