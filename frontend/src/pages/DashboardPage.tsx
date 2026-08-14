import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  FileText,
  Kanban,
  Wand2,
  Target,
  Briefcase,
  Plus,
  ArrowUpRight,
  TrendingUp,
  Clock,
  Sparkles,
  CheckCircle2,
  AlertCircle,
  FileCheck,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { resumesApi } from '../api/resumes';
import { applicationsApi } from '../api/applications';
import { ResumeResponse } from '../types/resume';
import { ApplicationResponse, ApplicationSummaryResponse } from '../types/application';
import { Card } from '../components/common/Card';
import { Button } from '../components/common/Button';
import { Badge } from '../components/common/Badge';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

export const DashboardPage: React.FC = () => {
  const { user } = useAuth();
  const [resumes, setResumes] = useState<ResumeResponse[]>([]);
  const [applications, setApplications] = useState<ApplicationResponse[]>([]);
  const [appSummary, setAppSummary] = useState<ApplicationSummaryResponse | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const loadDashboardData = async () => {
      setIsLoading(true);
      try {
        const [resList, appList, summary] = await Promise.allSettled([
          resumesApi.getAllResumes(),
          applicationsApi.getApplications(),
          applicationsApi.getApplicationSummary(),
        ]);

        if (resList.status === 'fulfilled') setResumes(resList.value);
        if (appList.status === 'fulfilled') setApplications(appList.value);
        if (summary.status === 'fulfilled') setAppSummary(summary.value);
      } finally {
        setIsLoading(false);
      }
    };

    loadDashboardData();
  }, []);

  if (isLoading) {
    return <LoadingSpinner label="Loading your dashboard..." size="lg" />;
  }

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'OFFERED':
      case 'ACCEPTED':
        return <Badge variant="success">{status}</Badge>;
      case 'INTERVIEWING':
        return <Badge variant="warning">{status}</Badge>;
      case 'REJECTED':
        return <Badge variant="danger">{status}</Badge>;
      default:
        return <Badge variant="info">{status}</Badge>;
    }
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Welcome Banner */}
      <div className="glass-panel p-8 rounded-3xl border border-indigo-500/30 relative overflow-hidden flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
        <div className="absolute -right-10 -bottom-10 w-72 h-72 bg-indigo-500/15 rounded-full blur-3xl pointer-events-none" />
        <div>
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-300 text-xs font-semibold mb-3">
            <Sparkles className="w-3.5 h-3.5 text-indigo-400" />
            <span>Executive Career Command Center</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
            Welcome back, {user?.firstName || 'User'}! 👋
          </h1>
          <p className="text-slate-300 text-sm mt-1 max-w-xl">
            You have <span className="text-indigo-300 font-semibold">{resumes.length} resumes</span> and{' '}
            <span className="text-emerald-300 font-semibold">{applications.length} active job applications</span> in your pipeline.
          </p>
        </div>

        <div className="flex flex-wrap gap-3 shrink-0">
          <Link to="/resumes">
            <Button variant="primary" leftIcon={<Plus className="w-4 h-4" />}>
              Create Resume
            </Button>
          </Link>
          <Link to="/ai/tailor">
            <Button variant="outline" leftIcon={<Wand2 className="w-4 h-4" />}>
              AI Tailor
            </Button>
          </Link>
        </div>
      </div>

      {/* Metrics Row */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <Card className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-2xl bg-indigo-500/15 border border-indigo-500/30 flex items-center justify-center text-indigo-400 shrink-0">
            <FileText className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Total Resumes</p>
            <h3 className="text-2xl font-extrabold text-white font-heading mt-0.5">{resumes.length}</h3>
          </div>
        </Card>

        <Card className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-2xl bg-emerald-500/15 border border-emerald-500/30 flex items-center justify-center text-emerald-400 shrink-0">
            <Kanban className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Job Applications</p>
            <h3 className="text-2xl font-extrabold text-white font-heading mt-0.5">
              {appSummary?.totalCount ?? applications.length}
            </h3>
          </div>
        </Card>

        <Card className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-2xl bg-amber-500/15 border border-amber-500/30 flex items-center justify-center text-amber-400 shrink-0">
            <Target className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Interviews Rate</p>
            <h3 className="text-2xl font-extrabold text-white font-heading mt-0.5">
              {appSummary?.statusCounts?.INTERVIEWING ?? 0} Active
            </h3>
          </div>
        </Card>

        <Card className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-2xl bg-violet-500/15 border border-violet-500/30 flex items-center justify-center text-violet-400 shrink-0">
            <TrendingUp className="w-6 h-6" />
          </div>
          <div>
            <p className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Offers Received</p>
            <h3 className="text-2xl font-extrabold text-white font-heading mt-0.5">
              {(appSummary?.statusCounts?.OFFERED ?? 0) + (appSummary?.statusCounts?.ACCEPTED ?? 0)}
            </h3>
          </div>
        </Card>
      </div>

      {/* Main Grid Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left Column: Recent Applications */}
        <div className="lg:col-span-2 space-y-5">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-white font-heading flex items-center gap-2">
              <Kanban className="w-5 h-5 text-indigo-400" />
              Recent Job Applications
            </h2>
            <Link to="/applications" className="text-xs font-semibold text-indigo-400 hover:text-indigo-300 flex items-center gap-1">
              View All <ArrowUpRight className="w-4 h-4" />
            </Link>
          </div>

          <Card className="p-0 overflow-hidden border border-slate-800">
            {applications.length === 0 ? (
              <div className="p-8 text-center text-slate-400">
                <p className="text-sm">No job applications tracked yet.</p>
                <Link to="/jobs" className="inline-block mt-3">
                  <Button variant="outline" size="sm">Browse & Match Jobs</Button>
                </Link>
              </div>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs">
                  <thead className="bg-slate-900/80 border-b border-slate-800 text-slate-400 uppercase font-mono">
                    <tr>
                      <th className="px-6 py-3.5 font-semibold">Job Title</th>
                      <th className="px-6 py-3.5 font-semibold">Company</th>
                      <th className="px-6 py-3.5 font-semibold">Status</th>
                      <th className="px-6 py-3.5 font-semibold">Applied Date</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800/60">
                    {applications.slice(0, 5).map((app) => (
                      <tr key={app.id} className="hover:bg-slate-800/40 transition-colors">
                        <td className="px-6 py-4 font-semibold text-slate-200">{app.jobTitle}</td>
                        <td className="px-6 py-4 text-slate-300">{app.company}</td>
                        <td className="px-6 py-4">{getStatusBadge(app.status)}</td>
                        <td className="px-6 py-4 text-slate-400">
                          {new Date(app.appliedAt).toLocaleDateString()}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Card>
        </div>

        {/* Right Column: AI Career Tools Shortcuts & Quick Actions */}
        <div className="space-y-5">
          <h2 className="text-lg font-bold text-white font-heading flex items-center gap-2">
            <Sparkles className="w-5 h-5 text-indigo-400" />
            AI Career Suite
          </h2>

          <div className="space-y-4">
            <Link to="/ai/tailor" className="block">
              <Card hoverable className="flex items-center gap-4">
                <div className="w-10 h-10 rounded-xl bg-indigo-500/20 text-indigo-400 flex items-center justify-center shrink-0">
                  <Wand2 className="w-5 h-5" />
                </div>
                <div>
                  <h4 className="text-sm font-bold text-white">AI Resume Tailor</h4>
                  <p className="text-xs text-slate-400">Match bullet points to job descriptions</p>
                </div>
              </Card>
            </Link>

            <Link to="/ai/ats" className="block">
              <Card hoverable className="flex items-center gap-4">
                <div className="w-10 h-10 rounded-xl bg-violet-500/20 text-violet-400 flex items-center justify-center shrink-0">
                  <Target className="w-5 h-5" />
                </div>
                <div>
                  <h4 className="text-sm font-bold text-white">ATS Keyword Analyzer</h4>
                  <p className="text-xs text-slate-400">Score & identify missing keywords</p>
                </div>
              </Card>
            </Link>

            <Link to="/cover-letters" className="block">
              <Card hoverable className="flex items-center gap-4">
                <div className="w-10 h-10 rounded-xl bg-emerald-500/20 text-emerald-400 flex items-center justify-center shrink-0">
                  <FileCheck className="w-5 h-5" />
                </div>
                <div>
                  <h4 className="text-sm font-bold text-white">Cover Letter Generator</h4>
                  <p className="text-xs text-slate-400">Craft personalized cover letters</p>
                </div>
              </Card>
            </Link>

            <Link to="/jobs" className="block">
              <Card hoverable className="flex items-center gap-4">
                <div className="w-10 h-10 rounded-xl bg-amber-500/20 text-amber-400 flex items-center justify-center shrink-0">
                  <Briefcase className="w-5 h-5" />
                </div>
                <div>
                  <h4 className="text-sm font-bold text-white">Job Match Engine</h4>
                  <p className="text-xs text-slate-400">Find roles matched to your resume</p>
                </div>
              </Card>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};
