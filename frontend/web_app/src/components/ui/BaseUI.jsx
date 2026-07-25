import React from 'react';
import { motion } from 'framer-motion';

export const Button = ({ children, variant = 'primary', size = 'md', className = '', ...props }) => {
  const baseStyles = 'inline-flex items-center justify-center rounded-xl font-bold transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer active:scale-95';
  
  const variants = {
    primary: 'bg-gradient-to-r from-teal-600 via-teal-500 to-emerald-600 text-white hover:brightness-110 shadow-lg shadow-teal-500/25 focus:ring-teal-500',
    secondary: 'bg-teal-50 text-teal-700 hover:bg-teal-100/80 border border-teal-200/50 focus:ring-teal-400',
    outline: 'border-2 border-teal-600 text-teal-700 hover:bg-teal-50 hover:border-teal-700 focus:ring-teal-500',
    ghost: 'text-teal-700 hover:bg-teal-50 focus:ring-teal-400',
    danger: 'bg-gradient-to-r from-rose-600 to-red-500 text-white hover:brightness-110 shadow-lg shadow-rose-500/25 focus:ring-rose-500',
    doctor: 'bg-gradient-to-r from-violet-600 to-indigo-600 text-white hover:brightness-110 shadow-lg shadow-indigo-500/25 focus:ring-indigo-500',
  };

  const sizes = {
    sm: 'px-3.5 py-1.5 text-xs tracking-wide',
    md: 'px-5 py-2.5 text-sm tracking-wide',
    lg: 'px-7 py-3.5 text-base tracking-wide',
  };

  return (
    <motion.button
      whileHover={{ scale: 1.02 }}
      whileTap={{ scale: 0.98 }}
      className={`${baseStyles} ${variants[variant]} ${sizes[size]} ${className}`}
      {...props}
    >
      {children}
    </motion.button>
  );
};

export const Card = ({ children, className = '', animate = true }) => {
  const content = (
    <div className={`bg-white/90 backdrop-blur-md rounded-2xl clinical-shadow border border-slate-200/60 p-6 hover:border-slate-300/80 transition-all duration-300 ${className}`}>
      {children}
    </div>
  );

  if (!animate) return content;

  return (
    <motion.div
      initial={{ opacity: 0, y: 15 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35, ease: 'easeOut' }}
    >
      {content}
    </motion.div>
  );
};

export const Badge = ({ children, variant = 'gray', className = '' }) => {
  const variants = {
    teal: 'bg-teal-50 text-teal-700 border border-teal-200/60 shadow-xs',
    purple: 'bg-violet-50 text-violet-700 border border-violet-200/60 shadow-xs',
    red: 'bg-rose-50 text-rose-700 border border-rose-200/60 shadow-xs',
    amber: 'bg-amber-50 text-amber-700 border border-amber-200/60 shadow-xs',
    green: 'bg-emerald-50 text-emerald-700 border border-emerald-200/60 shadow-xs',
    gray: 'bg-slate-100 text-slate-700 border border-slate-200/60 shadow-xs',
  };

  return (
    <span className={`inline-flex items-center px-3 py-1 rounded-full text-xs font-bold tracking-wider uppercase ${variants[variant]} ${className}`}>
      {children}
    </span>
  );
};
