import { apiClient } from './client';
import { TemplateResponse } from '../types/template';

export const templatesApi = {
  getAllTemplates: async (): Promise<TemplateResponse[]> => {
    const res = await apiClient.get<TemplateResponse[]>('/api/v1/templates');
    return res.data;
  },
};
