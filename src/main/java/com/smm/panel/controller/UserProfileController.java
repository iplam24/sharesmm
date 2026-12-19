package com.smm.panel.controller;

import com.smm.panel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user/profile")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
public class UserProfileController {

    private final UserRepository userRepository;
    private final com.smm.panel.repository.TransactionRepository transactionRepository;

    @org.springframework.web.bind.annotation.GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(@org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int page, @org.springframework.web.bind.annotation.RequestParam(defaultValue = "10") int size, Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> {
            return ResponseEntity.ok(transactionRepository.findByWalletOrderByCreatedAtDesc(user.getWallet(), org.springframework.data.domain.PageRequest.of(page, size)));
        }).orElse(ResponseEntity.notFound().build());
    }

    @org.springframework.web.bind.annotation.GetMapping("/apikey")
    public ResponseEntity<?> getApiKey(Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> {
            return ResponseEntity.ok(Map.of("apiKey", user.getApiKey() != null ? user.getApiKey() : ""));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/generate-apikey")
    public ResponseEntity<?> generateApiKey(Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> {
            user.setApiKey(UUID.randomUUID().toString().replace("-", ""));
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("apiKey", user.getApiKey()));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/favorites/toggle/{serviceId}")
    public ResponseEntity<?> toggleFavorite(@org.springframework.web.bind.annotation.PathVariable Long serviceId, Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> {
            boolean added = true;
            if (user.getFavoriteServices().contains(serviceId)) {
                user.getFavoriteServices().remove(serviceId);
                added = false;
            } else {
                user.getFavoriteServices().add(serviceId);
            }
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("added", added, "favorites", user.getFavoriteServices()));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/change-email")
    public ResponseEntity<?> changeEmail(@org.springframework.web.bind.annotation.RequestBody Map<String, String> body, Principal principal) {
        String email = body.get("email");
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email không được để trống"));
        }
        return userRepository.findByUsername(principal.getName()).map(user -> {
            user.setEmail(email.trim());
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("success", true, "message", "Cập nhật email thành công"));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@org.springframework.web.bind.annotation.RequestBody Map<String, String> body, Principal principal, org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Mật khẩu mới không được để trống"));
        }
        return userRepository.findByUsername(principal.getName()).map(user -> {
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Mật khẩu cũ không chính xác"));
            }
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đổi mật khẩu thành công"));
        }).orElse(ResponseEntity.notFound().build());
    }
}
