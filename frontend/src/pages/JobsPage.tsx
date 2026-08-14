import React, { useEffect, useState } from 'react';
import {
  Briefcase,
  Search,
  MapPin,
  DollarSign,
  Target,
  Sparkles,
  CheckCircle,
  Plus,
  Building,
  ChevronRight,
} from 'lucide-react';
import { jobsApi } from '../api/jobs';
import { resumesApi } from '../api/resumes';
import { applicationsApi } from '../api/applications';
import { JobResponse, JobMatchResponse } from '../types/job';
import { ResumeResponse } from '../types/resume';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Input } from '../components/common/Input';
import { Badge } from '../components/common/Badge';
import { Modal } from '../components/common/Modal';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

export const JobsPage: React.FC = () => {
  const { showSuccess, showError } = useToast();

  const [jobs, setJobs] = useState<JobResponse[]>([]);
  const [resumes, setResumes] = useState<ResumeResponse[]>([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [isLoading, setIsLoading] = useState(true);

  // Resume Matcher mode
  const [selectedResumeId, setSelectedResumeId] = useState<number | null>(null);
  const [matchedJobs, setMatchedJobs] = useState<JobMatchResponse[]>([]);
  const [isMatching, setIsMatching] = useState(false);

  // Job Details Modal
  const [selectedJob, setSelectedJob] = useState<JobResponse | null>(null);

  // Track Application state
  const [isTracking, setIsTracking] = useState<number | null>(null);

  const fetchJobs = async (search?: string) => {
    setIsLoading(true);
    try {
      const [jobList, resList] = await Promise.all([
        jobsApi.searchJobs(search),
        resumesApi.getAllResumes().catch(() => []),
      ]);
      setJobs(jobList);
      setResumes(resList);
      if (resList.length > 0 && !selectedResumeId) {
        setSelectedResumeId(resList[0].id);
      }
    } catch (err: any) {
      showError('Failed to load jobs', err.message);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchJobs();
  }, []);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    fetchJobs(searchTerm.trim());
  };

  const handleRunMatchEngine = async () => {
    if (!selectedResumeId) return;
    setIsMatching(true);
    try {
      const matches = await jobsApi.getMatchingJobs(selectedResumeId);
      setMatchedJobs(matches);
      showSuccess('Match Engine Complete', `Calculated relevance for ${matches.length} jobs`);
    } catch (err: any) {
      showError('Matching Failed', err.message);
    } finally {
      setIsMatching(false);
    }
  };

  const handleTrackApplication = async (jobId: number, jobTitle: string) => {
    setIsTracking(jobId);
    try {
      await applicationsApi.createApplication({
        jobId,
        notes: 'Applied directly via CareerHub Job Matching',
      });
      showSuccess('Application Tracked!', `Added "${jobTitle}" to your pipeline`);
    } catch (err: any) {
      showError('Tracking Failed', err.message);
    } finally {
      setIsTracking(null);
    }
  };

  if (isLoading) {
    return <LoadingSpinner label="Searching career opportunities..." size="lg" />;
  }

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Top Banner */}
      <div className="glass-panel p-8 rounded-3xl border border-amber-500/30 relative overflow-hidden flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
        <div className="absolute -right-10 -bottom-10 w-72 h-72 bg-amber-500/15 rounded-full blur-3xl pointer-events-none" />
        <div>
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-amber-500/10 border border-amber-500/20 text-amber-300 text-xs font-semibold mb-3">
            <Briefcase className="w-3.5 h-3.5 text-amber-400" />
            <span>AI Job Recommendation Engine</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
            Job Board & Resume Matcher
          </h1>
          <p className="text-slate-300 text-sm mt-1 max-w-xl">
            Match open roles against your saved resumes or search across live position postings.
          </p>
        </div>

        {/* Resume Matcher Controls */}
        {resumes.length > 0 && (
          <div className="flex items-center gap-3 glass-card p-3 rounded-2xl border border-slate-800">
            <select
              className="bg-slate-900 border border-slate-700 rounded-xl px-3 py-2 text-xs text-slate-200 focus:outline-none focus:border-amber-500"
              value={selectedResumeId || ''}
              onChange={(e) => setSelectedResumeId(Number(e.target.value))}
            >
              {resumes.map((r) => (
                <option key={r.id} value={r.id}>
                  {r.title}
                </option>
              ))}
            </select>
            <Button
              variant="primary"
              size="sm"
              isLoading={isMatching}
              onClick={handleRunMatchEngine}
              leftIcon={<Target className="w-4 h-4" />}
            >
              Match Resume
            </Button>
          </div>
        )}
      </div>

      {/* Search Input Bar */}
      <form onSubmit={handleSearchSubmit} className="flex items-center gap-3">
        <div className="flex-1">
          <Input
            placeholder="Search by job title, company, or tech stack (e.g. Java, React, Remote)..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            leftIcon={<Search className="w-4 h-4" />}
          />
        </div>
        <Button type="submit" variant="secondary">
          Search
        </Button>
      </form>

      {/* Matched Jobs Section (if active) */}
      {matchedJobs.length > 0 && (
        <div className="space-y-4">
          <h2 className="text-lg font-bold text-white font-heading flex items-center gap-2">
            <Target className="w-5 h-5 text-amber-400" />
            AI Resume Match Results
          </h2>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {matchedJobs.map((m, idx) => (
              <Card key={idx} glass className="p-6 border border-amber-500/30">
                <div className="flex items-start justify-between gap-3 mb-3">
                  <div>
                    <h3 className="text-lg font-bold text-white font-heading">{m.job.title}</h3>
                    <p className="text-xs text-slate-400 flex items-center gap-1.5 mt-0.5">
                      <Building className="w-3.5 h-3.5" /> {m.job.company} &bull;{' '}
                      <MapPin className="w-3.5 h-3.5" /> {m.job.location}
                    </p>
                  </div>
                  <div className="px-3 py-1 rounded-full bg-amber-500/15 border border-amber-500/40 text-amber-300 font-extrabold text-sm font-heading shrink-0">
                    {m.matchPercentage}% Match
                  </div>
                </div>

                <div className="my-3 pt-2 border-t border-slate-800">
                  <p className="text-xs text-slate-400 mb-1.5 font-semibold">Matched Skills:</p>
                  <div className="flex flex-wrap gap-1.5">
                    {m.matchedSkills?.map((s, i) => (
                      <Badge key={i} variant="success">
                        {s}
                      </Badge>
                    ))}
                  </div>
                </div>

                <div className="mt-4 pt-3 border-t border-slate-800 flex items-center justify-between">
                  <span className="text-xs font-mono text-emerald-400 font-semibold">
                    {m.job.salary}
                  </span>
                  <Button
                    variant="primary"
                    size="sm"
                    isLoading={isTracking === m.job.id}
                    onClick={() => handleTrackApplication(m.job.id, m.job.title)}
                    leftIcon={<Plus className="w-3.5 h-3.5" />}
                  >
                    Track Application
                  </Button>
                </div>
              </Card>
            ))}
          </div>
        </div>
      )}

      {/* Main Jobs Listing */}
      <div className="space-y-4">
        <h2 className="text-lg font-bold text-white font-heading">
          All Available Positions ({jobs.length})
        </h2>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {jobs.map((job) => (
            <Card key={job.id} glass hoverable className="flex flex-col justify-between">
              <div>
                <div className="flex items-start justify-between gap-3 mb-3">
                  <div className="w-10 h-10 rounded-xl bg-slate-800 border border-slate-700 flex items-center justify-center text-slate-300 font-bold">
                    {job.company?.[0] || 'J'}
                  </div>
                  <span className="text-xs font-mono text-emerald-400 font-semibold">
                    {job.salary}
                  </span>
                </div>

                <h3 className="text-base font-bold text-white font-heading line-clamp-1">
                  {job.title}
                </h3>
                <p className="text-xs text-slate-400 mt-1 flex items-center gap-1.5">
                  <Building className="w-3.5 h-3.5" /> {job.company} &bull;{' '}
                  <MapPin className="w-3.5 h-3.5" /> {job.location}
                </p>

                <p className="text-xs text-slate-400 mt-3 line-clamp-3 leading-relaxed">
                  {job.description}
                </p>

                <div className="mt-4 flex flex-wrap gap-1.5">
                  {job.skills?.slice(0, 4).map((sk, i) => (
                    <Badge key={i} variant="primary">
                      {sk}
                    </Badge>
                  ))}
                </div>
              </div>

              <div className="mt-6 pt-4 border-t border-slate-800 flex items-center justify-between gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setSelectedJob(job)}
                >
                  View Details
                </Button>

                <Button
                  variant="primary"
                  size="sm"
                  isLoading={isTracking === job.id}
                  onClick={() => handleTrackApplication(job.id, job.title)}
                  leftIcon={<Plus className="w-3.5 h-3.5" />}
                >
                  Track Application
                </Button>
              </div>
            </Card>
          ))}
        </div>
      </div>

      {/* Job Details Modal */}
      <Modal
        isOpen={selectedJob !== null}
        onClose={() => setSelectedJob(null)}
        title={selectedJob?.title || 'Job Details'}
        subtitle={`${selectedJob?.company} • ${selectedJob?.location}`}
        maxWidth="xl"
      >
        {selectedJob && (
          <div className="space-y-5 text-slate-200 text-xs leading-relaxed">
            <div className="flex items-center justify-between p-4 bg-slate-900 rounded-xl border border-slate-800">
              <div>
                <span className="text-slate-400 block">Salary Range</span>
                <span className="text-sm font-bold text-emerald-400 font-mono">
                  {selectedJob.salary}
                </span>
              </div>
              <Button
                variant="primary"
                size="sm"
                isLoading={isTracking === selectedJob.id}
                onClick={() => {
                  handleTrackApplication(selectedJob.id, selectedJob.title);
                  setSelectedJob(null);
                }}
                leftIcon={<Plus className="w-3.5 h-3.5" />}
              >
                Track Application
              </Button>
            </div>

            <div>
              <h4 className="font-bold text-slate-100 uppercase text-[11px] tracking-wider mb-1">
                Description
              </h4>
              <p className="text-slate-300 whitespace-pre-wrap">{selectedJob.description}</p>
            </div>

            <div>
              <h4 className="font-bold text-slate-100 uppercase text-[11px] tracking-wider mb-1">
                Requirements
              </h4>
              <p className="text-slate-300 whitespace-pre-wrap">{selectedJob.requirements}</p>
            </div>

            <div>
              <h4 className="font-bold text-slate-100 uppercase text-[11px] tracking-wider mb-2">
                Required Tech Stack & Skills
              </h4>
              <div className="flex flex-wrap gap-1.5">
                {selectedJob.skills?.map((s, i) => (
                  <Badge key={i} variant="primary">
                    {s}
                  </Badge>
                ))}
              </div>
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
};
