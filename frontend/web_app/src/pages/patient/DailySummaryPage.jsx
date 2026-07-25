import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { CheckCircle, Frown, Sparkles, Flame, Activity, ArrowRight, ArrowLeft } from 'lucide-react';
import { useAuthStore } from '../../store/authStore';
import { getRecoveryDay } from '../../utils/algorithmUtils';

const DailySummaryPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const response = location.state?.response;
  
  const recoveryDay = getRecoveryDay(user?.surgeryDate);

  // Safely extract values from submitted response or current state
  const painLevel = response?.painLevel ?? 3;
  const exercisesList = response?.exercises || [];
  const totalExercisesCount = exercisesList.length || 3;
  const completedCount = exercisesList.filter(e => e.completed).length;

  const donePercent = totalExercisesCount > 0 ? (completedCount / totalExercisesCount) * 100 : 80;
  const partialPercent = 0; // We can assume 0 or small partial state
  const missedPercent = 100 - donePercent - partialPercent;

  const dateStr = new Date().toLocaleDateString('en-US', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric'
  });

  return (
    <div className="max-w-2xl mx-auto space-y-8 pb-12">
      {/* Success Icon */}
      <div className="text-center pt-8">
        <div className="w-20 h-20 bg-primary rounded-3xl flex items-center justify-center text-white mx-auto mb-6 shadow-lg shadow-primary/20">
          <CheckCircle size={40} />
        </div>
        <h1 className="text-3xl font-display font-bold text-text-primary">Day Complete!</h1>
        <p className="text-text-secondary mt-1">{dateStr}</p>
      </div>

      {/* Summary Stats Row */}
      <div className="grid grid-cols-3 gap-4">
        {/* Exercises Done Card */}
        <Card className="p-4 flex flex-col items-center text-center bg-surface border border-gray-100/50">
          <CheckCircle size={20} className="text-primary" />
          <span className="text-[10px] text-text-secondary font-bold uppercase tracking-wider mt-2">Exercises Done</span>
          <span className="text-lg font-extrabold text-text-primary mt-1">
            {completedCount === totalExercisesCount ? 'ALL' : `${completedCount}/${totalExercisesCount}`}
          </span>
        </Card>

        {/* Pain Logged Card */}
        <Card className="p-4 flex flex-col items-center text-center bg-surface border border-gray-100/50">
          <Frown size={20} className="text-primary" />
          <span className="text-[10px] text-text-secondary font-bold uppercase tracking-wider mt-2">Pain Logged</span>
          <span className="text-lg font-extrabold text-text-primary mt-1">{painLevel}/10</span>
        </Card>

        {/* Recovery Day Card */}
        <Card className="p-4 flex flex-col items-center text-center bg-surface border border-gray-100/50">
          <Flame size={20} className="text-primary" />
          <span className="text-[10px] text-text-secondary font-bold uppercase tracking-wider mt-2">Recovery Day</span>
          <span className="text-lg font-extrabold text-text-primary mt-1">Day {recoveryDay}</span>
        </Card>
      </div>

      {/* Today's Performance Header & Multi-color Progress Bar */}
      <div className="space-y-4">
        <h2 className="text-lg font-bold text-text-primary">Today's Performance</h2>
        <div className="w-full h-12 rounded-xl overflow-hidden flex shadow-sm">
          {donePercent > 0 && (
            <div 
              style={{ width: `${donePercent}%` }} 
              className="bg-primary h-full flex items-center justify-center text-white text-[10px] font-bold tracking-wider"
            >
              {Math.round(donePercent)}% DONE
            </div>
          )}
          {partialPercent > 0 && (
            <div 
              style={{ width: `${partialPercent}%` }} 
              className="bg-warning h-full"
            />
          )}
          {missedPercent > 0 && (
            <div 
              style={{ width: `${missedPercent}%` }} 
              className="bg-gray-200 h-full"
            />
          )}
        </div>

        <div className="flex justify-between items-center text-xs text-text-secondary px-1">
          <div className="flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-primary inline-block" />
            <span>Done</span>
          </div>
          <div className="flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-warning inline-block" />
            <span>Partial</span>
          </div>
          <div className="flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-gray-300 inline-block" />
            <span>Missed</span>
          </div>
        </div>
      </div>

      {/* Tomorrow's Plan Section */}
      <div className="space-y-4">
        <h2 className="text-lg font-bold text-text-primary">Tomorrow's Plan</h2>
        <Card className="p-6 bg-surface border border-gray-100">
          <div className="flex justify-between items-center">
            <div className="bg-warning/10 text-warning-dark font-extrabold text-xs px-3 py-1 rounded-md uppercase">
              {response?.assignedIntensityLevel || user?.assignedIntensityLevel || 'MEDIUM'}
            </div>
            <div className="text-sm font-semibold text-text-primary">
              {response?.assignedSets || user?.assignedSets || 2} Sets • {response?.assignedReps || user?.assignedReps || 10} Reps
            </div>
          </div>

          <div className="flex items-center gap-1.5 text-text-secondary text-[10px] font-bold tracking-widest mt-4 uppercase">
            <Sparkles size={14} className="text-gray-400" />
            <span>Generated by {user?.algorithmMode || 'DYNAMIC'} Algorithm</span>
          </div>

          <div className="mt-4 bg-primary/5 text-primary-dark p-4 rounded-xl text-xs leading-relaxed font-medium">
            Based on your pain score of {painLevel}, your next session plan has been optimized for your recovery progress.
          </div>
        </Card>
      </div>

      {/* Buttons */}
      <div className="space-y-3 pt-4">
        {user?.role === 'caretaker' ? (
          <Button 
            variant="outline" 
            onClick={() => navigate('/patient/charts')} 
            className="w-full h-14 text-base font-bold text-primary hover:bg-primary/5 border-primary flex items-center justify-center gap-2"
          >
            View Patient Progress
          </Button>
        ) : (
          <Button 
            variant="outline" 
            onClick={() => navigate('/patient/plan')} 
            className="w-full h-14 text-base font-bold text-primary hover:bg-primary/5 border-primary flex items-center justify-center gap-2"
          >
            View Full Plan
          </Button>
        )}
        
        <Button 
          onClick={() => navigate(user?.role === 'caretaker' ? '/caretaker/dashboard' : '/patient/dashboard')} 
          className="w-full h-14 text-base font-bold flex items-center justify-center gap-2"
        >
          Go to Home
        </Button>
      </div>
    </div>
  );
};

export default DailySummaryPage;
