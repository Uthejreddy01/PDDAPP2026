import React, { useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import { userApi } from '../../api/user.api';
import { messageApi } from '../../api/shared.api';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { Shield, ArrowLeft, Send, Check } from 'lucide-react';
import { motion } from 'framer-motion';

const SendRecommendationPage = () => {
  const { patientId } = useParams();
  const navigate = useNavigate();
  const [messageText, setMessageText] = useState('');
  const [category, setCategory] = useState('General Recommendation');
  const [previewAsPatient, setPreviewAsPatient] = useState(false);
  const [applyOverride, setApplyOverride] = useState(false);

  const { data: patient, isLoading } = useQuery({
    queryKey: ['patient', patientId],
    queryFn: () => userApi.getUser(patientId),
  });

  const mutation = useMutation({
    mutationFn: (msg) => messageApi.sendMessage(msg),
    onSuccess: () => {
      if (applyOverride) {
        navigate(`/doctor/patients/${patientId}/override`);
      } else {
        navigate(`/doctor/patients/${patientId}`);
      }
    }
  });

  const handleSend = () => {
    mutation.mutate({
      senderId: 'd1',
      receiverId: patientId,
      content: messageText,
      category,
    });
  };

  const templates = [
    "Great work today!",
    "Try smaller jaw movements...",
    "I've adjusted your intensity...",
  ];

  if (isLoading) return <div className="p-8 text-center text-text-secondary">Loading patient details...</div>;

  return (
    <div className="max-w-2xl mx-auto space-y-8 pb-12">
      {/* Header */}
      <header className="flex items-center gap-4">
        <Button variant="ghost" size="sm" onClick={() => navigate(-1)} className="rounded-full w-10 h-10 p-0 flex items-center justify-center">
          <ArrowLeft size={20} className="text-text-secondary" />
        </Button>
        <div>
          <h1 className="text-2xl font-display font-bold text-text-primary">New Message</h1>
          <p className="text-text-secondary text-sm">Send recommendation or guidance</p>
        </div>
      </header>

      {/* Patient Card */}
      <Card className="border border-gray-100 p-6">
        <div className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-xl bg-purple-100 flex items-center justify-center text-doctor font-bold text-lg">
            {patient?.name ? patient.name.split(' ').map(n => n[0]).join('') : 'AT'}
          </div>
          <div>
            <h2 className="font-bold text-text-primary text-lg">{patient?.name || 'Patient'}</h2>
            <p className="text-xs text-text-secondary">Message will be delivered to: {patient?.email}</p>
          </div>
        </div>
      </Card>

      {/* Category Selection */}
      <div className="space-y-3">
        <span className="text-[10px] uppercase font-bold text-text-secondary tracking-widest block">Message Category</span>
        <div className="flex gap-4">
          {['General Recommendation', 'Pain Management'].map((cat) => (
            <button
              key={cat}
              onClick={() => setCategory(cat)}
              className={`flex-1 py-3 px-4 border rounded-xl text-xs font-bold transition-all ${
                category === cat 
                  ? 'bg-surface border-doctor text-doctor shadow-sm' 
                  : 'bg-white border-gray-100 text-text-secondary hover:bg-gray-50'
              }`}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      {/* Quick Templates */}
      <div className="space-y-3">
        <span className="text-[10px] uppercase font-bold text-text-secondary tracking-widest block">Quick Templates</span>
        <div className="space-y-2">
          {templates.map((tpl) => (
            <button
              key={tpl}
              onClick={() => setMessageText(tpl)}
              className="w-full text-left p-3.5 bg-gray-50/50 border border-gray-100 rounded-xl hover:bg-gray-50 transition-all text-sm text-text-primary"
            >
              {tpl}
            </button>
          ))}
        </div>
      </div>

      {/* Message Textbox */}
      <div className="space-y-1.5 relative">
        <textarea
          value={messageText}
          onChange={(e) => setMessageText(e.target.value.slice(0, 1000))}
          placeholder="Write your message here..."
          className="w-full min-h-[160px] p-4 rounded-xl border border-gray-200 focus:ring-2 focus:ring-doctor focus:border-transparent outline-none transition-all text-sm"
        />
        <div className="text-right text-xs text-text-secondary">
          {messageText.length}/1000
        </div>
      </div>

      {/* Options */}
      <div className="space-y-4">
        {/* Switch Card */}
        <Card className="bg-gray-50/50 border border-gray-100 p-4" animate={false}>
          <div className="flex items-center justify-between">
            <div>
              <h3 className="text-sm font-bold text-text-primary">Preview as patient sees it</h3>
              <p className="text-xs text-text-secondary">View message with user-end styling</p>
            </div>
            <button
              onClick={() => setPreviewAsPatient(!previewAsPatient)}
              className={`w-11 h-6 rounded-full transition-all duration-300 relative ${
                previewAsPatient ? 'bg-doctor' : 'bg-gray-300'
              }`}
            >
              <div 
                className={`w-4 h-4 rounded-full bg-white absolute top-1 transition-all duration-300 ${
                  previewAsPatient ? 'left-6' : 'left-1'
                }`}
              />
            </button>
          </div>
        </Card>

        {/* Checkbox Card */}
        <Card className="bg-gray-50/50 border border-gray-100 p-4" animate={false}>
          <div className="flex items-start gap-3">
            <button
              onClick={() => setApplyOverride(!applyOverride)}
              className={`w-5 h-5 rounded border flex items-center justify-center flex-shrink-0 mt-0.5 transition-all ${
                applyOverride ? 'bg-doctor border-doctor text-white' : 'bg-white border-gray-300'
              }`}
            >
              {applyOverride && <Check size={14} />}
            </button>
            <div>
              <h3 className="text-sm font-bold text-text-primary">Also apply plan override?</h3>
              <p className="text-xs text-text-secondary">Checking this will take you to the intensity override screen next</p>
            </div>
          </div>
        </Card>
      </div>

      {/* Action Button */}
      <Button 
        onClick={handleSend}
        className="w-full py-4 text-base font-bold bg-doctor hover:bg-doctor/90 flex items-center justify-center gap-2 text-white shadow-lg shadow-doctor/10"
        disabled={!messageText || mutation.isPending}
      >
        <Send size={18} />
        {mutation.isPending ? 'Sending...' : 'Send Recommendation'}
      </Button>

      {/* Security Header */}
      <div className="flex items-center justify-center gap-2 text-gray-400 text-[10px] uppercase font-bold tracking-widest pt-4">
        <Shield size={14} />
        SECURE CLINICAL TRANSMISSION
      </div>
    </div>
  );
};

export default SendRecommendationPage;
