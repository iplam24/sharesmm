package com.smm.panel.controller;

import com.smm.panel.entity.User;
import com.smm.panel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

import com.smm.panel.entity.SystemConfig;
import com.smm.panel.repository.SystemConfigRepository;

@RestController
@RequestMapping("/api/git")
@RequiredArgsConstructor
public class GithubOAuthController {

    private final UserRepository userRepository;
    private final SystemConfigRepository systemConfigRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    private String getConfig(String key, String defaultValue) {
        return systemConfigRepository.findById(key)
                .map(SystemConfig::getValue)
                .orElse(defaultValue);
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getGitConfig() {
        return ResponseEntity.ok(Map.of(
            "clientId", getConfig("GITHUB_CLIENT_ID", "")
        ));
    }

    @GetMapping("/callback")
    public ResponseEntity<String> githubCallback(@RequestParam("code") String code, @RequestParam("state") String username) {
        try {
            String clientId = getConfig("GITHUB_CLIENT_ID", "");
            String clientSecret = getConfig("GITHUB_CLIENT_SECRET", "");
            String successUrl = getConfig("GITHUB_SUCCESS_URL", "http://localhost:5173/git-thanh-cong");

            // 1. Exchange code for access token
            String tokenUrl = "https://github.com/login/oauth/access_token";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Accept", "application/json");

            Map<String, String> requestBody = Map.of(
                    "client_id", clientId,
                    "client_secret", clientSecret,
                    "code", code
            );

            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);
            
            if (response.getBody() != null && response.getBody().containsKey("access_token")) {
                String accessToken = (String) response.getBody().get("access_token");

                // 2. Save token to user
                Optional<User> userOpt = userRepository.findByUsername(username);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    user.setGithubToken(accessToken);
                    userRepository.save(user);

                    // Return redirect to user-client
                    return ResponseEntity.status(HttpStatus.FOUND)
                            .location(java.net.URI.create(successUrl))
                            .build();
                } else {
                    return ResponseEntity.status(404).body("User not found");
                }
            } else {
                return ResponseEntity.status(400).body("Failed to get access token from GitHub");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Internal server error: " + e.getMessage());
        }
    }

    @GetMapping("/repos")
    public ResponseEntity<?> getRepositories() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty() || userOpt.get().getGithubToken() == null) {
            return ResponseEntity.status(400).body(Map.of("error", "User hasn't linked GitHub account yet"));
        }

        String githubToken = userOpt.get().getGithubToken();
        
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + githubToken);
            headers.set("Accept", "application/vnd.github.v3+json");

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object[]> response = restTemplate.exchange(
                    "https://api.github.com/user/repos?sort=updated&per_page=50", 
                    HttpMethod.GET, 
                    entity, 
                    Object[].class
            );

            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to fetch repositories from GitHub"));
        }
    }

    @GetMapping("/repos/{owner}/{repo}/branches")
    public ResponseEntity<?> getBranches(@PathVariable String owner, @PathVariable String repo) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty() || userOpt.get().getGithubToken() == null) {
            return ResponseEntity.status(400).body(Map.of("error", "User hasn't linked GitHub account yet"));
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + userOpt.get().getGithubToken());
            headers.set("Accept", "application/vnd.github.v3+json");

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object[]> response = restTemplate.exchange(
                    "https://api.github.com/repos/" + owner + "/" + repo + "/branches", 
                    HttpMethod.GET, 
                    entity, 
                    Object[].class
            );
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to fetch branches from GitHub: " + e.getMessage()));
        }
    }

    @GetMapping("/repos/{owner}/{repo}/contents")
    public ResponseEntity<?> getContents(@PathVariable String owner, @PathVariable String repo, @RequestParam(defaultValue = "") String path, @RequestParam(defaultValue = "main") String ref) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty() || userOpt.get().getGithubToken() == null) {
            return ResponseEntity.status(400).body(Map.of("error", "User hasn't linked GitHub account yet"));
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + userOpt.get().getGithubToken());
            headers.set("Accept", "application/vnd.github.v3+json");

            String url = "https://api.github.com/repos/" + owner + "/" + repo + "/contents/" + path + "?ref=" + ref;
            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<Object> response = restTemplate.exchange(
                    url, 
                    HttpMethod.GET, 
                    entity, 
                    Object.class
            );
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to fetch contents from GitHub: " + e.getMessage()));
        }
    }

    @PostMapping("/repos/{owner}/{repo}/keys")
    public ResponseEntity<?> addDeployKey(@PathVariable String owner, @PathVariable String repo, @RequestBody Map<String, String> payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty() || userOpt.get().getGithubToken() == null) {
            return ResponseEntity.status(400).body(Map.of("error", "User hasn't linked GitHub account yet"));
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + userOpt.get().getGithubToken());
            headers.set("Accept", "application/vnd.github.v3+json");
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

            String url = "https://api.github.com/repos/" + owner + "/" + repo + "/keys";
            
            // Format payload for github
            Map<String, Object> body = new java.util.HashMap<>();
            body.put("title", "VPS Deploy Key " + System.currentTimeMillis());
            body.put("key", payload.get("key"));
            body.put("read_only", true);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            ResponseEntity<Object> response = restTemplate.exchange(
                    url, 
                    HttpMethod.POST, 
                    entity, 
                    Object.class
            );
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to add deploy key to GitHub: " + e.getMessage()));
        }
    }
}
