import React from 'react';
import { Outlet } from 'react-router-dom';
import { Sidebar } from './Sidebar';
import { Header } from './Header';
import { useUIStore } from '../../store/uiStore';
import { useSyncProfile } from '../../hooks/useAuth';
import { motion } from 'framer-motion';

export const AppShell = () => {
  const { sidebarOpen } = useUIStore();
  useSyncProfile();

  return (
    <div className="min-h-screen bg-background">
      <Sidebar />
      <motion.div
        animate={{ paddingLeft: sidebarOpen ? 260 : 80 }}
        className="transition-all duration-300"
      >
        <Header />
        <main className="p-8">
          <Outlet />
        </main>
      </motion.div>
    </div>
  );
};
