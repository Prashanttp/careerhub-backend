export interface AtsScoreRequest {
  resumeId: number;
  jobDescription: string;
}

export interface AtsScoreResponse {
  matchScore: number;
  matchedKeywords: string[];
  missingKeywords: string[];
  suggestions: string[];
}

export interface TailorRequest {
  resumeId: number;
  jobDescription: string;
}

export interface SummaryRequest {
  resumeId: number;
}

export interface BulletsRequest {
  rawText: string;
}

export interface CoverLetterRequest {
  resumeId: number;
  jobDescription: string;
  company: string;
}

export interface SkillGapRequest {
  resumeId: number;
  jobId: number;
}

export interface SkillGapResponse {
  missingSkills: string[];
  learningPlan: string;
}
