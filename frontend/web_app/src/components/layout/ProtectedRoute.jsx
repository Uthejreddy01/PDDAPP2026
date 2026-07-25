import React from 'react';
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';

export const ProtectedRoute = ({ role, requireOnboarding = true }) => {
  const { user, token } = useAuthStore();
  const location = useLocation();

  if (!token || !user) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  if (role && user.role !== role) {
    return <Navigate to={`/${user.role}/dashboard`} replace />;
  }

  if (requireOnboarding && user.role === 'patient' && !user.isOnboarded && !location.pathname.includes('/onboarding')) {
    return <Navigate to="/onboarding/details" replace />;
  }

  return <Outlet />;
};
