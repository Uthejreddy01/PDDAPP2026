import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button, Card } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { useMutation } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { useAuthStore } from '../../store/authStore';
import { ArrowRight, Info } from 'lucide-react';

const PatientDetailsPage = () => {
  const navigate = useNavigate();
  const { user, updateUser } = useAuthStore();

  const [name, setName] = useState(user?.name || '');
  const [dob, setDob] = useState(user?.dob || '');
  const [gender, setGender] = useState(user?.gender || 'male');
  const [phoneNumber, setPhoneNumber] = useState(user?.phoneNumber || '');

  const mutation = useMutation({
    mutationFn: (updates) => userApi.updateProfile(updates),
    onSuccess: (data) => {
      updateUser(data);
      navigate('/onboarding/surgery-date');
    }
  });

  const handleSubmit = (e) => {
    e.preventDefault();
    mutation.mutate({ name, dob, gender, phoneNumber });
  };

  const genders = ['male', 'female', 'other'];

  return (
    <div className="space-y-8">
      <div className="text-center">
        <h1 className="text-3xl font-display font-bold text-text-primary mb-2">Patient Profile</h1>
        <p className="text-text-secondary">Please enter your personal information to customize your rehabilitation program.</p>
      </div>

      <Card className="p-8 max-w-xl mx-auto">
        <form onSubmit={handleSubmit} className="space-y-6">
          <Input
            label="Full Name"
            placeholder="Enter full name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />

          <Input
            label="Date of Birth"
            type="date"
            value={dob}
            onChange={(e) => setDob(e.target.value)}
            required
          />

          <div className="flex flex-col gap-1.5">
            <label className="text-sm font-medium text-text-secondary uppercase tracking-wider text-[10px]">Gender</label>
            <div className="flex bg-gray-100 p-1 rounded-xl">
              {genders.map((g) => (
                <button
                  key={g}
                  type="button"
                  onClick={() => setGender(g)}
                  className={`flex-1 py-2.5 rounded-lg text-sm font-bold capitalize transition-all ${
                    gender === g 
                      ? 'bg-white text-primary shadow-sm font-extrabold' 
                      : 'text-text-secondary hover:text-text-primary'
                  }`}
                >
                  {g}
                </button>
              ))}
            </div>
          </div>

          <div className="flex flex-col gap-1.5">
            <label className="text-sm font-medium text-text-secondary uppercase tracking-wider text-[10px]">Phone Number (Optional)</label>
            <div className="flex gap-2">
              <span className="inline-flex items-center px-4 rounded-lg border border-gray-200 bg-gray-50 text-text-secondary text-sm font-bold">
                +91
              </span>
              <Input
                placeholder="Mobile number"
                type="tel"
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value.replace(/\D/g, ''))}
                className="flex-1"
              />
            </div>
          </div>

          <Card className="bg-primary/5 border border-primary/10 rounded-xl p-4 flex items-center gap-3" animate={false}>
            <Info className="text-primary flex-shrink-0" size={20} />
            <p className="text-sm text-text-secondary leading-relaxed">
              A caretaker account can be linked to this recovery profile after onboarding.
            </p>
          </Card>

          <Button 
            type="submit" 
            className="w-full py-3 text-lg font-bold flex items-center justify-center gap-2"
            disabled={mutation.isPending || !name || !dob}
          >
            {mutation.isPending ? 'Saving...' : 'Continue'}
            <ArrowRight size={18} />
          </Button>
        </form>
      </Card>
    </div>
  );
};

export default PatientDetailsPage;
