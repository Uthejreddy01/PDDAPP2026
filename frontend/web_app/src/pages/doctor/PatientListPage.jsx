import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { reportApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { Search, Filter, ChevronRight, User as UserIcon, Calendar, Activity, X, Copy, Check, RefreshCw, Key } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';

import { useAuthStore } from '../../store/authStore';
import { getDoctorInviteCode } from '../../utils/algorithmUtils';

const PatientListPage = () => {
  const navigate = useNavigate();
  const { user } = useAuthStore();
  const [searchTerm, setSearchTerm] = useState('');
  const [showInviteModal, setShowInviteModal] = useState(false);
  const [inviteCode, setInviteCode] = useState(() => getDoctorInviteCode(user));
  const [copied, setCopied] = useState(false);

  const { data: patients, isLoading } = useQuery({
    queryKey: ['patients'],
    queryFn: userApi.getAllPatients,
  });

  const handleGenerateCode = async () => {
    try {
      const res = await reportApi.generateInviteCode();
      setInviteCode(res.code || res.inviteCode || getDoctorInviteCode(user));
    } catch {
      setInviteCode(getDoctorInviteCode(user));
    }
  };


  const handleCopyCode = () => {
    navigator.clipboard.writeText(inviteCode);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const filteredPatients = patients?.filter(p => 
    p.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    p.email.toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div className="space-y-8">
      <header className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-display font-bold text-text-primary">Patients</h1>
          <p className="text-text-secondary mt-1">Manage and monitor your assigned patients</p>
        </div>
        <Button className="gap-2" onClick={() => { setShowInviteModal(true); handleGenerateCode(); }}>
          <UserIcon size={18} />
          Invite New Patient
        </Button>
      </header>

      {/* Invite Code Modal */}
      <AnimatePresence>
        {showInviteModal && (
          <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-[100] flex items-center justify-center p-4">
            <motion.div 
              initial={{ scale: 0.95, opacity: 0 }}
              animate={{ scale: 1, opacity: 1 }}
              exit={{ scale: 0.95, opacity: 0 }}
              className="bg-white rounded-2xl p-6 max-w-md w-full shadow-2xl relative border border-gray-100 space-y-6"
            >
              <div className="flex items-center justify-between border-b pb-4">
                <div className="flex items-center space-x-3">
                  <div className="p-2.5 bg-teal-50 text-teal-600 rounded-xl">
                    <Key className="w-5 h-5" />
                  </div>
                  <div>
                    <h3 className="font-bold text-gray-900 text-lg">Patient Invite Code</h3>
                    <p className="text-xs text-gray-500">6-Digit Clinic Access Token</p>
                  </div>
                </div>
                <button 
                  onClick={() => setShowInviteModal(false)}
                  className="p-1 text-gray-400 hover:text-gray-600 rounded-lg"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              <div className="text-center py-4 space-y-3 bg-teal-50/50 rounded-2xl border border-teal-100">
                <p className="text-xs uppercase font-bold text-teal-700 tracking-wider">Share this code with your patient</p>
                <div className="text-4xl font-mono font-black text-teal-900 tracking-widest py-2">
                  {inviteCode}
                </div>
                <p className="text-xs text-gray-500 px-4">
                  The patient enters this code during onboarding to link their account directly to your clinical portal.
                </p>
              </div>

              <div className="flex items-center gap-3">
                <Button 
                  variant="outline" 
                  className="flex-1 gap-2 text-sm" 
                  onClick={handleGenerateCode}
                >
                  <RefreshCw size={16} />
                  New Code
                </Button>
                <Button 
                  className="flex-1 gap-2 text-sm bg-teal-600 hover:bg-teal-700 text-white" 
                  onClick={handleCopyCode}
                >
                  {copied ? <Check size={16} /> : <Copy size={16} />}
                  {copied ? 'Copied!' : 'Copy Code'}
                </Button>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>

      <Card className="p-0 overflow-hidden">
        <div className="p-4 border-b border-gray-100 flex flex-col md:flex-row gap-4 items-center justify-between bg-gray-50/50">
          <div className="relative w-full md:w-96">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary" size={18} />
            <input 
              type="text"
              placeholder="Search by name or email..."
              className="w-full pl-10 pr-4 py-2 rounded-lg border border-gray-200 focus:ring-2 focus:ring-primary outline-none text-sm"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
          </div>
          <div className="flex gap-2 w-full md:w-auto">
            <Button variant="outline" size="sm" className="gap-2 flex-1 md:flex-none">
              <Filter size={16} />
              Filter
            </Button>
          </div>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left">
            <thead>
              <tr className="bg-gray-50/50 text-[10px] uppercase tracking-wider font-bold text-text-secondary border-b border-gray-100">
                <th className="px-6 py-4">Patient</th>
                <th className="px-6 py-4">Recovery Status</th>
                <th className="px-6 py-4">Algorithm</th>
                <th className="px-6 py-4">Latest Pain</th>
                <th className="px-6 py-4">Adherence</th>
                <th className="px-6 py-4"></th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-100">
              {isLoading ? (
                [...Array(5)].map((_, i) => (
                  <tr key={i} className="animate-pulse">
                    <td className="px-6 py-4"><div className="h-10 w-40 bg-gray-100 rounded" /></td>
                    <td className="px-6 py-4"><div className="h-6 w-20 bg-gray-100 rounded" /></td>
                    <td className="px-6 py-4"><div className="h-6 w-20 bg-gray-100 rounded" /></td>
                    <td className="px-6 py-4"><div className="h-8 w-8 bg-gray-100 rounded-full" /></td>
                    <td className="px-6 py-4"><div className="h-6 w-24 bg-gray-100 rounded" /></td>
                    <td className="px-6 py-4"></td>
                  </tr>
                ))
              ) : filteredPatients?.map((patient) => {
                const targetId = patient.uid || patient.id || 'p1';
                const formattedAdherence = Number(patient.adherence || 0).toFixed(2);
                return (
                  <tr 
                    key={targetId} 
                    className="hover:bg-gray-50 transition-colors cursor-pointer group"
                    onClick={() => navigate(`/doctor/patients/${targetId}`)}
                  >
                    <td className="px-6 py-6">
                      <div className="flex items-center gap-3">
                        <div className="w-10 h-10 rounded-full bg-primary-light flex items-center justify-center text-primary-dark font-bold">
                          {patient.name.charAt(0)}
                        </div>
                        <div>
                          <p className="font-bold text-text-primary group-hover:text-primary transition-colors">
                            {patient.name} <span className="text-primary font-bold text-xs">[{patient.condition || 'Oral Surgery'}]</span>
                          </p>
                          <p className="text-xs text-text-secondary">{patient.email} • {patient.address || 'Local Clinic'}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-6">
                      <div className="flex items-center gap-2">
                        <Calendar size={14} className="text-text-secondary" />
                        <span className="text-sm font-medium">Day {patient.recoveryDay || 1}</span>
                      </div>
                    </td>
                    <td className="px-6 py-6">
                      <Badge variant={patient.algorithmMode === 'dynamic' ? 'teal' : 'gray'}>
                        {patient.algorithmMode ? patient.algorithmMode.toUpperCase() : 'STATIC'}
                      </Badge>
                    </td>
                    <td className="px-6 py-6">
                      <div className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold text-white ${
                        (patient.latestPain || 0) <= 3 ? 'bg-success' : (patient.latestPain || 0) <= 6 ? 'bg-warning' : 'bg-danger'
                      }`}>
                        {patient.latestPain || 0}
                      </div>
                    </td>
                    <td className="px-6 py-6">
                      <div className="flex items-center gap-2">
                        <div className="w-16 h-1.5 bg-gray-100 rounded-full overflow-hidden">
                          <div className="h-full bg-success" style={{ width: `${Math.min(100, Math.max(0, patient.adherence || 0))}%` }} />
                        </div>
                        <span className="text-xs font-bold">{formattedAdherence}%</span>
                      </div>
                    </td>
                    <td className="px-6 py-6 text-right">
                      <ChevronRight size={18} className="text-gray-300 group-hover:text-primary transition-colors inline-block" />
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
          {(!filteredPatients || filteredPatients.length === 0) && !isLoading && (
            <div className="text-center py-20">
              <p className="text-text-secondary">No patients found matching your search.</p>
            </div>
          )}
        </div>
      </Card>
    </div>
  );
};

export default PatientListPage;

