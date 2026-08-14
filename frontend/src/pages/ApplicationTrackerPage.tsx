import React, { useEffect, useState } from 'react';
import {
  Kanban,
  Plus,
  Trash2,
  Edit2,
  Building,
  Calendar,
  FileText,
  Clock,
  ArrowRight,
  TrendingUp,
} from 'lucide-react';
import { applicationsApi } from '../api/applications';
import { ApplicationResponse, ApplicationStatus, ApplicationSummaryResponse } from '../types/application';
import { useToast } from '../context/ToastContext';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Badge } from '../components/common/Badge';
import { Modal } from '../components/common/Modal';
import { LoadingSpinner } from '../components/common/LoadingSpinner';

const STATUS_COLUMNS: { key: ApplicationStatus; label: string; color: string }[] = [
  { key: 'APPLIED', label: 'Applied', color: 'border-sky-500/40 text-sky-400 bg-sky-500/10' },
  { key: 'INTERVIEWING', label: 'Interviewing', color: 'border-amber-500/40 text-amber-400 bg-amber-500/10' },
  { key: 'OFFERED', label: 'Offered', color: 'border-emerald-500/40 text-emerald-400 bg-emerald-500/10' },
  { key: 'ACCEPTED', label: 'Accepted', color: 'border-indigo-500/40 text-indigo-400 bg-indigo-500/10' },
  { key: 'REJECTED', label: 'Rejected', color: 'border-rose-500/40 text-rose-400 bg-rose-500/10' },
];

