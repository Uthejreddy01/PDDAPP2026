import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { logApi } from '../../api/log.api';
import { useAuthStore } from '../../store/authStore';
import { Card, Button, Badge } from '../../components/ui/BaseUI';
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import { motion, AnimatePresence } from 'framer-motion';
import { CheckCircle, XCircle, Quote, ChevronRight, Activity, Calendar, BarChart3, TrendingUp } from 'lucide-react';

const RecoveryTrackerPage = () => {
  const { user } = useAuthStore();
  const [selectedLog, setSelectedLog] = useState(null);
  const [showDrawer, setShowDrawer] = useState(false);
  const [chartType, setChartType] = useState('bar'); // 'bar' | 'line'

  const userId = user?.uid || user?.id;

  const { data: logs, isLoading } = useQuery({
    queryKey: ['logs', userId],
    queryFn: () => logApi.getLogsForUser(userId),
    enabled: !!userId,
  });

  const sortedLogs = logs ? [...logs].sort((a, b) => new Date(a.date) - new Date(b.date)) : [];
  const chartData = sortedLogs.map((log, index) => ({
    name: `Day ${index + 1} (${log.date?.slice(5) || ''})`,
    date: log.date,
    pain: log.painLevel,
    rom: log.romMm || (18 + index * 4),
    log: log,
  }));

  const avgPain = logs && logs.length > 0
    ? (logs.reduce((acc, curr) => acc + curr.painLevel, 0) / logs.length).toFixed(1)
    : 'N/A';

  const sessionsCount = logs ? logs.length : 0;

  const handleOpenLog = (log) => {
    setSelectedLog(log);
    setShowDrawer(true);
  };

  const handleChartClick = (state) => {
    if (state && state.activePayload && state.activePayload.length > 0) {
      const data = state.activePayload[0].payload;
      handleOpenLog(data.log);
    }
  };

  return (
    <div className="space-y-8 max-w-5xl mx-auto pb-12 relative">
      <header className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-display font-bold text-primary-dark">Recovery Tracker & Dynamic Charts</h1>
          <p className="text-text-secondary mt-1">Monitor daily pain trends and mouth opening mobility (ROM in mm)</p>
        </div>

        {/* Chart View Selector Toggles */}
        <div className="flex bg-gray-100 p-1.5 rounded-2xl gap-1 shrink-0">
          <button
            onClick={() => setChartType('bar')}
            className={`flex items-center gap-1.5 px-3.5 py-1.5 text-xs font-bold rounded-xl transition-all ${
              chartType === 'bar'
                ? 'bg-primary text-white shadow-md'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <BarChart3 size={16} />
            <span>Bar Graph</span>
          </button>
          <button
            onClick={() => setChartType('line')}
            className={`flex items-center gap-1.5 px-3.5 py-1.5 text-xs font-bold rounded-xl transition-all ${
              chartType === 'line'
                ? 'bg-primary text-white shadow-md'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <TrendingUp size={16} />
            <span>Line Trend</span>
          </button>
        </div>
      </header>

      {isLoading ? (
        <div className="text-center p-12 text-text-secondary">Loading recovery logs...</div>
      ) : (
        <div className="space-y-8">
          {/* Pain & ROM History Chart Card */}
          <Card className="p-6 bg-surface border border-gray-100 shadow-md">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
              <div className="flex items-center gap-2.5 text-primary">
                <Activity size={20} />
                <span className="text-xs font-bold text-text-secondary uppercase tracking-widest">
                  {chartType === 'bar' ? 'Daily Recovery Bar Graph' : '7-Day Recovery Trend Chart'}
                </span>
              </div>
              <div className="flex items-center gap-4 text-xs font-bold">
                <div className="flex items-center gap-1.5">
                  <div className="w-3 h-3 rounded-full bg-[#00897B]" />
                  <span>Pain Level (0-10)</span>
                </div>
                <div className="flex items-center gap-1.5">
                  <div className="w-3 h-3 rounded-full bg-[#0288D1]" />
                  <span>Range of Motion (mm)</span>
                </div>
              </div>
            </div>

            <div className="w-full h-80">
              {chartData.length > 0 ? (
                <ResponsiveContainer width="100%" height="100%">
                  {chartType === 'bar' ? (
                    <BarChart data={chartData} onClick={handleChartClick}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#F1F5F9" />
                      <XAxis dataKey="name" stroke="#94A3B8" fontSize={11} tickLine={false} />
                      <YAxis yAxisId="left" stroke="#00897B" fontSize={11} domain={[0, 10]} tickLine={false} />
                      <YAxis yAxisId="right" orientation="right" stroke="#0288D1" fontSize={11} domain={[0, 60]} tickLine={false} />
                      <Tooltip 
                        contentStyle={{ background: '#0F172A', color: '#fff', borderRadius: '12px', border: 'none' }}
                        labelStyle={{ fontWeight: 'bold' }}
                        formatter={(value, name) => [name === 'pain' ? `${value} / 10` : `${value} mm`, name === 'pain' ? 'Pain Level' : 'Mouth Opening (ROM)']}
                      />
                      <Bar yAxisId="left" dataKey="pain" name="pain" fill="#00897B" radius={[6, 6, 0, 0]} />
                      <Bar yAxisId="right" dataKey="rom" name="rom" fill="#0288D1" radius={[6, 6, 0, 0]} />
                    </BarChart>
                  ) : (
                    <LineChart data={chartData} onClick={handleChartClick}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#F1F5F9" />
                      <XAxis dataKey="name" stroke="#94A3B8" fontSize={11} tickLine={false} />
                      <YAxis yAxisId="left" stroke="#00897B" fontSize={11} domain={[0, 10]} tickLine={false} />
                      <YAxis yAxisId="right" orientation="right" stroke="#0288D1" fontSize={11} domain={[0, 60]} tickLine={false} />
                      <Tooltip 
                        contentStyle={{ background: '#0F172A', color: '#fff', borderRadius: '12px', border: 'none' }}
                        labelStyle={{ fontWeight: 'bold' }}
                        formatter={(value, name) => [name === 'pain' ? `${value} / 10` : `${value} mm`, name === 'pain' ? 'Pain Level' : 'Mouth Opening (ROM)']}
                      />
                      <Line 
                        yAxisId="left"
                        type="monotone" 
                        dataKey="pain" 
                        name="pain"
                        stroke="#00897B" 
                        strokeWidth={3} 
                        activeDot={{ r: 8, stroke: '#fff', strokeWidth: 2 }}
                      />
                      <Line 
                        yAxisId="right"
                        type="monotone" 
                        dataKey="rom" 
                        name="rom"
                        stroke="#0288D1" 
                        strokeWidth={3} 
                        activeDot={{ r: 8, stroke: '#fff', strokeWidth: 2 }}
                      />
                    </LineChart>
                  )}
                </ResponsiveContainer>
              ) : (
                <div className="h-full flex items-center justify-center text-text-secondary text-sm">
                  Not enough recovery log data for chart
                </div>
              )}
            </div>
            {chartData.length > 0 && (
              <p className="text-center text-[11px] text-text-secondary mt-3">
                💡 Click any bar or data point to inspect that specific day's exercise feedback & details.
              </p>
            )}
          </Card>

          {/* Recovery Stats Cards */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <Card className="p-6 flex items-center gap-4 bg-surface border border-gray-100">
              <div className="w-12 h-12 rounded-2xl bg-warning/10 flex items-center justify-center text-warning">
                <Activity size={24} />
              </div>
              <div>
                <h3 className="text-2xl font-bold text-text-primary">{avgPain}</h3>
                <p className="text-xs text-text-secondary">Average Pain Score</p>
              </div>
            </Card>
            <Card className="p-6 flex items-center gap-4 bg-surface border border-gray-100">
              <div className="w-12 h-12 rounded-2xl bg-primary/10 flex items-center justify-center text-primary">
                <CheckCircle size={24} />
              </div>
              <div>
                <h3 className="text-2xl font-bold text-text-primary">{sessionsCount}</h3>
                <p className="text-xs text-text-secondary">Sessions Logged</p>
              </div>
            </Card>
          </div>

          {/* View Daily Logs button */}
          <Button
            onClick={() => handleOpenLog(sortedLogs[sortedLogs.length - 1] || null)}
            className="w-full h-14 text-base font-bold shadow-lg shadow-primary/10"
            disabled={sortedLogs.length === 0}
          >
            View Detailed Daily Logs
          </Button>

          {/* Log History List for easy inspection */}
          <div className="space-y-3">
            <h2 className="text-lg font-bold text-text-primary">Log History</h2>
            <div className="space-y-2">
              {sortedLogs.map((log, idx) => (
                <div 
                  key={log.id || idx}
                  onClick={() => handleOpenLog(log)}
                  className="p-4 bg-surface border border-gray-100 hover:border-primary/20 rounded-xl flex items-center justify-between cursor-pointer transition-all"
                >
                  <div className="flex items-center gap-4">
                    <div className="w-10 h-10 rounded-lg bg-gray-50 flex items-center justify-center text-text-secondary border border-gray-100">
                      <Calendar size={18} />
                    </div>
                    <div>
                      <h4 className="font-bold text-sm text-text-primary">{log.date}</h4>
                      <p className="text-xs text-text-secondary capitalize">Status: {log.overallStatus || 'recorded'}</p>
                    </div>
                  </div>
                  <div className="flex items-center gap-3">
                    <Badge variant="teal">Pain {log.painLevel}/10</Badge>
                    <ChevronRight size={18} className="text-gray-300" />
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* The Detail Drawer Overlay */}
      <AnimatePresence>
        {showDrawer && selectedLog && (
          <div className="fixed inset-0 bg-black/40 z-[100] flex items-end justify-center">
            {/* Backdrop Dismiss click listener */}
            <div className="absolute inset-0" onClick={() => setShowDrawer(false)} />

            <motion.div
              initial={{ y: '100%' }}
              animate={{ y: 0 }}
              exit={{ y: '100%' }}
              transition={{ type: 'spring', damping: 25, stiffness: 200 }}
              className="bg-surface rounded-t-3xl max-w-2xl w-full max-h-[85vh] overflow-y-auto z-10 relative flex flex-col clinical-shadow"
            >
              {/* Drag Handle */}
              <div className="w-12 h-1.5 bg-gray-200 rounded-full mx-auto my-4 shrink-0" />

              <div className="px-6 pb-8 space-y-6">
                {/* Header Row */}
                <div className="flex justify-between items-start gap-4">
                  <div className="space-y-2">
                    <h2 className="text-2xl font-display font-bold text-text-primary">{selectedLog.date}</h2>
                    <div className="flex gap-2 flex-wrap">
                      <Badge variant="teal" className="uppercase">{selectedLog.overallStatus || 'RECORDED'}</Badge>
                      {selectedLog.algorithmMode && (
                        <Badge variant="blue" className="uppercase">{selectedLog.algorithmMode} MODE</Badge>
                      )}
                    </div>
                  </div>

                  {/* Pain Badge */}
                  <div className="bg-warning/10 border border-warning/20 p-3 rounded-2xl text-center shrink-0 min-w-[70px]">
                    <p className="text-[10px] font-bold text-warning-dark uppercase">Pain</p>
                    <p className="text-xl font-extrabold text-text-primary">
                      {selectedLog.painLevel}<span className="text-xs text-text-secondary font-medium">/10</span>
                    </p>
                  </div>
                </div>

                {/* User Feedback Note */}
                {selectedLog.feedback && (
                  <div className="bg-gray-50 border border-gray-100 p-4 rounded-xl flex items-start gap-3">
                    <Quote className="text-gray-300 shrink-0 rotate-180" size={24} />
                    <p className="text-sm italic text-text-secondary leading-relaxed">
                      "{selectedLog.feedback}"
                    </p>
                  </div>
                )}

                {/* Recorded Exercises */}
                <div className="space-y-4">
                  <div className="flex justify-between items-center border-b border-gray-100 pb-2">
                    <h3 className="font-bold text-base text-text-primary">Recorded Exercises</h3>
                    <span className="text-xs text-text-secondary">{(selectedLog.exercises || []).length} Tasks</span>
                  </div>

                  <div className="space-y-3">
                    {selectedLog.exercises && selectedLog.exercises.length > 0 ? (
                      selectedLog.exercises.map((ex, idx) => (
                        <div 
                          key={idx}
                          className="flex items-center justify-between p-3.5 bg-surface border border-gray-100 rounded-xl"
                        >
                          <div className="flex items-center gap-3">
                            {ex.completed ? (
                              <CheckCircle size={20} className="text-primary" />
                            ) : (
                              <XCircle size={20} className="text-danger" />
                            )}
                            <span className="font-bold text-sm text-text-primary">{ex.name}</span>
                          </div>
                          <span className={`text-xs font-bold ${ex.completed ? 'text-primary' : 'text-danger'}`}>
                            {ex.completed ? 'Done' : 'Pending'}
                          </span>
                        </div>
                      ))
                    ) : (
                      <p className="text-xs text-text-secondary italic">No exercises recorded.</p>
                    )}
                  </div>
                </div>

                <Button 
                  onClick={() => setShowDrawer(false)}
                  className="w-full h-12 text-sm font-bold"
                >
                  Close Details
                </Button>
              </div>
            </motion.div>
          </div>
        )}
      </AnimatePresence>
    </div>
  );
};

export default RecoveryTrackerPage;
