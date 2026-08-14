export type SectionType =
  | 'PROFILE'
  | 'EDUCATION'
  | 'EXPERIENCE'
  | 'PROJECTS'
  | 'SKILLS'
  | 'ACHIEVEMENTS'
  | 'PERSONAL_INFO'
  | 'CERTIFICATIONS';

export interface ResumeSectionRequest {
  type: SectionType | string;
  content: any;
  displayOrder: number;
}

export interface ResumeSectionResponse {
  id: number;
  type: SectionType | string;
  content: any;
  displayOrder: number;
}

export interface ResumeRequest {
  title: string;
  templateId: number;
}

export interface ResumeResponse {
  id: number;
  title: string;
  templateId: number;
  templateName?: string;
  sections: ResumeSectionResponse[];
  createdAt: string;
  updatedAt: string;
}

/* Structured helpers for section contents */
export interface PersonalInfoContent {
  fullName: string;
  email: string;
  phone: string;
  location: string;
  linkedinUrl?: string;
  githubUrl?: string;
  portfolioUrl?: string;
}

export interface ExperienceItem {
  company: string;
  position: string;
  location?: string;
  startDate: string;
  endDate?: string;
  current?: boolean;
  description: string[];
}

export interface EducationItem {
  institution: string;
  degree: string;
  fieldOfStudy?: string;
  startDate: string;
  endDate?: string;
  gpa?: string;
}

export interface ProjectItem {
  name: string;
  description: string;
  technologies?: string[];
  link?: string;
}

export interface CertificationItem {
  name: string;
  issuer: string;
  issueDate?: string;
  credentialId?: string;
}
