import React, { useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useAuthStore } from '../../store/authStore';
import { logApi } from '../../api/log.api';
import { exerciseApi } from '../../api/exercise.api';
import { userApi } from '../../api/user.api';
import { reportApi, messageApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { StatCard } from '../../components/ui/InputAndStats';
import { getRecoveryDay, getStaticIntensity, getDynamicIntensity } from '../../utils/algorithmUtils';
import { Dumbbell, Activity, Calendar, MessageSquare, ChevronRight, Play, AlertTriangle, UserCheck, Flame, CheckCircle2, Square, Sparkles, X, ShieldCheck } from 'lucide-react';
import { useNavigate, useLocation } from 'react-router-dom';

const PatientHomePage = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const queryClient = useQueryClient();
  const { user, updateUser } = useAuthStore();
  const [painLevel, setPainLevel] = useState(3);
  const [submitSuccess, setSubmitSuccess] = useState(false);
  const [showCompletionModal, setShowCompletionModal] = useState(false);
  const [submittedSummary, setSubmittedSummary] = useState(null);
  const [submittedToday, setSubmittedToday] = useState(false);

  const userId = user?.uid || user?.id;
  const doctorId = user?.doctorId || user?.linkedDoctorId;

  const recoveryDay = getRecoveryDay(user?.surgeryDate);
  const intensity = user?.algorithmMode === 'static' 
    ? getStaticIntensity(recoveryDay) 
    : (user?.assignedReps && user?.assignedReps > 0
        ? {
            level: user?.assignedIntensityLevel || 'easy',
            reps: user?.assignedReps,
            sets: user?.assignedSets || 1,
            holdSec: user?.assignedHoldSec || 2
          }
        : getDynamicIntensity(3, 100, 'stable', recoveryDay)
      );

  const updateProfileMutation = useMutation({
    mutationFn: (updates) => userApi.updateProfile({ isOnboarded: true, ...updates }),
    onSuccess: (data) => {
      updateUser({ isOnboarded: true, ...data });
      queryClient.invalidateQueries(['latest-log', userId]);
    }
  });

  const mutation = useMutation({
    mutationFn: (logData) => logApi.createLog(logData),
    onSuccess: (data, variables) => {
      setSubmitSuccess(true);
      setSubmittedToday(true);
      queryClient.invalidateQueries(['latest-log', userId]);
      setSubmittedSummary({
        painLevel: variables.painLevel,
        overallStatus: variables.overallStatus,
        exerciseCount: variables.exercises ? variables.exercises.filter(e => e.completed).length : 0,
        totalCount: variables.exercises ? variables.exercises.length : 0,
        date: variables.date,
        response: data
      });
      setShowCompletionModal(true);
      setTimeout(() => setSubmitSuccess(false), 3000);
    }
  });

  const toggleAlgorithmMode = () => {
    const currentMode = user?.algorithmMode || 'static';
    const newMode = currentMode === 'static' ? 'dynamic' : 'static';
    updateProfileMutation.mutate({ algorithmMode: newMode });
  };

  const { data: latestLog } = useQuery({
    queryKey: ['latest-log', userId],
    queryFn: () => logApi.getLatestLog(userId),
    enabled: !!userId,
  });

  const { data: exercises } = useQuery({
    queryKey: ['exercises'],
    queryFn: exerciseApi.getAll,
  });

  const { data: doctor } = useQuery({
    queryKey: ['linked-doctor', doctorId],
    queryFn: () => userApi.getUser(doctorId),
    enabled: !!doctorId,
  });

  const { data: messages } = useQuery({
    queryKey: ['messages', doctorId],
    queryFn: () => doctorId ? messageApi.getConversation(doctorId) : Promise.resolve([]),
    enabled: !!doctorId,
  });

  const latestDoctorMessage = messages && messages.length > 0 ? messages[messages.length - 1]?.content : null;

  const isTodayLog = latestLog && latestLog.date === new Date().toISOString().split('T')[0];
  const isTodaySubmitted = isTodayLog || submittedToday;

  const [completedMap, setCompletedMap] = useState({});

  useEffect(() => {
    const dateKey = latestLog?.date || new Date().toISOString().slice(0, 10);
    const saved = localStorage.getItem('completed_exercises_' + userId + '_' + dateKey);
    const initialMap = saved ? JSON.parse(saved) : {};
    if (isTodaySubmitted && latestLog?.exercises) {
      latestLog.exercises.forEach(e => {
        if (e.exerciseId || e.name) {
          if (e.completed) initialMap[e.exerciseId || e.name] = true;
        }
      });
    }
    setCompletedMap(initialMap);
  }, [isTodaySubmitted, latestLog, userId]);

  const toggleExerciseCheck = (ex, e) => {
    e.stopPropagation();
    const key = ex.id || ex.name;
    setCompletedMap(prev => {
      const updated = { ...prev, [key]: !prev[key] };
      const dateKey = latestLog?.date || new Date().toISOString().slice(0, 10);
      localStorage.setItem('completed_exercises_' + userId + '_' + dateKey, JSON.stringify(updated));
      return updated;
    });
  };

  const hasCompletedExercises = (() => {
    if (!exercises || exercises.length === 0) return true;
    if (recoveryDay === 0) return true;
    return exercises.every(ex => {
      const key = ex.id || ex.name;
      return completedMap[key] || (isTodaySubmitted && latestLog?.exercises?.some(e => (e.exerciseId === ex.id || e.name === ex.name) && e.completed));
    });
  })();

  const handlePainLogSubmit = () => {
    if (isTodaySubmitted) return;
    const currentExercises = exercises ? exercises.map(ex => {
      const key = ex.id || ex.name;
      return {
        exerciseId: ex.id,
        name: ex.name,
        completed: !!completedMap[key]
      };
    }) : [];

    const isAllDone = currentExercises.length > 0 && currentExercises.every(e => e.completed);

    mutation.mutate({
      userId: userId,
      date: new Date().toISOString().split('T')[0],
      painLevel: parseInt(painLevel),
      feedback: 'Daily check-in from home',
      exercises: currentExercises,
      overallStatus: isAllDone ? 'completed' : 'partial',
      reportedBy: 'self',
      algorithmMode: user.algorithmMode,
      assignedIntensityLevel: intensity.level,
      assignedReps: intensity.reps,
      assignedSets: intensity.sets,
      assignedHoldSec: intensity.holdSec
    });
  };

  return (
    <div className="space-y-8 max-w-5xl mx-auto pb-12">
      {/* Premium Greeting Card with Gradient */}
      <div className="rounded-3xl overflow-hidden bg-gradient-to-r from-primary-dark via-primary to-primary-light text-white p-8 shadow-xl relative">
        <div className="absolute right-6 bottom-0 opacity-10">
          <Flame size={180} />
        </div>
        <div className="flex justify-between items-center relative z-10">
          <div>
            <p className="text-white/80 text-sm font-medium">Good morning,</p>
            <h1 className="text-3xl font-display font-bold mt-1">{user?.name || 'Patient'}</h1>
            <div className="mt-4 flex flex-wrap items-center gap-3">
              <div className="bg-white/10 backdrop-blur-sm px-4 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider">
                Day {recoveryDay} of recovery
              </div>
              <button
                onClick={toggleAlgorithmMode}
                disabled={updateProfileMutation.isPending}
                className="bg-white text-primary hover:bg-white/90 disabled:opacity-50 px-4 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider transition-all duration-200 flex items-center gap-1.5 shadow-sm"
              >
                <span>Mode: {user?.algorithmMode?.toUpperCase() || 'STATIC'}</span>
                <span className="text-[10px] opacity-65">(Switch)</span>
              </button>
            </div>
          </div>
          <div className="w-16 h-16 rounded-full bg-white/15 backdrop-blur-sm flex items-center justify-center">
            <Flame size={32} className="text-white" />
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-8">
          {/* Physician Card */}
          {doctor && (
            <div className="space-y-3">
              <h2 className="text-lg font-bold text-text-primary">From your Physician</h2>
              <Card className="p-6 border border-gray-100 bg-surface">
                <div className="flex items-center gap-4">
                  <div className="w-12 h-12 rounded-xl bg-accent-blue/10 flex items-center justify-center text-accent-blue">
                    <UserCheck size={24} />
                  </div>
                  <div>
                    <h3 className="font-bold text-text-primary">{doctor.name}</h3>
                    <p className="text-xs text-text-secondary">Clinical Specialist</p>
                  </div>
                </div>
                <p className="mt-4 text-sm text-text-secondary leading-relaxed bg-gray-50 p-4 rounded-xl">
                  {latestDoctorMessage || 'Your clinical team is monitoring your progress. Keep following your daily routine for optimal recovery.'}
                </p>
              </Card>
            </div>
          )}

          {/* Today's Exercises List */}
          <div className="space-y-4">
            <div className="flex justify-between items-center">
              <h2 className="text-xl font-display font-bold text-text-primary">Today's Exercises</h2>
              <Badge variant="teal">{exercises?.length || 0} Tasks</Badge>
            </div>

            {recoveryDay === 0 ? (
              <Card className="p-8 text-center bg-accent-blue/5 border border-accent-blue/10 flex flex-col items-center">
                <Activity size={48} className="text-accent-blue mb-4" />
                <h3 className="text-lg font-bold text-accent-blue">Rest & Recovery Day</h3>
                <p className="text-sm text-text-secondary mt-2 max-w-sm">
                  Today is your surgery day. Focus on resting and managing pain. Your active exercise plan will begin on Day 1.
                </p>
              </Card>
            ) : exercises && exercises.length > 0 ? (
              <div className="space-y-3">
                {exercises.map((ex) => {
                  const key = ex.id || ex.name;
                  const isDone = !!completedMap[key] || (isTodayLog && latestLog?.exercises?.some(e => (e.exerciseId === ex.id || e.name === ex.name) && e.completed));
                  return (
                    <div
                      key={ex.id}
                      onClick={() => navigate(`/patient/exercise/${ex.id}`)}
                      className={`flex items-center justify-between p-4 bg-surface border rounded-2xl cursor-pointer hover:-translate-y-0.5 transition-all duration-300 clinical-shadow ${
                        isDone ? 'border-primary/30 bg-primary/5' : 'border-gray-100'
                      }`}
                    >
                      <div className="flex items-center gap-4">
                        <div className={`w-12 h-12 rounded-xl flex items-center justify-center ${isDone ? 'bg-primary/15 text-primary' : 'bg-gray-100 text-text-secondary'}`}>
                          <Play size={20} fill={isDone ? 'currentColor' : 'none'} />
                        </div>
                        <div>
                          <h3 className="font-bold text-sm text-text-primary">{ex.name}</h3>
                          <p className="text-xs text-text-secondary">{intensity.sets} Sets • {intensity.reps} Reps • {intensity.holdSec}s Hold</p>
                        </div>
                      </div>
                      <div className="flex items-center gap-3">
                        <button
                          onClick={(e) => toggleExerciseCheck(ex, e)}
                          className={`flex items-center gap-1.5 px-3 py-1.5 rounded-xl text-xs font-bold transition-all border ${
                            isDone 
                            ? 'bg-success text-white border-success shadow-sm' 
                            : 'bg-gray-50 text-text-secondary border-gray-200 hover:bg-gray-100'
                          }`}
                        >
                          {isDone ? <CheckCircle2 size={16} /> : <Square size={16} />}
                          <span>{isDone ? 'Completed' : 'Mark Done'}</span>
                        </button>
                      </div>
                    </div>
                  );
                })}
                <Button 
                  onClick={() => {
                    const firstUncompleted = exercises.find(ex => {
                      const key = ex.id || ex.name;
                      return !completedMap[key] && (!isTodayLog || !latestLog?.exercises?.some(e => (e.exerciseId === ex.id || e.name === ex.name) && e.completed));
                    }) || exercises[0];
                    navigate(`/patient/exercise/${firstUncompleted.id}`);
                  }} 
                  className="w-full h-14 mt-4 text-base font-bold shadow-lg shadow-primary/10"
                >
                  {hasCompletedExercises ? "Review Today's Session" : exercises.some(ex => completedMap[ex.id || ex.name]) ? "Continue Today's Session" : "Start Today's Session"}
                </Button>
              </div>
            ) : (
              <p className="text-sm text-text-secondary">No exercises assigned yet.</p>
            )}
          </div>
        </div>

        {/* Pain Log Check-in Side Card */}
        <div className="space-y-6">
          <div className="space-y-3">
            <h2 className="text-lg font-bold text-text-primary">Daily Check-in</h2>
            <Card className="p-6 border border-warning/10 bg-warning/5 shadow-md">
              <div className="flex items-center gap-3 mb-6">
                <div className="w-10 h-10 rounded-full bg-warning/10 flex items-center justify-center text-warning">
                  <Activity size={20} />
                </div>
                <h3 className="font-bold text-text-primary text-base">Pain Level Today</h3>
              </div>

              <input
                type="range"
                min="0"
                max="10"
                value={painLevel}
                disabled={isTodaySubmitted}
                onChange={(e) => setPainLevel(parseInt(e.target.value))}
                className={`w-full h-2 rounded-lg appearance-none accent-warning ${
                  isTodaySubmitted ? 'bg-gray-200 opacity-60 cursor-not-allowed' : 'bg-gray-200 cursor-pointer'
                }`}
              />

              <div className="flex justify-between items-center mt-4">
                <span className="text-[10px] font-bold text-text-secondary uppercase">No Pain</span>
                <span className="w-10 h-10 rounded-xl bg-warning flex items-center justify-center text-white font-extrabold text-lg shadow-md shadow-warning/20">
                  {painLevel}
                </span>
                <span className="text-[10px] font-bold text-text-secondary uppercase">Severe</span>
              </div>

              {/* Status and Gate Messages */}
              {!hasCompletedExercises ? (
                <div className="mt-6 flex items-start gap-2.5 bg-red-50 text-red-800 p-3.5 rounded-xl border border-red-100">
                  <AlertTriangle size={18} className="text-red-600 shrink-0 mt-0.5" />
                  <p className="text-xs font-medium leading-normal">
                    Please complete today's exercises first to unlock pain log submission.
                  </p>
                </div>
              ) : isTodaySubmitted ? (
                <div className="mt-6 flex items-start gap-2.5 bg-emerald-50 text-emerald-800 p-3.5 rounded-xl border border-emerald-200/60">
                  <CheckCircle2 size={18} className="text-emerald-600 shrink-0 mt-0.5" />
                  <p className="text-xs font-medium leading-normal">
                    Today's session completed! Pain level <strong className="font-bold">{latestLog?.painLevel || painLevel}/10</strong> submitted. (Logged once for today)
                  </p>
                </div>
              ) : (
                <div className="mt-6 flex items-start gap-2.5 bg-teal-50 text-teal-800 p-3.5 rounded-xl border border-teal-200/80 animate-pulse">
                  <Sparkles size={18} className="text-teal-600 shrink-0 mt-0.5" />
                  <p className="text-xs font-bold leading-normal">
                    Compulsory Step: All exercises completed! Select pain level above and submit once to complete today's session.
                  </p>
                </div>
              )}

              {submitSuccess && (
                <div className="mt-4 bg-success/10 text-success-dark p-3 rounded-lg text-center text-xs font-bold">
                  Pain log submitted successfully!
                </div>
              )}

              <Button
                onClick={handlePainLogSubmit}
                disabled={!hasCompletedExercises || isTodaySubmitted || mutation.isPending}
                className={`w-full h-12 mt-6 text-sm font-bold transition-all ${
                  isTodaySubmitted
                    ? 'bg-emerald-100 text-emerald-800 border border-emerald-200 cursor-not-allowed shadow-none opacity-90'
                    : hasCompletedExercises
                    ? 'bg-gradient-to-r from-teal-600 to-emerald-600 hover:from-teal-700 hover:to-emerald-700 text-white shadow-lg shadow-teal-500/20 scale-[1.02]' 
                    : 'bg-primary hover:bg-primary-dark cursor-not-allowed opacity-60'
                }`}
              >
                {mutation.isPending 
                  ? 'Submitting Log...' 
                  : isTodaySubmitted 
                  ? "Today's Session Completed & Submitted ✓" 
                  : 'Submit Pain Log & Complete Today 🎉'}
              </Button>
            </Card>
          </div>

          <Card title="Quick Support" className="p-6">
            <h3 className="font-bold text-text-primary mb-3">Physician Support</h3>
            <div className="space-y-3">
              <Button variant="outline" className="w-full justify-start gap-2 text-sm" onClick={() => navigate('/inbox')}>
                <MessageSquare size={16} />
                Message Doctor
              </Button>
              <Button variant="outline" className="w-full justify-start gap-2 text-sm" onClick={() => navigate('/patient/calendar')}>
                <Calendar size={16} />
                View Exercise History
              </Button>
            </div>
          </Card>
        </div>
      </div>

      {/* Session Completion Pop-up Modal */}
      {showCompletionModal && (
        <div className="fixed inset-0 z-[200] flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-in fade-in duration-200">
          <div className="bg-surface border border-gray-100 rounded-3xl p-6 sm:p-8 max-w-md w-full shadow-2xl relative text-center space-y-6 animate-in zoom-in-95 duration-200">
            <button
              onClick={() => setShowCompletionModal(false)}
              className="absolute top-4 right-4 p-2 text-text-secondary hover:text-text-primary rounded-full hover:bg-gray-100 transition-colors"
            >
              <X size={20} />
            </button>

            <div className="mx-auto w-20 h-20 rounded-full bg-gradient-to-tr from-emerald-500 to-teal-400 flex items-center justify-center text-white shadow-lg shadow-teal-500/30">
              <CheckCircle2 size={44} />
            </div>

            <div>
              <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-teal-50 border border-teal-200/60 text-teal-800 text-xs font-bold uppercase tracking-wider mb-2">
                <Sparkles size={14} className="text-teal-600" /> Session Complete! 🎉
              </div>
              <h2 className="text-2xl font-display font-extrabold text-text-primary">Great Job Today!</h2>
              <p className="text-xs text-text-secondary mt-1 leading-relaxed">
                You have completed all assigned exercises and submitted your compulsory pain log for today.
              </p>
            </div>

            <div className="grid grid-cols-3 gap-3 bg-gray-50 p-4 rounded-2xl border border-gray-100 text-center">
              <div>
                <p className="text-[10px] uppercase font-bold text-text-secondary">Exercises</p>
                <p className="text-base font-extrabold text-primary mt-0.5">
                  {submittedSummary?.exerciseCount || exercises?.length || 0} / {submittedSummary?.totalCount || exercises?.length || 0}
                </p>
              </div>
              <div className="border-x border-gray-200">
                <p className="text-[10px] uppercase font-bold text-text-secondary">Pain Level</p>
                <p className="text-base font-extrabold text-warning mt-0.5">
                  {submittedSummary?.painLevel ?? painLevel} / 10
                </p>
              </div>
              <div>
                <p className="text-[10px] uppercase font-bold text-text-secondary">Recovery</p>
                <p className="text-base font-extrabold text-success mt-0.5">
                  Day {recoveryDay}
                </p>
              </div>
            </div>

            <div className="bg-teal-50/60 border border-teal-100 rounded-xl p-3.5 text-left flex items-start gap-3">
              <ShieldCheck size={20} className="text-teal-600 shrink-0 mt-0.5" />
              <p className="text-xs text-teal-900 font-medium leading-normal">
                Your clinical team can now review today's metrics and dynamic recovery status.
              </p>
            </div>

            <div className="space-y-2 pt-2">
              <Button
                onClick={() => {
                  setShowCompletionModal(false);
                  navigate('/patient/summary', { state: { response: submittedSummary?.response } });
                }}
                className="w-full h-12 text-sm font-bold bg-primary hover:bg-primary-dark shadow-md"
              >
                View Daily Summary
              </Button>
              <Button
                variant="outline"
                onClick={() => setShowCompletionModal(false)}
                className="w-full h-11 text-xs font-bold text-text-secondary hover:text-text-primary"
              >
                Back to Dashboard
              </Button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default PatientHomePage;
