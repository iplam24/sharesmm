package com.smm.panel.controller;

import com.smm.panel.entity.User;
import com.smm.panel.entity.WithdrawRequest;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.repository.WithdrawRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/withdrawals")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminWithdrawalController {

    private final WithdrawRequestRepository withdrawRequestRepository;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getAllWithdrawRequests() {
        List<Map<String, Object>> requests = withdrawRequestRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(req -> Map.<String, Object>of(
                        "id", req.getId(),
                        "amount", req.getAmount(),
                        "bankName", req.getBankName(),
                        "bankAccountNumber", req.getBankAccountNumber(),
                        "bankAccountName", req.getBankAccountName(),
                        "status", req.getStatus(),
                        "createdAt", req.getCreatedAt(),
                        "username", req.getUser().getUsername()
                ))
                .toList();
        return ResponseEntity.ok(requests);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approveRequest(@PathVariable Long id) {
        WithdrawRequest req = withdrawRequestRepository.findById(id).orElse(null);
        if (req == null) return ResponseEntity.notFound().build();

        if (!"PENDING".equals(req.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Yêu cầu đã được xử lý trước đó"));
        }

        req.setStatus("APPROVED");
        withdrawRequestRepository.save(req);

        // Add to totalCommission for history
        User user = req.getUser();
        if (user.getTotalCommission() == null) user.setTotalCommission(java.math.BigDecimal.ZERO);
        user.setTotalCommission(user.getTotalCommission().add(req.getAmount()));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("success", true, "message", "Đã duyệt yêu cầu rút tiền"));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable Long id) {
        WithdrawRequest req = withdrawRequestRepository.findById(id).orElse(null);
        if (req == null) return ResponseEntity.notFound().build();

        if (!"PENDING".equals(req.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Yêu cầu đã được xử lý trước đó"));
        }

        req.setStatus("REJECTED");
        withdrawRequestRepository.save(req);

        // Refund to pendingCommission
        User user = req.getUser();
        if (user.getPendingCommission() == null) user.setPendingCommission(java.math.BigDecimal.ZERO);
        user.setPendingCommission(user.getPendingCommission().add(req.getAmount()));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("success", true, "message", "Đã từ chối yêu cầu rút tiền và hoàn tiền"));
    }
}
