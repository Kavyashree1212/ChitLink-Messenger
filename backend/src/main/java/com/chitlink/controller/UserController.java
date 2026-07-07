package com.chitlink.controller;

import com.chitlink.model.User;
import com.chitlink.repository.UserRepository;
import com.chitlink.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    // GET current user profile
    @GetMapping("/me")
    public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) return ResponseEntity.notFound().build();

        User u = user.get();
        return ResponseEntity.ok(Map.of(
            "id", u.getId(),
            "username", u.getUsername(),
            "email", u.getEmail(),
            "fullName", u.getFullName() != null ? u.getFullName() : "",
            "verified", u.isVerified(),
            "verificationSource", u.getVerificationSource() != null ? u.getVerificationSource() : ""
        ));
    }

    // SEARCH users by username
    @GetMapping("/search")
    public ResponseEntity<?> searchUsers(@RequestParam String query) {
        List<User> allUsers = userRepository.findAll();
        List<Map<String, Object>> results = allUsers.stream()
            .filter(u -> u.getUsername().toLowerCase().contains(query.toLowerCase()))
            .map(u -> Map.<String, Object>of(
                "id", u.getId(),
                "username", u.getUsername(),
                "fullName", u.getFullName() != null ? u.getFullName() : "",
                "verified", u.isVerified()
            ))
            .toList();
        return ResponseEntity.ok(results);
    }

    // UPDATE social verification
    @PostMapping("/verify-social")
    public ResponseEntity<?> verifySocial(@RequestHeader("Authorization") String authHeader,
                                           @RequestBody Map<String, String> body) {
        String token = authHeader.substring(7);
        String email = jwtUtil.extractEmail(token);
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();

        User user = userOpt.get();
        user.setVerified(true);
        user.setVerificationSource(body.get("platform")); // instagram, linkedin, etc.
        user.setUpdatedAt(new Date());
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Social verification successful", "verified", true));
    }
}
