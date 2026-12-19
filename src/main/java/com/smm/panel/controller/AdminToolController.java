package com.smm.panel.controller;

import com.smm.panel.entity.SoftwareTool;
import com.smm.panel.repository.LicenseKeyRepository;
import com.smm.panel.repository.SoftwareToolRepository;
import com.smm.panel.service.SoftwareToolService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/tools")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminToolController {

    private final SoftwareToolRepository toolRepository;
    private final LicenseKeyRepository keyRepository;
    private final SoftwareToolService toolService;

    @GetMapping
    public ResponseEntity<?> getAllTools() {
        return ResponseEntity.ok(toolRepository.findAll());
    }

    @PostMapping
    public ResponseEntity<?> createTool(@RequestBody SoftwareTool tool) {
        return ResponseEntity.ok(toolRepository.save(tool));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTool(@PathVariable Long id, @RequestBody SoftwareTool toolData) {
        return toolRepository.findById(id).map(tool -> {
            tool.setName(toolData.getName());
            tool.setDescription(toolData.getDescription());
            tool.setImageUrl(toolData.getImageUrl());
            tool.setDownloadUrl(toolData.getDownloadUrl());
            tool.setVersion(toolData.getVersion());
            tool.setUpdateMessage(toolData.getUpdateMessage());
            tool.setPrice(toolData.getPrice());
            tool.setDefaultDurationDays(toolData.getDefaultDurationDays());
            tool.setDefaultMaxMachines(toolData.getDefaultMaxMachines());
            tool.setActive(toolData.isActive());
            return ResponseEntity.ok(toolRepository.save(tool));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTool(@PathVariable Long id) {
        if (!toolRepository.existsById(id)) return ResponseEntity.notFound().build();
        toolRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // Removed: Endpoint để lấy chi tiết một công cụ bằng slug
    // @GetMapping("/{slug}")
    // public ResponseEntity<?> getToolBySlug(@PathVariable String slug) {
    //     return toolRepository.findBySlug(slug)
    //             .map(ResponseEntity::ok) // Trả về toàn bộ đối tượng SoftwareTool
    //             .orElse(ResponseEntity.notFound().build());
    // }

    // --- KEYS MANAGEMENT ---

    @GetMapping("/{toolId}/keys")
    public ResponseEntity<?> getKeysByTool(@PathVariable Long toolId, Pageable pageable) {
        return toolRepository.findById(toolId).map(tool -> {
            return ResponseEntity.ok(keyRepository.findByTool(tool, pageable));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{toolId}/keys/generate")
    public ResponseEntity<?> generateKeys(@PathVariable Long toolId, @RequestBody Map<String, Integer> payload) {
        try {
            int qty = payload.getOrDefault("quantity", 1);
            int duration = payload.getOrDefault("durationDays", 30);
            int maxMachines = payload.getOrDefault("maxMachines", 1);
            toolService.generateKeys(toolId, qty, duration, maxMachines);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã tạo " + qty + " keys"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/keys/{keyId}/reset-hwid")
    public ResponseEntity<?> resetHwid(@PathVariable Long keyId) {
        try {
            toolService.resetHwid(keyId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã reset thiết bị cho Key này"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
