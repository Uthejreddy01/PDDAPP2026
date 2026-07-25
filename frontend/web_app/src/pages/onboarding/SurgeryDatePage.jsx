import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Button, Card } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { useMutation } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { useAuthStore } from '../../store/authStore';

const SurgeryDatePage = () => {
  const navigate = useNavigate();
  const [date, setDate] = useState('');
  const updateUser = useAuthStore((s) => s.updateUser);

  const mutation = useMutation({
    mutationFn: (surgeryDate) => userApi.updateProfile({ surgeryDate }),
    onSuccess: (data) => {
      updateUser(data);
      navigate('/onboarding/link-doctor');
    }
  });

  return (
    <div className="space-y-8">
      <div className="text-center">
        <h1 className="text-3xl font-display font-bold text-text-primary mb-2">When was your surgery?</h1>
        <p className="text-text-secondary">We use this to calculate your recovery phase and exercise intensity.</p>
      </div>

      <Card className="p-8 text-center max-w-xl mx-auto">
        <Input 
          type="date" 
          value={date} 
          onChange={(e) => setDate(e.target.value)} 
          className="mb-8 max-w-xs mx-auto"
        />
        
        <div className="flex gap-4">
          <Button variant="outline" onClick={() => navigate(-1)} className="flex-1">
            Back
          </Button>
          <Button 
            onClick={() => mutation.mutate(date)} 
            disabled={!date || mutation.isPending}
            className="flex-1"
          >
            {mutation.isPending ? 'Saving...' : 'Next'}
          </Button>
        </div>
      </Card>
    </div>
  );
};

export default SurgeryDatePage;
