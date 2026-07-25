import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion, AnimatePresence } from 'framer-motion';
import { useLogin } from '../../hooks/useAuth';
import { Button } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { Stethoscope, User, Heart } from 'lucide-react';
import { Link, useParams } from 'react-router-dom';

const loginSchema = z.object({
  email: z.string().email('Invalid email address'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
  role: z.enum(['patient', 'doctor', 'caretaker']),
});

const LoginPage = () => {
  const { role } = useParams();
  const [selectedRole, setSelectedRole] = useState(role || 'patient');
  const { mutate: login, isPending, error } = useLogin();

  const { register, handleSubmit, formState: { errors }, setValue } = useForm({
    resolver: zodResolver(loginSchema),
    defaultValues: { role: role || 'patient' },
  });

  React.useEffect(() => {
    if (role && ['patient', 'doctor', 'caretaker'].includes(role)) {
      setSelectedRole(role);
      setValue('role', role);
    }
  }, [role, setValue]);

  const onSubmit = (data) => {
    login(data);
  };

  const handleRoleChange = (role) => {
    setSelectedRole(role);
    setValue('role', role);
  };

  const roleConfigs = {
    patient: { icon: User, color: 'text-primary', bg: 'bg-primary', label: 'Patient' },
    doctor: { icon: Stethoscope, color: 'text-doctor', bg: 'bg-doctor', label: 'Doctor' },
    caretaker: { icon: Heart, color: 'text-danger', bg: 'bg-danger', label: 'Caretaker' },
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-background p-4">
      <motion.div 
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        className="max-w-md w-full bg-surface rounded-2xl clinical-shadow overflow-hidden"
      >
        <div className={`h-2 ${roleConfigs[selectedRole].bg} transition-all duration-500`} />
        
        <div className="p-8">
          <div className="text-center mb-8">
            <h1 className="text-3xl font-display font-bold text-text-primary mb-2">Welcome Back</h1>
            <p className="text-text-secondary">Please sign in to your account</p>
          </div>

          <div className="flex bg-gray-100 p-1 rounded-xl mb-8">
            {Object.entries(roleConfigs).map(([role, config]) => (
              <button
                key={role}
                onClick={() => handleRoleChange(role)}
                className={`flex-1 flex items-center justify-center gap-2 py-2.5 rounded-lg transition-all ${
                  selectedRole === role 
                  ? `bg-white shadow-sm ${config.color} font-bold` 
                  : 'text-text-secondary hover:text-text-primary'
                }`}
              >
                <config.icon size={18} />
                <span className="text-sm">{config.label}</span>
              </button>
            ))}
          </div>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <Input
              label="Email Address"
              type="email"
              placeholder="name@example.com"
              {...register('email')}
              error={errors.email}
            />

            <Input
              label="Password"
              type="password"
              placeholder="••••••••"
              {...register('password')}
              error={errors.password}
            />

            {error && (
              <motion.p 
                initial={{ opacity: 0, x: -10 }}
                animate={{ opacity: 1, x: 0 }}
                className="text-sm text-danger font-medium bg-red-50 p-3 rounded-lg"
              >
                {error.response?.data?.message || 'Invalid credentials. Please try again.'}
              </motion.p>
            )}

            <Button
              type="submit"
              className="w-full"
              variant={selectedRole === 'doctor' ? 'doctor' : selectedRole === 'caretaker' ? 'danger' : 'primary'}
              disabled={isPending}
            >
              {isPending ? 'Signing in...' : 'Sign In'}
            </Button>
          </form>

          <div className="mt-8 text-center space-y-2">
            <p className="text-sm text-text-secondary">
              Don't have an account?{' '}
              <Link to="/register" className="text-primary font-bold hover:underline">Create one</Link>
            </p>
            <Link to="/forgot-password" name="forgot-password" id="forgot-password" className="block text-xs text-text-secondary hover:text-primary transition-colors">
              Forgot your password?
            </Link>
          </div>
        </div>
      </motion.div>
    </div>
  );
};

export default LoginPage;
