import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { motion, AnimatePresence } from 'framer-motion';
import { exerciseApi } from '../../api/exercise.api';
import { useAuthStore } from '../../store/authStore';
import { Button } from '../../components/ui/BaseUI';
import { getRecoveryDay, getStaticIntensity, getDynamicIntensity } from '../../utils/algorithmUtils';
import { ChevronLeft, ChevronRight, X, Info, CheckCircle2 } from 'lucide-react';

import { userApi } from '../../api/user.api';

const ExerciseSessionPage = () => {
  const { exerciseId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [currentIdx, setCurrentIdx] = useState(0);
  const [repCount, setRepCount] = useState(0);
  const [isHolding, setIsHolding] = useState(false);
  const [holdTime, setHoldTime] = useState(0);

  const { data: patient } = useQuery({
    queryKey: ['linked-patient', user?.linkedPatientId],
    queryFn: () => userApi.getUser(user?.linkedPatientId),
    enabled: user?.role === 'caretaker' && !!user?.linkedPatientId,
  });

  const activeUser = user?.role === 'caretaker' ? patient : user;

  const recoveryDay = getRecoveryDay(activeUser?.surgeryDate);
  const intensity = activeUser?.algorithmMode === 'static' 
    ? getStaticIntensity(recoveryDay) 
    : (activeUser?.assignedReps && activeUser?.assignedReps > 0
        ? {
            level: activeUser?.assignedIntensityLevel || 'easy',
            reps: activeUser?.assignedReps,
            sets: activeUser?.assignedSets || 1,
            holdSec: activeUser?.assignedHoldSec || 2
          }
        : getDynamicIntensity(3, 100, 'stable', recoveryDay)
      );

  const { data: exercises } = useQuery({
    queryKey: ['exercises'],
    queryFn: exerciseApi.getAll,
  });

  const currentExercise = exercises?.[currentIdx];
  const totalExercises = exercises?.length || 0;

  useEffect(() => {
    let timer;
    if (isHolding) {
      timer = setInterval(() => {
        setHoldTime(prev => {
          if (prev >= intensity.holdSec) {
            setIsHolding(false);
            setRepCount(r => r + 1);
            return 0;
          }
          return prev + 0.1;
        });
      }, 100);
    }
    return () => clearInterval(timer);
  }, [isHolding, intensity.holdSec]);

  const handleNext = () => {
    if (currentIdx < totalExercises - 1) {
      setCurrentIdx(currentIdx + 1);
      setRepCount(0);
    } else {
      navigate('/patient/log');
    }
  };

  if (!currentExercise) return null;

  return (
    <div className="fixed inset-0 bg-white z-[100] flex flex-col">
      <nav className="h-16 border-b border-gray-100 flex items-center justify-between px-6">
        <button onClick={() => navigate(user?.role === 'caretaker' ? '/caretaker/dashboard' : '/patient/dashboard')} className="p-2 hover:bg-gray-100 rounded-full">
          <X size={24} className="text-text-secondary" />
        </button>
        <div className="flex-1 text-center">
          <p className="text-sm font-bold text-text-primary">
            Exercise {currentIdx + 1} of {totalExercises}
          </p>
          <div className="w-48 h-1 bg-gray-100 mx-auto mt-1 rounded-full overflow-hidden">
            <motion.div 
              className="h-full bg-primary" 
              animate={{ width: `${((currentIdx + 1) / totalExercises) * 100}%` }}
            />
          </div>
        </div>
        <div className="w-10" />
      </nav>

      <main className="flex-1 flex flex-col md:flex-row p-6 gap-8 overflow-y-auto">
        <div className="flex-1 flex flex-col justify-center max-w-2xl mx-auto w-full">
          <motion.div
            key={currentExercise.id}
            initial={{ opacity: 0, x: 20 }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: -20 }}
            className="space-y-6"
          >
            <div className="aspect-video bg-gray-100 rounded-2xl flex items-center justify-center text-gray-400 overflow-hidden relative border border-gray-200">
              {currentExercise.videoUrl ? (
                <iframe 
                  className="w-full h-full"
                  src={currentExercise.videoUrl.replace('watch?v=', 'embed/')} 
                  title="Exercise Video"
                />
              ) : (
                <div className="flex flex-col items-center">
                  <Dumbbell size={48} className="mb-2 opacity-20" />
                  <p>Video demonstration unavailable</p>
                </div>
              )}
            </div>

            <div>
              <h1 className="text-2xl font-display font-bold mb-2">{currentExercise.name}</h1>
              <p className="text-text-secondary leading-relaxed">{currentExercise.description}</p>
            </div>

            <div className="grid grid-cols-3 gap-4 bg-gray-50 p-4 rounded-xl">
              <div className="text-center">
                <p className="text-xs text-text-secondary uppercase">Reps</p>
                <p className="text-lg font-bold">{intensity.reps}</p>
              </div>
              <div className="text-center border-x border-gray-200">
                <p className="text-xs text-text-secondary uppercase">Hold</p>
                <p className="text-lg font-bold">{intensity.holdSec}s</p>
              </div>
              <div className="text-center">
                <p className="text-xs text-text-secondary uppercase">Sets</p>
                <p className="text-lg font-bold">{intensity.sets}</p>
              </div>
            </div>
          </motion.div>
        </div>

        <div className="w-full md:w-96 flex flex-col justify-center items-center gap-8 bg-gray-50 md:bg-transparent rounded-2xl p-8">
          <div className="relative w-64 h-64 flex items-center justify-center">
            <svg className="absolute inset-0 w-full h-full -rotate-90">
              <circle cx="128" cy="128" r="110" className="stroke-gray-100 fill-none stroke-[12]" />
              <motion.circle 
                cx="128" cy="128" r="110" 
                className="stroke-primary fill-none stroke-[12] stroke-linecap-round"
                style={{ pathLength: isHolding ? holdTime / intensity.holdSec : 0 }}
              />
            </svg>
            <div className="text-center">
              <motion.p 
                key={repCount}
                initial={{ scale: 0.8, opacity: 0 }}
                animate={{ scale: 1, opacity: 1 }}
                className="text-6xl font-bold text-text-primary"
              >
                {repCount}
              </motion.p>
              <p className="text-text-secondary uppercase tracking-widest text-sm font-medium mt-1">of {intensity.reps} reps</p>
            </div>
          </div>

          <div className="w-full space-y-4">
            <Button 
              className={`w-full py-6 text-xl h-20 rounded-2xl shadow-xl transition-all ${isHolding ? 'bg-primary-dark' : 'bg-primary'}`}
              onMouseDown={() => !isHolding && repCount < intensity.reps && setIsHolding(true)}
              onMouseUp={() => setIsHolding(false)}
              onTouchStart={() => !isHolding && repCount < intensity.reps && setIsHolding(true)}
              onTouchEnd={() => setIsHolding(false)}
              disabled={repCount >= intensity.reps}
            >
              {isHolding ? 'HOLDING...' : repCount >= intensity.reps ? 'SET COMPLETE' : 'PRESS & HOLD'}
            </Button>
            
            <AnimatePresence>
              {repCount >= intensity.reps && (
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  className="flex flex-col items-center gap-4"
                >
                  <div className="flex items-center gap-2 text-success font-bold">
                    <CheckCircle2 size={20} />
                    <span>Great job!</span>
                  </div>
                  <Button variant="secondary" className="w-full" onClick={handleNext}>
                    {currentIdx === totalExercises - 1 ? 'Finish Session' : 'Next Exercise'}
                  </Button>
                </motion.div>
              )}
            </AnimatePresence>
          </div>
        </div>
      </main>
    </div>
  );
};

const Dumbbell = ({ size, className }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className={className}>
    <path d="m6.5 6.5 11 11" /><path d="m10 10 4 4" /><path d="m3 7 4-4" /><path d="m15 19 4-4" /><path d="m3 3 4 4" /><path d="m17 17 4 4" /><path d="m2 4 5 5" /><path d="m15 17 5 5" /><path d="M18 2h2v2" /><path d="M22 6h-2V4" /><path d="M2 18h2v2" /><path d="M6 22h-2v-2" />
  </svg>
);

export default ExerciseSessionPage;
