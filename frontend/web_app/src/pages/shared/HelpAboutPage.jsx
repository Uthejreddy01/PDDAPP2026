import React from 'react';
import { Card, Button } from '../../components/ui/BaseUI';
import { 
  HelpCircle, BookOpen, MessageSquare, Shield, 
  ExternalLink, FileText, Smartphone, Globe, Activity 
} from 'lucide-react';

const HelpAboutPage = () => {
  return (
    <div className="max-w-4xl mx-auto space-y-8">
      <header>
        <h1 className="text-3xl font-display font-bold text-text-primary">Help & Support</h1>
        <p className="text-text-secondary mt-1">Resources and contact information for OralRehab users</p>
      </header>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
        <div className="space-y-6">
          <Card>
            <h2 className="text-lg font-bold mb-6 flex items-center gap-2">
              <BookOpen size={20} className="text-primary" />
              User Guides
            </h2>
            <div className="space-y-3">
              {[
                'How to log daily exercises',
                'Understanding intensity levels',
                'Connecting with your doctor',
                'Troubleshooting sync issues'
              ].map(topic => (
                <button key={topic} className="w-full text-left p-4 rounded-xl hover:bg-gray-50 flex items-center justify-between border border-gray-50 transition-all group">
                  <span className="text-sm font-medium text-text-primary">{topic}</span>
                  <ExternalLink size={14} className="text-gray-300 group-hover:text-primary transition-colors" />
                </button>
              ))}
            </div>
          </Card>

          <Card>
            <h2 className="text-lg font-bold mb-6 flex items-center gap-2">
              <MessageSquare size={20} className="text-accent-blue" />
              Contact Support
            </h2>
            <p className="text-sm text-text-secondary leading-relaxed mb-6">
              If you're experiencing technical difficulties or have questions about the clinical study, our team is here to help.
            </p>
            <div className="space-y-3">
              <Button variant="outline" className="w-full justify-start gap-3">
                <MailIcon size={18} />
                support@oralrehab.edu
              </Button>
              <Button variant="outline" className="w-full justify-start gap-3">
                <Globe size={18} />
                Visit Help Center
              </Button>
            </div>
          </Card>
        </div>

        <div className="space-y-6">
          <Card className="bg-gray-900 text-white border-none shadow-xl">
            <h2 className="text-lg font-bold mb-4">About OralRehab</h2>
            <p className="text-sm text-gray-400 leading-relaxed mb-6">
              OralRehab is a research-driven adaptive digital therapeutic framework designed to improve recovery outcomes for patients undergoing complex oral surgeries.
            </p>
            <div className="space-y-4">
              <div className="flex items-center gap-3">
                <div className="w-8 h-8 rounded-lg bg-white/10 flex items-center justify-center text-primary">
                  <Shield size={18} />
                </div>
                <div className="flex-1">
                  <p className="text-xs font-bold">Medically Validated</p>
                  <p className="text-[10px] text-gray-500">Protocols reviewed by specialists</p>
                </div>
              </div>
              <div className="flex items-center gap-3">
                <div className="w-8 h-8 rounded-lg bg-white/10 flex items-center justify-center text-accent-blue">
                  <Smartphone size={18} />
                </div>
                <div className="flex-1">
                  <p className="text-xs font-bold">Version 2.4.0</p>
                  <p className="text-[10px] text-gray-500">Latest build: May 2026</p>
                </div>
              </div>
            </div>
            <div className="pt-6 border-t border-gray-800 mt-6 flex gap-4">
              <button className="text-[10px] text-gray-500 hover:text-white transition-colors">Privacy Policy</button>
              <button className="text-[10px] text-gray-500 hover:text-white transition-colors">Terms of Service</button>
            </div>
          </Card>

          <Card>
            <h2 className="text-lg font-bold mb-4">Emergency Contact</h2>
            <p className="text-xs text-text-secondary leading-relaxed mb-4">
              If you're experiencing severe pain (Level 9+), unusual swelling, or signs of infection, please contact your surgical team immediately or visit the emergency department.
            </p>
            <Button variant="danger" className="w-full gap-2">
              <Activity size={18} />
              Clinical Emergency Contact
            </Button>
          </Card>
        </div>
      </div>
    </div>
  );
};

const MailIcon = ({ size, className }) => (
  <svg width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" className={className}>
    <rect width="20" height="16" x="2" y="4" rx="2" /><path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7" />
  </svg>
);

export default HelpAboutPage;
