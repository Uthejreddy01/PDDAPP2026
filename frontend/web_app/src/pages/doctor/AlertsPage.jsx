import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { Bell, AlertTriangle, AlertCircle, ChevronRight, User as UserIcon } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const AlertsPage = () => {
  const navigate = useNavigate();
  const { data: stats } = useQuery({
    queryKey: ['doctor-stats'],
    queryFn: dashboardApi.getDoctorStats,
  });

  const alerts = stats?.alerts || [];

  return (
    <div className="space-y-8">
      <header>
        <h1 className="text-3xl font-display font-bold text-text-primary">Clinical Alerts</h1>
        <p className="text-text-secondary mt-1">High-priority patient events requiring review</p>
      </header>

      <div className="grid grid-cols-1 gap-4">
        {alerts.map((alert, i) => (
          <Card 
            key={i} 
            className={`border-l-4 p-6 hover:shadow-md transition-all cursor-pointer ${
              alert.isHigh ? 'border-danger bg-red-50/20' : 'border-warning bg-amber-50/20'
            }`}
            onClick={() => navigate(`/doctor/patients/${alert.patientId}`)}
          >
            <div className="flex items-center gap-6">
              <div className={`w-12 h-12 rounded-full flex items-center justify-center text-white ${
                alert.isHigh ? 'bg-danger' : 'bg-warning'
              }`}>
                {alert.isHigh ? <AlertCircle size={24} /> : <AlertTriangle size={24} />}
              </div>
              <div className="flex-1">
                <div className="flex items-center gap-3 mb-1">
                  <h3 className="font-bold text-lg text-text-primary">{alert.name}</h3>
                  <Badge variant={alert.isHigh ? 'red' : 'amber'}>
                    {alert.isHigh ? 'HIGH RISK' : 'STALLED PROGRESS'}
                  </Badge>
                </div>
                <p className="text-text-secondary">{alert.description}</p>
                <div className="flex items-center gap-4 mt-3 text-xs text-text-secondary">
                  <span className="flex items-center gap-1">
                    <UserIcon size={12} />
                    ID: {alert.patientId.slice(0, 8)}
                  </span>
                  <span>•</span>
                  <span>Triggered 2 hours ago</span>
                </div>
              </div>
              <Button variant="ghost" className="gap-2">
                Review Profile
                <ChevronRight size={18} />
              </Button>
            </div>
          </Card>
        ))}

        {alerts.length === 0 && (
          <div className="text-center py-24 bg-gray-50 rounded-2xl border-2 border-dashed border-gray-200">
            <Bell size={48} className="mx-auto text-gray-300 mb-4" />
            <h3 className="text-lg font-bold text-text-primary">No Active Alerts</h3>
            <p className="text-text-secondary mt-1">All patient trajectories are currently within normal range.</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default AlertsPage;
