import React from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion } from 'framer-motion';
import { Button, Card } from '../../components/ui/BaseUI';
import { Input } from '../../components/ui/InputAndStats';
import { Link } from 'react-router-dom';
import { Mail, ArrowLeft } from 'lucide-react';

const forgotSchema = z.object({
  email: z.string().email('Invalid email address'),
});

const ForgotPasswordPage = () => {
  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: zodResolver(forgotSchema),
  });

  const onSubmit = (data) => {
    console.log('Reset password for:', data.email);
    // In a real app: await authApi.forgotPassword(data.email)
    alert('Password reset instructions sent if email exists.');
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-background p-4">
      <motion.div 
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className="max-w-md w-full bg-surface rounded-2xl clinical-shadow p-8"
      >
        <Link to="/login" className="inline-flex items-center gap-2 text-text-secondary hover:text-primary transition-colors mb-8 text-sm font-medium">
          <ArrowLeft size={16} />
          Back to Login
        </Link>

        <div className="text-center mb-8">
          <div className="w-16 h-16 bg-primary-light/30 rounded-full flex items-center justify-center text-primary mx-auto mb-4">
            <Mail size={32} />
          </div>
          <h1 className="text-2xl font-display font-bold text-text-primary mb-2">Forgot Password?</h1>
          <p className="text-text-secondary">No worries, we'll send you reset instructions.</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <Input
            label="Email Address"
            placeholder="name@example.com"
            {...register('email')}
            error={errors.email}
          />

          <Button type="submit" className="w-full">
            Send Reset Link
          </Button>
        </form>
      </motion.div>
    </div>
  );
};

export default ForgotPasswordPage;
