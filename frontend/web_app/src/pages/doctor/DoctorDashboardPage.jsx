import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { StatCard } from '../../components/ui/InputAndStats';
import { Users, Activity, AlertCircle, TrendingUp, Bell, Clock, ChevronRight } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';

const DoctorDashboardPage = () => {
  const navigate = useNavigate();
  const { data: stats, isLoading } = useQuery({
    queryKey: ['doctor-stats'],
    queryFn: dashboardApi.getDoctorStats,
  });

  return (
    <div className="space-y-8">
      <header className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-display font-bold text-text-primary">Clinical Dashboard</h1>
          <p className="text-text-secondary mt-1">Overview of your patient population recovery</p>
        </div>
        <div className="flex gap-3">
          <Button variant="outline" className="gap-2" onClick={() => navigate('/doctor/study')}>
            <TrendingUp size={18} />
            Study Comparison
          </Button>
          <Button className="gap-2" onClick={() => navigate('/doctor/patients')}>
            <Users size={18} />
            View Patients
          </Button>
        </div>
      </header>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard title="Active Patients" value={stats?.activePatients || 0} icon={Users} colorClass="text-primary" />
        <StatCard 
          title="Avg. Adherence" 
          value={stats?.averageAdherence !== undefined && stats?.averageAdherence !== null ? Number(stats.averageAdherence).toFixed(2) : '0.00'} 
          unit="%" 
          icon={TrendingUp} 
          colorClass="text-success" 
        />
        <StatCard 
          title="Avg. Pain Today" 
          value={stats?.averagePainToday !== undefined && stats?.averagePainToday !== null ? Number(stats.averagePainToday).toFixed(2) : '0.00'} 
          unit="/10" 
          icon={Activity} 
          colorClass="text-warning" 
        />
        <StatCard title="Needs Attention" value={stats?.needsAttentionCount || 0} icon={AlertCircle} colorClass="text-danger" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-6">
          <Card>
            <div className="flex items-center justify-between mb-6">
              <h2 className="text-xl font-bold flex items-center gap-2">
                <Bell size={20} className="text-danger" />
                Urgent Alerts
              </h2>
              <Badge variant="red">{stats?.alerts?.length || 0} High Priority</Badge>
            </div>

            <div className="space-y-4">
              {stats?.alerts?.map((alert, i) => (
                <motion.div
                  key={i}
                  initial={{ opacity: 0, x: -20 }}
                  animate={{ opacity: 1, x: 0 }}
                  transition={{ delay: i * 0.1 }}
                  className="flex items-center gap-4 p-4 rounded-xl bg-red-50/50 border border-red-100 group cursor-pointer hover:shadow-md transition-all"
                  onClick={() => navigate(`/doctor/patients/${alert.patientId || alert.id || 'p2'}`)}
                >
                  <div className="w-10 h-10 rounded-full bg-white flex items-center justify-center text-danger shadow-sm">
                    <AlertCircle size={20} />
                  </div>
                  <div className="flex-1">
                    <h3 className="font-bold text-text-primary">{alert.name}</h3>
                    <p className="text-sm text-text-secondary">{alert.description}</p>
                  </div>
                  <div className="text-right">
                    <Button variant="ghost" size="sm" className="group-hover:translate-x-1 transition-transform">
                      <ChevronRight size={18} />
                    </Button>
                  </div>
                </motion.div>
              ))}
              {(!stats?.alerts || stats.alerts.length === 0) && (
                <div className="text-center py-12 text-text-secondary">
                  <div className="w-16 h-16 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-4">
                    <CheckCircle size={32} className="text-success opacity-20" />
                  </div>
                  <p>All patients are on track today.</p>
                </div>
              )}
            </div>
          </Card>
        </div>

        <div className="space-y-6">
          <Card>
            <h2 className="text-lg font-bold mb-4 flex items-center gap-2">
              <Clock size={20} className="text-primary" />
              Recent Activity
            </h2>
            <div className="space-y-6">
              {stats?.recentActivity?.map((activity, i) => (
                <div key={i} className="flex gap-4 relative">
                  {i !== stats.recentActivity.length - 1 && (
                    <div className="absolute left-2.5 top-8 w-px h-10 bg-gray-100" />
                  )}
                  <div className={`w-5 h-5 rounded-full mt-1 shrink-0 ${activity.isAlert ? 'bg-danger' : 'bg-primary-light'}`} />
                  <div>
                    <p className="text-sm font-bold text-text-primary">{activity.title}</p>
                    <p className="text-xs text-text-secondary">{activity.desc}</p>
                    <p className="text-[10px] text-text-secondary mt-1">{activity.time}</p>
                  </div>
                </div>
              ))}
            </div>
          </Card>

          <Card className="bg-doctor text-white border-none shadow-doctor/30">
            <h2 className="text-lg font-bold mb-2">Researcher Note</h2>
            <p className="text-sm opacity-90 leading-relaxed">
              Dynamic algorithm mode shows 15% better adherence compared to static mode in the last 30 days.
            </p>
            <Button variant="ghost" className="text-white p-0 mt-4 h-auto text-xs hover:bg-transparent hover:underline">
              View study data →
            </Button>
          </Card>
        </div>
      </div>
    </div>
  );
};

const CheckCircle = ({ size, className }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className={className}>
    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" />
  </svg>
);

export default DoctorDashboardPage;
