import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { motion } from 'framer-motion';
import { exerciseApi } from '../../api/exercise.api';
import { logApi } from '../../api/log.api';
import { useAuthStore } from '../../store/authStore';
import { Button } from '../../components/ui/BaseUI';
import { getRecoveryDay, getStaticIntensity, getDynamicIntensity } from '../../utils/algorithmUtils';
import { ChevronLeft, ChevronRight, X, Info, CheckCircle2, Square, Check, ArrowRight, Play, Pause } from 'lucide-react';
import { userApi } from '../../api/user.api';

const ExerciseSessionPage = () => {
  const { exerciseId } = useParams();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [currentIdx, setCurrentIdx] = useState(0);
  const [repCount, setRepCount] = useState(0);
  const [setCount, setSetCount] = useState(1);
  const [isHolding, setIsHolding] = useState(false);
  const [holdTime, setHoldTime] = useState(0);
  const [completedMap, setCompletedMap] = useState({});

  const { data: patient } = useQuery({
    queryKey: ['linked-patient', user?.linkedPatientId],
    queryFn: () => userApi.getUser(user?.linkedPatientId),
    enabled: user?.role === 'caretaker' && !!user?.linkedPatientId,
  });

  const activeUser = user?.role === 'caretaker' ? patient : user;
  const userId = activeUser?.uid || activeUser?.id;
  const dateKey = new Date().toISOString().split('T')[0];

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

  const totalExercises = exercises?.length || 0;

  useEffect(() => {
    if (exercises && exerciseId) {
      const idx = exercises.findIndex(ex => ex.id === exerciseId || ex.name === exerciseId);
      if (idx !== -1) {
        setCurrentIdx(idx);
      }
    }
  }, [exercises, exerciseId]);

  useEffect(() => {
    if (userId) {
      const saved = localStorage.getItem('completed_exercises_' + userId + '_' + dateKey);
      if (saved) {
        try {
          setCompletedMap(JSON.parse(saved));
        } catch (e) {}
      }
    }
  }, [userId, dateKey]);

  const currentExercise = exercises?.[currentIdx];
  const currentKey = currentExercise ? (currentExercise.id || currentExercise.name) : null;
  const isCurrentCompleted = currentKey ? !!completedMap[currentKey] : false;

  const markExerciseCompleted = (ex) => {
    const key = ex.id || ex.name;
    const updated = { ...completedMap, [key]: true };
    setCompletedMap(updated);
    if (userId) {
      localStorage.setItem('completed_exercises_' + userId + '_' + dateKey, JSON.stringify(updated));
    }
    return updated;
  };

  useEffect(() => {
    let timer;
    if (isHolding) {
      timer = setInterval(() => {
        setHoldTime(prev => {
          if (prev >= intensity.holdSec) {
            const nextRep = repCount + 1;
            if (nextRep >= intensity.reps) {
              if (setCount < intensity.sets) {
                setSetCount(s => s + 1);
                setRepCount(0);
              } else {
                setRepCount(intensity.reps);
                setIsHolding(false);
                handleAutoAdvanceCurrentExercise();
              }
            } else {
              setRepCount(nextRep);
            }
            return 0;
          }
          return prev + 0.1;
        });
      }, 100);
    }
    return () => clearInterval(timer);
  }, [isHolding, holdTime, repCount, setCount, intensity.holdSec, intensity.reps, intensity.sets, currentIdx, exercises]);

  const handleAutoAdvanceCurrentExercise = async () => {
    if (!currentExercise) return;
    const updatedMap = markExerciseCompleted(currentExercise);

    if (currentIdx < totalExercises - 1) {
      setCurrentIdx(prev => prev + 1);
      setRepCount(0);
      setSetCount(1);
      setIsHolding(false);
      setHoldTime(0);
    } else {
      await saveSessionLog(updatedMap);
      const targetHome = user?.role === 'caretaker' ? '/caretaker/home' : '/patient/dashboard?completedSession=true';
      navigate(targetHome);
    }
  };

  const handleManualComplete = async () => {
    if (!currentExercise) return;
    const updatedMap = markExerciseCompleted(currentExercise);

    if (currentIdx < totalExercises - 1) {
      setCurrentIdx(prev => prev + 1);
      setRepCount(0);
      setSetCount(1);
      setIsHolding(false);
      setHoldTime(0);
    } else {
      await saveSessionLog(updatedMap);
      const targetHome = user?.role === 'caretaker' ? '/caretaker/home' : '/patient/dashboard?completedSession=true';
      navigate(targetHome);
    }
  };

  const handleNextOrSkip = () => {
    if (currentIdx < totalExercises - 1) {
      setCurrentIdx(prev => prev + 1);
      setRepCount(0);
      setSetCount(1);
      setIsHolding(false);
      setHoldTime(0);
    } else {
      const targetHome = user?.role === 'caretaker' ? '/caretaker/home' : '/patient/dashboard?completedSession=true';
      navigate(targetHome);
    }
  };

  const saveSessionLog = async (finalCompletedMap) => {
    if (!activeUser || !exercises) return;
    const logPayload = {
      userId: activeUser.uid || activeUser.id,
      date: dateKey,
      painLevel: 3,
      feedback: "Session exercises completed",
      reportedBy: user?.role === 'caretaker' ? 'caretaker' : 'self',
      overallStatus: exercises.every(ex => finalCompletedMap[ex.id || ex.name]) ? 'completed' : 'partial',
      exercises: exercises.map(ex => ({
        exerciseId: ex.id,
        name: ex.name,
        completed: !!finalCompletedMap[ex.id || ex.name]
      }))
    };

    try {
      await logApi.createLog(logPayload);
    } catch (e) {}
  };

  if (!currentExercise) return null;

  return (
    <div className="fixed inset-0 bg-white z-[100] flex flex-col">
      <nav className="border-b border-gray-100 px-6 py-3 bg-surface">
        <div className="flex items-center justify-between">
          <button onClick={() => navigate(user?.role === 'caretaker' ? '/caretaker/dashboard' : '/patient/dashboard')} className="p-2 hover:bg-gray-100 rounded-full transition-colors">
            <X size={24} className="text-text-secondary" />
          </button>
          
          <div className="text-center">
            <p className="text-xs uppercase tracking-wider font-bold text-text-secondary">Exercise Session</p>
            <p className="text-base font-bold text-text-primary">
              Exercise {currentIdx + 1} of {totalExercises}
            </p>
          </div>

          <div className="w-10" />
        </div>

        <div className="flex items-center justify-center gap-2 mt-3 overflow-x-auto pb-1 max-w-2xl mx-auto">
          {exercises?.map((ex, idx) => {
            const key = ex.id || ex.name;
            const isDone = !!completedMap[key];
            const isActive = idx === currentIdx;
            return (
              <button
                key={ex.id || idx}
                onClick={() => {
                  setCurrentIdx(idx);
                  setRepCount(0);
                  setSetCount(1);
                  setIsHolding(false);
                  setHoldTime(0);
                }}
                className={`flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold transition-all border shrink-0 ${
                  isActive
                    ? 'bg-primary text-white border-primary shadow-sm scale-105'
                    : isDone
                    ? 'bg-success/15 text-success-dark border-success/30'
                    : 'bg-gray-50 text-text-secondary border-gray-200 hover:bg-gray-100'
                }`}
              >
                {isDone ? <CheckCircle2 size={14} className={isActive ? 'text-white' : 'text-success'} /> : <Square size={14} />}
                <span>{ex.name}</span>
              </button>
            );
          })}
        </div>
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
            {isCurrentCompleted && (
              <div className="bg-success/10 border border-success/30 rounded-2xl p-4 flex items-center justify-between text-success-dark">
                <div className="flex items-center gap-2.5">
                  <CheckCircle2 size={22} className="text-success shrink-0" />
                  <span className="font-bold text-sm">Completed & Ticked Off!</span>
                </div>
                <span className="text-xs bg-success text-white px-3 py-1 rounded-full font-bold">Done ✓</span>
              </div>
            )}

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
              <div className="flex items-center gap-3 mb-1">
                <h1 className="text-2xl font-display font-bold text-text-primary">{currentExercise.name}</h1>
                {isCurrentCompleted && <CheckCircle2 size={24} className="text-success" />}
              </div>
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
              <p className="text-text-secondary uppercase tracking-widest text-sm font-medium mt-1">
                Rep {repCount} of {intensity.reps} (Set {setCount}/{intensity.sets})
              </p>
            </div>
          </div>

          <div className="w-full space-y-4">
            <div className="grid grid-cols-3 gap-3">
              <Button
                className={`py-4 text-base font-bold flex items-center justify-center gap-2 col-span-2 rounded-2xl shadow-lg transition-all ${
                  isHolding ? 'bg-amber-500 hover:bg-amber-600 text-white' : 'bg-primary hover:bg-primary-dark text-white'
                }`}
                onClick={() => setIsHolding(!isHolding)}
                disabled={repCount >= intensity.reps && setCount >= intensity.sets}
              >
                {isHolding ? (
                  <>
                    <Pause size={22} className="fill-current" />
                    <span>PAUSE</span>
                  </>
                ) : (
                  <>
                    <Play size={22} className="fill-current ml-1" />
                    <span>{repCount > 0 || holdTime > 0 ? 'RESUME' : 'START'}</span>
                  </>
                )}
              </Button>

              <Button
                variant="outline"
                className="py-4 text-base font-bold border-red-200 text-red-600 hover:bg-red-50 flex items-center justify-center gap-2 rounded-2xl"
                onClick={() => {
                  setIsHolding(false);
                  setHoldTime(0);
                  setRepCount(0);
                  setSetCount(1);
                }}
              >
                <Square size={20} className="fill-current" />
                <span>STOP</span>
              </Button>
            </div>

            <Button 
              variant="secondary" 
              className="w-full py-3 font-bold text-primary border border-primary/20 flex items-center justify-center gap-2 rounded-2xl" 
              onClick={handleManualComplete}
            >
              <CheckCircle2 size={18} className="text-success" />
              <span>{currentIdx < totalExercises - 1 ? 'Tick & Go to Next Exercise' : 'Tick & Finish Session'}</span>
            </Button>

            <button 
              className="w-full text-center text-xs font-bold text-text-secondary hover:text-text-primary hover:underline pt-2 flex items-center justify-center gap-1" 
              onClick={handleNextOrSkip}
            >
              <span>{currentIdx < totalExercises - 1 ? 'Next Exercise' : 'Skip & Finish'}</span>
              <ArrowRight size={14} />
            </button>
          </div>
        </div>
      </main>
    </div>
  );
};

const Dumbbell = ({ size, className }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className={className}>
    <path d="m6.5 6.5 11 11" /><path d="m10 10 4 4" /><path d="m3 7 4-4" /><path d="m15 19 4-4" /><path d="m15 17 5 5" /><path d="M18 2h2v2" /><path d="M22 6h-2V4" /><path d="M2 18h2v2" /><path d="M6 22h-2v-2" />
  </svg>
);

export default ExerciseSessionPage;
