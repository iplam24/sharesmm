package com.smm.panel.controller;

import com.smm.panel.entity.DeployHistory;
import com.smm.panel.entity.ProjectConfig;
import com.smm.panel.entity.User;
import com.smm.panel.repository.DeployHistoryRepository;
import com.smm.panel.repository.ProjectConfigRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.service.PremiumService;
import com.smm.panel.service.VpsDeployService;
import com.smm.panel.service.WebhookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/deploy")
public class DeployController {

    @Autowired
    private ProjectConfigRepository projectConfigRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VpsDeployService vpsDeployService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private DeployHistoryRepository deployHistoryRepository;

    @Autowired
    private WebhookService webhookService;

    @Autowired
    private PremiumService premiumService;

    public static final java.util.Map<Long, java.util.List<String>> deployLogs = new java.util.concurrent.ConcurrentHashMap<>();

    private void addLog(Long configId, String message) {
        deployLogs.computeIfAbsent(configId, k -> new java.util.concurrent.CopyOnWriteArrayList<>())
                  .add(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + " - " + message);
    }

    @GetMapping("/logs/{id}")
    public ResponseEntity<?> getLogs(@PathVariable Long id) {
        java.util.List<String> logs = deployLogs.getOrDefault(id, java.util.Collections.emptyList());
        return ResponseEntity.ok(Map.of("logs", logs));
    }

    @PostMapping("/start")
    public ResponseEntity<?> startDeploy(@RequestBody ProjectConfig payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        
        User user = userOpt.get();
        payload.setUser(user);

        // 1. Save config to database
        ProjectConfig savedConfig = projectConfigRepository.save(payload);

        // Increment manual deploy usage (free 5 per day for free users)
        premiumService.incrementManualDeploy(user);

        // Initialize logs
        addLog(savedConfig.getId(), "Khởi tạo tiến trình Deploy...");

        // Start deployment in background thread
        executeDeployment(savedConfig, user);

        return ResponseEntity.ok(Map.of("message", "Deployment started successfully!", "configId", savedConfig.getId()));
    }

