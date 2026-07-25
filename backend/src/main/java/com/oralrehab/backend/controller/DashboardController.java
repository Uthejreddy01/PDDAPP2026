package com.oralrehab.backend.controller;

import com.oralrehab.backend.dto.DoctorDashboardStats;
import com.oralrehab.backend.model.DailyLog;
import com.oralrehab.backend.model.User;
import com.oralrehab.backend.repository.DailyLogRepository;
import com.oralrehab.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @GetMapping("/doctor/stats")
    public ResponseEntity<DoctorDashboardStats> getDoctorStats(Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        
        Optional<User> doctorOpt = userRepository.findByEmail(principal.getName());
        if (doctorOpt.isEmpty()) return ResponseEntity.notFound().build();
        
        User doctor = doctorOpt.get();
        UUID doctorId = doctor.getId();

        // 1. Active Patients
        List<User> patients = userRepository.findAll().stream()
                .filter(u -> doctorId.equals(u.getDoctorId()))
                .collect(Collectors.toList());
        long activePatients = patients.size();

        // 2. Average Pain Today
        String today = LocalDate.now().toString();
        List<DailyLog> todayLogs = patients.stream()
                .flatMap(p -> dailyLogRepository.findByUserId(p.getId()).stream())
                .filter(log -> today.equals(log.getDate()))
                .collect(Collectors.toList());

        double avgPainToday = todayLogs.isEmpty() ? 0.0 : 
                todayLogs.stream().mapToInt(DailyLog::getPainLevel).average().orElse(0.0);

        // 3. Adherence (Simplified: % of patients who logged today)
        double adherence = activePatients == 0 ? 0.0 : (double) todayLogs.size() / activePatients * 100.0;

        // 4. Alerts (Patients with pain > 7 today)
        List<Map<String, Object>> alerts = todayLogs.stream()
                .filter(log -> log.getPainLevel() > 7)
                .map(log -> {
                    Map<String, Object> alert = new HashMap<>();
                    alert.put("name", log.getUser().getName());
                    alert.put("description", "High pain level reported: " + log.getPainLevel());
                    alert.put("isHigh", true);
                    alert.put("patientId", log.getUser().getId());
                    return alert;
                })
                .collect(Collectors.toList());

        // 5. Recent Activity
        List<Map<String, Object>> recentActivity = todayLogs.stream()
                .sorted(Comparator.comparing(DailyLog::getId).reversed()) // Placeholder for timestamp sorting
                .limit(5)
                .map(log -> {
                    Map<String, Object> activity = new HashMap<>();
                    activity.put("title", log.getUser().getName());
                    activity.put("desc", "Completed daily log");
                    activity.put("time", "Today");
                    activity.put("isAlert", log.getPainLevel() > 7);
                    return activity;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(new DoctorDashboardStats(
                activePatients,
                adherence,
                avgPainToday,
                alerts.size(),
                recentActivity,
                alerts
        ));
    }
}
