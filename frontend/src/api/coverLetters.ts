import { apiClient } from './client';
import {
  CoverLetterCreateRequest,
  CoverLetterResponse,
  CoverLetterUpdateRequest,
} from '../types/coverLetter';

export const coverLettersApi = {
  createCoverLetter: async (
    data: CoverLetterCreateRequest
  ): Promise<CoverLetterResponse> => {
    const res = await apiClient.post<CoverLetterResponse>(
      '/api/v1/cover-letters',
      data
    );
    return res.data;
  },

  getCoverLetters: async (): Promise<CoverLetterResponse[]> => {
    const res = await apiClient.get<CoverLetterResponse[]>('/api/v1/cover-letters');
    return res.data;
  },

  getCoverLetterById: async (id: number): Promise<CoverLetterResponse> => {
    const res = await apiClient.get<CoverLetterResponse>(
      `/api/v1/cover-letters/${id}`
    );
    return res.data;
  },

  updateCoverLetter: async (
    id: number,
    data: CoverLetterUpdateRequest
  ): Promise<CoverLetterResponse> => {
    const res = await apiClient.put<CoverLetterResponse>(
      `/api/v1/cover-letters/${id}`,
      data
    );
    return res.data;
  },

  deleteCoverLetter: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/v1/cover-letters/${id}`);
  },

  exportToPdf: async (id: number): Promise<Blob> => {
    const res = await apiClient.get(`/api/v1/cover-letters/${id}/pdf`, {
      responseType: 'blob',
    });
    return res.data;
  },
};
