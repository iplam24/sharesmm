package com.smm.panel.controller;

import com.smm.panel.service.SoftwareToolService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.smm.panel.security.SecurityUtils;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/client/tool")
@RequiredArgsConstructor
public class ToolApiController {

    private final SoftwareToolService toolService;
    // Removed: private final SoftwareToolRepository toolRepository;

    @PostMapping("/verify-key")
    public ResponseEntity<?> verifyKey(@RequestBody Map<String, Object> payload) {
        String key = payload.get("key") != null ? String.valueOf(payload.get("key")) : null;
        String hwid = payload.get("hwid") != null ? String.valueOf(payload.get("hwid")) : null;
        String timestamp = payload.get("timestamp") != null ? String.valueOf(payload.get("timestamp")) : null;
        String signature = payload.get("signature") != null ? String.valueOf(payload.get("signature")) : null;
        String clientVersion = payload.get("version") != null ? String.valueOf(payload.get("version")) : null;
        
        boolean isSimulation = payload.get("isSimulation") != null && Boolean.parseBoolean(String.valueOf(payload.get("isSimulation")));
        java.util.List<String> simulatedHwids = null;
        if (payload.get("simulatedHwids") instanceof java.util.List) {
            simulatedHwids = (java.util.List<String>) payload.get("simulatedHwids");
        }

        if (key == null || key.trim().isEmpty() || hwid == null || hwid.trim().isEmpty() || timestamp == null || signature == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "Missing key, hwid, timestamp, or signature"
            ));
        }

        // 1. Xác minh Signature HMAC-SHA256 (Chống giả mạo Request từ Postman)
        boolean isSignatureValid = SecurityUtils.verifyToolSignature(key.trim(), hwid.trim(), timestamp.trim(), signature.trim());
        if (!isSignatureValid) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                    "success", false,
                    "error", "Yêu cầu bị từ chối! Phát hiện giả mạo gói tin (Invalid Signature or Replay Attack)."
            ));
        }

        // 2. Xác minh Key trong Database
        try {
            // Xác minh xem có hợp lệ không (Nếu ném lỗi sẽ nhảy xuống catch)
            boolean valid = toolService.verifyKey(key.trim(), hwid.trim(), isSimulation, simulatedHwids);
            
            // Nếu hợp lệ, lấy thêm thông tin chi tiết (Ngày hết hạn, số máy, v.v.)
            java.util.Map<String, Object> info = toolService.checkKeyStatus(key.trim(), hwid.trim());
            info.put("success", true);
            info.put("message", "Key hợp lệ");

            // Kiểm tra phiên bản của tool
            com.smm.panel.entity.LicenseKey licenseKey = toolService.getLicenseKey(key.trim());
            if (licenseKey != null && licenseKey.getTool() != null) {
                com.smm.panel.entity.SoftwareTool tool = licenseKey.getTool();
                info.put("toolSlug", tool.getSlug());
                info.put("toolName", tool.getName());
                String latestVersion = tool.getVersion() != null ? tool.getVersion().trim() : "1.0.0";
                boolean hasUpdate = clientVersion != null && !clientVersion.trim().isEmpty() && !latestVersion.equals(clientVersion.trim());
                info.put("hasUpdate", hasUpdate);
                info.put("latestVersion", latestVersion);
                info.put("updateMessage", tool.getUpdateMessage());
                info.put("downloadUrl", tool.getDownloadUrl());
            }
            
            return ResponseEntity.ok(info);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    "success", false,
                    "error", e.getMessage()
            ));
        }
    }

    @PostMapping("/check-status")
    public ResponseEntity<?> checkStatus(@RequestBody Map<String, String> payload) {
        String key = payload.get("key");
        String hwid = payload.get("hwid");
        String timestamp = payload.get("timestamp");
        String signature = payload.get("signature");
        String clientVersion = payload.get("version");

        if (key == null || key.trim().isEmpty() || hwid == null || hwid.trim().isEmpty() || timestamp == null || signature == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Missing parameters"));
        }

        boolean isSignatureValid = SecurityUtils.verifyToolSignature(key.trim(), hwid.trim(), timestamp.trim(), signature.trim());
        if (!isSignatureValid) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "error", "Invalid Signature"));
        }

        try {
            java.util.Map<String, Object> info = toolService.checkKeyStatus(key.trim(), hwid.trim());
            info.put("success", true);

            // Kiểm tra phiên bản của tool
            com.smm.panel.entity.LicenseKey licenseKey = toolService.getLicenseKey(key.trim());
            if (licenseKey != null && licenseKey.getTool() != null) {
                com.smm.panel.entity.SoftwareTool tool = licenseKey.getTool();
                info.put("toolSlug", tool.getSlug());
                info.put("toolName", tool.getName());
                String latestVersion = tool.getVersion() != null ? tool.getVersion().trim() : "1.0.0";
                boolean hasUpdate = clientVersion != null && !clientVersion.trim().isEmpty() && !latestVersion.equals(clientVersion.trim());
                info.put("hasUpdate", hasUpdate);
                info.put("latestVersion", latestVersion);
                info.put("updateMessage", tool.getUpdateMessage());
                info.put("downloadUrl", tool.getDownloadUrl());
            }

            return ResponseEntity.ok(info);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "error", e.getMessage()));
        }
    }

    @GetMapping("/{slug}/check-update")
    public ResponseEntity<?> checkUpdateGet(@PathVariable String slug, @RequestParam String version) {
        return toolService.getToolBySlug(slug)
                .map(tool -> {
                    String latestVersion = tool.getVersion() != null ? tool.getVersion().trim() : "1.0.0";
                    boolean hasUpdate = !latestVersion.equals(version.trim());
                    return ResponseEntity.ok(Map.of(
                            "success", true,
                            "hasUpdate", hasUpdate,
                            "latestVersion", latestVersion,
                            "updateMessage", tool.getUpdateMessage() != null ? tool.getUpdateMessage() : "",
                            "downloadUrl", tool.getDownloadUrl() != null ? tool.getDownloadUrl() : ""
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/check-update")
    public ResponseEntity<?> checkUpdatePost(@RequestBody Map<String, String> payload) {
        String slug = payload.get("slug");
        String version = payload.get("version");

        if (slug == null || version == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Missing slug or version"));
        }

        return toolService.getToolBySlug(slug)
                .map(tool -> {
                    String latestVersion = tool.getVersion() != null ? tool.getVersion().trim() : "1.0.0";
                    boolean hasUpdate = !latestVersion.equals(version.trim());
                    return ResponseEntity.ok(Map.of(
                            "success", true,
                            "hasUpdate", hasUpdate,
                            "latestVersion", latestVersion,
                            "updateMessage", tool.getUpdateMessage() != null ? tool.getUpdateMessage() : "",
                            "downloadUrl", tool.getDownloadUrl() != null ? tool.getDownloadUrl() : ""
                    ));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/server-time")
    public ResponseEntity<?> getServerTime() {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "timestamp", System.currentTimeMillis(),
                "time", java.time.LocalDateTime.now().toString()
        ));
    }

    // Removed: Endpoint để lấy chi tiết một công cụ bằng slug cho người dùng cuối
    // @GetMapping("/{slug}")
    // public ResponseEntity<?> getToolBySlug(@PathVariable String slug) {
    //     return toolRepository.findBySlug(slug)
    //             .map(ResponseEntity::ok) // Trả về toàn bộ đối tượng SoftwareTool
    //             .orElse(ResponseEntity.notFound().build());
    // }
}
