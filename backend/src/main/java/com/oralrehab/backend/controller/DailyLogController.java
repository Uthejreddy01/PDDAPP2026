package com.oralrehab.backend.controller;

import com.oralrehab.backend.dto.DailyLogRequest;
import com.oralrehab.backend.dto.DailyLogResponse;
import com.oralrehab.backend.dto.IntensityResponse;
import com.oralrehab.backend.model.DailyLog;
import com.oralrehab.backend.model.ExerciseLog;
import com.oralrehab.backend.model.User;
import com.oralrehab.backend.repository.DailyLogRepository;
import com.oralrehab.backend.repository.UserRepository;
import com.oralrehab.backend.service.AdaptiveAlgorithmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/logs")
public class DailyLogController {

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdaptiveAlgorithmService adaptiveAlgorithmService;

    // ─── POST /api/logs ───────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<DailyLogResponse> submitDailyLog(@RequestBody DailyLogRequest request) {
        try {
            // Resolve the user from userId
            UUID userId;
            try {
                userId = UUID.fromString(request.getUserId());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }

            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            User user = userOpt.get();

            // Check if a log already exists for this user and date
            Optional<DailyLog> existingLogOpt = dailyLogRepository.findByUserId(userId).stream()
                    .filter(l -> request.getDate() != null && request.getDate().equals(l.getDate()))
                    .findFirst();

            boolean isNewLog = existingLogOpt.isEmpty();
            DailyLog log;
            if (existingLogOpt.isPresent()) {
                log = existingLogOpt.get();
            } else {
                log = new DailyLog();
                log.setUser(user);
                log.setDate(request.getDate());
            }

            log.setPainLevel(request.getPainLevel());
            log.setRomMm(request.getRomMm());
            log.setFeedback(request.getFeedback());
            log.setReportedBy(request.getReportedBy() != null ? request.getReportedBy() : "self");
            log.setAlgorithmMode(request.getAlgorithmMode() != null ? request.getAlgorithmMode() : user.getAlgorithmMode());
            log.setOverallStatus(request.getOverallStatus());

            // Map exercise DTOs -> ExerciseLog entities
            if (request.getExercises() != null) {
                if (log.getExercises() != null) {
                    log.getExercises().clear();
                } else {
                    log.setExercises(new ArrayList<>());
                }
                for (DailyLogRequest.ExerciseLogDto dto : request.getExercises()) {
                    ExerciseLog el = new ExerciseLog();
                    el.setDailyLog(log);
                    el.setName(dto.getName());
                    el.setCompleted(Boolean.TRUE.equals(dto.getCompleted()));
                    log.getExercises().add(el);
                }
            }

            DailyLog savedLog = dailyLogRepository.save(log);

            // Run adaptive algorithm - persists intensity back and increments recoveryDay
            IntensityResponse nextIntensity = adaptiveAlgorithmService.adaptRoutine(savedLog, isNewLog);

            DailyLogResponse response = new DailyLogResponse(
                    savedLog.getId().toString(),
                    nextIntensity
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    // ─── GET /api/logs/user/{userId} ─────────────────────────────────────────

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<DailyLog>> getDailyLogsForUser(@PathVariable UUID userId) {
        List<DailyLog> logs = dailyLogRepository.findByUserId(userId);
        return ResponseEntity.ok(logs);
    }

    // ─── GET /api/logs/user/{userId}/latest ──────────────────────────────────

    @GetMapping("/user/{userId}/latest")
    public ResponseEntity<DailyLog> getLatestLogForUser(@PathVariable UUID userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();

        Optional<DailyLog> latest = dailyLogRepository.findTopByUserOrderByDateDesc(userOpt.get());
        return latest.map(ResponseEntity::ok)
                     .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