export const ApplicationTrackerPage: React.FC = () => {
  const { showSuccess, showError } = useToast();

  const [applications, setApplications] = useState<ApplicationResponse[]>([]);
  const [summary, setSummary] = useState<ApplicationSummaryResponse | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // Status Update Modal
  const [selectedApp, setSelectedApp] = useState<ApplicationResponse | null>(null);
  const [newStatus, setNewStatus] = useState<ApplicationStatus>('APPLIED');
  const [notes, setNotes] = useState('');
  const [isUpdating, setIsUpdating] = useState(false);

  const fetchApplications = async () => {
    setIsLoading(true);
    try {
      const [appList, sumRes] = await Promise.all([
        applicationsApi.getApplications(),
        applicationsApi.getApplicationSummary().catch(() => null),
      ]);
      setApplications(appList);
      setSummary(sumRes);
    } catch (err: any) {
      showError('Failed to load applications', err.message);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchApplications();
  }, []);

  const handleOpenStatusModal = (app: ApplicationResponse) => {
    setSelectedApp(app);
    setNewStatus(app.status as ApplicationStatus);
    setNotes(app.notes || '');
  };

  const handleUpdateStatusSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedApp) return;

    setIsUpdating(true);
    try {
      await applicationsApi.updateApplicationStatus(selectedApp.id, {
        status: newStatus,
        notes: notes.trim(),
      });
      showSuccess('Status Updated', `Moved application to ${newStatus}`);
      setSelectedApp(null);
      fetchApplications();
    } catch (err: any) {
      showError('Update Failed', err.message);
    } finally {
      setIsUpdating(false);
    }
  };

  const handleDeleteApp = async (id: number, jobTitle: string) => {
    if (!window.confirm(`Remove application for "${jobTitle}"?`)) return;
    try {
      await applicationsApi.deleteApplication(id);
      showSuccess('Application Removed');
      setApplications((prev) => prev.filter((a) => a.id !== id));
    } catch (err: any) {
      showError('Delete Failed', err.message);
    }
  };

  if (isLoading) {
    return <LoadingSpinner label="Loading application pipeline board..." size="lg" />;
  }

  return (
    <div className="space-y-8 animate-in fade-in duration-300">
      {/* Header Banner */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
            Application Pipeline Tracker
          </h1>
          <p className="text-slate-400 text-sm mt-1">
            Kanban overview of all active job applications, interviews, and offers
          </p>
        </div>
        <div className="flex items-center gap-3">
          <span className="text-xs font-mono px-3 py-1.5 rounded-full bg-slate-900 border border-slate-800 text-slate-300">
            Total Tracked: <strong className="text-indigo-400">{summary?.totalCount ?? applications.length}</strong>
          </span>
        </div>
      </div>

      {/* Pipeline Columns Kanban Grid */}
      <div className="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-5 gap-5 overflow-x-auto pb-4">
        {STATUS_COLUMNS.map((col) => {
          const colApps = applications.filter((a) => a.status === col.key);

          return (
            <div key={col.key} className="space-y-4 min-w-[240px]">
              {/* Column Header */}
              <div className="flex items-center justify-between p-3 rounded-xl bg-slate-900/80 border border-slate-800">
                <span className={`text-xs font-extrabold uppercase font-mono tracking-wider ${col.color.split(' ')[1]}`}>
                  {col.label}
                </span>
                <span className="w-5 h-5 rounded-full bg-slate-800 text-slate-300 flex items-center justify-center text-[10px] font-bold">
                  {colApps.length}
                </span>
              </div>

              {/* Application Cards in Column */}
              <div className="space-y-3">
                {colApps.length === 0 ? (
                  <div className="p-4 text-center text-[11px] text-slate-600 rounded-xl border border-dashed border-slate-800">
                    No applications
                  </div>
                ) : (
                  colApps.map((app) => (
                    <Card
                      key={app.id}
                      glass
                      className="p-4 border border-slate-800 hover:border-slate-700 transition-all space-y-3"
                    >
                      <div>
                        <h4 className="text-sm font-bold text-white font-heading line-clamp-1">
                          {app.jobTitle}
                        </h4>
                        <p className="text-xs text-slate-400 flex items-center gap-1 mt-0.5">
                          <Building className="w-3.5 h-3.5" /> {app.company}
                        </p>
                      </div>

                      {app.notes && (
                        <p className="text-[11px] text-slate-400 bg-slate-950/60 p-2 rounded-lg line-clamp-2">
                          {app.notes}
                        </p>
                      )}

                      <div className="pt-2 border-t border-slate-800/80 flex items-center justify-between text-[10px] text-slate-500">
                        <span className="flex items-center gap-1">
                          <Calendar className="w-3 h-3" />
                          {new Date(app.appliedAt).toLocaleDateString()}
                        </span>
                        <div className="flex items-center gap-1">
                          <button
                            onClick={() => handleOpenStatusModal(app)}
                            className="p-1 rounded text-slate-400 hover:text-indigo-300 hover:bg-slate-800"
                            title="Update Status"
                          >
                            <Edit2 className="w-3.5 h-3.5" />
                          </button>
                          <button
                            onClick={() => handleDeleteApp(app.id, app.jobTitle)}
                            className="p-1 rounded text-slate-400 hover:text-rose-400 hover:bg-rose-500/10"
                            title="Delete"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      </div>
                    </Card>
                  ))
                )}
              </div>
            </div>
          );
        })}
      </div>

      {/* Update Status Modal */}
      <Modal
        isOpen={selectedApp !== null}
        onClose={() => setSelectedApp(null)}
        title="Update Application Status"
        subtitle={selectedApp ? `${selectedApp.jobTitle} at ${selectedApp.company}` : ''}
      >
        <form onSubmit={handleUpdateStatusSubmit} className="space-y-5">
          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">
              Pipeline Stage
            </label>
            <select
              className="w-full bg-slate-900 border border-slate-700 rounded-xl px-3 py-2 text-sm text-slate-200 focus:outline-none focus:border-indigo-500"
              value={newStatus}
              onChange={(e) => setNewStatus(e.target.value as ApplicationStatus)}
            >
              {STATUS_COLUMNS.map((col) => (
                <option key={col.key} value={col.key}>
                  {col.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="text-xs font-semibold text-slate-300 block mb-1.5">
              Notes / Next Steps
            </label>
            <textarea
              rows={4}
              placeholder="e.g. Completed technical round on Monday..."
              className="w-full bg-slate-900 border border-slate-700 rounded-xl p-3 text-xs text-slate-200 focus:outline-none focus:border-indigo-500"
              value={notes}
              onChange={(e) => setNotes(e.target.value)}
            />
          </div>

          <div className="flex justify-end gap-3 pt-4 border-t border-slate-800">
            <Button variant="ghost" type="button" onClick={() => setSelectedApp(null)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" isLoading={isUpdating}>
              Update Pipeline State
            </Button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
