package com.smm.panel.controller;

import com.smm.panel.entity.User;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.service.PremiumService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PremiumController {

    private final UserRepository userRepository;
    private final PremiumService premiumService;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElse(null);
    }

    @GetMapping("/premium/status")
    public ResponseEntity<?> status() {
        User user = getCurrentUser();
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        return ResponseEntity.ok(premiumService.getStatus(user));
    }

    @PostMapping("/premium/upgrade")
    public ResponseEntity<?> upgrade(@RequestBody Map<String, Object> payload) {
        User user = getCurrentUser();
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        String tier = String.valueOf(payload.getOrDefault("tier", ""));
        String transactionId = String.valueOf(payload.getOrDefault("transactionId", ""));
        BigDecimal amount = new BigDecimal(String.valueOf(payload.getOrDefault("amount", "0")));
        return ResponseEntity.ok(premiumService.requestUpgrade(user, tier, transactionId, amount));
    }

    @PostMapping("/usage/increment")
    public ResponseEntity<?> increment(@RequestBody Map<String, Object> payload) {
        User user = getCurrentUser();
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        return ResponseEntity.ok(premiumService.incrementManualDeploy(user));
    }
}
