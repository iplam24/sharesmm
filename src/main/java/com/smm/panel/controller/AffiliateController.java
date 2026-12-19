package com.smm.panel.controller;

import com.smm.panel.entity.Transaction;
import com.smm.panel.entity.User;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user/affiliate")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
public class AffiliateController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final com.smm.panel.repository.WithdrawRequestRepository withdrawRequestRepository;

    @GetMapping
    public ResponseEntity<?> getAffiliateData(Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> {
            if (user.getReferralCode() == null || user.getReferralCode().isEmpty()) {
                user.setReferralCode(UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
                userRepository.save(user);
            }

            long totalInvites = userRepository.countByReferredById(user.getId());
            
            // Get last 10 commission transactions
            List<Transaction> recentCommissions = transactionRepository.findByWalletOrderByCreatedAtDesc(user.getWallet())
                    .stream()
                    .filter(t -> "AFFILIATE_COMMISSION".equals(t.getType()))
                    .limit(10)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "referralCode", user.getReferralCode(),
                    "totalCommission", user.getTotalCommission() != null ? user.getTotalCommission() : 0,
                    "pendingCommission", user.getPendingCommission() != null ? user.getPendingCommission() : 0,
                    "hasReferredBy", user.getReferredById() != null,
                    "bankName", user.getBankName() != null ? user.getBankName() : "",
                    "bankAccountNumber", user.getBankAccountNumber() != null ? user.getBankAccountNumber() : "",
                    "bankAccountName", user.getBankAccountName() != null ? user.getBankAccountName() : "",
                    "totalInvites", totalInvites,
                    "recentCommissions", recentCommissions
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/apply-code")
    public ResponseEntity<?> applyReferralCode(@RequestBody Map<String, String> payload, Principal principal) {
        String code = payload.get("code");
        if (code == null || code.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Mã giới thiệu không hợp lệ"));
        }

        return userRepository.findByUsername(principal.getName()).map(user -> {
            if (user.getReferredById() != null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Bạn đã nhập mã giới thiệu rồi"));
            }

            if (code.equalsIgnoreCase(user.getReferralCode())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Không thể tự giới thiệu chính mình"));
            }

            User referrer = userRepository.findByReferralCode(code.toUpperCase()).orElse(null);
            if (referrer == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Mã giới thiệu không tồn tại"));
            }

            user.setReferredById(referrer.getId());
            userRepository.save(user);

            return ResponseEntity.ok(Map.of("success", true, "message", "Áp dụng mã giới thiệu thành công"));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/bank")
    public ResponseEntity<?> updateBankInfo(@RequestBody Map<String, String> payload, Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();

        user.setBankName(payload.get("bankName"));
        user.setBankAccountNumber(payload.get("bankAccountNumber"));
        user.setBankAccountName(payload.get("bankAccountName"));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("success", true, "message", "Cập nhật thông tin ngân hàng thành công"));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<?> requestWithdraw(@RequestBody Map<String, String> payload, Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();

        if (user.getBankName() == null || user.getBankAccountNumber() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng cập nhật thông tin ngân hàng trước khi rút"));
        }

        java.math.BigDecimal amount;
        try {
            amount = new java.math.BigDecimal(payload.get("amount"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Số tiền không hợp lệ"));
        }

        java.math.BigDecimal pending = user.getPendingCommission() != null ? user.getPendingCommission() : java.math.BigDecimal.ZERO;
        if (amount.compareTo(java.math.BigDecimal.ZERO) <= 0 || amount.compareTo(pending) > 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Số dư không đủ hoặc số tiền rút không hợp lệ"));
        }

        // Deduct from pending
        user.setPendingCommission(pending.subtract(amount));
        userRepository.save(user);

        // Create request
        com.smm.panel.entity.WithdrawRequest req = new com.smm.panel.entity.WithdrawRequest();
        req.setUser(user);
        req.setAmount(amount);
        req.setBankName(user.getBankName());
        req.setBankAccountNumber(user.getBankAccountNumber());
        req.setBankAccountName(user.getBankAccountName());
        req.setStatus("PENDING");
        withdrawRequestRepository.save(req);

        return ResponseEntity.ok(Map.of("success", true, "message", "Tạo yêu cầu rút tiền thành công"));
    }

    @GetMapping("/withdrawals")
    public ResponseEntity<?> getWithdrawHistory(Principal principal) {
        User user = userRepository.findByUsername(principal.getName()).orElse(null);
        if (user == null) return ResponseEntity.notFound().build();
        
        List<Map<String, Object>> list = withdrawRequestRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(req -> Map.<String, Object>of(
                        "id", req.getId(),
                        "amount", req.getAmount(),
                        "bankName", req.getBankName(),
                        "bankAccountNumber", req.getBankAccountNumber(),
                        "bankAccountName", req.getBankAccountName(),
                        "status", req.getStatus(),
                        "createdAt", req.getCreatedAt()
                ))
                .toList();
        return ResponseEntity.ok(list);
    }
}
