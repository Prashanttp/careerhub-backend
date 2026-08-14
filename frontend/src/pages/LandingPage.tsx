import React from 'react';
import { Link } from 'react-router-dom';
import {
  Sparkles,
  ArrowRight,
  CheckCircle,
  Zap,
  Target,
  FileText,
  Wand2,
  Kanban,
  Award,
  ShieldCheck,
  ChevronRight,
} from 'lucide-react';
import { Button } from '../components/common/Button';

export const LandingPage: React.FC = () => {
  return (
    <div className="relative overflow-hidden">
      {/* Background glow graphics */}
      <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[600px] h-[600px] bg-indigo-600/15 rounded-full blur-[140px] pointer-events-none" />
      <div className="absolute top-2/3 right-10 w-[400px] h-[400px] bg-violet-600/15 rounded-full blur-[120px] pointer-events-none" />

      {/* Hero Section */}
      <section className="pt-20 pb-24 px-6 text-center max-w-5xl mx-auto relative z-10">
        <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-indigo-500/10 border border-indigo-500/30 text-indigo-300 text-xs font-semibold tracking-wide mb-8 animate-in fade-in slide-in-from-top-4 duration-500">
          <Sparkles className="w-3.5 h-3.5 text-indigo-400" />
          <span>AI-Powered Career & Resume Automation</span>
        </div>

        <h1 className="text-4xl sm:text-6xl lg:text-7xl font-extrabold tracking-tight text-white mb-6 font-heading leading-tight">
          Land 3x More Interviews With <br className="hidden sm:inline" />
          <span className="gradient-text">AI Resume Tailoring</span> & Tracking
        </h1>

        <p className="text-lg sm:text-xl text-slate-300 max-w-3xl mx-auto mb-10 leading-relaxed">
          CareerHub analyzes job descriptions, optimizes your ATS keyword match, builds modern PDF resumes, and automatically tracks your job applications end-to-end.
        </p>

        <div className="flex flex-col sm:flex-row items-center justify-center gap-4 mb-16">
          <Link to="/register">
            <Button size="lg" variant="primary" rightIcon={<ArrowRight className="w-5 h-5" />}>
              Build Free Resume Now
            </Button>
          </Link>
          <Link to="/login">
            <Button size="lg" variant="outline">
              Sign In to Your Hub
            </Button>
          </Link>
        </div>

        {/* Hero Features Grid */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 pt-8 border-t border-slate-800/80">
          <div className="p-4 rounded-xl glass-card text-left">
            <div className="text-2xl font-extrabold text-indigo-400 font-heading">98.4%</div>
            <div className="text-xs text-slate-400 mt-1">ATS Pass Rate</div>
          </div>
          <div className="p-4 rounded-xl glass-card text-left">
            <div className="text-2xl font-extrabold text-violet-400 font-heading">&lt; 30s</div>
            <div className="text-xs text-slate-400 mt-1">AI Tailoring Speed</div>
          </div>
          <div className="p-4 rounded-xl glass-card text-left">
            <div className="text-2xl font-extrabold text-emerald-400 font-heading">1-Click</div>
            <div className="text-xs text-slate-400 mt-1">PDF Export</div>
          </div>
          <div className="p-4 rounded-xl glass-card text-left">
            <div className="text-2xl font-extrabold text-amber-400 font-heading">Kanban</div>
            <div className="text-xs text-slate-400 mt-1">Application Pipeline</div>
          </div>
        </div>
      </section>

      {/* Features Showcase Section */}
      <section id="features" className="py-20 px-6 max-w-7xl mx-auto relative z-10">
        <div className="text-center max-w-2xl mx-auto mb-16">
          <h2 className="text-3xl sm:text-4xl font-bold text-white font-heading">
            Everything You Need to Win Your Next Role
          </h2>
          <p className="text-slate-400 mt-3">
            An end-to-end suite of intelligent tools built specifically for modern job seekers.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          {/* Card 1 */}
          <div className="glass-card glass-card-hover p-8 rounded-2xl border border-slate-800 flex flex-col justify-between">
            <div>
              <div className="w-12 h-12 rounded-xl bg-indigo-500/10 border border-indigo-500/20 flex items-center justify-center text-indigo-400 mb-6">
                <Wand2 className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold text-white mb-3">AI Resume Tailoring</h3>
              <p className="text-sm text-slate-400 leading-relaxed">
                Paste any job description and let our Gemini-powered engine highlight key missing skills, rewrite bullet points, and craft custom summaries.
              </p>
            </div>
            <div className="mt-6 pt-4 border-t border-slate-800 text-xs font-semibold text-indigo-400 flex items-center gap-1">
              Explore Tailoring <ChevronRight className="w-4 h-4" />
            </div>
          </div>

          {/* Card 2 */}
          <div className="glass-card glass-card-hover p-8 rounded-2xl border border-slate-800 flex flex-col justify-between">
            <div>
              <div className="w-12 h-12 rounded-xl bg-violet-500/10 border border-violet-500/20 flex items-center justify-center text-violet-400 mb-6">
                <Target className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold text-white mb-3">ATS Score Analyzer</h3>
              <p className="text-sm text-slate-400 leading-relaxed">
                Instant keyword match breakdown. Get actionable score insights, keyword gaps, and formatting suggestions before submitting your application.
              </p>
            </div>
            <div className="mt-6 pt-4 border-t border-slate-800 text-xs font-semibold text-violet-400 flex items-center gap-1">
              Test ATS Analyzer <ChevronRight className="w-4 h-4" />
            </div>
          </div>

          {/* Card 3 */}
          <div className="glass-card glass-card-hover p-8 rounded-2xl border border-slate-800 flex flex-col justify-between">
            <div>
              <div className="w-12 h-12 rounded-xl bg-emerald-500/10 border border-emerald-500/20 flex items-center justify-center text-emerald-400 mb-6">
                <Kanban className="w-6 h-6" />
              </div>
              <h3 className="text-xl font-bold text-white mb-3">Application Tracker</h3>
              <p className="text-sm text-slate-400 leading-relaxed">
                Keep every opportunity organized with status updates (Applied, Interviewing, Offered), notes, dates, and live salary tracking.
              </p>
            </div>
            <div className="mt-6 pt-4 border-t border-slate-800 text-xs font-semibold text-emerald-400 flex items-center gap-1">
              View Application Tracker <ChevronRight className="w-4 h-4" />
            </div>
          </div>
        </div>
      </section>

      {/* CTA Banner */}
      <section className="py-16 px-6 max-w-5xl mx-auto my-12">
        <div className="glass-panel p-10 sm:p-14 rounded-3xl border border-indigo-500/30 text-center relative overflow-hidden">
          <div className="absolute -right-10 -bottom-10 w-60 h-60 bg-indigo-500/20 rounded-full blur-3xl" />
          <h2 className="text-3xl sm:text-4xl font-extrabold text-white mb-4 font-heading">
            Ready to Take Control of Your Career?
          </h2>
          <p className="text-slate-300 max-w-xl mx-auto mb-8 text-sm sm:text-base">
            Create your account in 30 seconds and start generating ATS-optimized resumes immediately.
          </p>
          <Link to="/register">
            <Button size="lg" variant="primary">
              Create Your Free Account
            </Button>
          </Link>
        </div>
      </section>
    </div>
  );
};
