import React from 'react';
import { useAuthStore } from '../../store/authStore';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { useForm } from 'react-hook-form';
import { useMutation, useQuery } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { motion } from 'framer-motion';

// Icons
import { ShieldCheck, User as UserIcon, Mail as MailIcon, Lock, Globe, Bell, ChevronRight } from 'lucide-react';

const ProfileSettingsPage = () => {
  const { user, updateUser } = useAuthStore();
  const { register, handleSubmit, reset } = useForm({
    defaultValues: {
      name: user?.name || '',
      email: user?.email || '',
      gender: user?.gender?.toLowerCase() || 'male',
      dob: user?.dob || '',
    }
  });

  React.useEffect(() => {
    if (user) {
      reset({
        name: user.name || '',
        email: user.email || '',
        gender: user.gender?.toLowerCase() || 'male',
        dob: user.dob || '',
      });
    }
  }, [user, reset]);

  const { data: doctor } = useQuery({
    queryKey: ['linked-doctor', user?.linkedDoctorId],
    queryFn: () => userApi.getUser(user?.linkedDoctorId),
    enabled: !!user?.linkedDoctorId,
  });

  const mutation = useMutation({
    mutationFn: (data) => userApi.updateProfile({
      name: data.name,
      gender: data.gender,
      dob: data.dob,
      isOnboarded: true,
    }),
    onSuccess: (data) => updateUser({ isOnboarded: true, ...data }),
  });

  const sections = [
    { id: 'profile', label: 'Profile Information', icon: UserIcon },
    { id: 'security', label: 'Security', icon: Lock },
    { id: 'notifications', label: 'Notifications', icon: Bell },
    { id: 'language', label: 'Language & Region', icon: Globe },
  ];

  return (
    <div className="max-w-4xl mx-auto space-y-8">
      <header>
        <h1 className="text-3xl font-display font-bold text-text-primary">Settings</h1>
        <p className="text-text-secondary mt-1">Manage your account and preferences</p>
      </header>

      <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
        <div className="space-y-2">
          {sections.map(s => (
            <button
              key={s.id}
              className={`w-full flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-bold transition-all ${
                s.id === 'profile' ? 'bg-primary text-white shadow-md' : 'text-text-secondary hover:bg-gray-100'
              }`}
            >
              <s.icon size={18} />
              {s.label}
            </button>
          ))}
        </div>

        <div className="md:col-span-3 space-y-8">
          <Card>
            <div className="flex items-center gap-6 mb-10 pb-8 border-b border-gray-50">
              <div className="w-24 h-24 rounded-2xl bg-primary-light flex items-center justify-center text-primary-dark text-3xl font-bold border-4 border-white shadow-xl">
                {user?.name ? user.name.charAt(0) : 'U'}
              </div>
              <div>
                <h2 className="text-xl font-bold text-text-primary">{user?.name || 'User Profile'}</h2>
                <div className="flex gap-2 mt-2">
                  <Badge variant={user?.role === 'doctor' ? 'purple' : 'teal'} className="capitalize">{user?.role || 'Patient'}</Badge>
                  <Badge variant="gray">Patient ID: {user?.uid ? user.uid.slice(0, 8) : 'GUEST'}</Badge>
                </div>
              </div>
            </div>

            <form onSubmit={handleSubmit((data) => mutation.mutate(data))} className="space-y-6">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <Input label="Full Name" {...register('name')} />
                <div>
                  <Input label="Email Address" disabled {...register('email')} className="opacity-60 cursor-not-allowed" />
                  <span className="text-[11px] text-gray-400 mt-1 block">Email address cannot be changed</span>
                </div>
                <div className="flex flex-col gap-1.5">
                  <label className="text-sm font-medium text-text-secondary">Gender</label>
                  <select
                    {...register('gender')}
                    className="w-full px-4 py-2 bg-gray-50 border border-gray-200 rounded-lg text-sm font-medium text-text-primary focus:outline-none focus:ring-2 focus:ring-primary/20 capitalize"
                  >
                    <option value="male">Male</option>
                    <option value="female">Female</option>
                    <option value="other">Other</option>
                  </select>
                </div>
                <Input type="date" label="Date of Birth" {...register('dob')} />
              </div>


              <div className="pt-6 border-t border-gray-50 flex justify-end">
                <Button type="submit" disabled={mutation.isPending}>
                  {mutation.isPending ? 'Saving...' : 'Save Changes'}
                </Button>
              </div>
            </form>
          </Card>

          <Card>
            <h2 className="text-lg font-bold mb-6">Medical Context</h2>
            <div className="space-y-4">
              <div className="flex items-center justify-between p-4 rounded-xl border border-gray-100">
                <div className="flex items-center gap-4">
                  <div className="w-10 h-10 rounded-full bg-blue-50 flex items-center justify-center text-blue-600">
                    <ShieldCheck size={20} />
                  </div>
                  <div>
                    <p className="font-bold text-sm">Algorithm Settings</p>
                    <p className="text-xs text-text-secondary">Currently using {user?.algorithmMode} recovery mode</p>
                  </div>
                </div>
                <Button variant="outline" size="sm">Manage</Button>
              </div>

              {user?.role === 'patient' && (
                <div className="flex items-center justify-between p-4 rounded-xl border border-gray-100">
                  <div className="flex items-center gap-4">
                    <div className="w-10 h-10 rounded-full bg-purple-50 flex items-center justify-center text-purple-600">
                      <UserIcon size={20} />
                    </div>
                    <div>
                      <p className="font-bold text-sm">Primary Doctor</p>
                      <p className="text-xs text-text-secondary">{doctor?.name || 'No doctor assigned'}</p>
                    </div>
                  </div>
                  <Button variant="outline" size="sm">View Contact</Button>
                </div>
              )}
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default ProfileSettingsPage;
