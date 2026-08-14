import React, { useEffect, useState } from 'react';
import { FileCheck, Plus, Download, Trash2, Edit, Sparkles, Building, User } from 'lucide-react';
import { coverLettersApi } from '../api/coverLetters';
import { aiApi } from '../api/ai';
import { resumesApi } from '../api/resumes';
import { CoverLetterResponse } from '../types/coverLetter';
import { ResumeResponse } from '../types/resume';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Modal } from '../components/common/Modal';
import { Input } from '../components/common/Input';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { EmptyState } from '../components/common/EmptyState';

export const CoverLetterPage: React.FC = () => {
  const { showSuccess, showError } = useToast();

  const [coverLetters, setCoverLetters] = useState<CoverLetterResponse[]>([]);
  const [resumes, setResumes] = useState<ResumeResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  // Generate / Create Modal state
  const [isCreateOpen, setIsCreateOpen] = useState(false);
  const [title, setTitle] = useState('');
  const [company, setCompany] = useState('');
  const [recipient, setRecipient] = useState('Hiring Manager');
  const [body, setBody] = useState('');
  const [selectedResumeId, setSelectedResumeId] = useState<number | undefined>(undefined);
  const [jobDescription, setJobDescription] = useState('');
  const [isGeneratingAi, setIsGeneratingAi] = useState(false);
  const [isSaving, setIsSaving] = useState(false);

  // Edit Modal state
  const [editingLetter, setEditingLetter] = useState<CoverLetterResponse | null>(null);

  const fetchLetters = async () => {
    setIsLoading(true);
    try {
      const [letters, resList] = await Promise.all([
        coverLettersApi.getCoverLetters(),
        resumesApi.getAllResumes().catch(() => []),
      ]);
      setCoverLetters(letters);
      setResumes(resList);
      if (resList.length > 0) setSelectedResumeId(resList[0].id);
    } catch (err: any) {
      showError('Failed to load cover letters', err.message);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchLetters();
  }, []);

  const handleGenerateAiBody = async () => {
    if (!selectedResumeId || !company.trim() || !jobDescription.trim()) {
      showError('Missing Fields', 'Please select a resume, company name, and job description.');
      return;
    }

    setIsGeneratingAi(true);
    try {
      const generated = await aiApi.generateCoverLetter({
        resumeId: selectedResumeId,
        company: company.trim(),
        jobDescription: jobDescription.trim(),
      });
      setBody(generated);
      if (!title) setTitle(`Cover Letter - ${company.trim()}`);
      showSuccess('Cover Letter Generated!', 'AI drafted your personalized letter');
    } catch (err: any) {
      showError('AI Generation Failed', err.message);
    } finally {
      setIsGeneratingAi(false);
    }
  };

  const handleSaveSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !company.trim() || !recipient.trim() || !body.trim()) return;

    setIsSaving(true);
    try {
      if (editingLetter) {
        await coverLettersApi.updateCoverLetter(editingLetter.id, {
          title: title.trim(),
          company: company.trim(),
          recipient: recipient.trim(),
          body: body.trim(),
          resumeId: selectedResumeId,
        });
        showSuccess('Cover Letter Updated');
      } else {
        await coverLettersApi.createCoverLetter({
          title: title.trim(),
          company: company.trim(),
          recipient: recipient.trim(),
          body: body.trim(),
          resumeId: selectedResumeId,
        });
        showSuccess('Cover Letter Saved');
      }
      setIsCreateOpen(false);
      setEditingLetter(null);
      resetForm();
      fetchLetters();
    } catch (err: any) {
      showError('Save Failed', err.message);
    } finally {
      setIsSaving(false);
    }
  };

  const handleDelete = async (id: number, letterTitle: string) => {
    if (!window.confirm(`Delete "${letterTitle}"?`)) return;
    try {
      await coverLettersApi.deleteCoverLetter(id);
      showSuccess('Cover Letter Deleted');
      setCoverLetters((prev) => prev.filter((cl) => cl.id !== id));
    } catch (err: any) {
      showError('Delete Failed', err.message);
    }
  };

  const handleDownloadPdf = async (id: number, letterTitle: string) => {
    try {
      showSuccess('Generating PDF...', 'Downloading cover letter');
      const blob = await coverLettersApi.exportToPdf(id);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `${letterTitle.replace(/\s+/g, '_')}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (err: any) {
      showError('Export Failed', err.message);
    }
  };

  const handleOpenEdit = (letter: CoverLetterResponse) => {
    setEditingLetter(letter);
    setTitle(letter.title);
    setCompany(letter.company);
    setRecipient(letter.recipient);
    setBody(letter.body);
    setSelectedResumeId(letter.resumeId);
    setIsCreateOpen(true);
  };

  const resetForm = () => {
    setTitle('');
    setCompany('');
    setRecipient('Hiring Manager');
    setBody('');
    setJobDescription('');
  };

  if (isLoading) {
    return <LoadingSpinner label="Loading cover letters..." size="lg" />;
  }

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Top Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
            Cover Letter Suite
          </h1>
          <p className="text-slate-400 text-sm mt-1">
            Generate and export tailored cover letters powered by AI
          </p>
        </div>
        <Button
          variant="primary"
          leftIcon={<Plus className="w-4 h-4" />}
          onClick={() => {
            setEditingLetter(null);
            resetForm();
            setIsCreateOpen(true);
          }}
        >
          New Cover Letter
        </Button>
      </div>

      {/* List Grid */}
      {coverLetters.length === 0 ? (
        <EmptyState
          icon={<FileCheck className="w-8 h-8" />}
          title="No Cover Letters Found"
          description="Create your first tailored cover letter using AI."
          actionLabel="Create Cover Letter"
          onAction={() => {
            setEditingLetter(null);
            resetForm();
            setIsCreateOpen(true);
          }}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {coverLetters.map((letter) => (
            <Card key={letter.id} glass hoverable className="flex flex-col justify-between">
              <div>
                <div className="flex items-center justify-between gap-2 mb-3">
                  <div className="w-9 h-9 rounded-xl bg-emerald-500/15 border border-emerald-500/30 flex items-center justify-center text-emerald-400">
                    <FileCheck className="w-5 h-5" />
                  </div>
                  <span className="text-xs font-semibold text-slate-400 flex items-center gap-1">
                    <Building className="w-3.5 h-3.5" /> {letter.company}
                  </span>
                </div>

                <h3 className="text-base font-bold text-white font-heading line-clamp-1">
                  {letter.title}
                </h3>
                <p className="text-xs text-slate-400 mt-1">
                  Recipient: <span className="text-slate-300">{letter.recipient}</span>
                </p>

                <p className="text-xs text-slate-300/80 mt-3 line-clamp-3 bg-slate-950/40 p-3 rounded-xl font-sans">
                  {letter.body}
                </p>
              </div>

              <div className="mt-6 pt-4 border-t border-slate-800 flex items-center justify-between">
                <Button
                  variant="outline"
                  size="sm"
                  leftIcon={<Edit className="w-3.5 h-3.5" />}
                  onClick={() => handleOpenEdit(letter)}
                >
                  Edit
                </Button>

                <div className="flex items-center gap-1">
                  <button
                    onClick={() => handleDownloadPdf(letter.id, letter.title)}
                    className="p-2 rounded-lg text-slate-400 hover:text-emerald-300 hover:bg-slate-800 transition-colors"
                    title="Export PDF"
                  >
                    <Download className="w-4 h-4" />
                  </button>

                  <button
                    onClick={() => handleDelete(letter.id, letter.title)}
                    className="p-2 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition-colors"
                    title="Delete"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* Create / Edit Modal */}
      <Modal
        isOpen={isCreateOpen}
        onClose={() => setIsCreateOpen(false)}
        title={editingLetter ? 'Edit Cover Letter' : 'Create Cover Letter'}
        subtitle="Generate with AI or draft manually"
        maxWidth="2xl"
      >
        <form onSubmit={handleSaveSubmit} className="space-y-5">
          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Document Title"
              placeholder="e.g. Cover Letter - Stripe"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              required
            />
            <Input
              label="Company Name"
              placeholder="e.g. Stripe Inc."
              value={company}
              onChange={(e) => setCompany(e.target.value)}
              required
            />
          </div>

          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Recipient Name / Role"
              placeholder="e.g. Hiring Manager"
              value={recipient}
              onChange={(e) => setRecipient(e.target.value)}
              required
            />
            <div>
              <label className="text-xs font-semibold text-slate-300 block mb-1.5">
                Attach Resume
              </label>
              <select
                className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3 py-2.5 text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
                value={selectedResumeId || ''}
                onChange={(e) => setSelectedResumeId(Number(e.target.value) || undefined)}
              >
                <option value="">None</option>
                {resumes.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.title}
                  </option>
                ))}
              </select>
            </div>
          </div>

          {/* AI Generator Helper Box */}
          <div className="p-4 bg-indigo-500/10 border border-indigo-500/30 rounded-xl space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-xs font-bold text-indigo-300 flex items-center gap-1.5">
                <Sparkles className="w-4 h-4 text-indigo-400" />
                AI Cover Letter Generator
              </span>
              <Button
                type="button"
                variant="outline"
                size="sm"
                isLoading={isGeneratingAi}
                onClick={handleGenerateAiBody}
                leftIcon={<Sparkles className="w-3.5 h-3.5" />}
              >
                Generate Draft Text
              </Button>
            </div>
            <textarea
              rows={3}
              placeholder="Paste Job Description here to let AI tailor the letter..."
              className="w-full bg-slate-900/90 border border-slate-700/80 rounded-xl p-2.5 text-xs text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500"
              value={jobDescription}
              onChange={(e) => setJobDescription(e.target.value)}
            />
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">
              Cover Letter Body
            </label>
            <textarea
              rows={8}
              placeholder="Dear Hiring Manager..."
              className="w-full bg-slate-900 border border-slate-700 rounded-xl p-3 text-xs text-slate-200 focus:outline-none focus:border-indigo-500 font-sans leading-relaxed"
              value={body}
              onChange={(e) => setBody(e.target.value)}
              required
            />
          </div>

          <div className="flex justify-end gap-3 pt-4 border-t border-slate-800">
            <Button variant="ghost" type="button" onClick={() => setIsCreateOpen(false)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" isLoading={isSaving}>
              Save Cover Letter
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
