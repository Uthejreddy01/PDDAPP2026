import React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion } from 'framer-motion';
import { useRegister } from '../../hooks/useAuth';
import { Button } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { Link } from 'react-router-dom';

const registerSchema = z.object({
  name: z.string().min(2, 'Name is too short'),
  email: z.string().email('Invalid email address'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
  role: z.enum(['patient', 'doctor', 'caretaker']),
  gender: z.string().min(1, 'Select gender'),
  dob: z.string().min(1, 'Enter date of birth'),
});

const RegisterPage = () => {
  const { mutate: registerUser, isPending, error } = useRegister();

  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: zodResolver(registerSchema),
    defaultValues: { role: 'patient' },
  });

  const onSubmit = (data) => {
    registerUser(data);
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-background p-4 py-12">
      <motion.div 
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className="max-w-xl w-full bg-surface rounded-2xl clinical-shadow overflow-hidden p-8"
      >
        <div className="text-center mb-10">
          <h1 className="text-3xl font-display font-bold text-text-primary mb-2">Create Account</h1>
          <p className="text-text-secondary">Join the OralRehab recovery platform</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <Input
              label="Full Name"
              placeholder="John Doe"
              {...register('name')}
              error={errors.name}
            />

            <Input
              label="Email Address"
              type="email"
              placeholder="john@example.com"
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

            <div className="flex flex-col gap-1.5">
              <label className="text-sm font-medium text-text-secondary">I am a...</label>
              <select 
                {...register('role')}
                className="w-full px-4 py-2 rounded-lg border border-gray-200 bg-white focus:ring-2 focus:ring-primary outline-none h-[42px]"
              >
                <option value="patient">Patient</option>
                <option value="doctor">Doctor</option>
                <option value="caretaker">Caretaker</option>
              </select>
              {errors.role && <span className="text-xs text-danger">{errors.role.message}</span>}
            </div>

            <Input
              label="Date of Birth"
              type="date"
              {...register('dob')}
              error={errors.dob}
            />

            <div className="flex flex-col gap-1.5">
              <label className="text-sm font-medium text-text-secondary">Gender</label>
              <select 
                {...register('gender')}
                className="w-full px-4 py-2 rounded-lg border border-gray-200 bg-white focus:ring-2 focus:ring-primary outline-none h-[42px]"
              >
                <option value="">Select Gender</option>
                <option value="male">Male</option>
                <option value="female">Female</option>
                <option value="other">Other</option>
              </select>
              {errors.gender && <span className="text-xs text-danger">{errors.gender.message}</span>}
            </div>
          </div>

          {error && (
            <p className="text-sm text-danger font-medium bg-red-50 p-3 rounded-lg text-center">
              {error.response?.data?.message || (typeof error.response?.data === 'string' ? error.response.data : 'Registration failed. Please try again.')}
            </p>
          )}

          <Button type="submit" className="w-full h-12 text-lg" disabled={isPending}>
            {isPending ? 'Creating Account...' : 'Register'}
          </Button>
        </form>

        <p className="mt-8 text-center text-sm text-text-secondary">
          Already have an account?{' '}
          <Link to="/login" className="text-primary font-bold hover:underline">Sign In</Link>
        </p>
      </motion.div>
    </div>
  );
};

export default RegisterPage;
