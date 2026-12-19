package com.smm.panel.controller;

import com.smm.panel.entity.SavedServer;
import com.smm.panel.entity.User;
import com.smm.panel.repository.SavedServerRepository;
import com.smm.panel.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/servers")
public class SavedServerController {

    @Autowired
    private SavedServerRepository savedServerRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getSavedServers() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return ResponseEntity.badRequest().body(Map.of("error", "User not found"));

        List<SavedServer> servers = savedServerRepository.findByUserOrderByIdDesc(user);
        return ResponseEntity.ok(servers);
    }

    @PostMapping
    public ResponseEntity<?> saveServer(@RequestBody Map<String, String> payload) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return ResponseEntity.badRequest().body(Map.of("error", "User not found"));

        String ip = payload.get("ip");
        String userStr = payload.get("user");
        String password = payload.get("password");
        String name = payload.get("name");

        if (ip == null || userStr == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid payload"));
        }

        Optional<SavedServer> existing = savedServerRepository.findByUserAndIpAndUsername(user, ip, userStr);
        if (existing.isPresent()) {
            SavedServer server = existing.get();
            server.setPassword(password);
            if (name != null && !name.isEmpty()) {
                server.setName(name);
            }
            savedServerRepository.save(server);
            return ResponseEntity.ok(server);
        } else {
            SavedServer server = new SavedServer();
            server.setUser(user);
            server.setIp(ip);
            server.setUsername(userStr);
            server.setPassword(password);
            server.setName(name);
            savedServerRepository.save(server);
            return ResponseEntity.ok(server);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteServer(@PathVariable Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) return ResponseEntity.badRequest().body(Map.of("error", "User not found"));

        Optional<SavedServer> existing = savedServerRepository.findById(id);
        if (existing.isPresent() && existing.get().getUser().getId().equals(user.getId())) {
            savedServerRepository.delete(existing.get());
            return ResponseEntity.ok(Map.of("message", "Deleted"));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Not found or not authorized"));
    }
}
