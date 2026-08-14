import React, { useEffect, useState } from 'react';
import { User, Mail, Shield, Activity, LogOut, CheckCircle2, AlertCircle, Server } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { healthApi, HealthResponse } from '../api/health';
import { Button } from '../components/common/Button';
import { Card } from '../components/common/Card';
import { Badge } from '../components/common/Badge';

export const ProfilePage: React.FC = () => {
  const { user, logout } = useAuth();
  const [health, setHealth] = useState<HealthResponse | null>(null);
  const [isLoadingHealth, setIsLoadingHealth] = useState(true);

  useEffect(() => {
    healthApi
      .checkHealth()
      .then((data) => setHealth(data))
      .catch(() => setHealth({ status: 'DOWN' }))
      .finally(() => setIsLoadingHealth(false));
  }, []);

  const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

  return (
    <div className="space-y-8 animate-in fade-in duration-300 max-w-4xl mx-auto">
      {/* Header Banner */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-white font-heading">
            Account Profile & System Status
          </h1>
          <p className="text-slate-400 text-sm mt-1">
            Manage your user credentials and monitor backend connectivity
          </p>
        </div>
        <Button variant="danger" leftIcon={<LogOut className="w-4 h-4" />} onClick={logout}>
          Sign Out
        </Button>
      </div>

      {/* User Information Card */}
      <Card glass className="p-8 border border-slate-800 space-y-6">
        <div className="flex items-center gap-5 pb-6 border-b border-slate-800">
          <div className="w-16 h-16 rounded-2xl gradient-bg-accent flex items-center justify-center text-white text-2xl font-bold font-heading shadow-xl shadow-indigo-500/25">
            {user?.firstName?.[0] || 'U'}
          </div>
          <div>
            <h2 className="text-xl font-bold text-white font-heading">
              {user?.firstName} {user?.lastName}
            </h2>
            <p className="text-xs text-slate-400 mt-0.5">{user?.email}</p>
            <div className="mt-2">
              <Badge variant="primary">{user?.role || 'ROLE_USER'}</Badge>
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div className="space-y-1">
            <span className="text-xs text-slate-400 font-semibold uppercase tracking-wider block">
              First Name
            </span>
            <p className="text-sm font-semibold text-slate-100">{user?.firstName}</p>
          </div>

          <div className="space-y-1">
            <span className="text-xs text-slate-400 font-semibold uppercase tracking-wider block">
              Last Name
            </span>
            <p className="text-sm font-semibold text-slate-100">{user?.lastName}</p>
          </div>

          <div className="space-y-1">
            <span className="text-xs text-slate-400 font-semibold uppercase tracking-wider block">
              Email Address
            </span>
            <p className="text-sm font-semibold text-slate-100">{user?.email}</p>
          </div>

          <div className="space-y-1">
            <span className="text-xs text-slate-400 font-semibold uppercase tracking-wider block">
              System Access Role
            </span>
            <p className="text-sm font-semibold text-slate-100">{user?.role || 'ROLE_USER'}</p>
          </div>
        </div>
      </Card>

      {/* Backend & Environment Status Card */}
      <Card glass className="p-8 border border-slate-800 space-y-6">
        <h3 className="text-lg font-bold text-white font-heading flex items-center gap-2">
          <Server className="w-5 h-5 text-indigo-400" />
          Spring Boot Backend Connection
        </h3>

        <div className="space-y-4">
          <div className="flex items-center justify-between p-4 bg-slate-900/80 rounded-xl border border-slate-800">
            <div className="flex items-center gap-3">
              <Activity className="w-5 h-5 text-indigo-400" />
              <div>
                <p className="text-xs font-semibold text-slate-300">API Endpoint Target</p>
                <p className="text-xs font-mono text-indigo-300">{apiBaseUrl}</p>
              </div>
            </div>
            <span className="text-[11px] font-mono text-slate-400 bg-slate-800 px-2.5 py-1 rounded-md">
              VITE_API_BASE_URL
            </span>
          </div>

          <div className="flex items-center justify-between p-4 bg-slate-900/80 rounded-xl border border-slate-800">
            <div className="flex items-center gap-3">
              {health?.status === 'UP' ? (
                <CheckCircle2 className="w-5 h-5 text-emerald-400" />
              ) : (
                <AlertCircle className="w-5 h-5 text-rose-400" />
              )}
              <div>
                <p className="text-xs font-semibold text-slate-300">Spring Boot Actuator Health</p>
                <p className="text-xs text-slate-400">Endpoint: /actuator/health</p>
              </div>
            </div>

            <div
              className={`px-3 py-1 rounded-full text-xs font-mono font-bold ${
                health?.status === 'UP'
                  ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/30'
                  : 'bg-rose-500/10 text-rose-400 border border-rose-500/30'
              }`}
            >
              {isLoadingHealth ? 'Checking...' : health?.status || 'DOWN'}
            </div>
          </div>
        </div>
      </Card>
    </div>
  );
};
