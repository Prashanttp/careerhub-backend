export type ApplicationStatus =
  | 'APPLIED'
  | 'INTERVIEWING'
  | 'OFFERED'
  | 'REJECTED'
  | 'ACCEPTED';

export interface ApplicationRequest {
  jobId: number;
  notes?: string;
}

export interface ApplicationStatusUpdateRequest {
  status: ApplicationStatus | string;
  notes?: string;
}

export interface ApplicationResponse {
  id: number;
  jobId: number;
  jobTitle: string;
  company: string;
  status: ApplicationStatus | string;
  notes?: string;
  appliedAt: string;
}

export interface ApplicationSummaryResponse {
  totalCount: number;
  statusCounts: Record<string, number>;
}
