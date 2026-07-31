import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useMutation, useQuery } from '@tanstack/react-query';
import { logApi } from '../../api/log.api';
import { exerciseApi } from '../../api/exercise.api';
import { userApi } from '../../api/user.api';
import { useAuthStore } from '../../store/authStore';
import { Button, Card, Badge } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { motion } from 'framer-motion';
import { getRecoveryDay, getStaticIntensity, getDynamicIntensity } from '../../utils/algorithmUtils';
import { Check, Frown, Meh, Smile } from 'lucide-react';

const PostExerciseLogPage = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [painLevel, setPainLevel] = useState(3);
  const [feedback, setFeedback] = useState('');
  const [overallStatus, setOverallStatus] = useState('completed');
  const [romMm, setRomMm] = useState(35);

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

  const [completedExercises, setCompletedExercises] = useState([]);

  const mutation = useMutation({
    mutationFn: (log) => logApi.createLog(log),
    onSuccess: (data) => {
      navigate('/patient/summary', { state: { response: data } });
    }
  });

  const handleSubmit = () => {
    if (!activeUser) return;
    const logRequest = {
      userId: activeUser.uid,
      date: new Date().toISOString().split('T')[0],
      painLevel,
      romMm,
      feedback,
      reportedBy: user.role === 'caretaker' ? 'caretaker' : 'self',
      algorithmMode: activeUser.algorithmMode,
      overallStatus,
      assignedIntensityLevel: intensity.level,
      assignedReps: intensity.reps,
      assignedSets: intensity.sets,
      assignedHoldSec: intensity.holdSec,
      exercises: exercises?.map(ex => ({
        exerciseId: ex.id,
        name: ex.name,
        completed: completedExercises.includes(ex.id)
      })) || []
    };
    mutation.mutate(logRequest);
  };

  return (
    <div className="max-w-2xl mx-auto space-y-8 pb-12">
      <header>
        <h1 className="text-3xl font-display font-bold text-text-primary">Session Complete!</h1>
        <p className="text-text-secondary mt-1">
          {user.role === 'caretaker' 
            ? `How is ${activeUser?.name || 'the patient'} feeling after today's exercises?` 
            : "How are you feeling after today's exercises?"
          }
        </p>
      </header>

      <Card>
        <div className="space-y-10">
          <div>
            <div className="flex items-center justify-between mb-6">
              <h2 className="text-lg font-bold">Pain Level</h2>
              <div className="flex items-center gap-2">
                <span className={`text-2xl font-bold ${painLevel <= 3 ? 'text-success' : painLevel <= 6 ? 'text-warning' : 'text-danger'}`}>
                  {painLevel}
                </span>
                <span className="text-text-secondary text-sm">/ 10</span>
              </div>
            </div>
            
            <input 
              type="range" 
              min="0" 
              max="10" 
              value={painLevel} 
              onChange={(e) => setPainLevel(parseInt(e.target.value))}
              className="w-full h-3 bg-gray-100 rounded-lg appearance-none cursor-pointer accent-primary"
            />
            
            <div className="flex justify-between mt-4 px-2">
              {[...Array(11)].map((_, i) => (
                <span key={i} className="text-[10px] text-text-secondary font-medium">{i}</span>
              ))}
            </div>
          </div>

          <div>
            <h2 className="text-lg font-bold mb-4">Completed Exercises</h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {exercises?.map(ex => (
                <button
                  key={ex.id}
                  onClick={() => {
                    setCompletedExercises(prev => 
                      prev.includes(ex.id) ? prev.filter(id => id !== ex.id) : [...prev, ex.id]
                    );
                  }}
                  className={`flex items-center justify-between p-3 rounded-xl border transition-all ${
                    completedExercises.includes(ex.id) 
                      ? 'bg-primary/5 border-primary text-primary-dark shadow-sm' 
                      : 'bg-white border-gray-100 text-text-secondary'
                  }`}
                >
                  <span className="text-sm font-medium">{ex.name}</span>
                  <div className={`w-5 h-5 rounded-md border flex items-center justify-center ${
                    completedExercises.includes(ex.id) ? 'bg-primary border-primary text-white' : 'border-gray-200'
                  }`}>
                    {completedExercises.includes(ex.id) && <Check size={14} />}
                  </div>
                </button>
              ))}
            </div>
          </div>

          <div className="flex flex-col gap-2">
            <label className="text-lg font-bold">Overall Session Status</label>
            <div className="flex gap-3">
              {['completed', 'partial', 'skipped'].map(status => (
                <button
                  key={status}
                  onClick={() => setOverallStatus(status)}
                  className={`flex-1 py-3 px-4 rounded-xl border text-sm font-bold capitalize transition-all ${
                    overallStatus === status 
                      ? 'bg-primary text-white border-primary shadow-md' 
                      : 'bg-white border-gray-100 text-text-secondary hover:bg-gray-50'
                  }`}
                >
                  {status}
                </button>
              ))}
            </div>
          </div>

          <div className="flex flex-col gap-2 bg-blue-50/50 p-4 rounded-xl border border-blue-100">
            <div className="flex items-center justify-between">
              <label className="text-sm font-bold text-gray-800 flex items-center gap-2">
                <span>📏 Maximum Mouth Opening (ROM)</span>
              </label>
              <span className="text-sm font-bold text-primary">{romMm} mm</span>
            </div>
            <input 
              type="range" 
              min="10" 
              max="60" 
              value={romMm} 
              onChange={(e) => setRomMm(parseInt(e.target.value))}
              className="w-full h-2.5 bg-gray-200 rounded-lg appearance-none cursor-pointer accent-primary"
            />
            <div className="flex justify-between text-[11px] text-text-secondary">
              <span>10mm (Severe Restrict)</span>
              <span>35-40mm (Functional Target)</span>
              <span>60mm (Full)</span>
            </div>
          </div>

          <div className="flex flex-col gap-2">
            <label className="text-lg font-bold">Feedback (Optional)</label>
            <textarea
              className="w-full p-4 rounded-xl border border-gray-200 focus:ring-2 focus:ring-primary outline-none transition-all min-h-[100px]"
              placeholder="Any stiffness, swelling, or concerns?"
              value={feedback}
              onChange={(e) => setFeedback(e.target.value)}
            />
          </div>

          <Button 
            onClick={handleSubmit} 
            className="w-full py-4 text-lg bg-gradient-to-r from-primary to-primary-dark hover:shadow-lg transition-all"
            disabled={mutation.isPending}
          >
            {mutation.isPending ? 'Submitting Log...' : 'Submit Daily Log & Claim Streak 🔥'}
          </Button>
        </div>
      </Card>
    </div>
  );
};

export default PostExerciseLogPage;
