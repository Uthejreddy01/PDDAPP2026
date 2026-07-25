import React from 'react';
import { NavLink } from 'react-router-dom';
import { motion, AnimatePresence } from 'framer-motion';
import { 
  Home, Dumbbell, Calendar, TrendingUp, MessageCircle, 
  User, LayoutDashboard, Users, Bell, BarChart2, 
  Heart, ClipboardCheck, ChevronLeft, ChevronRight, LogOut 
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
      className="h-screen bg-surface border-r border-gray-100 flex flex-col fixed left-0 top-0 z-50 overflow-hidden transition-all duration-300 clinical-shadow"
    >
      <div className="p-6 flex items-center justify-between">
        <AnimatePresence mode="wait">
          {sidebarOpen ? (
            <motion.h1 
              key="logo-full"
              initial={{ opacity: 0 }} 
              animate={{ opacity: 1 }} 
              exit={{ opacity: 0 }}
              className="text-xl font-bold text-primary font-display"
            >
              OralRehab<span className="text-accent-blue">.</span>
            </motion.h1>
          ) : (
            <motion.div 
              key="logo-short"
              initial={{ opacity: 0 }} 
              animate={{ opacity: 1 }} 
              exit={{ opacity: 0 }}
              className="w-8 h-8 bg-primary rounded-lg flex items-center justify-center text-white font-bold"
            >
              OR
            </motion.div>
          )}
        </AnimatePresence>
        <button onClick={toggleSidebar} className="p-1.5 hover:bg-gray-100 rounded-lg text-text-secondary transition-colors">
          {sidebarOpen ? <ChevronLeft size={20} /> : <ChevronRight size={20} />}
        </button>
      </div>

      <nav className="flex-1 px-4 space-y-2 mt-4">
        {links.map((link) => (
          <NavLink
            key={link.path}
            to={link.path}
            className={({ isActive }) =>
              `flex items-center gap-3 px-3 py-2.5 rounded-lg transition-all group ${
                isActive 
                ? 'bg-primary text-white shadow-md' 
                : 'text-text-secondary hover:bg-primary-light hover:text-primary-dark'
              }`
            }
          >
            <link.icon size={22} className={sidebarOpen ? '' : 'mx-auto'} />
            {sidebarOpen && <span className="font-medium">{link.label}</span>}
          </NavLink>
        ))}
      </nav>

      <div className="p-4 border-t border-gray-100">
        <button
          onClick={logout}
          className="flex items-center gap-3 px-3 py-2.5 w-full rounded-lg text-danger hover:bg-red-50 transition-colors"
        >
          <LogOut size={22} className={sidebarOpen ? '' : 'mx-auto'} />
          {sidebarOpen && <span className="font-medium">Logout</span>}
        </button>
      </div>
    </motion.aside>
  );
};
