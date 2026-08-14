export interface JobResponse {
  id: number;
  title: string;
  company: string;
  location: string;
  description: string;
  requirements: string;
  skills: string[];
  salary: string;
}

export interface JobMatchResponse {
  job: JobResponse;
  matchPercentage: number;
  matchedSkills: string[];
}
