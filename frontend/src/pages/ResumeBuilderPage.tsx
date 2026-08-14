import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  FileText,
  Plus,
  Trash2,
  Edit,
  Save,
  Download,
  Sparkles,
  ArrowLeft,
  ChevronDown,
  Wand2,
  CheckCircle,
  Eye,
} from 'lucide-react';
import { resumesApi } from '../api/resumes';
import { aiApi } from '../api/ai';
import { ResumeResponse, ResumeSectionResponse, SectionType } from '../types/resume';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Modal } from '../components/common/Modal';
import { Input } from '../components/common/Input';
import { Badge } from '../components/common/Badge';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

const SECTION_TYPES: SectionType[] = [
  'PERSONAL_INFO',
  'PROFILE',
  'EXPERIENCE',
  'EDUCATION',
  'SKILLS',
  'PROJECTS',
  'ACHIEVEMENTS',
  'CERTIFICATIONS',
];

export const ResumeBuilderPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const resumeId = Number(id);

  const [resume, setResume] = useState<ResumeResponse | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // Section Modal state
  const [isSectionModalOpen, setIsSectionModalOpen] = useState(false);
  const [editingSection, setEditingSection] = useState<ResumeSectionResponse | null>(null);
  const [sectionType, setSectionType] = useState<SectionType>('PERSONAL_INFO');
  const [displayOrder, setDisplayOrder] = useState<number>(0);
  const [rawContentJson, setRawContentJson] = useState<string>('{}');
  const [isSavingSection, setIsSavingSection] = useState(false);

  // AI Summary Generator state
  const [isGeneratingSummary, setIsGeneratingSummary] = useState(false);

  // AI Bullet Optimizer state
  const [isBulletModalOpen, setIsBulletModalOpen] = useState(false);
  const [rawBulletsInput, setRawBulletsInput] = useState('');
  const [improvedBullets, setImprovedBullets] = useState<string[]>([]);
  const [isImprovingBullets, setIsImprovingBullets] = useState(false);

  const fetchResume = async () => {
    if (!resumeId) return;
    setIsLoading(true);
    try {
      const data = await resumesApi.getResume(resumeId);
      setResume(data);
    } catch (err: any) {
      showError('Failed to load resume', err.message);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchResume();
  }, [resumeId]);

  const handleOpenAddSection = () => {
    setEditingSection(null);
    setSectionType('EXPERIENCE');
    const maxOrder = resume?.sections?.reduce((max, s) => Math.max(max, s.displayOrder), 0) || 0;
    setDisplayOrder(maxOrder + 1);
    setRawContentJson(JSON.stringify({ details: 'Sample details...' }, null, 2));
    setIsSectionModalOpen(true);
  };

  const handleOpenEditSection = (sec: ResumeSectionResponse) => {
    setEditingSection(sec);
    setSectionType(sec.type as SectionType);
    setDisplayOrder(sec.displayOrder);
    setRawContentJson(
      typeof sec.content === 'string' ? sec.content : JSON.stringify(sec.content, null, 2)
    );
    setIsSectionModalOpen(true);
  };

  const handleSaveSection = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!resumeId) return;

    let parsedContent: any;
    try {
      parsedContent = JSON.parse(rawContentJson);
    } catch (err) {
      // If plain text was provided, use as string
      parsedContent = rawContentJson;
    }

    setIsSavingSection(true);
    try {
      if (editingSection) {
        await resumesApi.updateSection(resumeId, editingSection.id, {
          type: sectionType,
          content: parsedContent,
          displayOrder,
        });
        showSuccess('Section Updated', `Updated ${sectionType}`);
      } else {
        await resumesApi.addSection(resumeId, {
          type: sectionType,
          content: parsedContent,
          displayOrder,
        });
        showSuccess('Section Added', `Added ${sectionType}`);
      }
      setIsSectionModalOpen(false);
      fetchResume();
    } catch (err: any) {
      showError('Failed to save section', err.message);
    } finally {
      setIsSavingSection(false);
    }
  };

  const handleDeleteSection = async (sectionId: number) => {
    if (!resumeId || !window.confirm('Delete this section?')) return;
    try {
      await resumesApi.deleteSection(resumeId, sectionId);
      showSuccess('Section Deleted', 'Removed section from resume');
      fetchResume();
    } catch (err: any) {
      showError('Delete Failed', err.message);
    }
  };

  const handleGenerateSummary = async () => {
    if (!resumeId) return;
    setIsGeneratingSummary(true);
    try {
      const aiSummary = await aiApi.generateSummary({ resumeId });
      showSuccess('AI Summary Generated!', 'Adding to profile section');

      // Check if PROFILE section already exists
      const existingProfile = resume?.sections.find((s) => s.type === 'PROFILE');
      if (existingProfile) {
        await resumesApi.updateSection(resumeId, existingProfile.id, {
          type: 'PROFILE',
          content: { summary: aiSummary },
          displayOrder: existingProfile.displayOrder,
        });
      } else {
        await resumesApi.addSection(resumeId, {
          type: 'PROFILE',
          content: { summary: aiSummary },
          displayOrder: 1,
        });
      }
      fetchResume();
    } catch (err: any) {
      showError('AI Summary Failed', err.message);
    } finally {
      setIsGeneratingSummary(false);
    }
  };

  const handleImproveBullets = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!rawBulletsInput.trim()) return;

    setIsImprovingBullets(true);
    try {
      const res = await aiApi.improveBullets({ rawText: rawBulletsInput.trim() });
      setImprovedBullets(res);
      showSuccess('Bullets Polish Complete', 'Generated high-impact action bullets');
    } catch (err: any) {
      showError('Improvement Failed', err.message);
    } finally {
      setIsImprovingBullets(false);
    }
  };

  const handleDownloadPdf = async () => {
    if (!resumeId || !resume) return;
    try {
      showSuccess('Rendering PDF...', 'Exporting document');
      const blob = await resumesApi.exportToPdf(resumeId);
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `${resume.title.replace(/\s+/g, '_')}.pdf`;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (err: any) {
      showError('Export Failed', 'Could not export resume PDF.');
    }
  };

  if (isLoading) {
    return <LoadingSpinner label="Loading resume builder..." size="lg" />;
  }

  if (!resume) {
    return (
      <div className="text-center py-16">
        <p className="text-slate-400">Resume not found.</p>
        <Button onClick={() => navigate('/resumes')} className="mt-4">
          Back to Resumes
        </Button>
      </div>
    );
  }

  const sortedSections = [...(resume.sections || [])].sort(
    (a, b) => a.displayOrder - b.displayOrder
  );

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Action Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/resumes')}
            className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div>
            <h1 className="text-xl sm:text-2xl font-extrabold text-white font-heading">
              {resume.title}
            </h1>
            <p className="text-xs text-slate-400 mt-0.5">
              Template: <span className="text-indigo-400 font-semibold">{resume.templateName || `ID ${resume.templateId}`}</span>
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <Button
            variant="outline"
            size="sm"
            leftIcon={<Sparkles className="w-4 h-4 text-indigo-400" />}
            isLoading={isGeneratingSummary}
            onClick={handleGenerateSummary}
          >
            AI Profile Summary
          </Button>

          <Button
            variant="outline"
            size="sm"
            leftIcon={<Wand2 className="w-4 h-4 text-violet-400" />}
            onClick={() => setIsBulletModalOpen(true)}
          >
            Polish Bullets
          </Button>

          <Button
            variant="primary"
            size="sm"
            leftIcon={<Download className="w-4 h-4" />}
            onClick={handleDownloadPdf}
          >
            Export PDF
          </Button>
        </div>
      </div>

      {/* Split Builder Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        {/* Left Column: Sections List & Editor Controls (7 cols) */}
        <div className="lg:col-span-6 space-y-6">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-white font-heading flex items-center gap-2">
              <FileText className="w-5 h-5 text-indigo-400" />
              Resume Sections ({sortedSections.length})
            </h2>
            <Button
              variant="primary"
              size="sm"
              leftIcon={<Plus className="w-4 h-4" />}
              onClick={handleOpenAddSection}
            >
              Add Section
            </Button>
          </div>

          <div className="space-y-4">
            {sortedSections.length === 0 ? (
              <Card className="text-center py-10">
                <p className="text-sm text-slate-400">No sections added yet.</p>
                <Button variant="outline" size="sm" className="mt-3" onClick={handleOpenAddSection}>
                  Add Your First Section
                </Button>
              </Card>
            ) : (
              sortedSections.map((sec) => (
                <Card key={sec.id} glass className="p-5 border border-slate-800/80">
                  <div className="flex items-center justify-between gap-3 mb-2">
                    <div className="flex items-center gap-2">
                      <Badge variant="primary">{sec.type}</Badge>
                      <span className="text-xs font-mono text-slate-500">Order: #{sec.displayOrder}</span>
                    </div>

                    <div className="flex items-center gap-1">
                      <button
                        onClick={() => handleOpenEditSection(sec)}
                        className="p-1.5 rounded-lg text-slate-400 hover:text-indigo-300 hover:bg-slate-800 transition-colors"
                        title="Edit Section"
                      >
                        <Edit className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => handleDeleteSection(sec.id)}
                        className="p-1.5 rounded-lg text-slate-400 hover:text-rose-400 hover:bg-rose-500/10 transition-colors"
                        title="Delete Section"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </div>

                  {/* Render content snippet */}
                  <pre className="text-xs text-slate-300 font-mono bg-slate-950/60 p-3 rounded-xl overflow-x-auto max-h-32">
                    {typeof sec.content === 'object'
                      ? JSON.stringify(sec.content, null, 2)
                      : String(sec.content)}
                  </pre>
                </Card>
              ))
            )}
          </div>
        </div>

        {/* Right Column: Live Styled Preview (6 cols) */}
        <div className="lg:col-span-6">
          <div className="sticky top-24 space-y-4">
            <div className="flex items-center justify-between">
              <h2 className="text-lg font-bold text-white font-heading flex items-center gap-2">
                <Eye className="w-5 h-5 text-indigo-400" />
                Live Preview
              </h2>
              <span className="text-xs font-mono text-emerald-400 bg-emerald-500/10 border border-emerald-500/20 px-2.5 py-1 rounded-full">
                Auto-Synced
              </span>
            </div>

            <div className="bg-slate-900 border border-slate-800 rounded-2xl p-8 shadow-2xl text-slate-100 min-h-[550px] space-y-6 font-sans">
              {/* Header Title */}
              <div className="border-b border-indigo-500/30 pb-4 text-center">
                <h1 className="text-2xl font-bold font-heading text-white tracking-wide uppercase">
                  {resume.title}
                </h1>
              </div>

              {/* Render Preview Sections */}
              {sortedSections.map((sec) => (
                <div key={sec.id} className="space-y-2">
                  <h3 className="text-xs font-bold text-indigo-400 uppercase tracking-widest border-b border-slate-800 pb-1">
                    {sec.type}
                  </h3>
                  <div className="text-xs text-slate-300 leading-relaxed font-sans pl-1">
                    {typeof sec.content === 'object' ? (
                      <div className="space-y-1">
                        {Object.entries(sec.content).map(([k, v]) => (
                          <div key={k} className="flex flex-col">
                            <span className="font-semibold text-slate-400 capitalize">{k}:</span>
                            <span className="text-slate-200">
                              {typeof v === 'object' ? JSON.stringify(v) : String(v)}
                            </span>
                          </div>
                        ))}
                      </div>
                    ) : (
                      <p>{String(sec.content)}</p>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* Modal 1: Add / Edit Section */}
      <Modal
        isOpen={isSectionModalOpen}
        onClose={() => setIsSectionModalOpen(false)}
        title={editingSection ? 'Edit Section' : 'Add New Section'}
        subtitle="Configure section type, display order, and content payload"
        maxWidth="xl"
      >
        <form onSubmit={handleSaveSection} className="space-y-5">
          <div className="grid grid-cols-2 gap-4">
            <div>
              <label className="text-xs font-semibold text-slate-300 block mb-1.5">
                Section Type
              </label>
              <select
                className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3 py-2 text-sm text-slate-200 focus:outline-none focus:border-indigo-500"
                value={sectionType}
                onChange={(e) => setSectionType(e.target.value as SectionType)}
              >
                {SECTION_TYPES.map((t) => (
                  <option key={t} value={t}>
                    {t}
                  </option>
                ))}
              </select>
            </div>

            <Input
              label="Display Order"
              type="number"
              value={displayOrder}
              onChange={(e) => setDisplayOrder(Number(e.target.value))}
              required
            />
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">
              Section Content (JSON or Plain Text)
            </label>
            <textarea
              rows={8}
              className="w-full bg-slate-950 border border-slate-700 rounded-xl p-3 font-mono text-xs text-indigo-300 focus:outline-none focus:border-indigo-500"
              value={rawContentJson}
              onChange={(e) => setRawContentJson(e.target.value)}
              required
            />
          </div>

          <div className="flex justify-end gap-3 pt-4 border-t border-slate-800">
            <Button variant="ghost" type="button" onClick={() => setIsSectionModalOpen(false)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" isLoading={isSavingSection}>
              Save Section
            </Button>
          </div>
        </form>
      </Modal>

      {/* Modal 2: AI Bullet Point Polish */}
      <Modal
        isOpen={isBulletModalOpen}
        onClose={() => setIsBulletModalOpen(false)}
        title="AI Bullet Point Polish"
        subtitle="Transform raw experience notes into high-impact metric bullets"
        maxWidth="xl"
      >
        <form onSubmit={handleImproveBullets} className="space-y-5">
          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">
              Raw Experience Notes / Bullet Points
            </label>
            <textarea
              rows={4}
              placeholder="e.g. Led a team of 4 developers to build a payment gateway microservice using Spring Boot and React"
              className="w-full bg-slate-900 border border-slate-700 rounded-xl p-3 text-sm text-slate-200 focus:outline-none focus:border-indigo-500"
              value={rawBulletsInput}
              onChange={(e) => setRawBulletsInput(e.target.value)}
              required
            />
          </div>

          <Button
            type="submit"
            variant="primary"
            className="w-full"
            isLoading={isImprovingBullets}
            leftIcon={<Wand2 className="w-4 h-4" />}
          >
            Generate AI Enhanced Bullets
          </Button>

          {improvedBullets.length > 0 && (
            <div className="mt-4 p-4 bg-slate-900/90 border border-indigo-500/30 rounded-xl space-y-3">
              <h4 className="text-xs font-bold text-indigo-400 uppercase tracking-wide">
                Suggested High-Impact Bullets:
              </h4>
              <ul className="space-y-2 text-xs text-slate-200 list-disc list-inside">
                {improvedBullets.map((bullet, idx) => (
                  <li key={idx} className="leading-relaxed">
                    {bullet}
                  </li>
                ))}
              </ul>
            </div>
          )}
        </form>
      </Modal>
    </div>
  );
};
