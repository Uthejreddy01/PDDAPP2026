import React, { useEffect, useState } from 'react';
import { motion, useSpring, useTransform } from 'framer-motion';

export const Input = React.forwardRef(({ label, error, className = '', inputClassName = '', ...props }, ref) => {
  return (
    <div className={`flex flex-col gap-1.5 ${className}`}>
      {label && <label className="text-sm font-medium text-text-secondary">{label}</label>}
      <input
        ref={ref}
        className={`w-full px-4 py-2 rounded-lg border bg-white focus:ring-2 focus:ring-primary focus:border-transparent transition-all outline-none ${
          error ? 'border-danger ring-danger' : 'border-gray-200'
        } ${inputClassName}`}
        {...props}
      />
      {error && <span className="text-xs text-danger font-medium">{error.message || error}</span>}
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

    let totalDuration = 1000;
    let increment = end / (totalDuration / 16);
    
    const timer = setInterval(() => {
      start += increment;
      if (start >= end) {
        setDisplayValue(end);
        clearInterval(timer);
      } else {
        setDisplayValue(Math.floor(start));
      }
    }, 16);

    return () => clearInterval(timer);
  }, [value, isNumeric]);

  return (
    <motion.div
      whileHover={{ y: -5 }}
      className="bg-surface rounded-xl clinical-shadow p-6 flex items-center gap-4 border border-gray-50"
    >
      <div className={`p-3 rounded-lg bg-gray-50 ${colorClass}`}>
        {Icon && <Icon size={24} />}
      </div>
      <div>
        <p className="text-sm text-text-secondary font-medium">{title}</p>
        <h3 className="text-2xl font-bold text-text-primary">
          {displayValue}{unit}
        </h3>
      </div>
    </motion.div>
  );
};
