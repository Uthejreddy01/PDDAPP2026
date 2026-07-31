package com.oralrehab.backend.controller;

import com.oralrehab.backend.model.User;
import com.oralrehab.backend.model.DailyLog;
import com.oralrehab.backend.repository.UserRepository;
import com.oralrehab.backend.repository.DailyLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Comparator;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DailyLogRepository dailyLogRepository;

    @Autowired
    private com.oralrehab.backend.repository.InviteCodeRepository inviteCodeRepository;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(savedUser);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable UUID id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            List<DailyLog> logs = dailyLogRepository.findByUserId(user.getId());
            if (!logs.isEmpty()) {
                logs.stream()
                    .max(java.util.Comparator.comparing(DailyLog::getDate))
                    .ifPresent(latestLog -> user.setLatestPainLevel(latestLog.getPainLevel()));

                long totalExercises = logs.stream()
                    .filter(l -> l.getExercises() != null)
                    .flatMap(l -> l.getExercises().stream())
                    .count();
                long completedExercises = logs.stream()
                    .filter(l -> l.getExercises() != null)
                    .flatMap(l -> l.getExercises().stream())
                    .filter(e -> Boolean.TRUE.equals(e.getCompleted()))
                    .count();

                double rate = totalExercises == 0 ? 100.0 : (double) completedExercises / totalExercises * 100.0;
                user.setAdherenceRate(rate);
            } else {
                user.setLatestPainLevel(0);
                user.setAdherenceRate(100.0);
            }
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.notFound().build();
    }

    // A simple endpoint to get all patients for a specific doctor
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<User>> getPatientsByDoctor(@PathVariable UUID doctorId) {
        // Find all users where doctorId matches the provided doctorId
        List<User> patients = userRepository.findAll().stream()
                .filter(u -> doctorId.equals(u.getDoctorId()))
                .toList();

        for (User p : patients) {
            List<DailyLog> logs = dailyLogRepository.findByUserId(p.getId());
            if (!logs.isEmpty()) {
                logs.stream()
                    .max(Comparator.comparing(DailyLog::getDate))
                    .ifPresent(latestLog -> p.setLatestPainLevel(latestLog.getPainLevel()));

                long totalExercises = logs.stream()
                    .filter(l -> l.getExercises() != null)
                    .flatMap(l -> l.getExercises().stream())
                    .count();
                long completedExercises = logs.stream()
                    .filter(l -> l.getExercises() != null)
                    .flatMap(l -> l.getExercises().stream())
                    .filter(e -> Boolean.TRUE.equals(e.getCompleted()))
                    .count();

                double rate = totalExercises == 0 ? 100.0 : (double) completedExercises / totalExercises * 100.0;
                p.setAdherenceRate(rate);
            } else {
                p.setLatestPainLevel(0);
                p.setAdherenceRate(100.0);
            }
        }
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/patients")
    public ResponseEntity<List<User>> getMyPatients(Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();

        return userRepository.findByEmail(principal.getName()).map(doctor -> {
            List<User> patients = userRepository.findAll().stream()
                    .filter(u -> doctor.getId().equals(u.getDoctorId()))
                    .toList();

            for (User p : patients) {
                List<DailyLog> logs = dailyLogRepository.findByUserId(p.getId());
                if (!logs.isEmpty()) {
                    logs.stream()
                        .max(Comparator.comparing(DailyLog::getDate))
                        .ifPresent(latestLog -> p.setLatestPainLevel(latestLog.getPainLevel()));

                    long totalExercises = logs.stream()
                        .filter(l -> l.getExercises() != null)
                        .flatMap(l -> l.getExercises().stream())
                        .count();
                    long completedExercises = logs.stream()
                        .filter(l -> l.getExercises() != null)
                        .flatMap(l -> l.getExercises().stream())
                        .filter(e -> Boolean.TRUE.equals(e.getCompleted()))
                        .count();

                    double rate = totalExercises == 0 ? 100.0 : (double) completedExercises / totalExercises * 100.0;
                    p.setAdherenceRate(rate);
                } else {
                    p.setLatestPainLevel(0);
                    p.setAdherenceRate(100.0);
                }
            }
            return ResponseEntity.ok(patients);
        }).orElse(ResponseEntity.status(403).build());
    }

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser(Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        String email = principal.getName();
        return userRepository.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/me")
    public ResponseEntity<User> updateProfile(Principal principal, @RequestBody User profileUpdates) {
        if (principal == null) return ResponseEntity.status(401).build();
        String email = principal.getName();
        
        return userRepository.findByEmail(email).map(user -> {
            if (profileUpdates.getName() != null) user.setName(profileUpdates.getName());
            if (profileUpdates.getDob() != null) user.setDob(profileUpdates.getDob());
            if (profileUpdates.getGender() != null) user.setGender(profileUpdates.getGender());
            if (profileUpdates.getSurgeryDate() != null) user.setSurgeryDate(profileUpdates.getSurgeryDate());
            if (profileUpdates.getAlgorithmMode() != null) user.setAlgorithmMode(profileUpdates.getAlgorithmMode());
            if (profileUpdates.getIsOnboarded() != null) {
                user.setIsOnboarded(profileUpdates.getIsOnboarded());
            } else if (Boolean.TRUE.equals(user.getIsOnboarded()) || user.getSurgeryDate() != null) {
                user.setIsOnboarded(true);
            }
            
            User updated = userRepository.save(user);
            return ResponseEntity.ok(updated);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/link-doctor/{doctorId}")
    public ResponseEntity<User> linkDoctor(Principal principal, @PathVariable UUID doctorId, @RequestParam(required = false) String code) {
        if (principal == null) return ResponseEntity.status(401).build();
        return userRepository.findByEmail(principal.getName()).map(user -> {
            user.setDoctorId(doctorId);
            if (code != null) {
                inviteCodeRepository.findByCode(code).ifPresent(c -> {
                    c.setUsed(true);
                    inviteCodeRepository.save(c);
                });
            }
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/link-caretaker/{caretakerId}")
    public ResponseEntity<User> linkCaretaker(Principal principal, @PathVariable UUID caretakerId) {
        if (principal == null) return ResponseEntity.status(401).build();
        return userRepository.findByEmail(principal.getName()).map(user -> {
            user.setCaretakerId(caretakerId);
            // Also link back on the caretaker side if needed
            userRepository.findById(caretakerId).ifPresent(caretaker -> {
                caretaker.setLinkedPatientId(user.getId());
                userRepository.save(caretaker);
            });
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{patientId}/override-intensity")
    public ResponseEntity<User> overrideIntensity(
            Principal principal,
            @PathVariable UUID patientId,
            @RequestParam Integer reps,
            @RequestParam Integer sets,
            @RequestParam Integer holdSec) {
        // In a real app, verify principal is a doctor and linked to this patient
        return userRepository.findById(patientId).map(user -> {
            user.setAlgorithmMode("manual"); // Switch to manual mode
            user.setAssignedReps(reps);
            user.setAssignedSets(sets);
            user.setAssignedHoldSec(holdSec);
            return ResponseEntity.ok(userRepository.save(user));
        }).orElse(ResponseEntity.notFound().build());
    }
}
