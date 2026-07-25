import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { logApi } from '../../api/log.api';
import { useAuthStore } from '../../store/authStore';
import { Card, Badge, Button } from '../../components/ui/BaseUI';
import { format, startOfMonth, endOfMonth, eachDayOfInterval, isSameDay, isToday, addMonths, subMonths } from 'date-fns';
import { ChevronLeft, ChevronRight, CheckCircle2, AlertCircle, XCircle, Calendar } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';

const CalendarPage = () => {
  const { user } = useAuthStore();
  const [currentMonth, setCurrentMonth] = useState(new Date());
  const [selectedDate, setSelectedDate] = useState(new Date());

  const { data: logs } = useQuery({
    queryKey: ['logs', user?.uid],
    queryFn: () => logApi.getLogsForUser(user?.uid),
    enabled: !!user?.uid,
  });

  const monthStart = startOfMonth(currentMonth);
  const monthEnd = endOfMonth(currentMonth);
  const days = eachDayOfInterval({ start: monthStart, end: monthEnd });

  const getLogForDay = (date) => logs?.find(log => isSameDay(new Date(log.date), date));

  const selectedLog = getLogForDay(selectedDate);

  const statusIcons = {
    completed: { icon: CheckCircle2, color: 'text-success', bg: 'bg-green-50' },
    partial: { icon: AlertCircle, color: 'text-warning', bg: 'bg-amber-50' },
    skipped: { icon: XCircle, color: 'text-danger', bg: 'bg-red-50' },
  };

  return (
    <div className="space-y-8">
      <header className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-display font-bold text-text-primary">Activity Calendar</h1>
          <p className="text-text-secondary mt-1">Track your consistency and recovery progress</p>
        </div>
      </header>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        <Card className="lg:col-span-2">
          <div className="flex items-center justify-between mb-8">
            <h2 className="text-xl font-bold">{format(currentMonth, 'MMMM yyyy')}</h2>
            <div className="flex gap-2">
              <Button variant="outline" size="sm" onClick={() => setCurrentMonth(subMonths(currentMonth, 1))}>
                <ChevronLeft size={18} />
              </Button>
              <Button variant="outline" size="sm" onClick={() => setCurrentMonth(addMonths(currentMonth, 1))}>
                <ChevronRight size={18} />
              </Button>
            </div>
          </div>

          <div className="grid grid-cols-7 gap-2 mb-2">
            {['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'].map(day => (
              <div key={day} className="text-center text-[10px] font-bold text-text-secondary uppercase tracking-widest py-2">
                {day}
              </div>
            ))}
          </div>

          <div className="grid grid-cols-7 gap-2">
            {/* Padding for start of month */}
            {[...Array(monthStart.getDay())].map((_, i) => (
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
                  className={`aspect-square rounded-xl flex flex-col items-center justify-center relative transition-all border ${
                    isSelected 
                    ? 'border-primary ring-2 ring-primary/20 bg-white' 
                    : 'border-transparent hover:bg-gray-50'
                  }`}
                >
                  <span className={`text-sm font-bold ${isCurrToday ? 'text-primary underline' : 'text-text-primary'}`}>
                    {format(day, 'd')}
                  </span>
                  {log && (
                    <div className={`w-1.5 h-1.5 rounded-full mt-1 ${
                      log.overallStatus === 'completed' ? 'bg-success' : log.overallStatus === 'partial' ? 'bg-warning' : 'bg-danger'
                    }`} />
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
                <span className="font-bold">{logs?.filter(l => isSameDay(startOfMonth(new Date(l.date)), monthStart)).length || 0}</span>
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
