import React from 'react';
import { useAuthStore } from '../../store/authStore';
import { Bell, Search, User as UserIcon } from 'lucide-react';

export const Header = () => {
  const { user } = useAuthStore();

  return (
    <header className="h-16 bg-surface/80 backdrop-blur-md border-b border-gray-100 flex items-center justify-between px-8 sticky top-0 z-40">
      <div className="flex items-center gap-4 bg-gray-100 px-3 py-1.5 rounded-full w-64">
        <Search size={18} className="text-text-secondary" />
        <input 
          type="text" 
          placeholder="Search..." 
          className="bg-transparent border-none outline-none text-sm w-full"
        />
      </div>

      <div className="flex items-center gap-6">
        <button className="relative text-text-secondary hover:text-primary transition-colors">
          <Bell size={22} />
          <span className="absolute -top-1 -right-1 w-2.5 h-2.5 bg-danger rounded-full border-2 border-surface"></span>
        </button>

        <div className="flex items-center gap-3 pl-6 border-l border-gray-100">
          <div className="text-right hidden sm:block">
            <p className="text-sm font-bold text-text-primary">{user?.name}</p>
            <p className="text-xs text-text-secondary capitalize">{user?.role}</p>
          </div>
          <div className="w-10 h-10 rounded-full bg-primary-light flex items-center justify-center text-primary-dark border border-primary/20">
            <UserIcon size={20} />
          </div>
        </div>
      </div>
    </header>
  );
};
