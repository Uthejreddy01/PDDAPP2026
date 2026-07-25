import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { ProtectedRoute } from '../components/layout/ProtectedRoute';
import { AppShell } from '../components/layout/AppShell';

// Lazy load pages for performance
const LoginPage = React.lazy(() => import('../pages/auth/LoginPage'));
const RegisterPage = React.lazy(() => import('../pages/auth/RegisterPage'));
const ForgotPasswordPage = React.lazy(() => import('../pages/auth/ForgotPasswordPage'));

// Onboarding
const OnboardingLayout = React.lazy(() => import('../pages/onboarding/OnboardingLayout'));
const PatientDetailsPage = React.lazy(() => import('../pages/onboarding/PatientDetailsPage'));
const SurgeryDatePage = React.lazy(() => import('../pages/onboarding/SurgeryDatePage'));
const DoctorInvitePage = React.lazy(() => import('../pages/onboarding/DoctorInvitePage'));
const NotificationPermPage = React.lazy(() => import('../pages/onboarding/NotificationPermPage'));
const SplashScreen = React.lazy(() => import('../pages/onboarding/SplashScreen'));

// Patient
const PatientHomePage = React.lazy(() => import('../pages/patient/PatientHomePage'));
const PlanPreviewPage = React.lazy(() => import('../pages/patient/PlanPreviewPage'));
const ExerciseSessionPage = React.lazy(() => import('../pages/patient/ExerciseSessionPage'));
const PostExerciseLogPage = React.lazy(() => import('../pages/patient/PostExerciseLogPage'));
const DailySummaryPage = React.lazy(() => import('../pages/patient/DailySummaryPage'));
const CalendarPage = React.lazy(() => import('../pages/patient/CalendarPage'));
const RecoveryJourneyPage = React.lazy(() => import('../pages/patient/RecoveryJourneyPage'));
const RecoveryTrackerPage = React.lazy(() => import('../pages/patient/RecoveryTrackerPage'));

// Doctor
const DoctorDashboardPage = React.lazy(() => import('../pages/doctor/DoctorDashboardPage'));
const PatientListPage = React.lazy(() => import('../pages/doctor/PatientListPage'));
const PatientDetailPage = React.lazy(() => import('../pages/doctor/PatientDetailPage'));
const StudyComparisonPage = React.lazy(() => import('../pages/doctor/StudyComparisonPage'));
const AlertsPage = React.lazy(() => import('../pages/doctor/AlertsPage'));
const AlgorithmDebugPage = React.lazy(() => import('../pages/doctor/AlgorithmDebugPage'));
const IntensityOverridePage = React.lazy(() => import('../pages/doctor/IntensityOverridePage'));
const SendRecommendationPage = React.lazy(() => import('../pages/doctor/SendRecommendationPage'));

const ExportReportPage = React.lazy(() => import('../pages/doctor/ExportReportPage'));
const PainAdherenceChartPage = React.lazy(() => import('../pages/doctor/PainAdherenceChartPage'));

// Caretaker
const CaretakerHomePage = React.lazy(() => import('../pages/caretaker/CaretakerHomePage'));
const ProxyConfirmPage = React.lazy(() => import('../pages/caretaker/ProxyConfirmPage'));

// Shared
const InboxPage = React.lazy(() => import('../pages/shared/InboxPage'));
const MessageDetailPage = React.lazy(() => import('../pages/shared/MessageDetailPage'));
const ProfileSettingsPage = React.lazy(() => import('../pages/shared/ProfileSettingsPage'));
const HelpAboutPage = React.lazy(() => import('../pages/shared/HelpAboutPage'));

