import React, { useEffect, useState } from 'react';
import { Target, Sparkles, CheckCircle2, AlertCircle, Lightbulb, FileText, ArrowRight } from 'lucide-react';
import { resumesApi } from '../api/resumes';
import { aiApi } from '../api/ai';
import { ResumeResponse } from '../types/resume';
import { AtsScoreResponse } from '../types/ai';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Badge } from '../components/common/Badge';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

export const AtsAnalyzerPage: React.FC = () => {
  const { showSuccess, showError } = useToast();

  const [resumes, setResumes] = useState<ResumeResponse[]>([]);
  const [selectedResumeId, setSelectedResumeId] = useState<number | null>(null);
  const [jobDescription, setJobDescription] = useState('');
  const [isLoading, setIsLoading] = useState(true);
  const [isAnalyzing, setIsAnalyzing] = useState(false);
  const [atsReport, setAtsReport] = useState<AtsScoreResponse | null>(null);

  useEffect(() => {
    resumesApi
      .getAllResumes()
      .then((data) => {
        setResumes(data);
        if (data.length > 0) setSelectedResumeId(data[0].id);
      })
      .catch((err) => showError('Failed to load resumes', err.message))
      .finally(() => setIsLoading(false));
  }, []);

  const handleAnalyze = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedResumeId || !jobDescription.trim()) return;

    setIsAnalyzing(true);
    setAtsReport(null);
    try {
      const res = await aiApi.checkAtsScore({
        resumeId: selectedResumeId,
        jobDescription: jobDescription.trim(),
      });
      setAtsReport(res);
      showSuccess('ATS Audit Complete!', `Match score: ${res.matchScore}%`);
    } catch (err: any) {
      showError('Analysis Failed', err.message);
    } finally {
      setIsAnalyzing(false);
    }
  };

  if (isLoading) {
    return <LoadingSpinner label="Loading ATS analyzer..." size="lg" />;
  }

  const getScoreColor = (score: number) => {
    if (score >= 80) return 'text-emerald-400 border-emerald-500/40 bg-emerald-500/10';
    if (score >= 60) return 'text-amber-400 border-amber-500/40 bg-amber-500/10';
    return 'text-rose-400 border-rose-500/40 bg-rose-500/10';
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Header Banner */}
      <div className="glass-panel p-8 rounded-3xl border border-violet-500/30 relative overflow-hidden">
        <div className="absolute -right-10 -bottom-10 w-72 h-72 bg-violet-500/15 rounded-full blur-3xl pointer-events-none" />
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-violet-500/10 border border-violet-500/20 text-violet-300 text-xs font-semibold mb-3">
          <Target className="w-3.5 h-3.5 text-violet-400" />
          <span>ATS Keyword Matcher</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
          ATS Resume Analyzer
        </h1>
        <p className="text-slate-300 text-sm mt-1 max-w-2xl">
          Check if your resume will pass automated Applicant Tracking Systems before applying.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Form Input Column (5 cols) */}
        <div className="lg:col-span-5 space-y-6">
          <Card>
            <form onSubmit={handleAnalyze} className="space-y-5">
              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-2">
                  Select Resume to Audit
                </label>
                {resumes.length === 0 ? (
                  <p className="text-xs text-rose-400">Please create a resume first.</p>
                ) : (
                  <select
                    className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3 py-2.5 text-sm text-slate-200 focus:outline-none focus:border-indigo-500"
                    value={selectedResumeId || ''}
                    onChange={(e) => setSelectedResumeId(Number(e.target.value))}
                  >
                    {resumes.map((r) => (
                      <option key={r.id} value={r.id}>
                        {r.title} (ID: {r.id})
                      </option>
                    ))}
                  </select>
                )}
              </div>

              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-2">
                  Job Description Text
                </label>
                <textarea
                  rows={10}
                  placeholder="Paste the job requirements and responsibility text here..."
                  className="w-full bg-slate-900 border border-slate-700 rounded-xl p-3 text-xs text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500"
                  value={jobDescription}
                  onChange={(e) => setJobDescription(e.target.value)}
                  required
                />
              </div>

              <Button
                type="submit"
                variant="primary"
                size="lg"
                className="w-full"
                isLoading={isAnalyzing}
                disabled={!selectedResumeId || !jobDescription.trim()}
                leftIcon={<Target className="w-4 h-4" />}
              >
                Run ATS Match Audit
              </Button>
            </form>
          </Card>
        </div>

        {/* Results Audit Report Column (7 cols) */}
        <div className="lg:col-span-7 space-y-6">
          {isAnalyzing ? (
            <Card className="py-24">
              <LoadingSpinner label="Auditing resume keywords against job requirements..." size="lg" />
            </Card>
          ) : atsReport ? (
            <div className="space-y-6">
              {/* Match Score Card */}
              <Card className="flex flex-col sm:flex-row items-center justify-between gap-6 p-6">
                <div>
                  <h3 className="text-lg font-bold text-white font-heading">
                    Overall ATS Match Score
                  </h3>
                  <p className="text-xs text-slate-400 mt-1">
                    Based on keyword overlap, section structure, and skill presence.
                  </p>
                </div>
                <div
                  className={`w-24 h-24 rounded-full border-4 flex flex-col items-center justify-center font-extrabold font-heading text-2xl shadow-xl shrink-0 ${getScoreColor(
                    atsReport.matchScore
                  )}`}
                >
                  <span>{atsReport.matchScore}%</span>
                  <span className="text-[10px] font-normal uppercase tracking-widest text-slate-400">
                    MATCH
                  </span>
                </div>
              </Card>

              {/* Matched & Missing Keywords */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                <Card>
                  <h4 className="text-xs font-bold text-emerald-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                    <CheckCircle2 className="w-4 h-4" /> Matched Keywords ({atsReport.matchedKeywords?.length || 0})
                  </h4>
                  <div className="flex flex-wrap gap-1.5">
                    {atsReport.matchedKeywords?.map((kw, i) => (
                      <Badge key={i} variant="success">
                        {kw}
                      </Badge>
                    )) || <span className="text-xs text-slate-500">None</span>}
                  </div>
                </Card>

                <Card>
                  <h4 className="text-xs font-bold text-rose-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
                    <AlertCircle className="w-4 h-4" /> Missing Keywords ({atsReport.missingKeywords?.length || 0})
                  </h4>
                  <div className="flex flex-wrap gap-1.5">
                    {atsReport.missingKeywords?.map((kw, i) => (
                      <Badge key={i} variant="danger">
                        {kw}
                      </Badge>
                    )) || <span className="text-xs text-slate-500">None</span>}
                  </div>
                </Card>
              </div>

              {/* Actionable Suggestions */}
              <Card>
                <h4 className="text-xs font-bold text-amber-400 uppercase tracking-wider mb-4 flex items-center gap-1.5">
                  <Lightbulb className="w-4 h-4" /> Recommended ATS Improvements
                </h4>
                <ul className="space-y-2.5 text-xs text-slate-300">
                  {atsReport.suggestions?.map((sug, i) => (
                    <li key={i} className="flex items-start gap-2.5 bg-slate-900/60 p-3 rounded-xl border border-slate-800">
                      <span className="w-5 h-5 rounded-full bg-amber-500/10 text-amber-400 flex items-center justify-center text-[10px] font-bold shrink-0 mt-0.5">
                        {i + 1}
                      </span>
                      <span className="leading-relaxed">{sug}</span>
                    </li>
                  )) || <li className="text-slate-500">No suggestions.</li>}
                </ul>
              </Card>
            </div>
          ) : (
            <Card className="text-center py-24 text-slate-500">
              <Target className="w-12 h-12 mx-auto mb-3 text-slate-600" />
              <p className="text-sm font-medium">Run an ATS audit to view your match score breakdown.</p>
            </Card>
          )}
        </div>
      </div>
    </div>
  );
};
