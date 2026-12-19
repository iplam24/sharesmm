package com.smm.panel.service;

import com.smm.panel.entity.ProjectConfig;
import org.springframework.stereotype.Service;

@Service
public class NodeDeployStrategy implements PlatformDeployStrategy {

    @Override
    public boolean supports(String platform) {
        String p = platform.toLowerCase();
        return p.contains("node") || p.contains("express") || p.contains("nest");
    }

    @Override
    public String getSetupEnvironmentCommand(String version) {
        return "REQ_VER=\"" + version + "\"\n" +
               "if command -v node >/dev/null 2>&1; then\n" +
               "    CUR_VER=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)\n" +
               "    if [ \"$CUR_VER\" -ge \"$REQ_VER\" ]; then\n" +
               "        echo \"Node.js v$CUR_VER đã được cài đặt (đáp ứng yêu cầu tối thiểu v$REQ_VER). Bỏ qua bước tải Node.js mới.\"\n" +
               "        sudo npm install -g pm2 yarn pnpm\n" +
               "        exit 0\n" +
               "    fi\n" +
               "fi\n" +
               "echo \"Tiến hành tải và cài đặt Node.js v$REQ_VER...\"\n" +
               "curl -fsSL https://deb.nodesource.com/setup_" + version + ".x | sudo -E bash - && " +
               "sudo apt-get install -y nodejs && " +
               "sudo npm install -g pm2 yarn pnpm";
    }

    @Override
    public String buildDeployCommand(ProjectConfig config, String workingDir, String repoName) {
        String deployCmd = "set -e; cd " + workingDir + "; ";
        deployCmd += "pm2 delete " + repoName + " 2>/dev/null || true; ";
        deployCmd += "npm install; ";
        if (config.getPlatform().toLowerCase().contains("nest")) {
            deployCmd += "npm run build; ";
        }
        String portEnv = config.getAppPort() != null ? "PORT=" + config.getAppPort() + " " : "";
        deployCmd += portEnv + "pm2 start npm --name \"" + repoName + "\" -- start; " +
                     "echo \"\\n--- LOG KHỞI ĐỘNG ỨNG DỤNG ---\"; " +
                     "sleep 5; pm2 logs \"" + repoName + "\" --lines 50 --nostream || true; " +
                     "if pm2 describe \"" + repoName + "\" | grep -w \"status\" | grep -q \"online\"; then " +
                     "    echo \"\\n[THÀNH CÔNG] Ứng dụng Node.js đã khởi chạy (Online)!\"; " +
                     "else " +
                     "    echo \"\\n[LỖI] Ứng dụng Node.js thất bại hoặc Crash (Not Online)!\"; exit 1; " +
                     "fi";
        return deployCmd;
    }

    @Override
    public String buildStopCommand(ProjectConfig config, String repoName) {
        return "pm2 stop " + repoName + " 2>/dev/null || pm2 delete " + repoName + " 2>/dev/null || true";
    }
}
