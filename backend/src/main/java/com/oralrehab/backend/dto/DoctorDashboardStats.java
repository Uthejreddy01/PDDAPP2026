package com.oralrehab.backend.dto;

import java.util.List;
import java.util.Map;

public class DoctorDashboardStats {
    private long activePatients;
    private double averageAdherence;
    private double averagePainToday;
    private long needsAttentionCount;
    private List<Map<String, Object>> recentActivity;
    private List<Map<String, Object>> alerts;

    public DoctorDashboardStats() {}

    public DoctorDashboardStats(long activePatients, double averageAdherence, double averagePainToday, long needsAttentionCount, List<Map<String, Object>> recentActivity, List<Map<String, Object>> alerts) {
        this.activePatients = activePatients;
        this.averageAdherence = averageAdherence;
        this.averagePainToday = averagePainToday;
        this.needsAttentionCount = needsAttentionCount;
        this.recentActivity = recentActivity;
        this.alerts = alerts;
    }

    public long getActivePatients() { return activePatients; }
    public void setActivePatients(long activePatients) { this.activePatients = activePatients; }
    public double getAverageAdherence() { return averageAdherence; }
    public void setAverageAdherence(double averageAdherence) { this.averageAdherence = averageAdherence; }
    public double getAveragePainToday() { return averagePainToday; }
    public void setAveragePainToday(double averagePainToday) { this.averagePainToday = averagePainToday; }
    public long getNeedsAttentionCount() { return needsAttentionCount; }
    public void setNeedsAttentionCount(long needsAttentionCount) { this.needsAttentionCount = needsAttentionCount; }
    public List<Map<String, Object>> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<Map<String, Object>> recentActivity) { this.recentActivity = recentActivity; }
    public List<Map<String, Object>> getAlerts() { return alerts; }
    public void setAlerts(List<Map<String, Object>> alerts) { this.alerts = alerts; }
}
