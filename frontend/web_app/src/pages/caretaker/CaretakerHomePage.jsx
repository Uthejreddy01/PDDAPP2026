import React, { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { exerciseApi } from '../../api/exercise.api';
import { logApi } from '../../api/log.api';
import { useAuthStore } from '../../store/authStore';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { Activity, Calendar, ShieldAlert, Heart, Flame, ChevronRight, FileSpreadsheet } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { getRecoveryDay, getStaticIntensity, getDynamicIntensity } from '../../utils/algorithmUtils';

const CaretakerHomePage = () => {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { user } = useAuthStore();
  const [painLevel, setPainLevel] = useState(3);
  const [submitSuccess, setSubmitSuccess] = useState(false);

  const { data: patient, isLoading: loadingPatient } = useQuery({
    queryKey: ['linked-patient', user?.linkedPatientId],
    queryFn: () => userApi.getUser(user?.linkedPatientId),
    enabled: !!user?.linkedPatientId,
  });

  const { data: doctor } = useQuery({
    queryKey: ['linked-doctor', patient?.linkedDoctorId],
    queryFn: () => userApi.getUser(patient?.linkedDoctorId),
    enabled: !!patient?.linkedDoctorId,
  });

  const recoveryDay = getRecoveryDay(patient?.surgeryDate);
  const intensity = patient?.algorithmMode === 'static' 
    ? getStaticIntensity(recoveryDay) 
    : (patient?.assignedReps && patient?.assignedReps > 0
        ? {
            level: patient?.assignedIntensityLevel || 'easy',
            reps: patient?.assignedReps,
            sets: patient?.assignedSets || 1,
            holdSec: patient?.assignedHoldSec || 2
          }
        : getDynamicIntensity(3, 100, 'stable', recoveryDay)
      );

  const { data: exercises, isLoading: loadingExercises } = useQuery({
    queryKey: ['exercises'],
    queryFn: exerciseApi.getAll,
  });

  const { data: latestLog } = useQuery({
    queryKey: ['latest-log', patient?.uid],
    queryFn: () => logApi.getLatestLog(patient?.uid),
    enabled: !!patient?.uid,
  });

  const isTodayLog = latestLog && latestLog.date === new Date().toISOString().split('T')[0];

  const mutation = useMutation({
    mutationFn: (logData) => logApi.createLog(logData),
    onSuccess: () => {
      setSubmitSuccess(true);
      queryClient.invalidateQueries(['latest-log', patient?.uid]);
      setTimeout(() => setSubmitSuccess(false), 3000);
    }
  });

  const handlePainLogSubmit = () => {
    if (!patient) return;

    const currentExercises = isTodayLog && latestLog.exercises
      ? latestLog.exercises.map(e => ({ exerciseId: e.exerciseId, name: e.name, completed: e.completed }))
      : [];

    const isAllDone = currentExercises.length >= (exercises?.length || 0) && currentExercises.every(e => e.completed);

    mutation.mutate({
      userId: patient.uid,
      date: new Date().toISOString().split('T')[0],
      painLevel: parseInt(painLevel),
      feedback: 'Caretaker proxy check-in',
      exercises: currentExercises,
      overallStatus: isAllDone ? 'completed' : 'partial',
      reportedBy: 'caretaker',
      algorithmMode: patient.algorithmMode,
      assignedIntensityLevel: intensity.level,
      assignedReps: intensity.reps,
      assignedSets: intensity.sets,
      assignedHoldSec: intensity.holdSec
    });
  };

  if (loadingPatient) return <div className="p-8 text-center text-text-secondary">Loading patient details...</div>;

  return (
    <div className="space-y-6 max-w-5xl mx-auto pb-12">
      {/* Proxy Banner */}
      {patient && (
        <div className="bg-warning/10 border-b border-warning/10 p-3 flex items-center gap-2.5 rounded-2xl">
          <ShieldAlert size={18} className="text-danger" />
          <span className="text-xs font-bold text-danger">
            Managing: {patient.name} — Proxy Mode Active
          </span>
        </div>
      )}

      {!patient ? (
        <Card className="text-center py-20">
          <Heart size={48} className="mx-auto text-gray-200 mb-4" />
          <h2 className="text-xl font-bold">No Patient Linked</h2>
          <p className="text-text-secondary mt-2 max-w-sm mx-auto">
            Please ask your patient or doctor to link your account to a patient's recovery profile.
          </p>
        </Card>
      ) : (
        <>
          {/* Greeting Card */}
          <div className="rounded-3xl overflow-hidden bg-primary text-white p-8 shadow-xl relative">
            <div className="absolute right-6 bottom-0 opacity-10">
              <Flame size={120} />
            </div>
            <div className="flex justify-between items-center relative z-10">
              <div>
                <p className="text-white/80 text-sm font-medium">Good morning,</p>
                <h1 className="text-2xl font-display font-bold mt-1">{user?.name || 'Caretaker'}</h1>
                <p className="text-white/70 text-xs mt-2">Day {recoveryDay} of recovery for {patient.name}</p>
              </div>
              <div className="bg-white/10 backdrop-blur-sm px-4 py-2 rounded-xl text-xs font-bold flex items-center gap-1.5 uppercase">
                <Flame size={14} className="text-white" />
                <span>6 DAY STREAK</span>
              </div>
            </div>
          </div>

          {/* Doctor Plan Adjusted Card */}
          {doctor && (
            <Card className="p-4 bg-accent-blue/5 border border-accent-blue/10 flex justify-between items-center">
              <div className="flex items-center gap-3">
                <Activity size={18} className="text-primary" />
                <span className="text-sm font-medium text-primary-dark">{doctor.name} has adjusted the plan.</span>
              </div>
              <button className="text-xs font-bold text-primary hover:underline" onClick={() => navigate('/patient/plan')}>VIEW</button>
            </Card>
          )}

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
            <div className="lg:col-span-2 space-y-6">
              <div className="flex justify-between items-center">
                <h2 className="text-lg font-bold text-text-primary">Today's Exercises for {patient.name}</h2>
                <Badge variant="teal">Active</Badge>
              </div>

              {loadingExercises ? (
                <div className="text-center py-8 text-text-secondary">Loading exercises...</div>
              ) : (
                <div className="space-y-3">
                  {exercises?.map((ex) => {
                    const isDone = isTodayLog && latestLog.exercises?.some(e => e.name === ex.name && e.completed);
                    return (
                      <div
                        key={ex.id}
                        onClick={() => navigate(`/patient/exercise/${ex.id}`)}
                        className={`flex items-center justify-between p-4 bg-surface border rounded-xl cursor-pointer hover:-translate-y-0.5 transition-all duration-300 clinical-shadow ${
                          isDone ? 'border-primary/20 bg-primary-light/5' : 'border-gray-100'
                        }`}
                      >
                        <div className="flex items-center gap-4">
                          <div className={`w-10 h-10 rounded-lg flex items-center justify-center ${isDone ? 'bg-primary text-white' : 'bg-gray-50 text-text-secondary'}`}>
                            <Activity size={18} />
                          </div>
                          <div>
                            <h3 className="font-bold text-sm text-text-primary">{ex.name}</h3>
                            <p className="text-xs text-text-secondary">{intensity.level.toUpperCase()} • {intensity.reps} Reps</p>
                          </div>
                        </div>
                        {isDone ? (
                          <span className="text-xs font-bold text-primary">COMPLETED</span>
                        ) : (
                          <ChevronRight size={18} className="text-gray-300" />
                        )}
                      </div>
                    );
                  })}
                </div>
              )}
            </div>

            {/* Pain Check-in Side Card */}
            <div>
              <Card className="p-6 border border-warning/10 bg-warning/5">
                <h3 className="font-bold text-text-primary text-base">How is {patient.name} feeling today?</h3>
                <p className="text-xs text-text-secondary mt-1">Log current pain level from 0 (None) to 10 (Severe)</p>

                <div className="mt-8">
                  <input
                    type="range"
                    min="0"
                    max="10"
                    value={painLevel}
                    onChange={(e) => setPainLevel(parseInt(e.target.value))}
                    className="w-full h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer accent-danger"
                  />
                  <div className="flex justify-between mt-3">
                    {[...Array(11)].map((_, i) => (
                      <span
                        key={i}
                        className={`text-xs font-medium transition-all ${
                          painLevel === i ? 'text-danger font-bold underline' : 'text-gray-400'
                        }`}
                      >
                        {i}
                      </span>
                    ))}
                  </div>
                </div>

                {submitSuccess && (
                  <div className="mt-6 bg-success/10 text-success-dark p-3 rounded-lg text-center text-xs font-bold">
                    Log submitted successfully!
                  </div>
                )}

                <Button
                  onClick={handlePainLogSubmit}
                  className="w-full h-12 mt-6 text-sm font-bold bg-danger hover:bg-danger-dark border-none"
                  disabled={mutation.isPending}
                >
                  {mutation.isPending ? 'SUBMITTING...' : 'SUBMIT DAILY LOG'}
                </Button>
              </Card>
            </div>
          </div>
        </>
      )}
    </div>
  );
};

export default CaretakerHomePage;
