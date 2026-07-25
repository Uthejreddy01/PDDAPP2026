import React from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { motion } from 'framer-motion';

const steps = [
  { path: '/onboarding/details', label: 'Details' },
  { path: '/onboarding/surgery-date', label: 'Surgery' },
  { path: '/onboarding/link-doctor', label: 'Connect' },
  { path: '/onboarding/notifications', label: 'Notifications' },
];

const OnboardingLayout = () => {
  const location = useLocation();
  const currentStepIdx = steps.findIndex(s => s.path === location.pathname);

  return (
    <div className="min-h-screen bg-background flex flex-col items-center py-12 px-6">
      <div className="max-w-2xl w-full">
        {/* Step Indicator */}
        <div className="flex items-center justify-center gap-4 mb-12">
          {steps.map((step, idx) => (
            <React.Fragment key={step.path}>
              <div className="flex flex-col items-center gap-2">
                <div 
                  className={`w-10 h-10 rounded-full flex items-center justify-center font-bold transition-all duration-500 border-2 ${
                    idx <= currentStepIdx 
                    ? 'bg-primary border-primary text-white' 
                    : 'bg-white border-gray-200 text-text-secondary'
                  }`}
                >
                  {idx + 1}
                </div>
                <span className={`text-[10px] uppercase tracking-widest font-bold ${
                  idx <= currentStepIdx ? 'text-primary' : 'text-text-secondary'
                }`}>
                  {step.label}
                </span>
              </div>
              {idx < steps.length - 1 && (
                <div className={`w-16 h-0.5 mt-[-20px] transition-all duration-500 ${
                  idx < currentStepIdx ? 'bg-primary' : 'bg-gray-200'
                }`} />
              )}
            </React.Fragment>
          ))}
        </div>

        <motion.div
          key={location.pathname}
          initial={{ opacity: 0, x: 20 }}
          animate={{ opacity: 1, x: 0 }}
          exit={{ opacity: 0, x: -20 }}
          transition={{ duration: 0.4 }}
        >
          <Outlet />
        </motion.div>
      </div>
    </div>
  );
};

export default OnboardingLayout;
