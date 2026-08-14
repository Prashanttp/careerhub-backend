import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { PublicLayout } from '../components/layout/PublicLayout';
import { AppLayout } from '../components/layout/AppLayout';
import { ProtectedRoute } from './ProtectedRoute';

import { LandingPage } from '../pages/LandingPage';
import { LoginPage } from '../pages/LoginPage';
import { RegisterPage } from '../pages/RegisterPage';
import { DashboardPage } from '../pages/DashboardPage';
import { ResumesPage } from '../pages/ResumesPage';
import { ResumeBuilderPage } from '../pages/ResumeBuilderPage';
import { AiTailorPage } from '../pages/AiTailorPage';
import { AtsAnalyzerPage } from '../pages/AtsAnalyzerPage';
import { CoverLetterPage } from '../pages/CoverLetterPage';
import { JobsPage } from '../pages/JobsPage';
import { ApplicationTrackerPage } from '../pages/ApplicationTrackerPage';
import { TemplatesPage } from '../pages/TemplatesPage';
import { ProfilePage } from '../pages/ProfilePage';

export const AppRouter: React.FC = () => {
  return (
    <BrowserRouter>
      <Routes>
        {/* Public Marketing Routes */}
        <Route element={<PublicLayout />}>
          <Route path="/" element={<LandingPage />} />
        </Route>

        {/* Auth Routes */}
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        {/* Protected Dashboard Routes */}
        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/resumes" element={<ResumesPage />} />
            <Route path="/resumes/builder/:id?" element={<ResumeBuilderPage />} />
            <Route path="/ai/tailor" element={<AiTailorPage />} />
            <Route path="/ai/ats" element={<AtsAnalyzerPage />} />
            <Route path="/cover-letters" element={<CoverLetterPage />} />
            <Route path="/jobs" element={<JobsPage />} />
            <Route path="/applications" element={<ApplicationTrackerPage />} />
            <Route path="/templates" element={<TemplatesPage />} />
            <Route path="/profile" element={<ProfilePage />} />
          </Route>
        </Route>

        {/* Catch-all fallback */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
};
