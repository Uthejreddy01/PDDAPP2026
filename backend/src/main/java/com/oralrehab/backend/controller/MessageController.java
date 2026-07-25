package com.oralrehab.backend.controller;

import com.oralrehab.backend.model.Message;
import com.oralrehab.backend.model.User;
import com.oralrehab.backend.repository.MessageRepository;
import com.oralrehab.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<Message> sendMessage(Principal principal, @RequestBody Message message) {
        if (principal == null) return ResponseEntity.status(401).build();
        User sender = userRepository.findByEmail(principal.getName()).orElse(null);
        if (sender == null) return ResponseEntity.notFound().build();

        message.setSenderId(sender.getId());
        message.setTimestamp(LocalDateTime.now());
        message.setRead(false);
        
        return ResponseEntity.ok(messageRepository.save(message));
    }

    @GetMapping("/conversation/{otherUserId}")
    public ResponseEntity<List<Message>> getConversation(Principal principal, @PathVariable UUID otherUserId) {
        if (principal == null) return ResponseEntity.status(401).build();
        User currentUser = userRepository.findByEmail(principal.getName()).orElse(null);
        if (currentUser == null) return ResponseEntity.notFound().build();

        List<Message> conversation = messageRepository.findConversation(currentUser.getId(), otherUserId);
        return ResponseEntity.ok(conversation);
    }

    @GetMapping("/unread")
    public ResponseEntity<List<Message>> getUnreadMessages(Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        User currentUser = userRepository.findByEmail(principal.getName()).orElse(null);
        if (currentUser == null) return ResponseEntity.notFound().build();

        return ResponseEntity.ok(messageRepository.findByReceiverIdAndIsReadFalse(currentUser.getId()));
    }
}
