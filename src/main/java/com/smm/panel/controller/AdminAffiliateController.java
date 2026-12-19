package com.smm.panel.controller;

import com.smm.panel.entity.User;
import com.smm.panel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/affiliates")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminAffiliateController {

    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getAffiliates() {
        // Fetch all users to see affiliate stats
        List<User> users = userRepository.findAll();

        List<Map<String, Object>> affiliatesData = users.stream()
            // Only include those who have invites or earned commission
            .filter(u -> {
                long invites = userRepository.countByReferredById(u.getId());
                return invites > 0 || (u.getTotalCommission() != null && u.getTotalCommission().compareTo(java.math.BigDecimal.ZERO) > 0);
            })
            .map(user -> {
                long totalInvites = userRepository.countByReferredById(user.getId());
                String referrerName = null;
                if (user.getReferredById() != null) {
                    referrerName = userRepository.findById(user.getReferredById()).map(User::getUsername).orElse(null);
                }

                return Map.<String, Object>of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "referralCode", user.getReferralCode() != null ? user.getReferralCode() : "",
                        "totalCommission", user.getTotalCommission() != null ? user.getTotalCommission() : 0,
                        "pendingCommission", user.getPendingCommission() != null ? user.getPendingCommission() : 0,
                        "totalInvites", totalInvites,
                        "referredBy", referrerName != null ? referrerName : ""
                );
        }).collect(Collectors.toList());

        return ResponseEntity.ok(affiliatesData);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveCommission(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Người dùng không tồn tại"));
        }

        java.math.BigDecimal pending = user.getPendingCommission() != null ? user.getPendingCommission() : java.math.BigDecimal.ZERO;
        if (pending.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Không có hoa hồng chờ duyệt"));
        }

        com.smm.panel.entity.Wallet wallet = user.getWallet();
        if (wallet == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Người dùng không có ví"));
        }

        // Move pending to balance
        wallet.setBalance(wallet.getBalance().add(pending));
        
        // Update total commission history
        if (user.getTotalCommission() == null) user.setTotalCommission(java.math.BigDecimal.ZERO);
        user.setTotalCommission(user.getTotalCommission().add(pending));
        
        // Reset pending
        user.setPendingCommission(java.math.BigDecimal.ZERO);
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("success", true, "message", "Duyệt hoa hồng thành công"));
    }
}
