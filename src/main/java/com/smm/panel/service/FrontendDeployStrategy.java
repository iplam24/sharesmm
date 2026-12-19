package com.smm.panel.service;

import com.smm.panel.entity.ProjectConfig;
import org.springframework.stereotype.Service;

@Service
public class FrontendDeployStrategy implements PlatformDeployStrategy {

    @Override
    public boolean supports(String platform) {
        String p = platform.toLowerCase();
        return p.contains("vue") || p.contains("react") || p.contains("angular") || p.contains("nuxt") || p.contains("next");
    }

    @Override
    public String getSetupEnvironmentCommand(String version) {
        // Frontend uses Node.js environment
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
        deployCmd += "npm install; npm run build; ";
        
        String platform = config.getPlatform().toLowerCase();
        String portEnv = config.getAppPort() != null ? "PORT=" + config.getAppPort() + " " : "";
        if (platform.contains("next") || platform.contains("nuxt")) {
            deployCmd += portEnv + "pm2 start npm --name \"" + repoName + "\" -- start; ";
        } else {
            // Static file serving using PM2
            String serveDir = platform.contains("react") && !config.getPlatform().contains("Vite") ? "build" : "dist";
            int port = config.getAppPort() != null ? config.getAppPort() : 3000;
            deployCmd += "pm2 serve " + serveDir + " " + port + " --name \"" + repoName + "\" --spa; ";
        }
        
        deployCmd += "echo \"\\n--- LOG KHỞI ĐỘNG FRONTEND ---\"; " +
                     "sleep 5; pm2 logs \"" + repoName + "\" --lines 30 --nostream || true; " +
                     "if pm2 describe \"" + repoName + "\" | grep -w \"status\" | grep -q \"online\"; then " +
                     "    echo \"\\n[THÀNH CÔNG] Frontend đã khởi chạy (Online)!\"; " +
                     "else " +
                     "    echo \"\\n[LỖI] Frontend thất bại hoặc Crash (Not Online)!\"; exit 1; " +
                     "fi";
        return deployCmd;
    }

    @Override
    public String buildStopCommand(ProjectConfig config, String repoName) {
        return "pm2 stop " + repoName + " 2>/dev/null || pm2 delete " + repoName + " 2>/dev/null || true";
    }
}
