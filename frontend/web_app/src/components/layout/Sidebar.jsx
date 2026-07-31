import React from 'react';
import { NavLink } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import { 
  Home, Dumbbell, Calendar, TrendingUp, MessageCircle, 
  User, LayoutDashboard, Users, Bell, BarChart2, 
  Heart, ClipboardCheck, ChevronLeft, ChevronRight, LogOut, Flame 
} from 'lucide-react';
import { useAuthStore } from '../../store/authStore';
import { useUIStore } from '../../store/uiStore';

const navByRole = {
  patient: [
    { label: 'Home', icon: Home, path: '/patient/home' },
    { label: "Today's Plan", icon: Dumbbell, path: '/patient/plan' },
    { label: 'Calendar', icon: Calendar, path: '/patient/calendar' },
    { label: 'Charts', icon: TrendingUp, path: '/patient/charts' },
    { label: 'Messages', icon: MessageCircle, path: '/inbox' },
    { label: 'Profile', icon: User, path: '/settings/profile' },
  ],
  doctor: [
    { label: 'Dashboard', icon: LayoutDashboard, path: '/doctor/dashboard' },
    { label: 'Patients', icon: Users, path: '/doctor/patients' },
    { label: 'Alerts', icon: Bell, path: '/doctor/alerts' },
    { label: 'Study', icon: BarChart2, path: '/doctor/study' },
    { label: 'Messages', icon: MessageCircle, path: '/inbox' },
    { label: 'Profile', icon: User, path: '/settings/profile' },
  ],
  caretaker: [
    { label: 'Home', icon: Home, path: '/caretaker/home' },
    { label: 'Calendar', icon: Calendar, path: '/patient/calendar' },
    { label: 'Charts', icon: TrendingUp, path: '/patient/charts' },
    { label: 'Messages', icon: MessageCircle, path: '/inbox' },
    { label: 'Profile', icon: User, path: '/settings/profile' },
  ],
};

export const Sidebar = () => {
  const { user, logout } = useAuthStore();
  const { sidebarOpen, toggleSidebar } = useUIStore();
  
  if (!user) return null;

  const links = navByRole[user.role] || [];

  return (
    <motion.aside
      animate={{ width: sidebarOpen ? 260 : 80 }}
      className="h-screen bg-white/95 backdrop-blur-xl border-r border-slate-200/80 flex flex-col fixed left-0 top-0 z-50 overflow-hidden transition-all duration-300 clinical-shadow"
    >
      <div className="p-6 flex items-center justify-between">
        <AnimatePresence mode="wait">
          {sidebarOpen ? (
            <motion.div 
              key="logo-full"
              initial={{ opacity: 0 }} 
              animate={{ opacity: 1 }} 
              exit={{ opacity: 0 }}
              className="flex items-center gap-2.5"
            >
              <div className="w-9 h-9 rounded-2xl bg-gradient-to-tr from-teal-600 via-teal-500 to-cyan-500 flex items-center justify-center text-white shadow-md shadow-teal-500/25">
                <Flame size={20} />
              </div>
              <h1 className="text-xl font-display font-extrabold text-text-primary tracking-tight">
                OralRehab<span className="text-teal-600">.</span>
              </h1>
            </motion.div>
          ) : (
            <motion.div 
              key="logo-short"
              initial={{ opacity: 0 }} 
              animate={{ opacity: 1 }} 
              exit={{ opacity: 0 }}
              className="w-10 h-10 bg-gradient-to-tr from-teal-600 to-cyan-500 rounded-2xl flex items-center justify-center text-white font-extrabold shadow-md shadow-teal-500/20"
            >
              OR
            </motion.div>
          )}
        </AnimatePresence>
        <button onClick={toggleSidebar} className="p-1.5 hover:bg-slate-100 rounded-xl text-text-secondary transition-colors cursor-pointer">
          {sidebarOpen ? <ChevronLeft size={20} /> : <ChevronRight size={20} />}
        </button>
      </div>

      <nav className="flex-1 px-4 space-y-2.5 mt-4">
        {links.map((link) => (
          <NavLink
            key={link.path}
            to={link.path}
            className={({ isActive }) =>
              `flex items-center gap-3.5 px-4 py-3 rounded-2xl transition-all duration-300 font-extrabold group ${
                isActive 
                ? user.role === 'doctor'
                  ? 'bg-gradient-to-r from-violet-600 via-indigo-600 to-cyan-600 text-white shadow-lg shadow-indigo-500/25 scale-[1.02]'
                  : 'bg-gradient-to-r from-teal-600 via-teal-500 to-cyan-600 text-white shadow-lg shadow-teal-500/25 scale-[1.02]' 
                : 'text-text-secondary hover:bg-teal-50/80 hover:text-teal-700 hover:scale-[1.01]'
              }`
            }
          >
            <link.icon size={22} className={sidebarOpen ? '' : 'mx-auto'} />
            {sidebarOpen && <span className="text-sm font-bold">{link.label}</span>}
          </NavLink>
        ))}
      </nav>

      <div className="p-4 border-t border-slate-200/80">
        <button
          onClick={logout}
          className="flex items-center gap-3 px-4 py-3 w-full rounded-2xl text-danger hover:bg-rose-50/80 font-bold transition-all cursor-pointer"
        >
          <LogOut size={22} className={sidebarOpen ? '' : 'mx-auto'} />
          {sidebarOpen && <span className="text-sm">Logout</span>}
        </button>
      </div>
    </motion.aside>
  );
};
