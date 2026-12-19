package com.smm.panel.controller;

import com.smm.panel.entity.ProjectConfig;
import com.smm.panel.entity.WebhookRegistration;
import com.smm.panel.repository.ProjectConfigRepository;
import com.smm.panel.repository.WebhookRegistrationRepository;
import com.smm.panel.service.PremiumService;
import com.smm.panel.service.VpsDeployService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class GithubWebhookReceiverController {

    private static final String HMAC_SHA256 = "HmacSHA256";

    private final WebhookRegistrationRepository webhookRegistrationRepository;
    private final ProjectConfigRepository projectConfigRepository;
    private final VpsDeployService vpsDeployService;
    private final PremiumService premiumService;

    @PostMapping("/github/{secret}")
    public ResponseEntity<?> handleGithubWebhook(
            @PathVariable String secret,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestHeader(value = "X-GitHub-Event", required = false) String event,
            @RequestBody String payload) {

        // 1. Find webhook registration by secret
        Optional<WebhookRegistration> regOpt = webhookRegistrationRepository.findByWebhookSecret(secret);
        if (regOpt.isEmpty() || !Boolean.TRUE.equals(regOpt.get().getActive())) {
            return ResponseEntity.status(404).body(Map.of("error", "Webhook not found or inactive"));
        }
        WebhookRegistration reg = regOpt.get();

        // 2. Verify HMAC signature (skip if no secret configured on GitHub side)
        if (signature != null && !signature.isBlank()) {
            String expected = "sha256=" + hmacSha256(secret, payload);
            if (!constantTimeEquals(expected, signature)) {
                return ResponseEntity.status(403).body(Map.of("error", "Invalid signature"));
            }
        }

        // 3. Handle event
        if ("ping".equalsIgnoreCase(event)) {
            return ResponseEntity.ok(Map.of("message", "Pong! Webhook is connected."));
        }

        if ("push".equalsIgnoreCase(event)) {
            return handlePushEvent(reg, payload);
        }

        return ResponseEntity.ok(Map.of("message", "Event " + event + " received but not processed"));
    }

    private ResponseEntity<?> handlePushEvent(WebhookRegistration reg, String payload) {
        // Parse sender login from payload
        String senderLogin = extractJsonField(payload, "sender", "login");
        String repoFullName = extractJsonField(payload, "repository", "full_name");
        String branch = extractJsonField(payload, "ref");
        if (branch != null && branch.startsWith("refs/heads/")) {
            branch = branch.substring("refs/heads/".length());
        }
        String commitId = extractJsonField(payload, "after");

        // Find the project config for this repo
        Optional<ProjectConfig> configOpt = projectConfigRepository
                .findTopByUserIdAndRepoFullNameOrderByIdDesc(reg.getUser().getId(), repoFullName);

        if (configOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of("message", "No project config found for " + repoFullName));
        }

        ProjectConfig config = configOpt.get();

        // Check if autoCi is enabled
        if (!Boolean.TRUE.equals(config.getAutoCi())) {
            return ResponseEntity.ok(Map.of("message", "autoCi is disabled for this project"));
        }
        // Auto CI/CD requires premium
        if (!premiumService.isAutoDeployAllowed(reg.getUser())) {
            return ResponseEntity.status(402).body(Map.of("error", "Auto CI/CD requires premium. Vui lòng nâng cấp gói."));
        }

        // Check if the branch matches
        String watchedBranch = config.getRepoBranch();
        if (watchedBranch != null && !watchedBranch.isBlank() && !watchedBranch.equals(branch)) {
            return ResponseEntity.ok(Map.of(
                    "message", "Branch mismatch. Watched: " + watchedBranch + ", Pushed: " + branch));
        }

        // Trigger deployment
        triggerAutoDeploy(config, senderLogin, commitId, branch);

        return ResponseEntity.ok(Map.of(
                "message", "Auto-deploy triggered for " + repoFullName + " on branch " + branch,
                "projectId", config.getId()
        ));
    }

    private void triggerAutoDeploy(ProjectConfig config, String triggeredBy, String commitId, String branch) {
        new Thread(() -> {
            try {
                String logPrefix = "[AUTO-CI] ";
                java.util.function.Consumer<String> logger = msg ->
                        System.out.println(logPrefix + msg);

                logger.accept("Auto-deploy triggered by " + triggeredBy + " | commit: " + commitId + " | branch: " + branch);

                // Pull latest code
                String repoName = config.getRepoFullName().split("/")[1];
                String targetDir = "/var/www/" + repoName;
                String safeName = config.getRepoFullName().replace("/", "_").replaceAll("[^a-zA-Z0-9_]", "");
                String keyPath = "~/.ssh/deploy_" + safeName;
                String gitSshCmd = "GIT_SSH_COMMAND='ssh -i " + keyPath + " -o StrictHostKeyChecking=no'";

                String pullCmd = "cd " + targetDir + " && " + gitSshCmd + " git fetch origin && " +
                        "git reset --hard origin/" + (config.getRepoBranch() != null ? config.getRepoBranch() : "main") + " && " +
                        gitSshCmd + " git pull origin " + (config.getRepoBranch() != null ? config.getRepoBranch() : "main");
                vpsDeployService.executeCommand(config.getVpsIp(), config.getVpsUser(),
                        config.getVpsPassword(), pullCmd, logger);

                // Pull latest + rebuild & restart via the existing deploy service
                vpsDeployService.deployApplication(config, logger);

                logger.accept("Auto-deploy completed successfully!");
            } catch (Exception e) {
                System.err.println("[AUTO-CI] Auto-deploy failed: " + e.getMessage());
            }
        }).start();
    }


    private String extractJsonField(String json, String... path) {
        try {
            com.fasterxml.jackson.databind.JsonNode root = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readTree(json);
            com.fasterxml.jackson.databind.JsonNode node = root;
            for (String p : path) {
                if (node == null) return null;
                node = node.get(p);
            }
            return node == null || node.isNull() ? null : node.asText();
        } catch (Exception e) {
            return null;
        }
    }

    private String hmacSha256(String secret, String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(key);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        byte[] aa = a.getBytes(StandardCharsets.UTF_8);
        byte[] bb = b.getBytes(StandardCharsets.UTF_8);
        if (aa.length != bb.length) return false;
        int result = 0;
        for (int i = 0; i < aa.length; i++) result |= aa[i] ^ bb[i];
        return result == 0;
    }
}
