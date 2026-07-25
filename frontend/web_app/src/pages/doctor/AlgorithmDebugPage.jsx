import React from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { logApi } from '../../api/log.api';
import { Card, Badge, Button } from '../../components/ui/BaseUI';
import { Code, Bug, ArrowLeft, Terminal, Activity, TrendingUp } from 'lucide-react';
import { formatDate } from '../../utils/algorithmUtils';

const AlgorithmDebugPage = () => {
  const { patientId } = useParams();
  const navigate = useNavigate();

  const { data: patient } = useQuery({
    queryKey: ['patient', patientId],
    queryFn: () => userApi.getUser(patientId),
  });

  const { data: logs } = useQuery({
    queryKey: ['logs', patientId],
    queryFn: () => logApi.getLogsForUser(patientId),
  });

  return (
    <div className="space-y-8">
      <header className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate(-1)}>
          <ArrowLeft size={20} />
        </Button>
        <div>
          <h1 className="text-3xl font-display font-bold text-text-primary">Algorithm Decision Trace</h1>
          <p className="text-text-secondary mt-1">Inspecting logic decisions for {patient?.name}</p>
        </div>
      </header>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="md:col-span-1 space-y-6">
          <Card>
            <h2 className="text-lg font-bold mb-4 flex items-center gap-2">
              <Activity size={18} className="text-primary" />
              Patient Context
            </h2>
            <div className="space-y-4 text-sm">
              <div className="flex justify-between">
                <span className="text-text-secondary">Current Phase</span>
                <span className="font-bold">Day {patient?.recoveryDay}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-text-secondary">Algorithm Mode</span>
                <Badge variant={patient?.algorithmMode === 'dynamic' ? 'teal' : 'gray'}>
                  {patient?.algorithmMode?.toUpperCase()}
                </Badge>
              </div>
              <div className="flex justify-between">
                <span className="text-text-secondary">Last Log Pain</span>
                <span className="font-bold">{patient?.latestPain || 0}/10</span>
              </div>
            </div>
          </Card>

          <Card className="bg-gray-900 text-green-400 font-mono text-xs p-4 overflow-hidden">
            <div className="flex items-center gap-2 mb-4 border-b border-gray-800 pb-2">
              <Terminal size={14} />
              <span>Logic Engine State</span>
            </div>
            <pre className="whitespace-pre-wrap">
{`{
  "recovery_day": ${patient?.recoveryDay},
  "avg_pain_7d": 3.4,
  "adherence_score": 0.88,
  "threshold_low": 3,
  "threshold_high": 7,
  "next_action": "INCREASE_INTENSITY"
}`}
            </pre>
          </Card>
        </div>

        <div className="md:col-span-2">
          <Card className="p-0 overflow-hidden">
            <div className="p-4 bg-gray-50 border-b border-gray-100 font-bold text-sm">
              Recent Decision History
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-left text-sm">
                <thead>
                  <tr className="border-b border-gray-100 text-[10px] uppercase tracking-widest text-text-secondary font-bold">
                    <th className="px-6 py-4">Date</th>
                    <th className="px-6 py-4">Input Pain</th>
                    <th className="px-6 py-4">Decision</th>
                    <th className="px-6 py-4">Assigned Intensity</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {logs?.map((log, i) => (
                    <tr key={i} className="hover:bg-gray-50">
                      <td className="px-6 py-4 font-medium">{formatDate(log.date)}</td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-0.5 rounded-full text-xs font-bold ${
                          log.painLevel <= 3 ? 'bg-success/10 text-success' : 'bg-warning/10 text-warning'
                        }`}>
                          {log.painLevel}
                        </span>
                      </td>
                      <td className="px-6 py-4">
                        <div className="flex items-center gap-2">
                          <TrendingUp size={14} className="text-primary" />
                          <span>Stable / Progressing</span>
                        </div>
                      </td>
                      <td className="px-6 py-4 font-bold text-text-secondary">
                        {log.assignedReps}r / {log.assignedSets}s
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default AlgorithmDebugPage;
