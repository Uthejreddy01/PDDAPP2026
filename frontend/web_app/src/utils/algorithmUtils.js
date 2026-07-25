import { format, differenceInDays } from 'date-fns';

export function getStaticIntensity(recoveryDay) {
  // static: 5 exercises fixed 4 reps each
  return { level: 'static', reps: 4, holdSec: 3, sets: 1 };
}

export function getIntensityColor(level) {
  return {
    easy: '#43A047',
    medium: '#FFA000',
    hard: '#E53935',
    static: '#3B82F6'
  }[level] ?? '#616161';
}

export function getRecoveryDay(surgeryDate) {
  if (!surgeryDate) return 1;
  const diff = differenceInDays(new Date(), new Date(surgeryDate));
  return Math.max(1, diff + 1);
}

export function formatDate(date) {
  if (!date) return '';
  return format(new Date(date), 'MMM dd, yyyy');
}

export function getDynamicIntensity(pain, completionPct, trend, recoveryDay = 1) {
  // Base reps scale as days increase due to pain at first few days
  let baseReps;
  if (recoveryDay <= 3) baseReps = 4;
  else if (recoveryDay <= 7) baseReps = 8;
  else if (recoveryDay <= 14) baseReps = 12;
  else if (recoveryDay <= 21) baseReps = 16;
  else baseReps = 20;

  // Dynamic adjustment based on pain
  let reps = baseReps;
  if (pain > 7) {
    reps = Math.max(4, reps - 3);
  } else if (pain <= 3) {
    reps = Math.min(25, reps + 2);
  }

  // Sets progression
  let sets = 1;
  if (recoveryDay > 14) sets = 3;
  else if (recoveryDay > 7) sets = 2;

  // Hold duration progression
  let holdSec = 2;
  if (recoveryDay > 21) holdSec = 10;
  else if (recoveryDay > 14) holdSec = 7;
  else if (recoveryDay > 7) holdSec = 5;
  else if (recoveryDay > 3) holdSec = 3;

  let level = 'easy';
  if (reps >= 15) level = 'hard';
  else if (reps >= 10) level = 'medium';

  return { level, reps, holdSec, sets };
}

export function getDoctorInviteCode(user) {
  const str = (user?.email || user?.uid || 'doctor@simats.com').toLowerCase();
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    hash = (hash << 5) - hash + str.charCodeAt(i);
    hash |= 0;
  }
  const positiveHash = Math.abs(hash);
  const code = (positiveHash % 900000 + 100000).toString();
  return code;
}

