import React, { useEffect, useState } from 'react';
import { Wand2, Sparkles, Copy, Check, FileText, ArrowRight } from 'lucide-react';
import { resumesApi } from '../api/resumes';
import { aiApi } from '../api/ai';
import { ResumeResponse } from '../types/resume';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

export const AiTailorPage: React.FC = () => {
  const { showSuccess, showError } = useToast();

  const [resumes, setResumes] = useState<ResumeResponse[]>([]);
  const [selectedResumeId, setSelectedResumeId] = useState<number | null>(null);
  const [jobDescription, setJobDescription] = useState('');
  const [isLoading, setIsLoading] = useState(true);
  const [isTailoring, setIsTailoring] = useState(false);
  const [tailoredResult, setTailoredResult] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);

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

  const handleTailorSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedResumeId || !jobDescription.trim()) return;

    setIsTailoring(true);
    setTailoredResult(null);
    try {
      const result = await aiApi.tailorResume({
        resumeId: selectedResumeId,
        jobDescription: jobDescription.trim(),
      });
      setTailoredResult(result);
      showSuccess('Resume Tailored!', 'Gemini AI customized your resume content.');
    } catch (err: any) {
      showError('Tailoring Failed', err.message);
    } finally {
      setIsTailoring(false);
    }
  };

  const handleCopy = () => {
    if (!tailoredResult) return;
    navigator.clipboard.writeText(tailoredResult);
    setCopied(true);
    showSuccess('Copied to Clipboard!');
    setTimeout(() => setCopied(false), 2000);
  };

  if (isLoading) {
    return <LoadingSpinner label="Loading tailoring suite..." size="lg" />;
  }

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Top Banner */}
      <div className="glass-panel p-8 rounded-3xl border border-indigo-500/30 relative overflow-hidden">
        <div className="absolute -right-10 -bottom-10 w-72 h-72 bg-indigo-500/15 rounded-full blur-3xl pointer-events-none" />
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-300 text-xs font-semibold mb-3">
          <Wand2 className="w-3.5 h-3.5 text-indigo-400" />
          <span>Gemini AI Engine</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
          AI Resume Tailor
        </h1>
        <p className="text-slate-300 text-sm mt-1 max-w-2xl">
          Instantly customize your resume for any specific job description to maximize relevance and ATS ranking.
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Input Form Column (5 cols) */}
        <div className="lg:col-span-5 space-y-6">
          <Card>
            <form onSubmit={handleTailorSubmit} className="space-y-5">
              <div>
                <label className="text-xs font-semibold text-slate-300 block mb-2">
                  Select Base Resume
                </label>
                {resumes.length === 0 ? (
                  <p className="text-xs text-rose-400">
                    No resumes found. Please create a resume first.
                  </p>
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
                  Target Job Description
                </label>
                <textarea
                  rows={10}
                  placeholder="Paste the full job posting requirements, key skills, and responsibilities here..."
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
                isLoading={isTailoring}
                disabled={!selectedResumeId || !jobDescription.trim()}
                leftIcon={<Sparkles className="w-4 h-4" />}
              >
                Tailor My Resume
              </Button>
            </form>
          </Card>
        </div>

        {/* Output Column (7 cols) */}
        <div className="lg:col-span-7">
          <Card className="h-full min-h-[500px] flex flex-col justify-between">
            <div>
              <div className="flex items-center justify-between pb-4 mb-4 border-b border-slate-800">
                <h3 className="text-sm font-bold text-white font-heading flex items-center gap-2">
                  <FileText className="w-4 h-4 text-indigo-400" />
                  Tailored Content Output
                </h3>
                {tailoredResult && (
                  <Button
                    variant="outline"
                    size="sm"
                    onClick={handleCopy}
                    leftIcon={copied ? <Check className="w-4 h-4 text-emerald-400" /> : <Copy className="w-4 h-4" />}
                  >
                    {copied ? 'Copied!' : 'Copy Text'}
                  </Button>
                )}
              </div>

              {isTailoring ? (
                <div className="py-24">
                  <LoadingSpinner label="Gemini AI is rewriting bullet points and matching keywords..." size="lg" />
                </div>
              ) : tailoredResult ? (
                <div className="prose prose-invert max-w-none text-xs text-slate-200 leading-relaxed font-sans whitespace-pre-wrap bg-slate-950/60 p-5 rounded-xl border border-slate-800">
                  {tailoredResult}
                </div>
              ) : (
                <div className="text-center py-24 text-slate-500">
                  <Wand2 className="w-12 h-12 mx-auto mb-3 text-slate-600" />
                  <p className="text-sm font-medium">Select a resume and paste a job description to generate tailored content.</p>
                </div>
              )}
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
};
