package com.smm.panel.controller;

import com.smm.panel.entity.LicenseKey;
import com.smm.panel.entity.SoftwareTool;
import com.smm.panel.repository.LicenseKeyRepository;
import com.smm.panel.repository.SoftwareToolRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.service.SoftwareToolService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/user/tools")
@RequiredArgsConstructor
public class UserToolController {

    private final SoftwareToolRepository toolRepository;
    private final LicenseKeyRepository keyRepository;
    private final SoftwareToolService toolService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getActiveTools(org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(toolRepository.findByActiveTrue(pageable));
    }

    // Đã xóa endpoint getToolById

    // Endpoint để lấy chi tiết một công cụ bằng slug cho người dùng cuối
    @GetMapping("/{slug}") // Đã đổi đường dẫn thành "/{slug}"
    public ResponseEntity<?> getToolBySlug(@PathVariable String slug) {
        return toolRepository.findBySlug(slug)
                .filter(SoftwareTool::isActive) // Chỉ trả về công cụ đang hoạt động
                .map(ResponseEntity::ok) // Trả về toàn bộ đối tượng SoftwareTool
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/my-keys")
    public ResponseEntity<?> getMyKeys(Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> {
            java.util.List<com.smm.panel.entity.LicenseKey> keys = keyRepository.findByUser(user);
            java.util.List<java.util.Map<String, Object>> result = keys.stream().map(key -> {
                java.util.Map<String, Object> map = new java.util.HashMap<>();
                map.put("id", key.getId());
                map.put("keyString", key.getKeyString());
                map.put("status", key.getStatus());
                map.put("durationDays", key.getDurationDays());
                map.put("maxMachines", key.getMaxMachines());
                map.put("purchasedAt", key.getPurchasedAt());
                map.put("expiresAt", key.getExpiresAt());
                
                if (key.getTool() != null) {
                    java.util.Map<String, Object> toolMap = new java.util.HashMap<>();
                    toolMap.put("id", key.getTool().getId());
                    toolMap.put("name", key.getTool().getName());
                    toolMap.put("slug", key.getTool().getSlug());
                    toolMap.put("downloadUrl", key.getTool().getDownloadUrl());
                    toolMap.put("version", key.getTool().getVersion());
                    map.put("tool", toolMap);
                }
                return map;
            }).collect(java.util.stream.Collectors.toList());
            return ResponseEntity.ok(result);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{toolId}/buy")
    public ResponseEntity<?> buyToolKey(@PathVariable Long toolId, Principal principal) {
        return userRepository.findByUsername(principal.getName()).map(user -> {
            try {
                LicenseKey key = toolService.buyLicenseKey(user, toolId);
                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Mua Key thành công",
                        "key", key.getKeyString()
                ));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
            }
        }).orElse(ResponseEntity.notFound().build());
    }
}
