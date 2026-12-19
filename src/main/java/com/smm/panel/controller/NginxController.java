package com.smm.panel.controller;

import com.smm.panel.entity.User;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.service.NginxService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/nginx")
@RequiredArgsConstructor
public class NginxController {

    private final NginxService nginxService;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    @GetMapping("/saved-configs")
    public ResponseEntity<?> getSavedConfigs() {
        User user = getCurrentUser();
        if (user == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        
        return ResponseEntity.ok(nginxService.getSavedConfigs(user));
    }

    @PostMapping("/list")
    public ResponseEntity<?> listConfigs(@RequestBody Map<String, String> payload) {
        try {
            String ip = payload.get("vpsIp");
            String user = payload.get("vpsUser");
            String pass = payload.get("vpsPassword");
            
            if (ip == null || user == null || pass == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing VPS credentials"));
            }
            
            var configs = nginxService.listConfigs(ip, user, pass);
            return ResponseEntity.ok(configs);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/add")
    public ResponseEntity<?> addConfig(@RequestBody Map<String, Object> payload) {
        try {
            User userObj = getCurrentUser();
            if (userObj == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

            String ip = (String) payload.get("vpsIp");
            String user = (String) payload.get("vpsUser");
            String pass = (String) payload.get("vpsPassword");
            String domain = (String) payload.get("domain");
            List<Map<String, Object>> routes = (List<Map<String, Object>>) payload.get("routes");
            Boolean enableSsl = payload.containsKey("enableSsl") && (Boolean) payload.get("enableSsl");
            
            if (ip == null || user == null || pass == null || domain == null || routes == null || routes.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing required fields or routes are empty"));
            }
            
            nginxService.addConfig(userObj, ip, user, pass, domain, routes, enableSsl);
            return ResponseEntity.ok(Map.of("success", true, "message", "Nginx config added successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/delete")
    public ResponseEntity<?> deleteConfig(@RequestBody Map<String, String> payload) {
        try {
            User userObj = getCurrentUser();
            if (userObj == null) return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));

            String ip = payload.get("vpsIp");
            String user = payload.get("vpsUser");
            String pass = payload.get("vpsPassword");
            String domain = payload.get("domain");
            
            if (ip == null || user == null || pass == null || domain == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Missing required fields"));
            }
            
            nginxService.deleteConfig(userObj, ip, user, pass, domain);
            return ResponseEntity.ok(Map.of("success", true, "message", "Nginx config deleted successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
