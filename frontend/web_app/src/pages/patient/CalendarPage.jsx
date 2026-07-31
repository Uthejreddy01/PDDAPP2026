import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { logApi } from '../../api/log.api';
import { useAuthStore } from '../../store/authStore';
import { Card, Badge, Button } from '../../components/ui/BaseUI';
import { format, startOfMonth, endOfMonth, eachDayOfInterval, isSameDay, isToday, addMonths, subMonths, startOfWeek, endOfWeek, subDays } from 'date-fns';
import { ChevronLeft, ChevronRight, CheckCircle2, AlertCircle, XCircle, Calendar, Filter } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';

const CalendarPage = () => {
  const { user } = useAuthStore();
  const [currentDate, setCurrentDate] = useState(new Date());
  const [selectedDate, setSelectedDate] = useState(new Date());
  const [viewRange, setViewRange] = useState('week'); // '2days' | '3days' | 'week' | 'month'

  const userId = user?.uid || user?.id;

  const { data: logs } = useQuery({
    queryKey: ['logs', userId],
    queryFn: () => logApi.getLogsForUser(userId),
    enabled: !!userId,
  });

  const getDaysToDisplay = () => {
    if (viewRange === '2days') {
      return eachDayOfInterval({ start: subDays(new Date(), 1), end: new Date() });
    }
    if (viewRange === '3days') {
      return eachDayOfInterval({ start: subDays(new Date(), 2), end: new Date() });
    }
    if (viewRange === 'week') {
      return eachDayOfInterval({ start: startOfWeek(currentDate), end: endOfWeek(currentDate) });
    }
    return eachDayOfInterval({ start: startOfMonth(currentDate), end: endOfMonth(currentDate) });
  };

  const days = getDaysToDisplay();

  const getLogForDay = (date) => {
    if (!logs) return null;
    const targetStr = format(date, 'yyyy-MM-dd');
    return logs.find(log => {
      if (log.date === targetStr) return true;
      try {
        const parts = log.date.split('-');
        if (parts.length === 3) {
          const logDate = new Date(parseInt(parts[0]), parseInt(parts[1]) - 1, parseInt(parts[2]));
          return isSameDay(logDate, date);
        }
      } catch (e) {}
      return false;
    });
  };

  const selectedLog = getLogForDay(selectedDate);

  const statusIcons = {
    completed: { icon: CheckCircle2, color: 'text-success', bg: 'bg-green-50' },
    partial: { icon: AlertCircle, color: 'text-warning', bg: 'bg-amber-50' },
    skipped: { icon: XCircle, color: 'text-danger', bg: 'bg-red-50' },
  };

  return (
    <div className="space-y-8">
      <header className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-display font-bold text-text-primary">Activity Calendar</h1>
          <p className="text-text-secondary mt-1">Track your consistency and recovery progress</p>
        </div>

        {/* View Range Filter Toggles */}
        <div className="flex bg-gray-100 p-1.5 rounded-2xl gap-1 shrink-0">
          {[
            { id: '2days', label: '2 Days' },
            { id: '3days', label: '3 Days' },
            { id: 'week', label: 'Week' },
            { id: 'month', label: 'Month' },
          ].map(tab => (
            <button
              key={tab.id}
              onClick={() => setViewRange(tab.id)}
              className={`px-3.5 py-1.5 text-xs font-bold rounded-xl transition-all ${
                viewRange === tab.id
                  ? 'bg-primary text-white shadow-md'
                  : 'text-text-secondary hover:text-text-primary'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </header>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <Card className="lg:col-span-2">
          <div className="flex items-center justify-between mb-8">
            <h2 className="text-xl font-bold">
              {viewRange === 'month' 
                ? format(currentDate, 'MMMM yyyy')
                : viewRange === 'week'
                  ? `Week of ${format(startOfWeek(currentDate), 'MMM d, yyyy')}`
                  : `Recent ${viewRange === '2days' ? '2 Days' : '3 Days'} Progress`}
            </h2>
            {viewRange !== '2days' && viewRange !== '3days' && (
              <div className="flex gap-2">
                <Button variant="outline" size="sm" onClick={() => setCurrentDate(subMonths(currentDate, 1))}>
                  <ChevronLeft size={18} />
                </Button>
                <Button variant="outline" size="sm" onClick={() => setCurrentDate(addMonths(currentDate, 1))}>
                  <ChevronRight size={18} />
                </Button>
              </div>
            )}
          </div>

          {viewRange === 'month' && (
            <div className="grid grid-cols-7 gap-2 mb-2">
              {['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'].map(day => (
                <div key={day} className="text-center text-[10px] font-bold text-text-secondary uppercase tracking-widest py-2">
                  {day}
                </div>
              ))}
            </div>
          )}

          <div className={`grid gap-3 ${
            viewRange === '2days' ? 'grid-cols-2' : viewRange === '3days' ? 'grid-cols-3' : 'grid-cols-7'
          }`}>
            {viewRange === 'month' && [...Array(startOfMonth(currentDate).getDay())].map((_, i) => (
              <div key={`pad-${i}`} className="aspect-square" />
            ))}

            {days.map(day => {
              const log = getLogForDay(day);
              const isSelected = isSameDay(day, selectedDate);
              const isCurrToday = isToday(day);

              return (
                <button
                  key={day.toISOString()}
                  onClick={() => setSelectedDate(day)}
                  className={`p-4 min-h-[90px] rounded-2xl flex flex-col items-center justify-between relative transition-all border ${
                    isSelected 
                    ? 'border-primary ring-2 ring-primary/20 bg-white shadow-md' 
                    : 'border-gray-100 hover:bg-gray-50 bg-white'
                  }`}
                >
                  <span className="text-[10px] font-bold text-text-secondary uppercase">
                    {format(day, 'EEE')}
                  </span>
                  <span className={`text-lg font-extrabold ${isCurrToday ? 'text-primary underline' : 'text-text-primary'}`}>
                    {format(day, 'd')}
                  </span>
                  {log ? (
                    <div className="flex items-center gap-1">
                      <div className={`w-2 h-2 rounded-full ${
                        log.overallStatus === 'completed' ? 'bg-success' : log.overallStatus === 'partial' ? 'bg-warning' : 'bg-danger'
                      }`} />
                      <span className="text-[9px] font-bold uppercase text-text-secondary">{log.overallStatus || 'Log'}</span>
                    </div>
                  ) : (
                    <span className="text-[9px] text-gray-300 font-medium">No log</span>
                  )}
                </button>
              );
            })}
          </div>
        </Card>

        <div className="space-y-6">
          <AnimatePresence mode="wait">
            <motion.div
              key={selectedDate.toISOString()}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
            >
              <Card>
                <h2 className="text-lg font-bold mb-4">{format(selectedDate, 'EEEE, MMM do')}</h2>
                {selectedLog ? (
                  <div className="space-y-6">
                    {(() => {
                      const status = selectedLog.overallStatus || 'completed';
                      const config = statusIcons[status] || statusIcons.completed;
                      const reportedBy = selectedLog.reportedBy || 'self';
                      return (
                        <div className={`p-4 rounded-xl flex items-center gap-3 ${config.bg}`}>
                          {React.createElement(config.icon, { 
                            className: config.color,
                            size: 20
                          })}
                          <div>
                            <p className={`text-sm font-bold capitalize ${config.color}`}>
                              {status}
                            </p>
                            <p className="text-xs text-text-secondary">Reported by {reportedBy}</p>
                          </div>
                        </div>
                      );
                    })()}

                    <div className="grid grid-cols-2 gap-4">
                      <div className="p-3 bg-gray-50 rounded-lg">
                        <p className="text-[10px] text-text-secondary uppercase">Pain Level</p>
                        <p className="text-xl font-bold">{selectedLog.painLevel}/10</p>
                      </div>
                      <div className="p-3 bg-gray-50 rounded-lg">
                        <p className="text-[10px] text-text-secondary uppercase">Algorithm</p>
                        <p className="text-sm font-bold capitalize">{selectedLog.algorithmMode}</p>
                      </div>
                    </div>

                    <div>
                      <p className="text-xs font-bold text-text-secondary uppercase tracking-widest mb-3">Exercises</p>
                      <div className="space-y-2">
                        {selectedLog.exercises?.map((ex, i) => (
                          <div key={i} className="flex items-center justify-between text-sm py-2 border-b border-gray-50 last:border-0">
                            <span className="text-text-primary">{ex.name}</span>
                            {ex.completed ? (
                              <CheckCircle2 size={16} className="text-success" />
                            ) : (
                              <XCircle size={16} className="text-gray-300" />
                            )}
                          </div>
                        ))}
                      </div>
                    </div>

                    {selectedLog.feedback && (
                      <div className="p-3 bg-blue-50/50 border border-blue-100 rounded-lg">
                        <p className="text-[10px] text-blue-600 font-bold uppercase mb-1">Feedback</p>
                        <p className="text-sm italic text-text-primary leading-relaxed">"{selectedLog.feedback}"</p>
                      </div>
                    )}
                  </div>
                ) : (
                  <div className="text-center py-12">
                    <div className="w-16 h-16 bg-gray-50 rounded-full flex items-center justify-center mx-auto mb-4">
                      <Calendar size={32} className="text-gray-300" />
                    </div>
                    <p className="text-sm text-text-secondary">No activity logged for this day.</p>
                  </div>
                )}
              </Card>
            </motion.div>
          </AnimatePresence>

          <Card className="bg-primary text-white border-none">
            <h3 className="font-bold mb-2">Monthly Stats</h3>
            <div className="space-y-2 text-sm opacity-90">
              <div className="flex justify-between">
                <span>Days Logged</span>
                <span className="font-bold">{logs?.filter(l => isSameDay(startOfMonth(new Date(l.date)), startOfMonth(currentDate))).length || 0}</span>
              </div>
              <div className="flex justify-between">
                <span>Completion Rate</span>
                <span className="font-bold">92%</span>
              </div>
            </div>
          </Card>
        </div>
      </div>
    </div>
  );
};

export default CalendarPage;
