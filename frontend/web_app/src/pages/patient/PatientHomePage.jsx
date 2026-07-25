import React, { useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useAuthStore } from '../../store/authStore';
import { logApi } from '../../api/log.api';
import { exerciseApi } from '../../api/exercise.api';
import { userApi } from '../../api/user.api';
import { reportApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { StatCard } from '../../components/ui/InputAndStats';
import { getRecoveryDay, getStaticIntensity, getDynamicIntensity } from '../../utils/algorithmUtils';
import { Dumbbell, Activity, Calendar, MessageSquare, ChevronRight, Play, AlertTriangle, UserCheck, Flame } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const PatientHomePage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { user, updateUser } = useAuthStore();
  const [painLevel, setPainLevel] = useState(3);
  const [submitSuccess, setSubmitSuccess] = useState(false);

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
    mutationFn: (updates) => userApi.updateProfile(updates),
    onSuccess: (data) => {
      updateUser(data);
      queryClient.invalidateQueries(['latest-log', user?.uid]);
    }
  });

  const toggleAlgorithmMode = () => {
    const currentMode = user?.algorithmMode || 'static';
    const newMode = currentMode === 'static' ? 'dynamic' : 'static';
    updateProfileMutation.mutate({ algorithmMode: newMode });
  };

  const { data: latestLog } = useQuery({
    queryKey: ['latest-log', user?.uid],
    queryFn: () => logApi.getLatestLog(user?.uid),
    enabled: !!user?.uid,
  });

  const { data: exercises } = useQuery({
    queryKey: ['exercises'],
    queryFn: exerciseApi.getAll,
  });

  const { data: doctor } = useQuery({
    queryKey: ['linked-doctor', user?.linkedDoctorId],
    queryFn: () => userApi.getUser(user?.linkedDoctorId),
    enabled: !!user?.linkedDoctorId,
  });

  const { data: messages } = useQuery({
    queryKey: ['messages', user?.uid],
    queryFn: () => reportApi.getMessagesForUser ? reportApi.getMessagesForUser(user?.uid) : Promise.resolve([]),
    enabled: !!user?.uid,
  });

  const latestDoctorMessage = messages?.find(m => m.senderId === user?.linkedDoctorId)?.content;

  const isTodayLog = latestLog && latestLog.date === new Date().toISOString().split('T')[0];

  const hasCompletedExercises = (() => {
    if (!exercises || exercises.length === 0) return true;
    if (recoveryDay === 0) return true;
    if (!isTodayLog || !latestLog.exercises) return false;
    return latestLog.exercises.some(e => e.completed);
  })();

  const mutation = useMutation({
    mutationFn: (logData) => logApi.createLog(logData),
    onSuccess: () => {
      setSubmitSuccess(true);
      queryClient.invalidateQueries(['latest-log', user?.uid]);
      setTimeout(() => setSubmitSuccess(false), 3000);
    }
  });

  const handlePainLogSubmit = () => {
    const currentExercises = isTodayLog && latestLog.exercises
      ? latestLog.exercises.map(e => ({ exerciseId: e.exerciseId, name: e.name, completed: e.completed }))
      : [];

    const isAllDone = currentExercises.length >= (exercises?.length || 0) && currentExercises.every(e => e.completed);

    mutation.mutate({
      userId: user.uid,
      date: new Date().toISOString().split('T')[0],
      painLevel: parseInt(painLevel),
      feedback: 'Self-checkin from home',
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
                  const isDone = isTodayLog && latestLog.exercises?.some(e => e.name === ex.name && e.completed);
                  return (
                    <div
                      key={ex.id}
                      onClick={() => navigate(`/patient/exercise/${ex.id}`)}
                      className={`flex items-center justify-between p-4 bg-surface border rounded-2xl cursor-pointer hover:-translate-y-0.5 transition-all duration-300 clinical-shadow ${
                        isDone ? 'border-primary/20 bg-primary-light/5' : 'border-gray-100'
                      }`}
                    >
                      <div className="flex items-center gap-4">
                        <div className={`w-12 h-12 rounded-xl flex items-center justify-center ${isDone ? 'bg-primary/10 text-primary' : 'bg-gray-100 text-text-secondary'}`}>
                          <Play size={20} fill={isDone ? 'currentColor' : 'none'} />
                        </div>
                        <div>
                          <h3 className="font-bold text-sm text-text-primary">{ex.name}</h3>
                          <p className="text-xs text-text-secondary">{intensity.sets} Sets • {intensity.reps} Reps • {intensity.holdSec}s Hold</p>
                        </div>
                      </div>
                      <div className="flex items-center gap-2">
                        {isDone ? (
                          <Badge variant="teal">Done</Badge>
                        ) : (
                          <ChevronRight size={20} className="text-gray-300" />
                        )}
                      </div>
                    </div>
                  );
                })}
                <Button 
                  onClick={() => navigate(`/patient/exercise/${exercises[0].id}`)} 
                  className="w-full h-14 mt-4 text-base font-bold shadow-lg shadow-primary/10"
                >
                  Start Today's Session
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
                onChange={(e) => setPainLevel(parseInt(e.target.value))}
                className="w-full h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer accent-warning"
              />

              <div className="flex justify-between items-center mt-4">
                <span className="text-[10px] font-bold text-text-secondary uppercase">No Pain</span>
                <span className="w-10 h-10 rounded-xl bg-warning flex items-center justify-center text-white font-extrabold text-lg shadow-md shadow-warning/20">
                  {painLevel}
                </span>
                <span className="text-[10px] font-bold text-text-secondary uppercase">Severe</span>
              </div>

              {/* Warning gate message */}
              {!hasCompletedExercises && (
                <div className="mt-6 flex items-start gap-2.5 bg-red-50 text-red-800 p-3.5 rounded-xl border border-red-100">
                  <AlertTriangle size={18} className="text-red-600 shrink-0 mt-0.5" />
                  <p className="text-xs font-medium leading-normal">
                    Please complete today's exercises first to submit your pain log.
                  </p>
                </div>
              )}

              {submitSuccess && (
                <div className="mt-6 bg-success/10 text-success-dark p-3 rounded-lg text-center text-xs font-bold">
                  Pain log submitted successfully!
                </div>
              )}

              <Button
                onClick={handlePainLogSubmit}
                disabled={!hasCompletedExercises || mutation.isPending}
                className="w-full h-12 mt-6 text-sm font-bold bg-primary hover:bg-primary-dark"
              >
                {mutation.isPending ? 'Submitting...' : 'Submit Pain Log'}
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
    </div>
  );
};

export default PatientHomePage;
