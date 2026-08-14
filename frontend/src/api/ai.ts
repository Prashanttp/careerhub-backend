import { apiClient } from './client';
import {
  AtsScoreRequest,
  AtsScoreResponse,
  BulletsRequest,
  CoverLetterRequest,
  SkillGapRequest,
  SkillGapResponse,
  SummaryRequest,
  TailorRequest,
} from '../types/ai';

export const aiApi = {
  checkAtsScore: async (data: AtsScoreRequest): Promise<AtsScoreResponse> => {
    const res = await apiClient.post<AtsScoreResponse>('/api/v1/ai/ats-score', data);
    return res.data;
  },

  tailorResume: async (data: TailorRequest): Promise<string> => {
    const res = await apiClient.post<string>('/api/v1/ai/tailor', data);
    return res.data;
  },

  generateSummary: async (data: SummaryRequest): Promise<string> => {
    const res = await apiClient.post<string>('/api/v1/ai/summary', data);
    return res.data;
  },

  improveBullets: async (data: BulletsRequest): Promise<string[]> => {
    const res = await apiClient.post<string[]>('/api/v1/ai/bullets', data);
    return res.data;
  },

  generateCoverLetter: async (data: CoverLetterRequest): Promise<string> => {
    const res = await apiClient.post<string>('/api/v1/ai/cover-letter', data);
    return res.data;
  },

  analyzeSkillGap: async (data: SkillGapRequest): Promise<SkillGapResponse> => {
    const res = await apiClient.post<SkillGapResponse>('/api/v1/ai/skill-gap', data);
    return res.data;
  },
};
