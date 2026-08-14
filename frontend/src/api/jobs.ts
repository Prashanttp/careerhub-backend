import { apiClient } from './client';
import { JobMatchResponse, JobResponse } from '../types/job';

export const jobsApi = {
  searchJobs: async (search?: string): Promise<JobResponse[]> => {
    const res = await apiClient.get<JobResponse[]>('/api/v1/jobs', {
      params: search ? { search } : undefined,
    });
    return res.data;
  },

  getJobById: async (id: number): Promise<JobResponse> => {
    const res = await apiClient.get<JobResponse>(`/api/v1/jobs/${id}`);
    return res.data;
  },

  getMatchingJobs: async (resumeId: number): Promise<JobMatchResponse[]> => {
    const res = await apiClient.get<JobMatchResponse[]>(
      `/api/v1/jobs/match/${resumeId}`
    );
    return res.data;
  },
};
