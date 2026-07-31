import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useMutation, useQuery } from '@tanstack/react-query';
import { logApi } from '../../api/log.api';
import { exerciseApi } from '../../api/exercise.api';
import { userApi } from '../../api/user.api';
import { useAuthStore } from '../../store/authStore';
import { Button, Card, Badge } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { Check, ClipboardCheck, ArrowLeft } from 'lucide-react';

const ProxyConfirmPage = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [painLevel, setPainLevel] = useState(3);
  const [romMm, setRomMm] = useState(35);
  const [feedback, setFeedback] = useState('');
  const [overallStatus, setOverallStatus] = useState('completed');
  
  const { data: patient } = useQuery({
    queryKey: ['linked-patient', user?.linkedPatientId],
    queryFn: () => userApi.getUser(user?.linkedPatientId),
    enabled: !!user?.linkedPatientId,
  });

  const { data: exercises } = useQuery({
    queryKey: ['exercises'],
    queryFn: exerciseApi.getAll,
  });

  const [completedExercises, setCompletedExercises] = useState([]);

  const mutation = useMutation({
    mutationFn: (log) => logApi.createLog(log),
    onSuccess: (data) => {
      alert('Log submitted successfully on behalf of patient.');
      navigate('/caretaker/dashboard');
    }
  });

  const handleSubmit = () => {
    if (!patient) return;

    const logRequest = {
      userId: patient.uid,
      date: new Date().toISOString(),
      painLevel,
      romMm,
      feedback: `[Reported by Caretaker] ${feedback}`,
      reportedBy: 'caretaker',
      algorithmMode: patient.algorithmMode,
      overallStatus,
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
      <header className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate(-1)}>
          <ArrowLeft size={20} />
        </Button>
        <div>
          <h1 className="text-3xl font-display font-bold text-text-primary">Proxy Logging</h1>
          <p className="text-text-secondary mt-1">Logging session for {patient?.name}</p>
        </div>
      </header>

      <Card className="border-l-4 border-primary bg-primary-light/5">
        <div className="flex gap-4">
          <ClipboardCheck className="text-primary shrink-0" size={24} />
          <div>
            <h3 className="font-bold text-primary-dark">Caretaker Reporting</h3>
            <p className="text-sm text-text-secondary leading-relaxed mt-1">
              You are logging this exercise session on behalf of the patient. Please ensure the information reflects their reported pain and performance accurately.
            </p>
          </div>
        </div>
      </Card>

      <Card>
        <div className="space-y-10">
          <div>
            <div className="flex items-center justify-between mb-6">
              <h2 className="text-lg font-bold">Patient's Pain Level</h2>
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
            <label className="text-lg font-bold">Caretaker Feedback</label>
            <textarea
              className="w-full p-4 rounded-xl border border-gray-200 focus:ring-2 focus:ring-primary outline-none transition-all min-h-[120px]"
              placeholder="Observation about the patient's performance or concerns..."
              value={feedback}
              onChange={(e) => setFeedback(e.target.value)}
            />
          </div>

          <Button 
            onClick={handleSubmit} 
            className="w-full py-4 text-lg"
            disabled={mutation.isPending}
          >
            {mutation.isPending ? 'Submitting Log...' : 'Confirm & Submit Log'}
          </Button>
        </div>
      </Card>
    </div>
  );
};

export default ProxyConfirmPage;
