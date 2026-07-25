import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { exerciseApi } from '../../api/exercise.api';
import { useAuthStore } from '../../store/authStore';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { getRecoveryDay, getStaticIntensity, getDynamicIntensity } from '../../utils/algorithmUtils';
import { Dumbbell, Info, CheckCircle2, ChevronRight, Play } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const PlanPreviewPage = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();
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

  const { data: exercises } = useQuery({
    queryKey: ['exercises'],
    queryFn: exerciseApi.getAll,
  });

  return (
    <div className="max-w-4xl mx-auto space-y-8">
      <header className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-display font-bold text-text-primary">Today's Plan</h1>
          <p className="text-text-secondary mt-1">Review your exercises and intensity before starting</p>
        </div>
        <Button onClick={() => navigate(`/patient/exercise/${exercises?.[0]?.id || 1}`)} className="gap-2">
          <Play size={18} fill="currentColor" />
          Start Session
        </Button>
      </header>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
        <Card className="md:col-span-1 h-fit">
          <h2 className="text-lg font-bold mb-6 flex items-center gap-2">
            <Info size={20} className="text-primary" />
            Session Config
          </h2>
          <div className="space-y-4">
            <div className="p-4 rounded-xl bg-gray-50 flex justify-between items-center">
              <span className="text-sm text-text-secondary">Difficulty</span>
              <Badge variant={intensity.level === 'hard' ? 'red' : intensity.level === 'medium' ? 'amber' : 'green'}>
                {intensity.level.toUpperCase()}
              </Badge>
            </div>
            <div className="p-4 rounded-xl bg-gray-50 flex justify-between items-center">
              <span className="text-sm text-text-secondary">Reps</span>
              <span className="font-bold">{intensity.reps}</span>
            </div>
            <div className="p-4 rounded-xl bg-gray-50 flex justify-between items-center">
              <span className="text-sm text-text-secondary">Sets</span>
              <span className="font-bold">{intensity.sets}</span>
            </div>
            <div className="p-4 rounded-xl bg-gray-50 flex justify-between items-center">
              <span className="text-sm text-text-secondary">Hold Time</span>
              <span className="font-bold">{intensity.holdSec}s</span>
            </div>
          </div>
        </Card>

        <div className="md:col-span-2 space-y-6">
          <h2 className="text-xl font-bold px-2">Exercise List</h2>
          <div className="space-y-4">
            {exercises?.map((ex, i) => (
              <Card key={ex.id} className="p-4 hover:border-primary/20 transition-all cursor-pointer group">
                <div className="flex gap-4">
                  <div className="w-24 h-24 rounded-lg bg-gray-100 flex items-center justify-center text-primary-light overflow-hidden">
                    {ex.videoUrl ? (
                      <img 
                        src={`https://img.youtube.com/vi/${ex.videoUrl.split('v=')[1]}/0.jpg`} 
                        alt={ex.name} 
                        className="w-full h-full object-cover"
                      />
                    ) : (
                      <Dumbbell size={32} className="opacity-20" />
                    )}
                  </div>
                  <div className="flex-1">
                    <div className="flex items-center justify-between">
                      <h3 className="font-bold text-text-primary group-hover:text-primary transition-colors">{ex.name}</h3>
                      <Badge variant="gray">#{i + 1}</Badge>
                    </div>
                    <p className="text-sm text-text-secondary line-clamp-2 mt-1 leading-relaxed">
                      {ex.description}
                    </p>
                    <div className="mt-3 flex items-center gap-2 text-[10px] font-bold text-primary uppercase tracking-widest">
                      <CheckCircle2 size={12} />
                      Required
                    </div>
                  </div>
                </div>
              </Card>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default PlanPreviewPage;
