import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { logApi } from '../../api/log.api';
import { reportApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { StatCard } from '../../components/ui/InputAndStats';
import { 
  ChevronLeft, FileText, Activity, MessageSquare, 
  Settings, Download, Calendar, ArrowRight, Save
} from 'lucide-react';
import { 
  LineChart, Line, XAxis, YAxis, CartesianGrid, 
  Tooltip, ResponsiveContainer, BarChart, Bar 
} from 'recharts';
import { formatDate } from '../../utils/algorithmUtils';
import { motion } from 'framer-motion';

const PatientDetailPage = () => {
  const { patientId } = useParams();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('overview');

  const { data: patient, isLoading: loadingPatient } = useQuery({
    queryKey: ['patient', patientId],
    queryFn: () => userApi.getUser(patientId),
    refetchInterval: 3000,
  });

  const { data: logs } = useQuery({
    queryKey: ['logs', patientId],
    queryFn: () => logApi.getLogsForUser(patientId),
    enabled: !!patientId,
    refetchInterval: 3000,
  });

  const exportMutation = useMutation({
    mutationFn: () => reportApi.exportPdf(patientId),
    onSuccess: (blob) => {
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `Report_${patient.name}_${new Date().toLocaleDateString()}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
    }
  });

  if (loadingPatient) return <div className="p-8">Loading patient details...</div>;

  const chartData = logs?.map(log => ({
    date: formatDate(log.date).split(',')[0],
    pain: log.painLevel,
    completed: log.exercises?.filter(e => e.completed).length || 0,
    total: log.exercises?.length || 0,
  })).reverse();

  const avgPain = logs && logs.length > 0
    ? (logs.reduce((sum, l) => sum + (l.painLevel || 0), 0) / logs.length).toFixed(2)
    : (patient?.latestPain ? Number(patient.latestPain).toFixed(2) : '0.00');

  const adherence = logs && logs.length > 0
    ? ((logs.filter(l => l.overallStatus === 'completed' || l.completed).length / logs.length) * 100).toFixed(2)
    : (patient?.adherence ? Number(patient.adherence).toFixed(2) : '100.00');

  return (
    <div className="space-y-8">
      <header className="flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="sm" onClick={() => navigate('/doctor/patients')}>
            <ChevronLeft size={20} />
          </Button>
          <div className="w-16 h-16 rounded-2xl bg-primary-light flex items-center justify-center text-primary-dark text-2xl font-bold">
            {patient?.name ? patient.name.charAt(0) : 'P'}
          </div>
          <div>
            <h1 className="text-2xl font-display font-bold text-text-primary">{patient?.name || 'Patient Overview'}</h1>
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <span>{patient?.gender || 'Patient'}</span>
              <span>•</span>
              <span>{patient?.email || ''}</span>
            </div>
          </div>
        </div>
        <div className="flex gap-3">
          <Button variant="outline" className="gap-2" onClick={() => exportMutation.mutate()}>
            <Download size={18} />
            Export PDF
          </Button>
          <Button className="gap-2" onClick={() => navigate(`/doctor/patients/${patientId}/recommend`)}>
            <MessageSquare size={18} />
            Message
          </Button>
        </div>
      </header>

      <div className="flex border-b border-gray-100 gap-8 overflow-x-auto no-scrollbar">
        {['overview', 'logs', 'charts', 'settings'].map(tab => (
          <button
            key={tab}
            onClick={() => setActiveTab(tab)}
            className={`pb-4 px-2 text-sm font-bold capitalize transition-all relative ${
              activeTab === tab ? 'text-primary' : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            {tab}
            {activeTab === tab && (
              <motion.div layoutId="tab-underline" className="absolute bottom-0 left-0 right-0 h-1 bg-primary rounded-full" />
            )}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
        <div className="lg:col-span-3 space-y-8">
          {activeTab === 'overview' && (
            <div className="space-y-8">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                <StatCard title="Recovery Day" value={patient?.recoveryDay || 1} icon={Calendar} colorClass="text-accent-blue" />
                <StatCard title="Avg. Pain" value={avgPain} icon={Activity} colorClass="text-danger" />
                <StatCard title="Adherence" value={adherence} unit="%" icon={Save} colorClass="text-success" />
              </div>

              <Card>
                <h2 className="text-lg font-bold mb-6">Current Protocol</h2>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
                  <div className="space-y-4">
                    <div className="flex justify-between p-4 rounded-xl bg-gray-50">
                      <span className="text-text-secondary">Algorithm Mode</span>
                      <Badge variant={patient?.algorithmMode === 'dynamic' ? 'teal' : 'gray'}>
                        {patient?.algorithmMode ? patient.algorithmMode.toUpperCase() : 'STATIC'}
                      </Badge>
                    </div>
                    <div className="flex justify-between p-4 rounded-xl bg-gray-50">
                      <span className="text-text-secondary">Intensity Level</span>
                      <Badge variant="amber">{patient?.assignedIntensityLevel?.toUpperCase() || 'MEDIUM'}</Badge>
                    </div>
                  </div>
                  <div className="space-y-4">
                    <div className="flex justify-between px-2">
                      <span className="text-sm font-medium">Daily Target</span>
                      <span className="text-sm text-text-secondary">
                        {patient?.assignedSets || 3} Sets / {patient?.assignedReps || 12} Reps ({patient?.assignedHoldSec || 5}s Hold)
                      </span>
                    </div>
                    <div className="flex justify-between px-2">
                      <span className="text-sm font-medium">Surgery Date</span>
                      <span className="text-sm text-text-secondary">{formatDate(patient?.surgeryDate)}</span>
                    </div>
                  </div>
                </div>
              </Card>

              <Card>
                <div className="flex items-center justify-between mb-6">
                  <h2 className="text-lg font-bold">Recent Exercise Logs</h2>
                  <Button variant="ghost" size="sm" onClick={() => setActiveTab('logs')}>View all logs</Button>
                </div>
                <div className="space-y-4">
                  {logs?.slice(0, 3).map(log => (
                    <div key={log.id} className="p-4 border border-gray-100 rounded-xl flex items-center justify-between hover:border-primary/20 transition-all">
                      <div className="flex items-center gap-4">
                        <div className={`w-10 h-10 rounded-full flex items-center justify-center text-white font-bold ${
                          log.painLevel <= 3 ? 'bg-success' : log.painLevel <= 6 ? 'bg-warning' : 'bg-danger'
                        }`}>
                          {log.painLevel}
                        </div>
                        <div>
                          <p className="font-bold text-sm">{formatDate(log.date)}</p>
                          <p className="text-xs text-text-secondary">
                            {log.exercises?.filter(e => e.completed).length || 0} of {log.exercises?.length || 0} exercises completed {log.romMm ? `• ${log.romMm}mm ROM` : ''}
                          </p>
                        </div>
                      </div>
                      <ArrowRight size={18} className="text-gray-300" />
                    </div>
                  ))}
                  {(!logs || logs.length === 0) && (
                    <p className="text-sm text-text-secondary text-center py-6">No logs submitted yet for this patient.</p>
                  )}
                </div>
              </Card>
            </div>
          )}

          {activeTab === 'charts' && (
            <div className="space-y-8">
              <Card className="h-96">
                <h2 className="text-lg font-bold mb-6">Pain Trend Over Time</h2>
                <ResponsiveContainer width="100%" height="80%">
                  <LineChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#F1F5F9" />
                    <XAxis dataKey="date" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#64748B' }} />
                    <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#64748B' }} domain={[0, 10]} />
                    <Tooltip contentStyle={{ borderRadius: '12px', border: 'none', boxShadow: '0 4px 20px rgba(0,0,0,0.1)' }} />
                    <Line type="monotone" dataKey="pain" stroke="#00897B" strokeWidth={3} dot={{ fill: '#00897B', strokeWidth: 2, r: 4 }} />
                  </LineChart>
                </ResponsiveContainer>
              </Card>

              <Card className="h-96">
                <h2 className="text-lg font-bold mb-6">Exercise Completion</h2>
                <ResponsiveContainer width="100%" height="80%">
                  <BarChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#F1F5F9" />
                    <XAxis dataKey="date" axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#64748B' }} />
                    <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 12, fill: '#64748B' }} />
                    <Tooltip contentStyle={{ borderRadius: '12px', border: 'none', boxShadow: '0 4px 20px rgba(0,0,0,0.1)' }} />
                    <Bar dataKey="completed" fill="#2F80ED" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </Card>
            </div>
          )}

          {activeTab === 'logs' && (
            <Card>
              <h2 className="text-lg font-bold mb-6">Complete Exercise History & Pain Logs</h2>
              <div className="space-y-6">
                {logs?.map(log => (
                  <div key={log.id} className="p-6 border border-gray-100 rounded-2xl hover:shadow-sm transition-all space-y-4 bg-surface">
                    <div className="flex items-start justify-between">
                      <div className="flex items-center gap-4">
                        <div className={`w-12 h-12 rounded-2xl flex items-center justify-center text-white text-lg font-bold shadow-sm ${
                          log.painLevel <= 3 ? 'bg-success' : log.painLevel <= 6 ? 'bg-warning' : 'bg-danger'
                        }`}>
                          {log.painLevel}
                        </div>
                        <div>
                          <p className="font-bold text-text-primary text-base">{formatDate(log.date)}</p>
                          <p className="text-xs text-text-secondary capitalize flex items-center gap-2 mt-0.5">
                            <span>Status: <strong>{log.overallStatus || 'completed'}</strong></span>
                            {log.romMm && <span>• ROM: <strong>{log.romMm} mm</strong></span>}
                          </p>
                        </div>
                      </div>
                      <Badge variant={log.reportedBy === 'self' ? 'teal' : 'purple'}>
                        {log.reportedBy ? log.reportedBy.toUpperCase() : 'SELF'} REPORT
                      </Badge>
                    </div>

                    {/* Itemized Exercise List with Ticks */}
                    {log.exercises && log.exercises.length > 0 && (
                      <div className="bg-gray-50 p-4 rounded-xl space-y-2">
                        <p className="text-xs font-bold text-text-secondary uppercase tracking-wider">Exercise Breakdown</p>
                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 mt-2">
                          {log.exercises.map((ex, idx) => (
                            <div key={idx} className="flex items-center justify-between p-2.5 bg-white rounded-lg border border-gray-100 text-xs">
                              <span className="font-medium text-text-primary">{ex.name}</span>
                              <span className={`px-2 py-0.5 rounded-full font-bold text-[10px] ${
                                ex.completed ? 'bg-success/15 text-success-dark' : 'bg-gray-100 text-text-secondary'
                              }`}>
                                {ex.completed ? 'Completed ✓' : 'Pending'}
                              </span>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}

                    <div className="bg-gray-50 p-4 rounded-xl">
                      <p className="text-xs font-bold text-text-secondary uppercase tracking-wider mb-1">Patient Feedback</p>
                      <p className="text-sm text-text-primary italic">"{log.feedback || 'No feedback notes entered'}"</p>
                    </div>
                  </div>
                ))}
                {(!logs || logs.length === 0) && (
                  <p className="text-sm text-text-secondary text-center py-10">No exercise logs found for this patient.</p>
                )}
              </div>
            </Card>
          )}
        </div>

        <div className="space-y-6">
          <Card className="sticky top-24">
            <h2 className="text-lg font-bold mb-4">Clinical Actions</h2>
            <div className="space-y-3">
              <Button variant="outline" className="w-full justify-start gap-2 text-sm" onClick={() => navigate(`/doctor/patients/${patientId}/override`)}>
                <Settings size={18} />
                Intensity Override
              </Button>
              <Button variant="outline" className="w-full justify-start gap-2 text-sm" onClick={() => navigate(`/doctor/patients/${patientId}/debug`)}>
                <Activity size={18} />
                Algorithm Debug
              </Button>
              <Button variant="outline" className="w-full justify-start gap-2 text-sm" onClick={() => navigate(`/doctor/patients/${patientId}/chart`)}>
                <FileText size={18} />
                Pain & Adherence Chart
              </Button>
              <Button variant="outline" className="w-full justify-start gap-2 text-sm" onClick={() => navigate(`/doctor/patients/${patientId}/export`)}>
                <Download size={18} />
                Export Clinical Report
              </Button>
              <Button variant="primary" className="w-full justify-start gap-2 text-sm" onClick={() => navigate(`/doctor/patients/${patientId}/recommend`)}>
                <MessageSquare size={18} />
                Send Recommendation
              </Button>
              <div className="pt-4 border-t border-gray-100 mt-4">
                <p className="text-xs text-text-secondary mb-2">Algorithm mode is currently set to {patient?.algorithmMode || 'dynamic'}.</p>
                <Button variant="secondary" size="sm" className="w-full text-xs">
                  Switch to {patient?.algorithmMode === 'dynamic' ? 'Static' : 'Dynamic'}
                </Button>
              </div>
            </div>
          </Card>
        </div>

      </div>
    </div>
  );
};

export default PatientDetailPage;
