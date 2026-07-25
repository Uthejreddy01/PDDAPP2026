package com.oralrehab.backend.controller;

import com.oralrehab.backend.model.InviteCode;
import com.oralrehab.backend.model.User;
import com.oralrehab.backend.repository.InviteCodeRepository;
import com.oralrehab.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/invites")
public class InviteController {

    @Autowired
    private InviteCodeRepository inviteCodeRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/generate")
    public ResponseEntity<java.util.Map<String, String>> generateCode(Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        
        Optional<User> doctorOpt = userRepository.findByEmail(principal.getName());
        if (doctorOpt.isEmpty()) return ResponseEntity.notFound().build();
        
        User doctor = doctorOpt.get();
        
        // Return existing unused code if available
        Optional<InviteCode> existing = inviteCodeRepository.findByDoctorIdAndIsUsedFalse(doctor.getId());
        String code;
        if (existing.isPresent()) {
            code = existing.get().getCode();
        } else {
            code = String.format("%06d", new Random().nextInt(999999));
            InviteCode inviteCode = new InviteCode(code, doctor.getId());
            inviteCodeRepository.save(inviteCode);
        }
        
        return ResponseEntity.ok(java.util.Map.of("code", code));
    }

    @GetMapping("/verify/{code}")
    public ResponseEntity<User> verifyCode(@PathVariable String code) {
        Optional<InviteCode> inviteOpt = inviteCodeRepository.findByCode(code);
        if (inviteOpt.isEmpty() || inviteOpt.get().isUsed()) {
            return ResponseEntity.notFound().build();
        }

        UUID doctorId = inviteOpt.get().getDoctorId();
        return userRepository.findById(doctorId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
