import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { 
  BarChart, Bar, XAxis, YAxis, CartesianGrid, 
  Tooltip, ResponsiveContainer, Legend, LineChart, Line, Cell 
} from 'recharts';
import { TrendingUp, Users, Activity, FileText } from 'lucide-react';

const StudyComparisonPage = () => {
  const { data: comparison, isLoading } = useQuery({
    queryKey: ['study-comparison'],
    queryFn: dashboardApi.getStudyComparison,
  });

  const adherenceData = [
    { name: 'Static', score: 72, color: '#64748B' },
    { name: 'Dynamic', score: 88, color: '#00897B' },
  ];

  const painData = [
    { day: 'Day 1', static: 7.2, dynamic: 7.4 },
    { day: 'Day 3', static: 6.5, dynamic: 5.8 },
    { day: 'Day 7', static: 5.4, dynamic: 3.2 },
    { day: 'Day 14', static: 3.2, dynamic: 1.5 },
  ];

  return (
    <div className="space-y-8">
      <header>
        <h1 className="text-3xl font-display font-bold text-text-primary">Study Comparison</h1>
        <p className="text-text-secondary mt-1">Analyzing the efficacy of Static vs. Dynamic adaptive therapeutics</p>
      </header>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        <Card className="h-[450px]">
          <div className="flex items-center justify-between mb-8">
            <div>
              <h2 className="text-lg font-bold">Average Adherence Rate</h2>
              <p className="text-xs text-text-secondary">Completion percentage across groups</p>
            </div>
            <Badge variant="teal">30-Day Analysis</Badge>
          </div>
          <ResponsiveContainer width="100%" height="80%">
            <BarChart data={adherenceData} layout="vertical">
              <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#F1F5F9" />
              <XAxis type="number" domain={[0, 100]} hide />
              <YAxis dataKey="name" type="category" axisLine={false} tickLine={false} tick={{ fontSize: 14, fontWeight: 'bold' }} />
              <Tooltip 
                cursor={{ fill: 'transparent' }}
                contentStyle={{ borderRadius: '12px', border: 'none', boxShadow: '0 4px 20px rgba(0,0,0,0.1)' }}
              />
              <Bar dataKey="score" radius={[0, 8, 8, 0]} barSize={40}>
                {adherenceData.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
          <div className="mt-4 flex justify-between px-4">
            <p className="text-sm font-bold text-primary">Dynamic Algorithm: +16% Efficiency</p>
          </div>
        </Card>

        <Card className="h-[450px]">
          <div className="flex items-center justify-between mb-8">
            <div>
              <h2 className="text-lg font-bold">Pain Trajectory Comparison</h2>
              <p className="text-xs text-text-secondary">Mean reported pain level (0-10)</p>
            </div>
            <Activity className="text-danger" size={20} />
          </div>
          <ResponsiveContainer width="100%" height="80%">
            <LineChart data={painData}>
              <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#F1F5F9" />
              <XAxis dataKey="day" axisLine={false} tickLine={false} tick={{ fontSize: 12 }} />
              <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 12 }} domain={[0, 10]} />
              <Tooltip contentStyle={{ borderRadius: '12px', border: 'none', boxShadow: '0 4px 20px rgba(0,0,0,0.1)' }} />
              <Legend verticalAlign="top" align="right" height={36} />
              <Line name="Static" type="monotone" dataKey="static" stroke="#64748B" strokeWidth={2} dot={true} />
              <Line name="Dynamic" type="monotone" dataKey="dynamic" stroke="#00897B" strokeWidth={4} dot={{ r: 6 }} />
            </LineChart>
          </ResponsiveContainer>
        </Card>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <Card className="border-l-4 border-primary">
          <div className="flex items-center gap-3 mb-4">
            <Users size={20} className="text-primary" />
            <h3 className="font-bold">Cohort Size</h3>
          </div>
          <div className="space-y-2">
            <div className="flex justify-between text-sm">
              <span className="text-text-secondary">Static Group</span>
              <span className="font-bold">128 Patients</span>
            </div>
            <div className="flex justify-between text-sm">
              <span className="text-text-secondary">Dynamic Group</span>
              <span className="font-bold">142 Patients</span>
            </div>
          </div>
        </Card>

        <Card className="border-l-4 border-success">
          <div className="flex items-center gap-3 mb-4">
            <TrendingUp size={20} className="text-success" />
            <h3 className="font-bold">Recovery Speed</h3>
          </div>
          <p className="text-sm text-text-secondary">
            Dynamic group reached "Pain-Free" state <span className="text-success font-bold">2.4 days faster</span> on average.
          </p>
        </Card>

        <Card className="border-l-4 border-accent-blue">
          <div className="flex items-center gap-3 mb-4">
            <FileText size={20} className="text-accent-blue" />
            <h3 className="font-bold">Latest Findings</h3>
          </div>
          <p className="text-sm text-text-secondary">
            Patient feedback indicates higher satisfaction with auto-adjusting intensities.
          </p>
        </Card>
      </div>
    </div>
  );
};

export default StudyComparisonPage;
