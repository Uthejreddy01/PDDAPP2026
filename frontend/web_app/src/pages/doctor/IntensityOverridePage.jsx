import React from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { useForm } from 'react-hook-form';
import { Card, Button } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { Settings, Save, ArrowLeft, Info, AlertTriangle } from 'lucide-react';
import { motion } from 'framer-motion';

const IntensityOverridePage = () => {
  const { patientId } = useParams();
  const navigate = useNavigate();

  const { data: patient, isLoading } = useQuery({
    queryKey: ['patient', patientId],
    queryFn: () => userApi.getUser(patientId),
  });

  const { register, handleSubmit, formState: { errors } } = useForm({
    values: {
      reps: patient?.assignedReps || 10,
      sets: patient?.assignedSets || 3,
      holdSec: patient?.assignedHoldSec || 5,
    }
  });

  const mutation = useMutation({
    mutationFn: (data) => userApi.overrideIntensity(patientId, data),
    onSuccess: () => {
      alert('Intensity override applied successfully.');
      navigate(`/doctor/patients/${patientId}`);
    }
  });

  if (isLoading) return <div className="p-8">Loading...</div>;

  return (
    <div className="max-w-2xl mx-auto space-y-8">
      <header className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate(-1)}>
          <ArrowLeft size={20} />
        </Button>
        <div>
          <h1 className="text-2xl font-display font-bold">Intensity Override</h1>
          <p className="text-text-secondary">Adjust exercise protocol for {patient?.name}</p>
        </div>
      </header>

      <Card className="border-l-4 border-warning bg-amber-50/10 mb-8">
        <div className="flex gap-4">
          <AlertTriangle className="text-warning shrink-0" size={24} />
          <div>
            <h3 className="font-bold text-amber-900">Clinical Warning</h3>
            <p className="text-sm text-amber-800 leading-relaxed mt-1">
              Manual overrides will disable the dynamic algorithm logic for this patient until the next recovery phase milestone. 
              Ensure clinical justification is documented.
            </p>
          </div>
        </div>
      </Card>

      <Card>
        <form onSubmit={handleSubmit(mutation.mutate)} className="space-y-8">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
            <div className="flex flex-col gap-1.5">
              <label className="text-sm font-medium text-text-secondary">Reps per Set</label>
              <input 
                type="number"
                {...register('reps', { valueAsNumber: true })}
                className="w-full px-4 py-3 rounded-xl border border-gray-200 focus:ring-2 focus:ring-primary outline-none font-bold text-lg"
              />
            </div>
            <div className="flex flex-col gap-1.5">
              <label className="text-sm font-medium text-text-secondary">Total Sets</label>
              <input 
                type="number"
                {...register('sets', { valueAsNumber: true })}
                className="w-full px-4 py-3 rounded-xl border border-gray-200 focus:ring-2 focus:ring-primary outline-none font-bold text-lg"
              />
            </div>
            <div className="flex flex-col gap-1.5">
              <label className="text-sm font-medium text-text-secondary">Hold Time (sec)</label>
              <input 
                type="number"
                {...register('holdSec', { valueAsNumber: true })}
                className="w-full px-4 py-3 rounded-xl border border-gray-200 focus:ring-2 focus:ring-primary outline-none font-bold text-lg"
              />
            </div>
          </div>

          <div className="bg-gray-50 p-6 rounded-2xl">
            <h4 className="text-sm font-bold text-text-primary mb-4 flex items-center gap-2">
              <Info size={16} className="text-primary" />
              Impact Summary
            </h4>
            <div className="grid grid-cols-2 gap-4 text-xs">
              <div className="flex justify-between border-b border-gray-200 pb-2">
                <span className="text-text-secondary">Current Total Reps</span>
                <span className="font-bold">{(patient?.assignedReps || 0) * (patient?.assignedSets || 0)}</span>
              </div>
              <div className="flex justify-between border-b border-gray-200 pb-2">
                <span className="text-text-secondary">New Total Reps</span>
                <span className="font-bold text-primary">{(mutation.variables?.reps || 0) * (mutation.variables?.sets || 0) || '—'}</span>
              </div>
            </div>
          </div>

          <div className="flex gap-4">
            <Button variant="outline" className="flex-1" type="button" onClick={() => navigate(-1)}>
              Cancel
            </Button>
            <Button className="flex-1 gap-2" type="submit" disabled={mutation.isPending}>
              <Save size={18} />
              {mutation.isPending ? 'Saving...' : 'Apply Override'}
            </Button>
          </div>
        </form>
      </Card>
    </div>
  );
};

export default IntensityOverridePage;
