package com.smm.panel.controller;

import com.smm.panel.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminLogController {

    private final ActivityLogRepository activityLogRepository;

    @GetMapping
    public ResponseEntity<?> getLogs(org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(activityLogRepository.findAllByOrderByCreatedAtDesc(pageable));
    }
}
