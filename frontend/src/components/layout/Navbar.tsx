import React, { useState, useEffect } from 'react';
import { Menu, Bell, Search, Activity, User, ShieldCheck } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { healthApi } from '../../api/health';
import { Link } from 'react-router-dom';

interface NavbarProps {
  onOpenSidebar: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({ onOpenSidebar }) => {
  const { user } = useAuth();
  const [healthStatus, setHealthStatus] = useState<'UP' | 'DOWN' | 'CHECKING'>('CHECKING');

  useEffect(() => {
    healthApi
      .checkHealth()
      .then((res) => {
        setHealthStatus(res.status === 'UP' ? 'UP' : 'DOWN');
      })
      .catch(() => {
        setHealthStatus('DOWN');
      });
  }, []);

  return (
    <header className="sticky top-0 z-30 h-16 glass-panel border-b border-slate-800 flex items-center justify-between px-4 sm:px-6">
      <div className="flex items-center gap-4">
        <button
          onClick={onOpenSidebar}
          className="p-2 rounded-xl text-slate-400 hover:text-white hover:bg-slate-800 md:hidden"
          aria-label="Open navigation menu"
        >
          <Menu className="w-5 h-5" />
        </button>

        <div className="relative hidden sm:block w-64 md:w-80">
          <Search className="w-4 h-4 absolute left-3.5 top-1/2 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            placeholder="Search resumes, jobs, tools..."
            className="w-full bg-slate-900/60 border border-slate-800 rounded-xl pl-10 pr-4 py-1.5 text-xs text-slate-200 placeholder-slate-500 focus:outline-none focus:border-indigo-500/50 focus:ring-1 focus:ring-indigo-500/50 transition-all"
          />
        </div>
      </div>

      <div className="flex items-center gap-3">
        {/* Backend health pill */}
        <div
          className={`flex items-center gap-1.5 px-3 py-1 rounded-full text-[11px] font-mono border ${
            healthStatus === 'UP'
              ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-400'
              : healthStatus === 'DOWN'
              ? 'bg-rose-500/10 border-rose-500/30 text-rose-400'
              : 'bg-slate-800 border-slate-700 text-slate-400'
          }`}
          title={`Backend status: ${healthStatus}`}
        >
          <span
            className={`w-2 h-2 rounded-full ${
              healthStatus === 'UP'
                ? 'bg-emerald-400 animate-pulse'
                : healthStatus === 'DOWN'
                ? 'bg-rose-400'
                : 'bg-slate-400'
            }`}
          />
          <span className="hidden sm:inline">API Status:</span> {healthStatus}
        </div>

        {/* User profile dropdown trigger */}
        <Link
          to="/profile"
          className="flex items-center gap-2 pl-2 pr-3 py-1 rounded-xl bg-slate-900/60 border border-slate-800 hover:border-slate-700 transition-colors"
        >
          <div className="w-7 h-7 rounded-lg gradient-bg-accent flex items-center justify-center text-white text-xs font-bold">
            {user?.firstName?.[0] || 'U'}
          </div>
          <span className="text-xs font-medium text-slate-200 hidden md:inline">
            {user?.firstName}
          </span>
        </Link>
      </div>
    </header>
  );
};
