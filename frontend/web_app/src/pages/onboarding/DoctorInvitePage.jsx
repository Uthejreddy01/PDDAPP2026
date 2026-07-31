import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Button, Card } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { useMutation } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { reportApi } from '../../api/shared.api';
import { useAuthStore } from '../../store/authStore';
import { User, CheckCircle2 } from 'lucide-react';

const DoctorInvitePage = () => {
  const navigate = useNavigate();
  const [code, setCode] = useState('');
  const [verifiedDoctor, setVerifiedDoctor] = useState(null);
  const [verificationError, setVerificationError] = useState(null);
  const updateUser = useAuthStore((s) => s.updateUser);

  const verifyMutation = useMutation({
    mutationFn: async (inviteCode) => {
      return reportApi.verifyInviteCode(inviteCode);
    },
    onSuccess: (doctor) => {
      setVerifiedDoctor(doctor);
      setVerificationError(null);
    },
    onError: () => {
      setVerifiedDoctor(null);
      setVerificationError("Invalid or expired invite code.");
    }
  });

  const linkMutation = useMutation({
    mutationFn: async () => {
      if (!verifiedDoctor) return;
      const doctorId = verifiedDoctor.id || verifiedDoctor.uid;
      return userApi.linkDoctor(doctorId, code);
    },
    onSuccess: (updatedUser) => {
      updateUser(updatedUser);
      navigate('/onboarding/notifications');
    }
  });

  useEffect(() => {
    if (code.length === 6) {
      verifyMutation.mutate(code);
    } else {
      setVerifiedDoctor(null);
      setVerificationError(null);
    }
  }, [code]);

  const handleContinue = () => {
    if (verifiedDoctor && !linkMutation.isPending) {
      linkMutation.mutate();
    }
  };

  return (
    <div className="space-y-8">
      <div className="text-center">
        <h1 className="text-3xl font-display font-bold text-text-primary mb-2">Connect with your Doctor</h1>
        <p className="text-text-secondary">Enter the 6-digit invite code provided by your clinic.</p>
      </div>

      <Card className="p-8 text-center max-w-xl mx-auto">
        <div className="flex justify-center gap-4 mb-6">
          <Input 
            placeholder="Enter 6-digit code" 
            maxLength={6}
            value={code}
            onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))}
            className="text-center max-w-xs mx-auto"
            inputClassName="text-center text-2xl tracking-[0.5em] font-bold"
            disabled={verifyMutation.isPending || linkMutation.isPending}
          />
        </div>

        {verifyMutation.isPending && (
          <p className="text-sm text-text-secondary">Verifying code...</p>
        )}

        {verifiedDoctor && (
          <div className="space-y-4">
            <div className="flex items-center justify-center gap-2 text-primary font-bold text-sm">
              <CheckCircle2 size={16} />
              <span>CODE VERIFIED</span>
            </div>
            
            <div className="p-4 border border-gray-100 rounded-2xl bg-white flex items-center gap-4 text-left max-w-xs mx-auto shadow-sm">
              <div className="w-12 h-12 rounded-2xl bg-primary/10 flex items-center justify-center text-primary-dark">
                <User size={24} />
              </div>
              <div>
                <h4 className="font-bold text-text-primary text-base leading-tight">{verifiedDoctor.name}</h4>
                <p className="text-xs text-text-secondary font-semibold uppercase tracking-wider mt-0.5">
                  {verifiedDoctor.role || 'DOCTOR'}
                </p>
              </div>
            </div>
          </div>
        )}

        {verificationError && (
          <p className="text-sm text-danger font-medium bg-red-50 p-2 rounded max-w-xs mx-auto">
            {verificationError}
          </p>
        )}

        {linkMutation.isError && (
          <p className="mt-4 text-sm text-danger font-medium bg-red-50 p-2 rounded">
            Failed to link doctor. Please try again.
          </p>
        )}

        <div className="mt-8">
          <Button 
            onClick={handleContinue} 
            disabled={!verifiedDoctor || linkMutation.isPending}
            className="w-full h-12 font-bold"
          >
            {linkMutation.isPending ? 'Connecting...' : 'Continue'}
          </Button>
        </div>
      </Card>
    </div>
  );
};

export default DoctorInvitePage;
