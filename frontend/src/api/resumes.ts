import { apiClient } from './client';
import {
  ResumeRequest,
  ResumeResponse,
  ResumeSectionRequest,
  ResumeSectionResponse,
} from '../types/resume';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

export const resumesApi = {
  createResume: async (data: ResumeRequest): Promise<ResumeResponse> => {
    const res = await apiClient.post<ResumeResponse>('/api/v1/resumes', data);
    return res.data;
  },

  getAllResumes: async (): Promise<ResumeResponse[]> => {
    const res = await apiClient.get<ResumeResponse[]>('/api/v1/resumes');
    return res.data;
  },

  getResume: async (id: number): Promise<ResumeResponse> => {
    const res = await apiClient.get<ResumeResponse>(`/api/v1/resumes/${id}`);
    return res.data;
  },

  updateResume: async (id: number, data: ResumeRequest): Promise<ResumeResponse> => {
    const res = await apiClient.put<ResumeResponse>(`/api/v1/resumes/${id}`, data);
    return res.data;
  },

  deleteResume: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/v1/resumes/${id}`);
  },

  addSection: async (
    id: number,
    data: ResumeSectionRequest
  ): Promise<ResumeSectionResponse> => {
    const res = await apiClient.post<ResumeSectionResponse>(
      `/api/v1/resumes/${id}/sections`,
      data
    );
    return res.data;
  },

  updateSection: async (
    id: number,
    sectionId: number,
    data: ResumeSectionRequest
  ): Promise<ResumeSectionResponse> => {
    const res = await apiClient.put<ResumeSectionResponse>(
      `/api/v1/resumes/${id}/sections/${sectionId}`,
      data
    );
    return res.data;
  },

  deleteSection: async (id: number, sectionId: number): Promise<void> => {
    await apiClient.delete(`/api/v1/resumes/${id}/sections/${sectionId}`);
  },

  exportToPdf: async (id: number): Promise<Blob> => {
    const res = await apiClient.get(`/api/v1/resumes/${id}/pdf`, {
      responseType: 'blob',
    });
    return res.data;
  },

  uploadPhoto: async (id: number, file: File): Promise<ResumeResponse> => {
    const formData = new FormData();
    formData.append('file', file);
    const res = await apiClient.post<ResumeResponse>(
      `/api/v1/resumes/${id}/photo`,
      formData,
      {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      }
    );
    return res.data;
  },

  getPhotoUrl: (id: number): string => {
    return `${API_BASE_URL}/api/v1/resumes/${id}/photo`;
  },
};
