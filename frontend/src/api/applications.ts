import { apiClient } from './client';
import {
  ApplicationRequest,
  ApplicationResponse,
  ApplicationStatusUpdateRequest,
  ApplicationSummaryResponse,
} from '../types/application';

export const applicationsApi = {
  createApplication: async (
    data: ApplicationRequest
  ): Promise<ApplicationResponse> => {
    const res = await apiClient.post<ApplicationResponse>(
      '/api/v1/applications',
      data
    );
    return res.data;
  },

  getApplications: async (): Promise<ApplicationResponse[]> => {
    const res = await apiClient.get<ApplicationResponse[]>('/api/v1/applications');
    return res.data;
  },

  getApplicationSummary: async (): Promise<ApplicationSummaryResponse> => {
    const res = await apiClient.get<ApplicationSummaryResponse>(
      '/api/v1/applications/summary'
    );
    return res.data;
  },

  getApplicationById: async (id: number): Promise<ApplicationResponse> => {
    const res = await apiClient.get<ApplicationResponse>(
      `/api/v1/applications/${id}`
    );
    return res.data;
  },

  updateApplicationStatus: async (
    id: number,
    data: ApplicationStatusUpdateRequest
  ): Promise<ApplicationResponse> => {
    const res = await apiClient.put<ApplicationResponse>(
      `/api/v1/applications/${id}/status`,
      data
    );
    return res.data;
  },

  deleteApplication: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/v1/applications/${id}`);
  },
};
