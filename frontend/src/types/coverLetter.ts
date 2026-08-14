export interface CoverLetterCreateRequest {
  title: string;
  company: string;
  recipient: string;
  body: string;
  resumeId?: number;
}

export interface CoverLetterUpdateRequest {
  title: string;
  company: string;
  recipient: string;
  body: string;
  resumeId?: number;
}

export interface CoverLetterResponse {
  id: number;
  title: string;
  company: string;
  recipient: string;
  body: string;
  resumeId?: number;
  resumeTitle?: string;
  createdAt: string;
  updatedAt: string;
}
