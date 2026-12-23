export type Role = 'STUDENT' | 'PLACEMENT_CELL' | 'RECRUITER';

export type ApplicationStage =
  | 'APPLIED'
  | 'SCREENING'
  | 'INTERVIEW'
  | 'OFFERED'
  | 'REJECTED';

export interface AuthUser {
  token: string;
  id: number;
  name: string;
  email: string;
  role: Role;
  universityName: string;
}

export interface DriveRole {
  id: number;
  title: string;
  companyName: string;
  universityName: string;
  location: string;
  stipend: string;
  requiredSkills: string;
  open: boolean;
  createdAt: string;
}

export interface CandidateApplication {
  id: number;
  studentId: number;
  studentName: string;
  studentEmail: string;
  universityName: string;
  driveRoleId: number;
  driveTitle: string;
  companyName: string;
  stage: ApplicationStage;
  resumeUrl: string;
  videoResumeUrl?: string | null;
  skillsSummary: string;
  aiSummary: string;
  fitScore: number;
  reviewerNotes?: string | null;
  appliedAt: string;
  updatedAt: string;
}

export interface PipelineStats {
  totalApplications: number;
  byStage: Record<string, number>;
  byUniversity: Record<string, number>;
}
