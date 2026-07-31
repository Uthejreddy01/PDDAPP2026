import React, { useEffect, useState } from 'react';
import { motion } from 'framer-motion';

export const Input = React.forwardRef(({ label, error, className = '', inputClassName = '', ...props }, ref) => {
  return (
    <div className={`flex flex-col gap-1.5 ${className}`}>
      {label && <label className="text-xs font-bold uppercase tracking-wider text-text-secondary">{label}</label>}
      <input
        ref={ref}
        className={`w-full px-4 py-3 rounded-2xl border bg-white/90 focus:ring-2 focus:ring-primary/40 focus:border-primary transition-all duration-200 outline-none text-sm font-medium shadow-xs ${
          error ? 'border-danger ring-danger/30' : 'border-slate-200'
        } ${inputClassName}`}
        {...props}
      />
      {error && <span className="text-xs text-danger font-bold mt-0.5">{error.message || error}</span>}
    </div>
  );
});

export const StatCard = ({ title, value, unit = '', icon: Icon, colorClass = 'text-primary' }) => {
  const isNumeric = value !== null && value !== undefined && !isNaN(Number(value)) && isFinite(Number(value));
  const [displayValue, setDisplayValue] = useState(isNumeric ? 0 : value);

  useEffect(() => {
    if (!isNumeric) {
      setDisplayValue(value);
      return;
    }
    
    let start = 0;
    const end = Number(value);
    if (start === end) {
      setDisplayValue(end);
      return;
    }

    let totalDuration = 800;
    let increment = end / (totalDuration / 16);
    
    const timer = setInterval(() => {
      start += increment;
      if (start >= end) {
        setDisplayValue(end);
        clearInterval(timer);
      } else {
        setDisplayValue(Number.isInteger(end) ? Math.floor(start) : Number(start.toFixed(2)));
      }
    }, 16);

    return () => clearInterval(timer);
  }, [value, isNumeric]);

  return (
    <motion.div
      whileHover={{ y: -4, scale: 1.01 }}
      transition={{ duration: 0.2 }}
      className="bg-white/95 backdrop-blur-xl rounded-3xl clinical-shadow p-6 flex items-center gap-5 border border-slate-200/80 hover:border-teal-500/30 group transition-all"
    >
      <div className={`w-14 h-14 rounded-2xl flex items-center justify-center bg-slate-50 group-hover:scale-110 transition-transform duration-300 shadow-sm ${colorClass}`}>
        {Icon && <Icon size={26} />}
      </div>
      <div>
        <p className="text-xs font-bold uppercase tracking-wider text-text-secondary mb-0.5">{title}</p>
        <h3 className="text-2xl font-display font-extrabold text-text-primary">
          {displayValue}{unit}
        </h3>
      </div>
    </motion.div>
  );
};
