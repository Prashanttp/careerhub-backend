import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  FileText,
  Plus,
  Download,
  Trash2,
  Edit3,
  Image as ImageIcon,
  Clock,
  Sparkles,
  ExternalLink,
} from 'lucide-react';
import { resumesApi } from '../api/resumes';
import { templatesApi } from '../api/templates';
import { ResumeResponse } from '../types/resume';
import { TemplateResponse } from '../types/template';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Modal } from '../components/common/Modal';
import { Input } from '../components/common/Input';
import { Badge } from '../components/common/Badge';
import { LoadingSpinner } from '../components/common/LoadingSpinner';
import { EmptyState } from '../components/common/EmptyState';

export const ResumesPage: React.FC = () => {
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const [resumes, setResumes] = useState<ResumeResponse[]>([]);
  const [templates, setTemplates] = useState<TemplateResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  // Create Modal State
  const [isCreateOpen, setIsCreateOpen] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [selectedTemplateId, setSelectedTemplateId] = useState<number>(1);
  const [isCreating, setIsCreating] = useState(false);

  // Photo Upload Modal State
  const [uploadResumeId, setUploadResumeId] = useState<number | null>(null);
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [isUploading, setIsUploading] = useState(false);

  const fetchResumes = async () => {
    setIsLoading(true);
    try {
      const [resList, tmplList] = await Promise.all([
        resumesApi.getAllResumes(),
        templatesApi.getAllTemplates().catch(() => []),
      ]);
      setResumes(resList);
      setTemplates(tmplList);
      if (tmplList.length > 0) setSelectedTemplateId(tmplList[0].id);
    } catch (err: any) {
      showError('Error Loading Resumes', err.message);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchResumes();
  }, []);

  const handleCreateResume = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newTitle.trim()) return;

    setIsCreating(true);
    try {
      const newResume = await resumesApi.createResume({
        title: newTitle.trim(),
        templateId: selectedTemplateId,
      });
      showSuccess('Resume Created!', `Started ${newResume.title}`);
      setIsCreateOpen(false);
      setNewTitle('');
      navigate(`/resumes/builder/${newResume.id}`);
    } catch (err: any) {
      showError('Failed to Create Resume', err.message);
    } finally {
      setIsCreating(false);
    }
  };

  const handleDeleteResume = async (id: number, title: string) => {
    if (!window.confirm(`Are you sure you want to delete "${title}"?`)) return;
    try {
      await resumesApi.deleteResume(id);
      showSuccess('Resume Deleted', `Removed ${title}`);
      setResumes((prev) => prev.filter((r) => r.id !== id));
    } catch (err: any) {
      showError('Delete Failed', err.message);
    }
  };

  const handleDownloadPdf = async (id: number, title: string) => {
    try {
      showSuccess('Generating PDF...', 'Preparing your resume download');
      const blob = await resumesApi.exportToPdf(id);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `${title.replace(/\s+/g, '_')}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (err: any) {
      showError('Export Failed', 'Could not render PDF document.');
    }
  };

  const handlePhotoUploadSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!uploadResumeId || !selectedFile) return;

    setIsUploading(true);
    try {
      await resumesApi.uploadPhoto(uploadResumeId, selectedFile);
      showSuccess('Photo Uploaded', 'Resume photo updated successfully');
      setUploadResumeId(null);
      setSelectedFile(null);
      fetchResumes();
    } catch (err: any) {
      showError('Upload Failed', err.message);
    } finally {
      setIsUploading(false);
    }
  };

  if (isLoading) {
    return <LoadingSpinner label="Fetching your resumes..." size="lg" />;
  }

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Top Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
            Resume Studio
          </h1>
          <p className="text-slate-400 text-sm mt-1">
            Manage, edit, export, and tailor your multi-format resumes
          </p>
        </div>
        <Button
          variant="primary"
          leftIcon={<Plus className="w-4 h-4" />}
          onClick={() => setIsCreateOpen(true)}
        >
          Create New Resume
        </Button>
      </div>

      {/* Resume Cards Grid */}
      {resumes.length === 0 ? (
        <EmptyState
          icon={<FileText className="w-8 h-8" />}
          title="No Resumes Found"
          description="Create your first resume with modern layout templates and AI bullet point polish."
          actionLabel="Create Resume Now"
          onAction={() => setIsCreateOpen(true)}
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {resumes.map((resume) => (
            <Card key={resume.id} glass hoverable className="flex flex-col justify-between group">
              <div>
                <div className="flex items-start justify-between gap-3 mb-4">
                  <div className="w-10 h-10 rounded-xl bg-indigo-500/15 border border-indigo-500/30 flex items-center justify-center text-indigo-400 shrink-0">
                    <FileText className="w-5 h-5" />
                  </div>
                  <Badge variant="primary">Template {resume.templateId}</Badge>
                </div>

                <h3 className="text-lg font-bold text-white font-heading group-hover:text-indigo-300 transition-colors line-clamp-1">
                  {resume.title}
                </h3>
                <p className="text-xs text-slate-400 mt-1 flex items-center gap-1.5">
                  <Clock className="w-3.5 h-3.5" /> Updated{' '}
                  {new Date(resume.updatedAt || resume.createdAt).toLocaleDateString()}
                </p>

                <div className="mt-4 pt-3 border-t border-slate-800/80 flex items-center justify-between text-xs text-slate-400">
                  <span>{resume.sections?.length || 0} Sections</span>
                </div>
              </div>

              {/* Action Buttons */}
              <div className="mt-6 pt-4 border-t border-slate-800 flex items-center justify-between gap-2">
                <Link to={`/resumes/builder/${resume.id}`}>
                  <Button variant="primary" size="sm" leftIcon={<Edit3 className="w-3.5 h-3.5" />}>
                    Builder
                  </Button>
                </Link>

                <div className="flex items-center gap-1">
                  <button
                    onClick={() => handleDownloadPdf(resume.id, resume.title)}
                    className="p-2 rounded-lg text-slate-400 hover:text-indigo-300 hover:bg-slate-800 transition-colors"
                    title="Export PDF"
                  >
                    <Download className="w-4 h-4" />
                  </button>

                  <button
                    onClick={() => setUploadResumeId(resume.id)}
                    className="p-2 rounded-lg text-slate-400 hover:text-amber-300 hover:bg-slate-800 transition-colors"
                    title="Upload Photo"
                  >
                    <ImageIcon className="w-4 h-4" />
                  </button>

                  <button
                    onClick={() => handleDeleteResume(resume.id, resume.title)}
                    className="p-2 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition-colors"
                    title="Delete Resume"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* Modal 1: Create New Resume */}
      <Modal
        isOpen={isCreateOpen}
        onClose={() => setIsCreateOpen(false)}
        title="Create New Resume"
        subtitle="Choose a title and a template to begin"
      >
        <form onSubmit={handleCreateResume} className="space-y-5">
          <Input
            label="Resume Title"
            placeholder="e.g. Senior Software Engineer 2026"
            value={newTitle}
            onChange={(e) => setNewTitle(e.target.value)}
            required
          />

          <div>
            <label className="text-xs font-semibold tracking-wide text-slate-300 block mb-2">
              Select Template
            </label>
            <div className="grid grid-cols-2 gap-3">
              {templates.length === 0 ? (
                <div
                  onClick={() => setSelectedTemplateId(1)}
                  className={`p-4 rounded-xl border cursor-pointer text-xs font-semibold text-center ${
                    selectedTemplateId === 1
                      ? 'border-indigo-500 bg-indigo-500/15 text-indigo-200'
                      : 'border-slate-800 bg-slate-900 text-slate-400'
                  }`}
                >
                  Standard Professional (ID: 1)
                </div>
              ) : (
                templates.map((tmpl) => (
                  <div
                    key={tmpl.id}
                    onClick={() => setSelectedTemplateId(tmpl.id)}
                    className={`p-4 rounded-xl border cursor-pointer text-xs font-semibold transition-all ${
                      selectedTemplateId === tmpl.id
                        ? 'border-indigo-500 bg-indigo-500/15 text-indigo-200 shadow-md shadow-indigo-500/10'
                        : 'border-slate-800 bg-slate-900 text-slate-400 hover:border-slate-700'
                    }`}
                  >
                    {tmpl.name} (ID: {tmpl.id})
                  </div>
                ))
              )}
            </div>
          </div>

          <div className="flex justify-end gap-3 pt-4 border-t border-slate-800">
            <Button variant="ghost" type="button" onClick={() => setIsCreateOpen(false)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" isLoading={isCreating}>
              Create Resume
            </Button>
          </div>
        </form>
      </Modal>

      {/* Modal 2: Upload Photo */}
      <Modal
        isOpen={uploadResumeId !== null}
        onClose={() => setUploadResumeId(null)}
        title="Upload Resume Photo"
        subtitle="Attach a professional portrait for this resume"
      >
        <form onSubmit={handlePhotoUploadSubmit} className="space-y-5">
          <Input
            type="file"
            accept="image/*"
            onChange={(e) => setSelectedFile(e.target.files?.[0] || null)}
            required
          />

          <div className="flex justify-end gap-3 pt-4 border-t border-slate-800">
            <Button variant="ghost" type="button" onClick={() => setUploadResumeId(null)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" isLoading={isUploading} disabled={!selectedFile}>
              Upload Photo
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
