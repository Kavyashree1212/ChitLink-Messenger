package com.chitlink.controller;

import com.chitlink.model.Message;
import com.chitlink.model.User;
import com.chitlink.repository.MessageRepository;
import com.chitlink.repository.UserRepository;
import com.chitlink.security.JwtUtil;
import com.chitlink.service.AesEncryptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired private MessageRepository messageRepository;
    @Autowired private AesEncryptionService aesEncryptionService;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private UserRepository userRepository;

    private Optional<User> getUserFromToken(String authHeader) {
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        return userRepository.findByEmail(email);
    }

    // Send message
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {

        Optional<User> senderOpt = getUserFromToken(authHeader);
        if (senderOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "Sender not found"));

        String senderId  = senderOpt.get().getId();
        String receiverId = body.get("receiverId");
        String plainText  = body.get("message");

        String encrypted = aesEncryptionService.encrypt(plainText);
        Message msg = new Message();
        msg.setSenderId(senderId);
        msg.setReceiverId(receiverId);
        msg.setEncryptedMessage(encrypted);
        msg.setTimestamp(new Date());
        messageRepository.save(msg);

        return ResponseEntity.ok(Map.of("message", "Message sent", "id", msg.getId()));
    }

    // Get chat history between two users
    @GetMapping("/history")
    public ResponseEntity<?> getChatHistory(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String otherUserId) {

        Optional<User> meOpt = getUserFromToken(authHeader);
        if (meOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "User not found"));

        String myId = meOpt.get().getId();

        List<Message> sent     = messageRepository.findBySenderIdAndReceiverIdOrderByTimestampAsc(myId, otherUserId);
        List<Message> received = messageRepository.findBySenderIdAndReceiverIdOrderByTimestampAsc(otherUserId, myId);

        List<Map<String, Object>> sentList = sent.stream().map(m -> Map.<String, Object>of(
            "id", m.getId(), "senderId", m.getSenderId(), "receiverId", m.getReceiverId(),
            "message", aesEncryptionService.decrypt(m.getEncryptedMessage()),
            "timestamp", m.getTimestamp(), "type", "sent"
        )).toList();

        List<Map<String, Object>> receivedList = received.stream().map(m -> Map.<String, Object>of(
            "id", m.getId(), "senderId", m.getSenderId(), "receiverId", m.getReceiverId(),
            "message", aesEncryptionService.decrypt(m.getEncryptedMessage()),
            "timestamp", m.getTimestamp(), "type", "received"
        )).toList();

        return ResponseEntity.ok(Map.of("sent", sentList, "received", receivedList));
    }

    // NEW: Get ALL messages received by current user (inbox) — for notifications
    @GetMapping("/inbox")
    public ResponseEntity<?> getInbox(@RequestHeader("Authorization") String authHeader) {
        Optional<User> meOpt = getUserFromToken(authHeader);
        if (meOpt.isEmpty()) return ResponseEntity.badRequest().body(Map.of("message", "User not found"));

        String myId = meOpt.get().getId();

        // Get all messages where I am the receiver
        List<Message> allReceived = messageRepository.findByReceiverIdOrderByTimestampDesc(myId);

        // Group by sender, keep last message per sender
        Map<String, Map<String, Object>> bySender = new LinkedHashMap<>();
        for (Message m : allReceived) {
            if (!bySender.containsKey(m.getSenderId())) {
                // Get sender info
                Optional<User> sender = userRepository.findById(m.getSenderId());
                String senderName = sender.map(User::getFullName).orElse("Unknown");
                String senderUsername = sender.map(User::getUsername).orElse("unknown");
                boolean verified = sender.map(User::isVerified).orElse(false);

                bySender.put(m.getSenderId(), Map.of(
                    "senderId", m.getSenderId(),
                    "senderName", senderName,
                    "senderUsername", senderUsername,
                    "verified", verified,
                    "lastMessage", aesEncryptionService.decrypt(m.getEncryptedMessage()),
                    "timestamp", m.getTimestamp()
                ));
            }
        }

        return ResponseEntity.ok(new ArrayList<>(bySender.values()));
    }
}
