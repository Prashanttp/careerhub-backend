import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { LayoutTemplate, Eye, Plus, CheckCircle, Sparkles } from 'lucide-react';
import { templatesApi } from '../api/templates';
import { resumesApi } from '../api/resumes';
import { TemplateResponse } from '../types/template';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Modal } from '../components/common/Modal';
import { Input } from '../components/common/Input';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

export const TemplatesPage: React.FC = () => {
  const navigate = useNavigate();
  const { showSuccess, showError } = useToast();

  const [templates, setTemplates] = useState<TemplateResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  // Preview Modal
  const [previewTemplate, setPreviewTemplate] = useState<TemplateResponse | null>(null);

  // Create Resume from Template Modal
  const [createModalTemplate, setCreateModalTemplate] = useState<TemplateResponse | null>(null);
  const [newTitle, setNewTitle] = useState('');
  const [isCreating, setIsCreating] = useState(false);

  useEffect(() => {
    templatesApi
      .getAllTemplates()
      .then((data) => setTemplates(data))
      .catch((err) => showError('Failed to load templates', err.message))
      .finally(() => setIsLoading(false));
  }, []);

  const handleCreateResumeFromTemplate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!createModalTemplate || !newTitle.trim()) return;

    setIsCreating(true);
    try {
      const newResume = await resumesApi.createResume({
        title: newTitle.trim(),
        templateId: createModalTemplate.id,
      });
      showSuccess('Resume Created!', `Using template "${createModalTemplate.name}"`);
      setCreateModalTemplate(null);
      setNewTitle('');
      navigate(`/resumes/builder/${newResume.id}`);
    } catch (err: any) {
      showError('Failed to Create Resume', err.message);
    } finally {
      setIsCreating(false);
    }
  };

  if (isLoading) {
    return <LoadingSpinner label="Loading resume template library..." size="lg" />;
  }

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Header Banner */}
      <div className="glass-panel p-8 rounded-3xl border border-indigo-500/30 relative overflow-hidden">
        <div className="absolute -right-10 -bottom-10 w-72 h-72 bg-indigo-500/15 rounded-full blur-3xl pointer-events-none" />
        <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-500/20 text-indigo-300 text-xs font-semibold mb-3">
          <LayoutTemplate className="w-3.5 h-3.5 text-indigo-400" />
          <span>ATS-Formatted Designs</span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
          Resume Templates Library
        </h1>
        <p className="text-slate-300 text-sm mt-1 max-w-xl">
          Choose from clean, high-impact resume layouts optimized for applicant tracking engines.
        </p>
      </div>

      {/* Templates Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {templates.map((tmpl) => (
          <Card key={tmpl.id} glass hoverable className="flex flex-col justify-between group">
            <div>
              <div className="h-44 bg-slate-900 border border-slate-800 rounded-xl p-4 overflow-hidden relative group-hover:border-indigo-500/40 transition-colors">
                <div
                  className="w-full h-full text-[8px] font-mono text-slate-400 leading-tight select-none opacity-80 overflow-hidden"
                  dangerouslySetInnerHTML={{ __html: tmpl.htmlContent || '<div>Template Layout Preview</div>' }}
                />
                <div className="absolute inset-0 bg-gradient-to-t from-slate-950 via-slate-950/20 to-transparent flex items-end p-4">
                  <span className="text-xs font-extrabold text-white font-heading">
                    {tmpl.name}
                  </span>
                </div>
              </div>

              <div className="mt-4">
                <h3 className="text-base font-bold text-white font-heading">{tmpl.name}</h3>
                <p className="text-xs text-slate-400 mt-1">ID #{tmpl.id} &bull; ATS Recommended</p>
              </div>
            </div>

            <div className="mt-6 pt-4 border-t border-slate-800 flex items-center justify-between gap-3">
              <Button
                variant="outline"
                size="sm"
                leftIcon={<Eye className="w-3.5 h-3.5" />}
                onClick={() => setPreviewTemplate(tmpl)}
              >
                Preview
              </Button>

              <Button
                variant="primary"
                size="sm"
                leftIcon={<Plus className="w-3.5 h-3.5" />}
                onClick={() => {
                  setCreateModalTemplate(tmpl);
                  setNewTitle(`${tmpl.name} Resume`);
                }}
              >
                Use Template
              </Button>
            </div>
          </Card>
        ))}
      </div>

      {/* Preview Modal */}
      <Modal
        isOpen={previewTemplate !== null}
        onClose={() => setPreviewTemplate(null)}
        title={previewTemplate?.name || 'Template Preview'}
        subtitle={`Template ID #${previewTemplate?.id}`}
        maxWidth="2xl"
      >
        {previewTemplate && (
          <div className="space-y-4">
            <div
              className="bg-slate-950 p-6 border border-slate-800 rounded-xl font-mono text-xs text-slate-300 max-h-[60vh] overflow-y-auto"
              dangerouslySetInnerHTML={{ __html: previewTemplate.htmlContent }}
            />
            <div className="flex justify-end pt-4 border-t border-slate-800">
              <Button
                variant="primary"
                onClick={() => {
                  setCreateModalTemplate(previewTemplate);
                  setNewTitle(`${previewTemplate.name} Resume`);
                  setPreviewTemplate(null);
                }}
                leftIcon={<Plus className="w-4 h-4" />}
              >
                Use This Template
              </Button>
            </div>
          </div>
        )}
      </Modal>

      {/* Create Resume Modal */}
      <Modal
        isOpen={createModalTemplate !== null}
        onClose={() => setCreateModalTemplate(null)}
        title={`Create Resume with ${createModalTemplate?.name}`}
        subtitle="Give your new resume a title to launch the builder"
      >
        <form onSubmit={handleCreateResumeFromTemplate} className="space-y-5">
          <Input
            label="Resume Title"
            value={newTitle}
            onChange={(e) => setNewTitle(e.target.value)}
            required
          />

          <div className="flex justify-end gap-3 pt-4 border-t border-slate-800">
            <Button variant="ghost" type="button" onClick={() => setCreateModalTemplate(null)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" isLoading={isCreating}>
              Create Resume
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
