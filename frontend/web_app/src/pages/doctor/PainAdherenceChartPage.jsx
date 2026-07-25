import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer, BarChart, Bar } from 'recharts';
import { ArrowLeft, TrendingUp, AlertTriangle, CheckCircle, Activity, Calendar } from 'lucide-react';

const mockChartData = [
  { day: 'Day 1', pain: 8, adherence: 60, reps: 6 },
  { day: 'Day 2', pain: 7, adherence: 80, reps: 8 },
  { day: 'Day 3', pain: 7, adherence: 100, reps: 10 },
  { day: 'Day 4', pain: 6, adherence: 90, reps: 9 },
  { day: 'Day 5', pain: 5, adherence: 100, reps: 10 },
  { day: 'Day 6', pain: 4, adherence: 100, reps: 10 },
  { day: 'Day 7', pain: 3, adherence: 100, reps: 10 },
];

export default function PainAdherenceChartPage() {
  const { patientId = 'P001' } = useParams();
  const navigate = useNavigate();
  const [timeframe, setTimeframe] = useState('7d');

  return (
    <div className="p-6 max-w-6xl mx-auto space-y-6">
      <button 
        onClick={() => navigate(-1)}
        className="flex items-center text-sm text-gray-500 hover:text-gray-700 transition"
      >
        <ArrowLeft className="w-4 h-4 mr-1" /> Back to Patient Profile
      </button>

      {/* Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-white p-6 rounded-xl border border-gray-100 shadow-sm">
        <div className="flex items-center space-x-3">
          <div className="p-3 bg-teal-50 text-teal-600 rounded-lg">
            <Activity className="w-6 h-6" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-gray-900">Pain vs. Adherence Analytics</h1>
            <p className="text-sm text-gray-500">Patient ID: {patientId} — Longitudinal recovery metrics</p>
          </div>
        </div>

        <div className="flex items-center space-x-2">
          {['7d', '14d', '30d'].map((t) => (
            <button
              key={t}
              onClick={() => setTimeframe(t)}
              className={`px-3 py-1.5 rounded-lg text-xs font-bold uppercase transition ${
                timeframe === t 
                  ? 'bg-teal-600 text-white shadow-sm' 
                  : 'bg-gray-100 text-gray-600 hover:bg-gray-200'
              }`}
            >
              {t}
            </button>
          ))}
        </div>
      </div>

      {/* Summary KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-white p-5 rounded-xl border border-gray-100 shadow-sm flex items-center space-x-4">
          <div className="p-3 bg-emerald-50 text-emerald-600 rounded-lg">
            <CheckCircle className="w-6 h-6" />
          </div>
          <div>
            <div className="text-2xl font-bold text-gray-900">90%</div>
            <div className="text-xs text-gray-500 font-medium">Avg. Exercise Adherence</div>
          </div>
        </div>

        <div className="bg-white p-5 rounded-xl border border-gray-100 shadow-sm flex items-center space-x-4">
          <div className="p-3 bg-blue-50 text-blue-600 rounded-lg">
            <TrendingUp className="w-6 h-6" />
          </div>
          <div>
            <div className="text-2xl font-bold text-gray-900">-5 pts</div>
            <div className="text-xs text-gray-500 font-medium">Pain Score Reduction</div>
          </div>
        </div>

        <div className="bg-white p-5 rounded-xl border border-gray-100 shadow-sm flex items-center space-x-4">
          <div className="p-3 bg-amber-50 text-amber-600 rounded-lg">
            <AlertTriangle className="w-6 h-6" />
          </div>
          <div>
            <div className="text-2xl font-bold text-gray-900">Low</div>
            <div className="text-xs text-gray-500 font-medium">Complication Risk</div>
          </div>
        </div>
      </div>

      {/* Main Dual Line Chart */}
      <div className="bg-white p-6 rounded-xl border border-gray-100 shadow-sm space-y-4">
        <h2 className="text-lg font-bold text-gray-800">Pain Level vs. Exercise Adherence Trend</h2>
        <div className="h-80 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={mockChartData} margin={{ top: 10, right: 30, left: 0, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
              <XAxis dataKey="day" stroke="#94a3b8" fontSize={12} />
              <YAxis yAxisId="left" stroke="#ef4444" fontSize={12} domain={[0, 10]} />
              <YAxis yAxisId="right" orientation="right" stroke="#10b981" fontSize={12} domain={[0, 100]} />
              <Tooltip />
              <Legend />
              <Line yAxisId="left" type="monotone" dataKey="pain" name="Pain Level (0-10)" stroke="#ef4444" strokeWidth={3} dot={{ r: 5 }} />
              <Line yAxisId="right" type="monotone" dataKey="adherence" name="Adherence (%)" stroke="#10b981" strokeWidth={3} dot={{ r: 5 }} />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Reps Completed Bar Chart */}
      <div className="bg-white p-6 rounded-xl border border-gray-100 shadow-sm space-y-4">
        <h2 className="text-lg font-bold text-gray-800">Daily Exercise Repetitions Completed</h2>
        <div className="h-60 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={mockChartData}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
              <XAxis dataKey="day" stroke="#94a3b8" fontSize={12} />
              <YAxis stroke="#64748b" fontSize={12} />
              <Tooltip />
              <Bar dataKey="reps" name="Reps Completed" fill="#0d9488" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}
