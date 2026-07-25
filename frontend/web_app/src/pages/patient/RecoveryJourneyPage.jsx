import React from 'react';
import { useAuthStore } from '../../store/authStore';
import { Card, Badge } from '../../components/ui/BaseUI';
import { getRecoveryDay, formatDate } from '../../utils/algorithmUtils';
import { motion } from 'framer-motion';
import { CheckCircle2, Circle, Flag, Star, Trophy, Calendar } from 'lucide-react';

const RecoveryJourneyPage = () => {
  const { user } = useAuthStore();
  const recoveryDay = getRecoveryDay(user?.surgeryDate);

  const milestones = [
    { day: 1, title: 'Surgery Completed', desc: 'Starting your recovery journey', icon: Flag, completed: true },
    { day: 3, title: 'First Phase Done', desc: 'Moving past initial acute recovery', icon: Star, completed: recoveryDay > 3 },
    { day: 7, title: 'Week 1 Milestone', desc: 'Consistency is paying off', icon: Trophy, completed: recoveryDay > 7 },
    { day: 14, title: 'Halfway Point', desc: 'Strength and mobility improving', icon: CheckCircle2, completed: recoveryDay > 14 },
    { day: 28, title: 'Recovery Complete', desc: 'Full mobility reached', icon: Trophy, completed: recoveryDay > 28 },
  ];

  return (
    <div className="max-w-4xl mx-auto space-y-12 pb-20">
      <header className="text-center">
        <h1 className="text-4xl font-display font-bold text-text-primary mb-3">Recovery Journey</h1>
        <p className="text-text-secondary">Tracking your path back to full health</p>
      </header>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-8 mb-12">
        <Card className="text-center bg-primary text-white border-none">
          <p className="text-xs uppercase tracking-widest opacity-80 mb-1">Current Day</p>
          <p className="text-5xl font-bold">{recoveryDay}</p>
        </Card>
        <Card className="text-center">
          <p className="text-xs uppercase tracking-widest text-text-secondary mb-1">Surgery Date</p>
          <p className="text-2xl font-bold text-text-primary">{formatDate(user?.surgeryDate)}</p>
        </Card>
        <Card className="text-center">
          <p className="text-xs uppercase tracking-widest text-text-secondary mb-1">Overall Progress</p>
          <p className="text-2xl font-bold text-text-primary">{(Math.min(recoveryDay / 28, 1) * 100).toFixed(0)}%</p>
        </Card>
      </div>

      <div className="relative">
        {/* Timeline line */}
        <div className="absolute left-6 md:left-1/2 top-0 bottom-0 w-1 bg-gray-100 -translate-x-1/2 rounded-full" />

        <div className="space-y-16">
          {milestones.map((ms, i) => (
            <motion.div 
              key={i}
              initial={{ opacity: 0, y: 20 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              className={`flex items-center gap-8 relative ${i % 2 === 0 ? 'md:flex-row' : 'md:flex-row-reverse'}`}
            >
              <div className="flex-1 hidden md:block" />
              
              <div className={`w-12 h-12 rounded-full flex items-center justify-center z-10 clinical-shadow transition-colors duration-500 ${
                ms.completed ? 'bg-primary text-white' : 'bg-white text-gray-300 border-4 border-gray-100'
              }`}>
                <ms.icon size={24} />
              </div>

              <Card className="flex-1 relative group">
                <div className={`absolute top-0 bottom-0 w-2 left-0 rounded-l-xl ${ms.completed ? 'bg-primary' : 'bg-gray-200'}`} />
                <div className="flex justify-between items-start mb-2">
                  <h3 className={`font-bold text-lg ${ms.completed ? 'text-primary-dark' : 'text-text-secondary'}`}>
                    {ms.title}
                  </h3>
                  <Badge variant={ms.completed ? 'teal' : 'gray'}>Day {ms.day}</Badge>
                </div>
                <p className="text-sm text-text-secondary leading-relaxed">{ms.desc}</p>
                {ms.completed && (
                  <div className="mt-4 flex items-center gap-2 text-success text-xs font-bold uppercase tracking-wider">
                    <CheckCircle2 size={14} />
                    Achieved
                  </div>
                )}
              </Card>
            </motion.div>
          ))}
        </div>
      </div>

      <Card className="bg-gray-900 text-white p-12 text-center overflow-hidden relative">
        <div className="absolute top-0 right-0 w-64 h-64 bg-primary/20 rounded-full -translate-y-1/2 translate-x-1/2 blur-3xl" />
        <div className="relative z-10">
          <h2 className="text-2xl font-display font-bold mb-4">You're doing great!</h2>
          <p className="text-gray-400 max-w-lg mx-auto mb-8">
            Every day you complete your exercises, you're building a stronger foundation for a full recovery.
          </p>
          <div className="flex justify-center gap-8">
            <div className="text-center">
              <p className="text-3xl font-bold text-primary">12</p>
              <p className="text-xs text-gray-500 uppercase mt-1">Days Streak</p>
            </div>
            <div className="text-center border-x border-gray-800 px-8">
              <p className="text-3xl font-bold text-primary">85%</p>
              <p className="text-xs text-gray-500 uppercase mt-1">Consistency</p>
            </div>
            <div className="text-center">
              <p className="text-3xl font-bold text-primary">0</p>
              <p className="text-xs text-gray-500 uppercase mt-1">Missed Days</p>
            </div>
          </div>
        </div>
      </Card>
    </div>
  );
};

export default RecoveryJourneyPage;
