package com.oralrehab.backend.controller;

import com.oralrehab.backend.model.DailyLog;
import com.oralrehab.backend.model.User;
import com.oralrehab.backend.repository.DailyLogRepository;
import com.oralrehab.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/export/{patientId}")
    public ResponseEntity<byte[]> exportPatientReport(@PathVariable UUID patientId) {
        User user = userRepository.findById(patientId).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();

        List<DailyLog> logs = dailyLogRepository.findByUserIdOrderByDateAsc(patientId);

        StringBuilder report = new StringBuilder();
        report.append("Oral Rehabilitation Recovery Report\n");
        report.append("==================================\n");
        report.append("Patient: ").append(user.getName()).append("\n");
        report.append("Surgery Date: ").append(user.getSurgeryDate()).append("\n");
        report.append("\n");
        report.append("Date,Pain Level,Reps,Hold Time\n");

        for (DailyLog log : logs) {
            report.append(log.getDate()).append(",")
                  .append(log.getPainLevel()).append(",")
                  .append(log.getAssignedReps()).append(",")
                  .append(log.getAssignedHoldSec()).append("\n");
        }

        byte[] output = report.toString().getBytes();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "report_" + patientId + ".csv");
        
        return new ResponseEntity<>(output, headers, HttpStatus.OK);
    }
}
