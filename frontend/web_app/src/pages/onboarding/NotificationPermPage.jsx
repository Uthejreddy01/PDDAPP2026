import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Button, Card } from '../../components/ui/BaseUI';
import { useAuthStore } from '../../store/authStore';
import { userApi } from '../../api/user.api';
import { Bell, Clock, MessageSquare, Check, ShieldAlert } from 'lucide-react';
import { motion } from 'framer-motion';

const NotificationPermPage = () => {
  const navigate = useNavigate();
  const updateUser = useAuthStore((s) => s.updateUser);

  const handleComplete = () => {
    userApi.updateProfile({ isOnboarded: true }).then((updatedUser) => {
      updateUser(updatedUser);
      navigate('/patient/dashboard');
    });
  };

  const notificationTypes = [
    {
      title: 'Daily reminder',
      subtitle: "We'll remind you when it's time for your exercises",
      icon: Clock,
    },
    {
      title: 'Missed session',
      subtitle: 'Get a nudge if you miss a session',
      icon: Bell,
    },
    {
      title: 'Doctor messages',
      subtitle: 'Receive updates from your doctor',
      icon: MessageSquare,
    },
  ];

  return (
    <div className="space-y-8 max-w-xl mx-auto">
      <div className="text-center space-y-2">
        {/* Illustration */}
        <div className="relative w-40 h-40 bg-accent-blue/10 rounded-3xl flex items-center justify-center mx-auto mb-6">
          <Bell size={64} className="text-primary-dark" />
          <div className="absolute bottom-2 right-2 w-8 h-8 bg-primary rounded-full border-4 border-white flex items-center justify-center text-white">
            <Check size={16} strokeWidth={3} />
          </div>
        </div>

        <h1 className="text-3xl font-display font-bold text-text-primary">Stay on Track</h1>
        <p className="text-text-secondary max-w-sm mx-auto">
          Receive important updates and reminders to help your recovery progress.
        </p>
      </div>

      <div className="space-y-4">
        {notificationTypes.map((item, idx) => {
          const Icon = item.icon;
          return (
            <Card key={idx} className="p-4 bg-accent-blue/5 border border-gray-100 flex items-center gap-4">
              <div className="w-10 h-10 rounded-lg bg-surface flex items-center justify-center border border-gray-100 text-primary">
                <Icon size={20} />
              </div>
              <div className="flex-1">
                <h3 className="font-bold text-sm text-text-primary">{item.title}</h3>
                <p className="text-xs text-text-secondary leading-normal">{item.subtitle}</p>
              </div>
            </Card>
          );
        })}
      </div>

      <div className="space-y-3 pt-4">
        <Button onClick={handleComplete} className="w-full h-14 text-base font-bold">
          Allow Notifications
        </Button>
        <button 
          onClick={handleComplete}
          className="w-full py-2.5 text-sm text-primary font-bold hover:underline transition-all block text-center"
        >
          Not now
        </button>
      </div>
    </div>
  );
};

export default NotificationPermPage;
