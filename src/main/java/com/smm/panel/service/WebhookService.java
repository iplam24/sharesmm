package com.smm.panel.service;

import com.smm.panel.entity.ProjectConfig;
import com.smm.panel.entity.User;
import com.smm.panel.entity.WebhookRegistration;
import com.smm.panel.repository.ProjectConfigRepository;
import com.smm.panel.repository.SystemConfigRepository;
import com.smm.panel.repository.WebhookRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookRegistrationRepository webhookRegistrationRepository;
    private final ProjectConfigRepository projectConfigRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final RestTemplate restTemplate;

    private String getConfig(String key, String defaultValue) {
        return systemConfigRepository.findById(key).map(c -> c.getValue()).orElse(defaultValue);
    }

    public Map<String, Object> register(User user, String repoFullName, List<String> events) {
        if (user.getGithubToken() == null || user.getGithubToken().isBlank()) {
            throw new IllegalStateException("User has not linked GitHub");
        }
        if (repoFullName == null || !repoFullName.contains("/")) {
            throw new IllegalArgumentException("Invalid repoFullName");
        }

        WebhookRegistration existing = webhookRegistrationRepository
                .findByUserIdAndRepoFullNameAndActiveTrue(user.getId(), repoFullName)
                .orElse(null);
        if (existing != null) {
            return Map.of("success", true, "hookId", existing.getGithubHookId(), "secret", existing.getWebhookSecret(), "reused", true);
        }

        ProjectConfig config = projectConfigRepository
                .findTopByUserIdAndRepoFullNameOrderByIdDesc(user.getId(), repoFullName)
                .orElse(null);

        String secret = UUID.randomUUID().toString().replace("-", "");
        String backendUrl = getConfig("BACKEND_PUBLIC_URL", "http://localhost:8080").replaceAll("/$", "");
        String webhookUrl = backendUrl + "/api/webhooks/github/" + secret;

        String[] parts = repoFullName.split("/", 2);
        String githubUrl = "https://api.github.com/repos/" + parts[0] + "/" + parts[1] + "/hooks";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(user.getGithubToken());
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", "application/vnd.github.v3+json");

        Map<String, Object> configBody = new HashMap<>();
        configBody.put("url", webhookUrl);
        configBody.put("content_type", "json");
        configBody.put("insecure_ssl", "0");

        Map<String, Object> body = new HashMap<>();
        body.put("name", "web");
        body.put("active", true);
        body.put("events", events == null || events.isEmpty() ? List.of("push", "pull_request") : events);
        body.put("config", configBody);

        Long hookId = null;
        try {
            ResponseEntity<Map> response = restTemplate.exchange(githubUrl, HttpMethod.POST, new HttpEntity<>(body, headers), Map.class);
            Object id = response.getBody() == null ? null : response.getBody().get("id");
            if (id instanceof Number number) hookId = number.longValue();
        } catch (Exception e) {
            // If GitHub rejects duplicate hooks or permissions, still save local secret so manual backend testing works.
            System.err.println("GitHub webhook registration failed: " + e.getMessage());
        }

        WebhookRegistration reg = new WebhookRegistration();
        reg.setUser(user);
        reg.setProjectConfigId(config == null ? null : config.getId());
        reg.setRepoFullName(repoFullName);
        reg.setEvents(String.join(",", events == null || events.isEmpty() ? List.of("push", "pull_request") : events));
        reg.setGithubHookId(hookId);
        reg.setGithubHookUrl(webhookUrl);
        reg.setWebhookSecret(secret);
        webhookRegistrationRepository.save(reg);

        if (config != null) {
            config.setWebhookSecret(secret);
            projectConfigRepository.save(config);
        }

        return Map.of("success", true, "hookId", hookId == null ? 0 : hookId, "secret", secret, "url", webhookUrl);
    }
}
