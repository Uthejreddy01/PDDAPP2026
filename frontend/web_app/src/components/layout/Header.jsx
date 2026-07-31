import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';
import { Bell, Search, User as UserIcon } from 'lucide-react';

export const Header = () => {
  const { user } = useAuthStore();
  const navigate = useNavigate();

  return (
    <header className="h-20 bg-white/80 backdrop-blur-xl border-b border-slate-200/80 flex items-center justify-between px-8 sticky top-0 z-40 clinical-shadow">
      <div className="flex items-center gap-3 bg-slate-100/80 hover:bg-slate-100 px-4 py-2 rounded-full w-72 border border-slate-200/60 focus-within:ring-2 focus-within:ring-primary/40 transition-all">
        <Search size={18} className="text-text-secondary shrink-0" />
        <input 
          type="text" 
          placeholder="Search patient, metrics, logs..." 
          className="bg-transparent border-none outline-none text-xs font-medium text-text-primary w-full placeholder-slate-400"
        />
      </div>

      <div className="flex items-center gap-6">
        <button 
          onClick={() => navigate('/inbox')}
          className="relative p-2.5 text-text-secondary hover:text-primary hover:bg-teal-50/80 rounded-full transition-all cursor-pointer"
          title="View Notifications & Inbox"
        >
          <Bell size={22} />
          <span className="absolute top-2 right-2 w-2.5 h-2.5 bg-danger rounded-full ring-2 ring-white"></span>
        </button>

        <div 
          onClick={() => navigate('/settings/profile')}
          className="flex items-center gap-3.5 pl-6 border-l border-slate-200/80 cursor-pointer group"
          title="Open Profile Settings"
        >
          <div className="text-right hidden sm:block">
            <p className="text-sm font-bold text-text-primary group-hover:text-primary transition-colors">{user?.name || 'User'}</p>
            <p className="text-[11px] font-extrabold uppercase tracking-wider text-teal-700 bg-teal-50 px-2 py-0.5 rounded-md border border-teal-200/60 inline-block">
              {user?.role || 'Guest'}
            </p>
          </div>
          <div className="w-11 h-11 rounded-2xl bg-gradient-to-tr from-teal-600 to-cyan-500 flex items-center justify-center text-white font-extrabold text-base shadow-md shadow-teal-500/20 group-hover:scale-105 transition-transform">
            {user?.name ? user.name.charAt(0) : <UserIcon size={20} />}
          </div>
        </div>
      </div>
    </header>
  );
};
