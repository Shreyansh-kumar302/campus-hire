import { useEffect, useState } from 'react';
import { api } from './api';
import type {
  ApplicationStage,
  AuthUser,
  CandidateApplication,
  DriveRole,
  PipelineStats,
  Role,
} from './types';

const STAGES: ApplicationStage[] = [
  'APPLIED',
  'SCREENING',
  'INTERVIEW',
  'OFFERED',
  'REJECTED',
];

const STAGE_BADGE: Record<ApplicationStage, string> = {
  APPLIED: 'bg-slate-100 text-slate-700',
  SCREENING: 'bg-amber-100 text-amber-800',
  INTERVIEW: 'bg-indigo-100 text-indigo-800',
  OFFERED: 'bg-emerald-100 text-emerald-800',
  REJECTED: 'bg-rose-100 text-rose-800',
};

export default function App() {
  const [user, setUser] = useState<AuthUser | null>(() => {
    const saved = localStorage.getItem('campushire_user');
    return saved ? (JSON.parse(saved) as AuthUser) : null;
  });
  const [drives, setDrives] = useState<DriveRole[]>([]);
  const [applications, setApplications] = useState<CandidateApplication[]>([]);
  const [stats, setStats] = useState<PipelineStats | null>(null);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  // Auth form state
  const [isRegister, setIsRegister] = useState(false);
  const [email, setEmail] = useState('recruiter@campushire.dev');
  const [password, setPassword] = useState('demo1234');
  const [name, setName] = useState('');
  const [role, setRole] = useState<Role>('STUDENT');
  const [universityName, setUniversityName] = useState('KIIT University');

  // Student apply form
  const [selectedDriveId, setSelectedDriveId] = useState<number | null>(null);
  const [resumeUrl, setResumeUrl] = useState('');
  const [videoResumeUrl, setVideoResumeUrl] = useState('');
  const [skillsSummary, setSkillsSummary] = useState('');

  // Recruiter filters & new drive form
  const [filterUniversity, setFilterUniversity] = useState('');
  const [filterStage, setFilterStage] = useState('');
  const [showNewDrive, setShowNewDrive] = useState(false);
  const [driveTitle, setDriveTitle] = useState('');
  const [driveCompany, setDriveCompany] = useState('AntBox');
  const [driveUni, setDriveUni] = useState('KIIT University');
  const [driveLocation, setDriveLocation] = useState('Bhubaneswar (On-site)');
  const [driveStipend, setDriveStipend] = useState('₹15,000/mo');
  const [driveSkills, setDriveSkills] = useState('React, TypeScript, Java, Spring Boot, PostgreSQL');

  const isStaff = user?.role === 'RECRUITER' || user?.role === 'PLACEMENT_CELL';

  useEffect(() => {
    api.listDrives().then(setDrives).catch(() => {});
  }, []);

  useEffect(() => {
    if (!user) return;
    localStorage.setItem('campushire_user', JSON.stringify(user));
    loadDashboard();
  }, [user, filterUniversity, filterStage]);

  async function loadDashboard() {
    if (!user) return;
    try {
      const [apps, driveList] = await Promise.all([
        api.listApplications(user.token, {
          university: filterUniversity || undefined,
          stage: filterStage || undefined,
        }),
        api.listDrives(),
      ]);
      setApplications(apps);
      setDrives(driveList);
      if (isStaff) {
        const s = await api.getStats(user.token);
        setStats(s);
      }
    } catch (e) {
      setError((e as Error).message);
    }
  }

  async function handleAuth(e: React.FormEvent) {
    e.preventDefault();
    setError('');
    try {
      const authUser = isRegister
        ? await api.register({ name, email, password, role, universityName })
        : await api.login(email, password);
      setUser(authUser);
    } catch (err) {
      setError((err as Error).message);
    }
  }

  function quickLogin(demoEmail: string) {
    setIsRegister(false);
    setEmail(demoEmail);
    setPassword('demo1234');
    api
      .login(demoEmail, 'demo1234')
      .then(setUser)
      .catch((err: Error) => setError(err.message));
  }

  function logout() {
    localStorage.removeItem('campushire_user');
    setUser(null);
    setApplications([]);
    setStats(null);
  }

  async function handleApply(e: React.FormEvent) {
    e.preventDefault();
    if (!user || !selectedDriveId) return;
    setError('');
    setNotice('');
    try {
      await api.submitApplication(
        {
          driveRoleId: selectedDriveId,
          resumeUrl,
          videoResumeUrl: videoResumeUrl || undefined,
          skillsSummary,
        },
        user.token
      );
      setSelectedDriveId(null);
      setResumeUrl('');
      setVideoResumeUrl('');
      setSkillsSummary('');
      setNotice('Application submitted and automatically screened!');
      loadDashboard();
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function handleStageChange(appId: number, stage: ApplicationStage) {
    if (!user) return;
    setError('');
    try {
      await api.updateStage(appId, stage, `Moved to ${stage}`, user.token);
      loadDashboard();
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function handleCreateDrive(e: React.FormEvent) {
    e.preventDefault();
    if (!user) return;
    setError('');
    try {
      await api.createDrive(
        {
          title: driveTitle,
          companyName: driveCompany,
          universityName: driveUni,
          location: driveLocation,
          stipend: driveStipend,
          requiredSkills: driveSkills,
        },
        user.token
      );
      setShowNewDrive(false);
      setDriveTitle('');
      setNotice('Campus drive published!');
      loadDashboard();
    } catch (err) {
      setError((err as Error).message);
    }
  }

  return (
    <div className="min-h-screen">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
          <div className="flex items-center gap-2">
            <span className="rounded-lg bg-indigo-600 px-2.5 py-1 text-sm font-bold text-white">
              CH
            </span>
            <span className="text-lg font-semibold">CampusHire</span>
            <span className="hidden text-xs text-slate-500 sm:inline">
              Spring Boot + PostgreSQL + React/TS
            </span>
          </div>
          {user && (
            <div className="flex items-center gap-3 text-sm">
              <div className="text-right">
                <div className="font-medium">{user.name}</div>
                <div className="text-xs text-slate-500">
                  {user.role} · {user.universityName}
                </div>
              </div>
              <button
                onClick={logout}
                className="rounded-md border border-slate-300 px-3 py-1.5 text-xs font-medium hover:bg-slate-100"
              >
                Sign out
              </button>
            </div>
          )}
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-4 py-6">
        {error && (
          <div className="mb-4 rounded-lg border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-800">
            {error}
          </div>
        )}
        {notice && (
          <div className="mb-4 rounded-lg border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
            {notice}
          </div>
        )}

        {!user ? (
          <div className="grid gap-8 md:grid-cols-2">
            <div className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
              <h1 className="text-xl font-bold">
                {isRegister ? 'Create account' : 'Sign in to CampusHire'}
              </h1>
              <p className="mt-1 text-sm text-slate-600">
                End-to-end campus drive registration, AI screening, and recruiter pipeline.
              </p>

              <form onSubmit={handleAuth} className="mt-5 space-y-3">
                {isRegister && (
                  <>
                    <input
                      className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                      placeholder="Full Name"
                      value={name}
                      onChange={(e) => setName(e.target.value)}
                      required
                    />
                    <div className="grid grid-cols-2 gap-2">
                      <select
                        className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                        value={role}
                        onChange={(e) => setRole(e.target.value as Role)}
                      >
                        <option value="STUDENT">Student</option>
                        <option value="PLACEMENT_CELL">Placement Cell</option>
                        <option value="RECRUITER">Recruiter</option>
                      </select>
                      <input
                        className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
                        placeholder="University"
                        value={universityName}
                        onChange={(e) => setUniversityName(e.target.value)}
                        required
                      />
                    </div>
                  </>
                )}
                <input
                  type="email"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
                <input
                  type="password"
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
                  placeholder="Password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
                <button
                  type="submit"
                  className="w-full rounded-lg bg-indigo-600 py-2 text-sm font-semibold text-white hover:bg-indigo-700"
                >
                  {isRegister ? 'Register' : 'Sign In'}
                </button>
              </form>

              <div className="mt-4 flex items-center justify-between text-xs text-slate-600">
                <button
                  onClick={() => setIsRegister(!isRegister)}
                  className="font-medium text-indigo-600 hover:underline"
                >
                  {isRegister ? 'Already have an account? Sign in' : 'Need an account? Register'}
                </button>
              </div>

              <div className="mt-5 border-t border-slate-200 pt-4">
                <div className="mb-2 text-xs font-semibold uppercase tracking-wide text-slate-500">
                  1-Click Demo Accounts
                </div>
                <div className="flex flex-wrap gap-2">
                  <button
                    onClick={() => quickLogin('recruiter@campushire.dev')}
                    className="rounded-md bg-slate-100 px-2.5 py-1.5 text-xs font-medium hover:bg-slate-200"
                  >
                    Recruiter Demo
                  </button>
                  <button
                    onClick={() => quickLogin('placement@kiit.ac.in')}
                    className="rounded-md bg-slate-100 px-2.5 py-1.5 text-xs font-medium hover:bg-slate-200"
                  >
                    Placement Cell Demo
                  </button>
                  <button
                    onClick={() => quickLogin('shreyansh@kiit.ac.in')}
                    className="rounded-md bg-slate-100 px-2.5 py-1.5 text-xs font-medium hover:bg-slate-200"
                  >
                    Student Demo
                  </button>
                </div>
              </div>
            </div>

            <div className="space-y-3">
              <h2 className="text-lg font-semibold">Open Campus Drives</h2>
              {drives.map((d) => (
                <div key={d.id} className="rounded-xl border border-slate-200 bg-white p-4">
                  <div className="flex items-start justify-between">
                    <div>
                      <div className="font-semibold">{d.title}</div>
                      <div className="text-sm text-slate-600">
                        {d.companyName} · {d.location}
                      </div>
                    </div>
                    <span className="rounded-full bg-indigo-50 px-2.5 py-0.5 text-xs font-medium text-indigo-700">
                      {d.stipend}
                    </span>
                  </div>
                  <div className="mt-2 text-xs text-slate-500">
                    Skills: {d.requiredSkills}
                  </div>
                </div>
              ))}
            </div>
          </div>
        ) : (
          <div className="space-y-6">
            {isStaff && stats && (
              <div className="grid grid-cols-2 gap-3 sm:grid-cols-6">
                <div className="rounded-xl border border-slate-200 bg-white p-3">
                  <div className="text-xs text-slate-500">Total</div>
                  <div className="text-2xl font-bold">{stats.totalApplications}</div>
                </div>
                {STAGES.map((s) => (
                  <div key={s} className="rounded-xl border border-slate-200 bg-white p-3">
                    <div className="text-xs text-slate-500">{s}</div>
                    <div className="text-2xl font-bold">{stats.byStage[s] ?? 0}</div>
                  </div>
                ))}
              </div>
            )}

            <section className="rounded-xl border border-slate-200 bg-white p-5">
              <div className="flex items-center justify-between">
                <h2 className="text-lg font-semibold">Campus Drives</h2>
                {isStaff && (
                  <button
                    onClick={() => setShowNewDrive(!showNewDrive)}
                    className="rounded-lg bg-indigo-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-700"
                  >
                    {showNewDrive ? 'Cancel' : '+ Post Drive'}
                  </button>
                )}
              </div>

              {showNewDrive && (
                <form onSubmit={handleCreateDrive} className="mt-4 grid gap-3 rounded-lg bg-slate-50 p-4 sm:grid-cols-2">
                  <input
                    className="rounded-md border border-slate-300 px-3 py-1.5 text-sm"
                    placeholder="Role Title"
                    value={driveTitle}
                    onChange={(e) => setDriveTitle(e.target.value)}
                    required
                  />
                  <input
                    className="rounded-md border border-slate-300 px-3 py-1.5 text-sm"
                    placeholder="Company"
                    value={driveCompany}
                    onChange={(e) => setDriveCompany(e.target.value)}
                    required
                  />
                  <input
                    className="rounded-md border border-slate-300 px-3 py-1.5 text-sm"
                    placeholder="University"
                    value={driveUni}
                    onChange={(e) => setDriveUni(e.target.value)}
                    required
                  />
                  <input
                    className="rounded-md border border-slate-300 px-3 py-1.5 text-sm"
                    placeholder="Stipend"
                    value={driveStipend}
                    onChange={(e) => setDriveStipend(e.target.value)}
                    required
                  />
                  <input
                    className="rounded-md border border-slate-300 px-3 py-1.5 text-sm sm:col-span-2"
                    placeholder="Required Skills (comma separated)"
                    value={driveSkills}
                    onChange={(e) => setDriveSkills(e.target.value)}
                    required
                  />
                  <button
                    type="submit"
                    className="rounded-md bg-indigo-600 py-2 text-sm font-semibold text-white sm:col-span-2"
                  >
                    Publish Drive
                  </button>
                </form>
              )}

              <div className="mt-4 grid gap-3 md:grid-cols-2">
                {drives.map((d) => (
                  <div key={d.id} className="rounded-lg border border-slate-200 p-4">
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <div className="font-semibold">{d.title}</div>
                        <div className="text-xs text-slate-600">
                          {d.companyName} · {d.universityName} · {d.location}
                        </div>
                      </div>
                      <span className="rounded-full bg-indigo-50 px-2 py-0.5 text-xs font-medium text-indigo-700">
                        {d.stipend}
                      </span>
                    </div>
                    <div className="mt-2 text-xs text-slate-500">
                      Required: {d.requiredSkills}
                    </div>
                    {user.role === 'STUDENT' && (
                      <button
                        onClick={() => setSelectedDriveId(d.id)}
                        className="mt-3 rounded-md bg-slate-900 px-3 py-1.5 text-xs font-medium text-white hover:bg-slate-800"
                      >
                        Apply Now
                      </button>
                    )}
                  </div>
                ))}
              </div>

              {selectedDriveId && user.role === 'STUDENT' && (
                <form onSubmit={handleApply} className="mt-4 space-y-3 rounded-lg border border-indigo-200 bg-indigo-50/40 p-4">
                  <div className="font-semibold text-sm">Submit Application</div>
                  <input
                    className="w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm"
                    placeholder="Resume / GitHub / Portfolio URL"
                    value={resumeUrl}
                    onChange={(e) => setResumeUrl(e.target.value)}
                    required
                  />
                  <input
                    className="w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm"
                    placeholder="Video Resume URL (optional)"
                    value={videoResumeUrl}
                    onChange={(e) => setVideoResumeUrl(e.target.value)}
                  />
                  <textarea
                    className="w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm"
                    rows={3}
                    placeholder="Your key skills & projects (e.g. React, TypeScript, Java, Spring Boot, PostgreSQL)"
                    value={skillsSummary}
                    onChange={(e) => setSkillsSummary(e.target.value)}
                    required
                  />
                  <div className="flex gap-2">
                    <button
                      type="submit"
                      className="rounded-md bg-indigo-600 px-4 py-2 text-xs font-semibold text-white"
                    >
                      Submit & Run AI Screening
                    </button>
                    <button
                      type="button"
                      onClick={() => setSelectedDriveId(null)}
                      className="rounded-md border border-slate-300 bg-white px-4 py-2 text-xs font-medium"
                    >
                      Cancel
                    </button>
                  </div>
                </form>
              )}
            </section>

            <section className="rounded-xl border border-slate-200 bg-white p-5">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <h2 className="text-lg font-semibold">
                  {isStaff ? 'Candidate Pipeline' : 'My Applications'}
                </h2>
                {isStaff && (
                  <div className="flex gap-2">
                    <input
                      className="rounded-md border border-slate-300 px-3 py-1.5 text-xs"
                      placeholder="Filter by university..."
                      value={filterUniversity}
                      onChange={(e) => setFilterUniversity(e.target.value)}
                    />
                    <select
                      className="rounded-md border border-slate-300 px-3 py-1.5 text-xs"
                      value={filterStage}
                      onChange={(e) => setFilterStage(e.target.value)}
                    >
                      <option value="">All Stages</option>
                      {STAGES.map((s) => (
                        <option key={s} value={s}>
                          {s}
                        </option>
                      ))}
                    </select>
                  </div>
                )}
              </div>

              <div className="mt-4 space-y-3">
                {applications.length === 0 ? (
                  <p className="text-sm text-slate-500">No applications found.</p>
                ) : (
                  applications.map((app) => (
                    <div
                      key={app.id}
                      className="rounded-lg border border-slate-200 p-4"
                    >
                      <div className="flex flex-wrap items-start justify-between gap-2">
                        <div>
                          <div className="font-semibold">
                            {app.studentName}{' '}
                            <span className="text-xs font-normal text-slate-500">
                              ({app.universityName})
                            </span>
                          </div>
                          <div className="text-xs text-slate-600">
                            {app.driveTitle} · {app.companyName}
                          </div>
                        </div>
                        <div className="flex items-center gap-2">
                          <span className="rounded-full bg-slate-900 px-2.5 py-0.5 text-xs font-semibold text-white">
                            Fit: {app.fitScore}%
                          </span>
                          <span
                            className={`rounded-full px-2.5 py-0.5 text-xs font-semibold ${STAGE_BADGE[app.stage]}`}
                          >
                            {app.stage}
                          </span>
                        </div>
                      </div>

                      <div className="mt-2 rounded-md bg-slate-50 p-2.5 text-xs text-slate-700">
                        <span className="font-semibold">AI Screening:</span> {app.aiSummary}
                      </div>

                      <div className="mt-2 flex flex-wrap items-center justify-between gap-2 text-xs">
                        <div className="flex gap-3">
                          <a
                            href={app.resumeUrl}
                            target="_blank"
                            rel="noreferrer"
                            className="font-medium text-indigo-600 hover:underline"
                          >
                            Resume / GitHub ↗
                          </a>
                          {app.videoResumeUrl && (
                            <a
                              href={app.videoResumeUrl}
                              target="_blank"
                              rel="noreferrer"
                              className="font-medium text-indigo-600 hover:underline"
                            >
                              Video Resume ↗
                            </a>
                          )}
                        </div>

                        {isStaff && (
                          <div className="flex items-center gap-1.5">
                            <span className="text-slate-500">Move stage:</span>
                            <select
                              className="rounded border border-slate-300 px-2 py-1 text-xs"
                              value={app.stage}
                              onChange={(e) =>
                                handleStageChange(
                                  app.id,
                                  e.target.value as ApplicationStage
                                )
                              }
                            >
                              {STAGES.map((s) => (
                                <option key={s} value={s}>
                                  {s}
                                </option>
                              ))}
                            </select>
                          </div>
                        )}
                      </div>
                    </div>
                  ))
                )}
              </div>
            </section>
          </div>
        )}
      </main>
    </div>
  );
}
