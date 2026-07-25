export const MOCK_USERS = {
  doctor: {
    id: 'd1',
    uid: 'd1',
    name: 'Dr. Sarah Wilson',
    email: 'doctor@example.com',
    role: 'doctor',
    isOnboarded: true,
  },
  patient: {
    id: 'p1',
    uid: 'p1',
    name: 'James Rodriguez',
    email: 'patient@example.com',
    role: 'patient',
    isOnboarded: true,
    recoveryDay: 12,
    algorithmMode: 'dynamic',
    assignedReps: 15,
    assignedSets: 3,
    assignedHoldSec: 10,
    surgeryDate: '2026-04-29',
  },
  caretaker: {
    id: 'c1',
    uid: 'c1',
    name: 'Emily Davis',
    email: 'caretaker@example.com',
    role: 'caretaker',
    isOnboarded: true,
  }
};

export const MOCK_PATIENTS = [
  {
    uid: 'p1',
    name: 'James Rodriguez',
    email: 'james@example.com',
    recoveryDay: 12,
    algorithmMode: 'dynamic',
    latestPain: 3,
    adherence: 85,
  },
  {
    uid: 'p2',
    name: 'Michael Chen',
    email: 'm.chen@example.com',
    recoveryDay: 5,
    algorithmMode: 'static',
    latestPain: 7,
    adherence: 40,
  },
  {
    uid: 'p3',
    name: 'Amina Okafor',
    email: 'amina.o@example.com',
    recoveryDay: 24,
    algorithmMode: 'dynamic',
    latestPain: 1,
    adherence: 98,
  },
  {
    uid: 'p4',
    name: 'Elena Rossi',
    email: 'elena@example.com',
    recoveryDay: 2,
    algorithmMode: 'static',
    latestPain: 9,
    adherence: 100,
  }
];

export const MOCK_EXERCISES = [
  { id: 1, name: 'Jaw Opening', description: 'Gently open your jaw as wide as possible without pain.', reps: 10, sets: 3, holdSec: 5 },
  { id: 2, name: 'Side-to-Side Slide', description: 'Slide your lower jaw slowly from left to right.', reps: 10, sets: 2, holdSec: 3 },
  { id: 3, name: 'Tongue Press', description: 'Press your tongue against the roof of your mouth.', reps: 15, sets: 3, holdSec: 10 },
  { id: 4, name: 'Resistance Opening', description: 'Place your thumb under your chin and provide light resistance while opening.', reps: 10, sets: 2, holdSec: 5 },
  { id: 5, name: 'Lip Pucker', description: 'Pucker your lips as if to kiss and hold.', reps: 10, sets: 2, holdSec: 5 }
];

