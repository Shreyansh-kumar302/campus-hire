import type {
  ApplicationStage,
  AuthUser,
  CandidateApplication,
  DriveRole,
  PipelineStats,
  Role,
} from './types';

const rawBase = import.meta.env.VITE_API_BASE_URL;
const API_BASE = !rawBase
  ? '/api'
  : rawBase.startsWith('http') || rawBase.startsWith('/')
    ? rawBase
    : `https://${rawBase}/api`;

async function request<T>(
  path: string,
  options: RequestInit = {},
  token?: string
): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string>),
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: res.statusText }));
    throw new Error(err.error || `Request failed (${res.status})`);
  }
  return res.json() as Promise<T>;
}

export const api = {
  login: (email: string, password: string) =>
    request<AuthUser>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  register: (payload: {
    name: string;
    email: string;
    password: string;
    role: Role;
    universityName: string;
  }) =>
    request<AuthUser>('/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  listDrives: () => request<DriveRole[]>('/drives'),

  createDrive: (
    payload: {
      title: string;
      companyName: string;
      universityName: string;
      location: string;
      stipend: string;
      requiredSkills: string;
    },
    token: string
  ) =>
    request<DriveRole>(
      '/drives',
      { method: 'POST', body: JSON.stringify(payload) },
      token
    ),

  listApplications: (
    token: string,
    filters?: { university?: string; driveRoleId?: string; stage?: string }
  ) => {
    const params = new URLSearchParams();
    if (filters?.university) params.set('university', filters.university);
    if (filters?.driveRoleId) params.set('driveRoleId', filters.driveRoleId);
    if (filters?.stage) params.set('stage', filters.stage);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<CandidateApplication[]>(`/applications${qs}`, {}, token);
  },

  submitApplication: (
    payload: {
      driveRoleId: number;
      resumeUrl: string;
      videoResumeUrl?: string;
      skillsSummary: string;
    },
    token: string
  ) =>
    request<CandidateApplication>(
      '/applications',
      { method: 'POST', body: JSON.stringify(payload) },
      token
    ),

  updateStage: (
    id: number,
    stage: ApplicationStage,
    reviewerNotes: string,
    token: string
  ) =>
    request<CandidateApplication>(
      `/applications/${id}/stage`,
      { method: 'PATCH', body: JSON.stringify({ stage, reviewerNotes }) },
      token
    ),

  getStats: (token: string) =>
    request<PipelineStats>('/applications/stats', {}, token),
};
