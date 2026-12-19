package com.smm.panel.controller;

import com.smm.panel.entity.SavedServer;
import com.smm.panel.entity.User;
import com.smm.panel.repository.SavedServerRepository;
import com.smm.panel.service.VpsDeployService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

@RestController
@RequestMapping("/api/servers")
@RequiredArgsConstructor
public class SavedServerMetricsController {

    private final SavedServerRepository savedServerRepository;
    private final VpsDeployService vpsDeployService;

    @GetMapping("/{id}/metrics")
    public ResponseEntity<?> getMetrics(@PathVariable Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> userOpt = savedServerRepository
                .findById(id)
                .map(SavedServer::getUser)
                .filter(u -> u.getUsername().equals(username));
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Server not found or unauthorized"));
        }
        SavedServer server = savedServerRepository.findById(id).orElseThrow();
        try {
            String ip = server.getIp();
            String vpsUser = server.getUsername();
            String password = server.getPassword();

            // Run commands to collect metrics
            StringBuilder output = new StringBuilder();
            Consumer<String> logger = output::append;

            // CPU and memory (top -b -n1)
            vpsDeployService.executeCommand(ip, vpsUser, password, "top -b -n1 | head -n 10", logger);
            // Disk usage
            vpsDeployService.executeCommand(ip, vpsUser, password, "df -h", logger);
            // Uptime
            vpsDeployService.executeCommand(ip, vpsUser, password, "uptime", logger);

            return ResponseEntity.ok(Map.of(
                    "serverId", id,
                    "metrics", output.toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to collect metrics: " + e.getMessage()));
        }
    }
}
