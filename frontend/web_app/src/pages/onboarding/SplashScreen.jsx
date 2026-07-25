import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Card } from '../../components/ui/BaseUI';
import { Stethoscope, User, Heart, Shield, ChevronRight, Activity } from 'lucide-react';

const SplashScreen = () => {
  const navigate = useNavigate();
  const [selectedRole, setSelectedRole] = useState('patient');

  const roleCards = [
    {
      id: 'patient',
      title: 'Patient',
      subtitle: 'Manage my own recovery',
      icon: User,
      iconBg: 'bg-primary/10',
      iconColor: 'text-primary',
      borderColor: 'border-primary'
    },
    {
      id: 'caretaker',
      title: 'Caretaker',
      subtitle: 'For patients under 15',
      icon: Heart,
      iconBg: 'bg-danger/10',
      iconColor: 'text-danger',
      borderColor: 'border-danger'
    },
    {
      id: 'doctor',
      title: 'Doctor',
      subtitle: 'Monitor patient progress',
      icon: Shield,
      iconBg: 'bg-doctor/10',
      iconColor: 'text-doctor',
      borderColor: 'border-doctor'
    }
  ];

  const handleRoleSelect = (roleId) => {
    setSelectedRole(roleId);
  };

  const handleLoginClick = () => {
    navigate(`/login/${selectedRole}`);
  };

  return (
    <div className="min-h-screen flex flex-col justify-between bg-background p-6">
      <div className="flex-1 flex flex-col items-center justify-center max-w-md mx-auto w-full">
        {/* Logo */}
        <motion.div
          initial={{ scale: 0.8, opacity: 0 }}
          animate={{ scale: 1, opacity: 1 }}
          transition={{ duration: 0.5 }}
          className="w-24 h-24 bg-primary/10 rounded-3xl flex items-center justify-center mb-4 clinical-shadow"
        >
          <Activity size={50} className="text-primary" />
        </motion.div>

        <motion.h1
          initial={{ y: 10, opacity: 0 }}
          animate={{ y: 0, opacity: 1 }}
          transition={{ delay: 0.1 }}
          className="text-3xl font-display font-bold text-text-primary text-center"
        >
          OralRehab
        </motion.h1>
        
        <motion.p
          initial={{ y: 10, opacity: 0 }}
          animate={{ y: 0, opacity: 1 }}
          transition={{ delay: 0.2 }}
          className="text-text-secondary text-center mt-1 mb-12"
        >
          Your guided recovery companion
        </motion.p>

        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.3 }}
          className="w-full space-y-4"
        >
          <p className="text-xs font-bold text-text-secondary uppercase tracking-widest text-center mb-2">
            Continue As
          </p>

          {roleCards.map((card) => {
            const isSelected = selectedRole === card.id;
            const Icon = card.icon;
            return (
              <div
                key={card.id}
                onClick={() => handleRoleSelect(card.id)}
                className={`w-full flex items-center justify-between p-4 bg-surface rounded-xl border-2 cursor-pointer transition-all duration-300 clinical-shadow hover:-translate-y-0.5 ${
                  isSelected ? `${card.borderColor} ring-2 ring-offset-2 ring-primary/20` : 'border-gray-100'
                }`}
              >
                <div className="flex items-center gap-4">
                  <div className={`w-12 h-12 rounded-xl flex items-center justify-center ${card.iconBg} ${card.iconColor}`}>
                    <Icon size={24} />
                  </div>
                  <div>
                    <h3 className="font-bold text-text-primary text-base">{card.title}</h3>
                    <p className="text-xs text-text-secondary">{card.subtitle}</p>
                  </div>
                </div>
                <ChevronRight size={20} className={isSelected ? card.iconColor : 'text-gray-300'} />
              </div>
            );
          })}
        </motion.div>

        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ delay: 0.4 }}
          className="mt-8 text-center"
        >
          <span className="text-sm text-text-secondary">Already have an account? </span>
          <button
            onClick={handleLoginClick}
            className="text-sm text-primary font-bold hover:underline"
          >
            Log in
          </button>
        </motion.div>
      </div>

      {/* Footer */}
      <div className="text-center pt-8 border-t border-gray-100/50">
        <div className="flex items-center justify-center gap-1.5 text-text-secondary text-xs font-bold">
          <Activity size={14} className="text-gray-400" />
          <span>OralRehab</span>
        </div>
        <p className="text-[10px] text-text-secondary mt-1">
          © 2026 OralRehab Clinical Systems
        </p>
      </div>
    </div>
  );
};

export default SplashScreen;
