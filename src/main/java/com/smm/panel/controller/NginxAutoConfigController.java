package com.smm.panel.controller;

import com.smm.panel.entity.NginxConfig;
import com.smm.panel.entity.User;
import com.smm.panel.repository.NginxConfigRepository;
import com.smm.panel.repository.SavedServerRepository;
import com.smm.panel.service.NginxService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/nginx-auto")
@RequiredArgsConstructor
public class NginxAutoConfigController {

    private final NginxService nginxService;
    private final NginxConfigRepository nginxConfigRepository;
    private final SavedServerRepository savedServerRepository;
    private final com.smm.panel.repository.UserRepository userRepository;

    /**
     * POST /api/nginx-auto/auto-config
     * Body: { "serverId": Long, "domain": String, "routes": [{ "path": "/", "port": "3000" }], "enableSsl": boolean }
     */
    @PostMapping("/auto-config")
    public ResponseEntity<?> autoConfig(@RequestBody Map<String, Object> payload) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        User user = userOpt.get();

        Long serverId = payload.get("serverId") == null ? null
                : Long.parseLong(payload.get("serverId").toString());
        String domain = payload.get("domain") == null ? null : payload.get("domain").toString();

        if (serverId == null || domain == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "serverId and domain are required"));
        }

        var serverOpt = savedServerRepository.findById(serverId);
        if (serverOpt.isEmpty() || !serverOpt.get().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Server not found"));
        }

        var server = serverOpt.get();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> routesRaw = (List<Map<String, Object>>) payload.get("routes");
        if (routesRaw == null || routesRaw.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "routes cannot be empty"));
        }

        boolean enableSsl = Boolean.TRUE.equals(payload.get("enableSsl"));

        try {
            nginxService.addConfig(user, server.getIp(), server.getUsername(),
                    server.getPassword(), domain, routesRaw, enableSsl);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Nginx config created for " + domain,
                    "domain", domain
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to configure Nginx: " + e.getMessage()));
        }
    }

    /**
     * GET /api/nginx-auto/configs/{serverId}
     */
    @GetMapping("/configs/{serverId}")
    public ResponseEntity<?> listConfigs(@PathVariable Long serverId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        var serverOpt = savedServerRepository.findById(serverId);
        if (serverOpt.isEmpty() || !serverOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Server not found"));
        }

        var server = serverOpt.get();
        try {
            List<Map<String, String>> configs = nginxService.listConfigs(
                    server.getIp(), server.getUsername(), server.getPassword());
            return ResponseEntity.ok(Map.of("configs", configs));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to list configs: " + e.getMessage()));
        }
    }

    /**
     * DELETE /api/nginx-auto/config/{serverId}/{domain}
     */
    @DeleteMapping("/config/{serverId}/{domain}")
    public ResponseEntity<?> deleteConfig(@PathVariable Long serverId, @PathVariable String domain) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        var serverOpt = savedServerRepository.findById(serverId);
        if (serverOpt.isEmpty() || !serverOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Server not found"));
        }

        var server = serverOpt.get();
        try {
            nginxService.deleteConfig(userOpt.get(), server.getIp(),
                    server.getUsername(), server.getPassword(), domain);
            return ResponseEntity.ok(Map.of("success", true, "message", "Config deleted for " + domain));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to delete Nginx config: " + e.getMessage()));
        }
    }
}