export const AppRouter = () => {
  return (
    <React.Suspense fallback={<div className="h-screen w-full flex items-center justify-center bg-background text-primary font-bold">Loading OralRehab...</div>}>
      <Routes>
        {/* Public / Landing */}
        <Route path="/" element={<SplashScreen />} />
        <Route path="/splash" element={<SplashScreen />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/login/:role" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
        <Route path="/forgot_password" element={<ForgotPasswordPage />} />

        {/* Onboarding */}
        <Route element={<ProtectedRoute role="patient" requireOnboarding={false} />}>
          <Route element={<OnboardingLayout />}>
            <Route path="/onboarding/details" element={<PatientDetailsPage />} />
            <Route path="/onboarding/surgery-date" element={<SurgeryDatePage />} />
            <Route path="/onboarding/surgery_date" element={<SurgeryDatePage />} />
            <Route path="/onboarding/link-doctor" element={<DoctorInvitePage />} />
            <Route path="/onboarding/doctor_invite" element={<DoctorInvitePage />} />
            <Route path="/onboarding/notifications" element={<NotificationPermPage />} />
          </Route>
        </Route>

        {/* Patient Only */}
        <Route element={<ProtectedRoute role="patient" />}>
          <Route element={<AppShell />}>
            <Route path="/patient/dashboard" element={<PatientHomePage />} />
            <Route path="/patient/home" element={<PatientHomePage />} />
            <Route path="/patient/plan" element={<PlanPreviewPage />} />
            <Route path="/patient/plan_preview" element={<PlanPreviewPage />} />
            <Route path="/patient/journey" element={<RecoveryJourneyPage />} />
            <Route path="/patient/recovery_journey" element={<RecoveryJourneyPage />} />
            <Route path="/patient/log" element={<PostExerciseLogPage />} />
            <Route path="/patient/log/:role" element={<PostExerciseLogPage />} />
            <Route path="/patient/summary" element={<DailySummaryPage />} />
            <Route path="/patient/summary/:role" element={<DailySummaryPage />} />
          </Route>
        </Route>

        {/* Doctor */}
        <Route element={<ProtectedRoute role="doctor" />}>
          <Route element={<AppShell />}>
            <Route path="/doctor/dashboard" element={<DoctorDashboardPage />} />
            <Route path="/doctor/patients" element={<PatientListPage />} />
            <Route path="/doctor/patients/:patientId" element={<PatientDetailPage />} />
            <Route path="/doctor/patient/:patientId" element={<PatientDetailPage />} />
            <Route path="/doctor/patients/:patientId/debug" element={<AlgorithmDebugPage />} />
            <Route path="/doctor/debug/:patientId" element={<AlgorithmDebugPage />} />
            <Route path="/doctor/patients/:patientId/override" element={<IntensityOverridePage />} />
            <Route path="/doctor/override/:patientId" element={<IntensityOverridePage />} />
            <Route path="/doctor/patients/:patientId/recommend" element={<SendRecommendationPage />} />
            <Route path="/doctor/message/:patientId" element={<SendRecommendationPage />} />
            <Route path="/doctor/patients/:patientId/chart" element={<PainAdherenceChartPage />} />
            <Route path="/doctor/chart/:patientId" element={<PainAdherenceChartPage />} />
            <Route path="/doctor/patients/:patientId/export" element={<ExportReportPage />} />
            <Route path="/doctor/export/:patientId" element={<ExportReportPage />} />
            <Route path="/doctor/study" element={<StudyComparisonPage />} />
            <Route path="/doctor/alerts" element={<AlertsPage />} />
          </Route>
        </Route>

        {/* Caretaker */}
        <Route element={<ProtectedRoute role="caretaker" />}>
          <Route element={<AppShell />}>
            <Route path="/caretaker/dashboard" element={<CaretakerHomePage />} />
            <Route path="/caretaker/home" element={<CaretakerHomePage />} />
            <Route path="/caretaker/proxy-log" element={<ProxyConfirmPage />} />
            <Route path="/caretaker/confirm" element={<ProxyConfirmPage />} />
          </Route>
        </Route>

        {/* Shared (AppShell wrapper) */}
        <Route element={<ProtectedRoute />}>
          <Route element={<AppShell />}>
            <Route path="/inbox" element={<InboxPage />} />
            <Route path="/shared/inbox/:role" element={<InboxPage />} />
            <Route path="/inbox/:messageId" element={<MessageDetailPage />} />
            <Route path="/shared/message/:messageId" element={<MessageDetailPage />} />
            <Route path="/settings/profile" element={<ProfileSettingsPage />} />
            <Route path="/shared/settings/:role" element={<ProfileSettingsPage />} />
            <Route path="/help" element={<HelpAboutPage />} />
            <Route path="/shared/help/:role" element={<HelpAboutPage />} />
            <Route path="/patient/calendar" element={<CalendarPage />} />
            <Route path="/patient/calendar/:role" element={<CalendarPage />} />
            <Route path="/patient/charts" element={<RecoveryTrackerPage />} />
            <Route path="/patient/pain_trend/:role" element={<RecoveryTrackerPage />} />
          </Route>
        </Route>

        {/* Shared (No AppShell wrapper) */}
        <Route element={<ProtectedRoute />}>
          <Route path="/patient/exercise/:exerciseId" element={<ExerciseSessionPage />} />
          <Route path="/patient/exercise/:role/:exerciseId/:reps/:holdTime" element={<ExerciseSessionPage />} />
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </React.Suspense>
  );
};