export const MOCK_LOGS = [
  { 
    id: 7, 
    userId: 'p1', 
    date: '2026-07-24', 
    painLevel: 2, 
    romMm: 42,
    repsCompleted: 15, 
    setsCompleted: 3, 
    completed: true,
    overallStatus: 'completed',
    feedback: "Day 7: Full functional opening reached! Minimal discomfort.",
    reportedBy: 'self',
    exercises: [
      { exerciseId: 1, name: 'Jaw Opening', completed: true },
      { exerciseId: 2, name: 'Side-to-Side Slide', completed: true },
      { exerciseId: 3, name: 'Tongue Press', completed: true },
      { exerciseId: 4, name: 'Resistance Opening', completed: true }
    ],
    algorithmMode: 'dynamic',
    assignedIntensityLevel: 'advanced',
    assignedReps: 15,
    assignedSets: 3,
    assignedHoldSec: 10
  },
  { 
    id: 6, 
    userId: 'p1', 
    date: '2026-07-23', 
    painLevel: 3, 
    romMm: 38,
    repsCompleted: 15, 
    setsCompleted: 3, 
    completed: true,
    overallStatus: 'completed',
    feedback: "Day 6: Mild discomfort only. Holding 8 seconds easily.",
    reportedBy: 'self',
    exercises: [
      { exerciseId: 1, name: 'Jaw Opening', completed: true },
      { exerciseId: 2, name: 'Side-to-Side Slide', completed: true },
      { exerciseId: 3, name: 'Tongue Press', completed: true }
    ],
    algorithmMode: 'dynamic',
    assignedIntensityLevel: 'medium',
    assignedReps: 15,
    assignedSets: 3,
    assignedHoldSec: 8
  },
  { 
    id: 5, 
    userId: 'p1', 
    date: '2026-07-22', 
    painLevel: 4, 
    romMm: 34,
    repsCompleted: 12, 
    setsCompleted: 3, 
    completed: true,
    overallStatus: 'completed',
    feedback: "Day 5: Swelling reduced significantly.",
    reportedBy: 'self',
    exercises: [
      { exerciseId: 1, name: 'Jaw Opening', completed: true },
      { exerciseId: 2, name: 'Side-to-Side Slide', completed: true },
      { exerciseId: 3, name: 'Tongue Press', completed: true }
    ],
    algorithmMode: 'dynamic',
    assignedIntensityLevel: 'medium',
    assignedReps: 12,
    assignedSets: 3,
    assignedHoldSec: 6
  },
  { 
    id: 4, 
    userId: 'p1', 
    date: '2026-07-21', 
    painLevel: 5, 
    romMm: 30,
    repsCompleted: 12, 
    setsCompleted: 2, 
    completed: true,
    overallStatus: 'completed',
    feedback: "Day 4: Hold time increased to 5 seconds.",
    reportedBy: 'self',
    exercises: [
      { exerciseId: 1, name: 'Jaw Opening', completed: true },
      { exerciseId: 2, name: 'Side-to-Side Slide', completed: true },
      { exerciseId: 3, name: 'Tongue Press', completed: true }
    ],
    algorithmMode: 'dynamic',
    assignedIntensityLevel: 'medium',
    assignedReps: 12,
    assignedSets: 2,
    assignedHoldSec: 5
  },
  { 
    id: 3, 
    userId: 'p1', 
    date: '2026-07-20', 
    painLevel: 6, 
    romMm: 26,
    repsCompleted: 10, 
    setsCompleted: 2, 
    completed: true,
    overallStatus: 'completed',
    feedback: "Day 3: Exercises feeling smoother.",
    reportedBy: 'self',
    exercises: [
      { exerciseId: 1, name: 'Jaw Opening', completed: true },
      { exerciseId: 2, name: 'Side-to-Side Slide', completed: true }
    ],
    algorithmMode: 'dynamic',
    assignedIntensityLevel: 'easy',
    assignedReps: 10,
    assignedSets: 2,
    assignedHoldSec: 4
  },
  { 
    id: 2, 
    userId: 'p1', 
    date: '2026-07-19', 
    painLevel: 7, 
    romMm: 22,
    repsCompleted: 10, 
    setsCompleted: 2, 
    completed: true,
    overallStatus: 'completed',
    feedback: "Day 2: Slight improvement in mouth opening.",
    reportedBy: 'self',
    exercises: [
      { exerciseId: 1, name: 'Jaw Opening', completed: true },
      { exerciseId: 2, name: 'Side-to-Side Slide', completed: true }
    ],
    algorithmMode: 'dynamic',
    assignedIntensityLevel: 'easy',
    assignedReps: 10,
    assignedSets: 2,
    assignedHoldSec: 3
  },
  { 
    id: 1, 
    userId: 'p1', 
    date: '2026-07-18', 
    painLevel: 8, 
    romMm: 18,
    repsCompleted: 8, 
    setsCompleted: 1, 
    completed: true,
    overallStatus: 'completed',
    feedback: "Day 1 Post-Op: Jaw very stiff after surgery.",
    reportedBy: 'self',
    exercises: [
      { exerciseId: 1, name: 'Jaw Opening', completed: true }
    ],
    algorithmMode: 'dynamic',
    assignedIntensityLevel: 'easy',
    assignedReps: 8,
    assignedSets: 1,
    assignedHoldSec: 2
  }
];