    @GetMapping("/list")
    public ResponseEntity<?> getDeployedProjects() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        return ResponseEntity.ok(projectConfigRepository.findByUserId(userOpt.get().getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProjectConfig(@PathVariable Long id, @RequestBody ProjectConfig payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Optional<ProjectConfig> existingOpt = projectConfigRepository.findById(id);
        if (existingOpt.isEmpty() || !existingOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Project Config not found"));
        }

        ProjectConfig existing = existingOpt.get();
        existing.setVpsIp(payload.getVpsIp());
        existing.setVpsUser(payload.getVpsUser());
        if (payload.getVpsPassword() != null && !payload.getVpsPassword().isEmpty()) {
            existing.setVpsPassword(payload.getVpsPassword());
        }
        existing.setDbType(payload.getDbType());
        existing.setDbName(payload.getDbName());
        existing.setDbUsername(payload.getDbUsername());
        if (payload.getDbPassword() != null && !payload.getDbPassword().isEmpty()) {
            existing.setDbPassword(payload.getDbPassword());
        }
        existing.setDbPublicAccess(payload.getDbPublicAccess());
        
        // Cập nhật thêm các trường về App
        existing.setAppPort(payload.getAppPort());
        existing.setPlatform(payload.getPlatform());
        existing.setPlatformVersion(payload.getPlatformVersion());
        existing.setAutoCi(payload.getAutoCi());
        existing.setAutoNginx(payload.getAutoNginx());

        projectConfigRepository.save(existing);
        return ResponseEntity.ok(Map.of("message", "Project configuration updated successfully!"));
    }

    @PostMapping("/{id}/redeploy")
    public ResponseEntity<?> redeployProject(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Optional<ProjectConfig> existingOpt = projectConfigRepository.findById(id);
        if (existingOpt.isEmpty() || !existingOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Project Config not found"));
        }

        ProjectConfig config = existingOpt.get();
        // Count as manual deploy (free 5/day)
        premiumService.incrementManualDeploy(userOpt.get());
        // Clear old logs
        deployLogs.put(config.getId(), new java.util.concurrent.CopyOnWriteArrayList<>());
        addLog(config.getId(), "Khởi tạo tiến trình Redeploy...");

        executeDeployment(config, userOpt.get());

        return ResponseEntity.ok(Map.of("message", "Redeployment started successfully!", "configId", config.getId()));
    }

    @PostMapping("/{id}/stop")
    public ResponseEntity<?> stopProject(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        Optional<ProjectConfig> existingOpt = projectConfigRepository.findById(id);
        if (existingOpt.isEmpty() || !existingOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Project Config not found"));
        }

        ProjectConfig config = existingOpt.get();
        deployLogs.put(config.getId(), new java.util.concurrent.CopyOnWriteArrayList<>());
        addLog(config.getId(), "Khởi tạo tiến trình Stop...");

        new Thread(() -> {
            try {
                java.util.function.Consumer<String> logger = msg -> addLog(config.getId(), msg.trim());
                vpsDeployService.stopApplication(config, logger);
                addLog(config.getId(), "=========================================");
                addLog(config.getId(), "TẤT CẢ QUÁ TRÌNH HOÀN TẤT THÀNH CÔNG! [DONE]");
            } catch (Exception e) {
                e.printStackTrace();
                addLog(config.getId(), "LỖI KHI STOP: " + e.getMessage() + " [ERROR]");
            }
        }).start();

        return ResponseEntity.ok(Map.of("message", "Stop command sent successfully!", "configId", config.getId()));
    }

    private void executeDeployment(ProjectConfig savedConfig, User user) {
        new Thread(() -> {
            try {
                addLog(savedConfig.getId(), "Bắt đầu kết nối SSH tới VPS " + savedConfig.getVpsIp() + "...");
                // 2. Generate SSH Key on VPS
                addLog(savedConfig.getId(), "Đang tạo SSH Key và thiết lập known_hosts trên VPS...");
                String sshPublicKey = vpsDeployService.generateSshKey(
                    savedConfig.getVpsIp(), 
                    savedConfig.getVpsUser(), 
                    savedConfig.getVpsPassword(),
                    savedConfig.getRepoFullName()
                );
                
                // Clean the public key output
                String cleanKey = "";
                for (String line : sshPublicKey.split("\n")) {
                    if (line.startsWith("ssh-rsa") || line.startsWith("ssh-ed25519") || line.startsWith("ecdsa-sha2-nistp256")) {
                        cleanKey = line.trim();
                        break;
                    }
                }
                
                // 3. Add Deploy Key to GitHub
                if (!cleanKey.isEmpty() && user.getGithubToken() != null) {
                    addLog(savedConfig.getId(), "Đã lấy được Public Key từ VPS. Đang đẩy lên GitHub Deploy Keys...");
                    try {
                        HttpHeaders headers = new HttpHeaders();
                        headers.set("Authorization", "Bearer " + user.getGithubToken());
                        headers.set("Accept", "application/vnd.github.v3+json");
                        
                        String[] repoParts = savedConfig.getRepoFullName().split("/");
                        String url = "https://api.github.com/repos/" + repoParts[0] + "/" + repoParts[1] + "/keys";
                        
                        Map<String, Object> body = new java.util.HashMap<>();
                        String title = savedConfig.getDeployKeyTitle();
                        if (title == null || title.trim().isEmpty()) {
                            title = "VPS Deploy - " + savedConfig.getVpsIp();
                        }
                        body.put("title", title);
                        body.put("key", cleanKey);
                        body.put("read_only", true);

                        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
                        restTemplate.exchange(url, HttpMethod.POST, entity, Object.class);
                        addLog(savedConfig.getId(), "Thêm Deploy Key lên GitHub thành công!");
                    } catch (org.springframework.web.client.HttpStatusCodeException e) {
                        if (e.getStatusCode().value() == 422) {
                            addLog(savedConfig.getId(), "SSH Key này đã tồn tại trên GitHub (Được tái sử dụng). Bỏ qua bước tạo Key.");
                        } else {
                            String errMessage = "Lỗi khi thêm Deploy Key lên GitHub (HTTP " + e.getStatusCode().value() + "): " + e.getResponseBodyAsString();
                            System.err.println(errMessage);
                            addLog(savedConfig.getId(), errMessage + " [ERROR]");
                            addLog(savedConfig.getId(), "Bạn có thể cần cấp quyền cho OAuth App vào Organization của bạn, hoặc bạn không có quyền Admin ở kho lưu trữ này.");
                            return; // Dừng lại không deploy tiếp
                        }
                    } catch (Exception e) {
                        System.err.println("Failed to add deploy key: " + e.getMessage());
                        addLog(savedConfig.getId(), "Lỗi khi thêm Deploy Key lên GitHub: " + e.getMessage() + " [ERROR]");
                        return; // Dừng lại
                    }
                } else {
                    addLog(savedConfig.getId(), "LỖI: Không tìm thấy SSH Key hợp lệ từ VPS hoặc chưa liên kết GitHub. [ERROR]");
                    addLog(savedConfig.getId(), "Dữ liệu trả về từ VPS khi tạo key:");
                    for (String l : sshPublicKey.split("\n")) {
                        addLog(savedConfig.getId(), "   " + l.trim());
                    }
                    if (user.getGithubToken() == null) {
                        addLog(savedConfig.getId(), "Lý do: Chưa có Token GitHub. Hãy kết nối GitHub trên Panel.");
                    }
                    return; // DỪNG LẠI KHÔNG DEPLOY TIẾP
                }
                
                // 4. In the future: Execute platform specific install scripts (vpsDeployService.installEnvironment)
                // 5. Run git clone & build & start app
                addLog(savedConfig.getId(), "=========================================");
                addLog(savedConfig.getId(), "GIAI ĐOẠN 2: CÀI ĐẶT MÔI TRƯỜNG VÀ DEPLOY MÃ NGUỒN");
                
                java.util.function.Consumer<String> logger = msg -> addLog(savedConfig.getId(), msg.trim());
                
                // Cài đặt môi trường
                vpsDeployService.setupEnvironment(savedConfig, logger);
                
                // Cài đặt Database
                vpsDeployService.installDatabase(savedConfig, logger);
                
                // Deploy ứng dụng
                vpsDeployService.deployApplication(savedConfig, logger);

                addLog(savedConfig.getId(), "=========================================");
                addLog(savedConfig.getId(), "TẤT CẢ QUÁ TRÌNH HOÀN TẤT THÀNH CÔNG! [DONE]");

            } catch (Exception e) {
                e.printStackTrace();
                addLog(savedConfig.getId(), "LỖI TRIỂN KHAI QUAN TRỌNG: " + e.getMessage() + " [ERROR]");
            }
        }).start();
    }

    @PostMapping("/webhook/register")
    public ResponseEntity<?> registerWebhook(@RequestBody Map<String, Object> payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        User user = userOpt.get();
        String repoFullName = payload.get("repoFullName") == null ? null : payload.get("repoFullName").toString();
        @SuppressWarnings("unchecked")
        java.util.List<String> events = (java.util.List<String>) payload.get("events");
        if (events == null || events.isEmpty()) {
            events = java.util.List.of("push", "pull_request");
        }
        try {
            return ResponseEntity.ok(webhookService.register(user, repoFullName, events));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        return ResponseEntity.ok(deployHistoryRepository.findByUserIdOrderByCreatedAtDesc(userOpt.get().getId()));
    }

    @PostMapping("/{id}/rollback")
    public ResponseEntity<?> rollback(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        Optional<ProjectConfig> configOpt = projectConfigRepository.findById(id);
        if (configOpt.isEmpty() || !configOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Project Config not found"));
        }
        ProjectConfig config = configOpt.get();
        String targetCommit = payload.get("commitSha") == null ? null : payload.get("commitSha").toString();
        if (targetCommit == null || targetCommit.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "commitSha is required"));
        }
        new Thread(() -> {
            try {
                String repoName = config.getRepoFullName().split("/")[1];
                String targetDir = "/var/www/" + repoName;
                String safeName = config.getRepoFullName().replace("/", "_").replaceAll("[^a-zA-Z0-9_]", "");
                String keyPath = "~/.ssh/deploy_" + safeName;
                String gitSshCmd = "GIT_SSH_COMMAND='ssh -i " + keyPath + " -o StrictHostKeyCheckingChecking=no'".replace("StrictHostKeyCheckingChecking", "StrictHostKeyChecking");
                String cmd = "cd " + targetDir + " && " + gitSshCmd + " git reset --hard " + targetCommit;
                vpsDeployService.executeCommand(config.getVpsIp(), config.getVpsUser(),
                        config.getVpsPassword(), cmd, msg -> addLog(config.getId(), msg.trim()));
                addLog(config.getId(), "Rollback to " + targetCommit + " completed! [DONE]");
            } catch (Exception e) {
                addLog(config.getId(), "Rollback failed: " + e.getMessage() + " [ERROR]");
            }
        }).start();
        return ResponseEntity.ok(Map.of("message", "Rollback to " + targetCommit + " initiated", "configId", id));
    }

    @PostMapping("/{id}/history")
    public ResponseEntity<?> saveDeployHistory(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<User> userOpt = userRepository.findByUsername(auth.getName());
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        Optional<ProjectConfig> configOpt = projectConfigRepository.findById(id);
        if (configOpt.isEmpty() || !configOpt.get().getUser().getId().equals(userOpt.get().getId())) {
            return ResponseEntity.status(404).body(Map.of("error", "Project Config not found"));
        }
        DeployHistory history = new DeployHistory();
        history.setUser(userOpt.get());
        history.setProjectConfigId(id);
        history.setRepoFullName(configOpt.get().getRepoFullName());
        history.setBranch(payload.get("branch") == null ? null : payload.get("branch").toString());
        history.setCommitSha(payload.get("commitSha") == null ? null : payload.get("commitSha").toString());
        history.setTrigger(payload.get("trigger") == null ? "manual" : payload.get("trigger").toString());
        history.setStatus(payload.get("status") == null ? "in_progress" : payload.get("status").toString());
        history.setDurationSeconds(payload.get("durationSeconds") == null ? null : Long.parseLong(payload.get("durationSeconds").toString()));
        history.setErrorMessage(payload.get("errorMessage") == null ? null : payload.get("errorMessage").toString());
        deployHistoryRepository.save(history);
        return ResponseEntity.ok(Map.of("success", true, "historyId", history.getId()));
    }
}
