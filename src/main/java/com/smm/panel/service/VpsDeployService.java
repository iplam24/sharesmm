package com.smm.panel.service;

import com.jcraft.jsch.*;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Properties;

@Service
public class VpsDeployService {

    private final List<PlatformDeployStrategy> strategies;

    public VpsDeployService(List<PlatformDeployStrategy> strategies) {
        this.strategies = strategies;
    }

    private PlatformDeployStrategy getStrategy(String platform) {
        return strategies.stream()
            .filter(s -> s.supports(platform))
            .findFirst()
            .orElse(null);
    }

    public String executeCommand(String host, String user, String password, String command, java.util.function.Consumer<String> logger) throws Exception {
        JSch jsch = new JSch();
        Session session = jsch.getSession(user, host, 22);
        session.setPassword(password);
        
        Properties config = new Properties();
        config.put("StrictHostKeyChecking", "no");
        session.setConfig(config);
        
        session.connect(10000);
        
        ChannelExec channel = (ChannelExec) session.openChannel("exec");
        channel.setCommand(command);
        channel.setErrStream(System.err);
        
        InputStream in = channel.getInputStream();
        InputStream err = channel.getExtInputStream(); // stderr
        channel.connect();
        
        byte[] tmp = new byte[1024];
        StringBuilder output = new StringBuilder();
        
        while (true) {
            boolean readAnything = false;
            while (in.available() > 0) {
                int i = in.read(tmp, 0, 1024);
                if (i < 0) break;
                String chunk = new String(tmp, 0, i);
                output.append(chunk);
                if (logger != null) logger.accept(chunk);
                readAnything = true;
            }
            while (err.available() > 0) {
                int i = err.read(tmp, 0, 1024);
                if (i < 0) break;
                String chunk = new String(tmp, 0, i);
                output.append(chunk);
                if (logger != null) logger.accept(chunk); // log stderr too
                readAnything = true;
            }
            if (channel.isClosed()) {
                if (in.available() > 0 || err.available() > 0) continue;
                int exitStatus = channel.getExitStatus();
                if (exitStatus > 0) {
                    throw new Exception("Lệnh Linux trả về mã lỗi (Exit Code: " + exitStatus + ")");
                }
                break;
            }
            if (!readAnything) {
                try { Thread.sleep(500); } catch (Exception ee) {}
            }
        }
        
        channel.disconnect();
        session.disconnect();
        
        return output.toString();
    }

    public String generateSshKey(String host, String user, String password, String repoFullName) throws Exception {
        // Generate SSH key specific to this repository
        String safeName = repoFullName.replace("/", "_").replaceAll("[^a-zA-Z0-9_]", "");
        String keyPath = "~/.ssh/deploy_" + safeName;
        String command = "mkdir -p ~/.ssh && chmod 700 ~/.ssh && " +
                         "if [ ! -f " + keyPath + " ]; then ssh-keygen -t rsa -b 4096 -N '' -f " + keyPath + "; fi && " +
                         "ssh-keyscan github.com >> ~/.ssh/known_hosts 2>/dev/null && " +
                         "cat " + keyPath + ".pub";
        return executeCommand(host, user, password, command, null);
    }

    public void setupEnvironment(com.smm.panel.entity.ProjectConfig config, java.util.function.Consumer<String> logger) throws Exception {
        String host = config.getVpsIp();
        String user = config.getVpsUser();
        String password = config.getVpsPassword();
        String platform = config.getPlatform();
        String version = config.getPlatformVersion();
        
        PlatformDeployStrategy strategy = getStrategy(platform);
        if (strategy == null) {
            logger.accept("Không nhận diện được môi trường (Platform: " + platform + "). Bỏ qua bước cài đặt.\n");
            return;
        }

        String command = strategy.getSetupEnvironmentCommand(version);

        logger.accept("Đang thực thi lệnh kiểm tra và cài đặt hệ thống. Quá trình này có thể mất vài phút...\n");
        executeCommand(host, user, password, command, logger);
        logger.accept("\nCài đặt môi trường thành công!\n");
    }

    public void installDatabase(com.smm.panel.entity.ProjectConfig config, java.util.function.Consumer<String> logger) throws Exception {
        if (config.getDbType() == null || config.getDbType().equalsIgnoreCase("none")) {
            return; // No DB needed
        }
        
        if (config.getDbType().equalsIgnoreCase("mysql")) {
            logger.accept("Kiểm tra sự tồn tại của MySQL...\n");
            
            // 1. Install MySQL if not exists
            String installCmd = 
                "if dpkg -l | grep -qw mysql-server; then\n" +
                "    echo \"MySQL Server đã được cài đặt. Đang kiểm tra trạng thái...\"\n" +
                "    sudo systemctl start mysql || true\n" +
                "else\n" +
                "    echo \"Đang tải và cài đặt MySQL Server...\"\n" +
                "    sudo apt-get update && sudo DEBIAN_FRONTEND=noninteractive apt-get install -y mysql-server\n" +
                "    sudo systemctl start mysql || true\n" +
                "fi";
            executeCommand(config.getVpsIp(), config.getVpsUser(), config.getVpsPassword(), installCmd, logger);
            
            // 2. Configure MySQL
            String dbName = config.getDbName();
            String dbUser = config.getDbUsername() != null && !config.getDbUsername().isEmpty() ? config.getDbUsername() : "root";
            String dbPass = config.getDbPassword();
            boolean isPublic = Boolean.TRUE.equals(config.getDbPublicAccess());
            String hostAccess = isPublic ? "%" : "localhost";
            
            logger.accept("Đang tạo Database '" + dbName + "' và User '" + dbUser + "'...\n");
            
            String sqlCommands = 
                "CREATE DATABASE IF NOT EXISTS \\`" + dbName + "\\`; " +
                "CREATE USER IF NOT EXISTS '" + dbUser + "'@'localhost' IDENTIFIED BY '" + dbPass + "'; " +
                "ALTER USER '" + dbUser + "'@'localhost' IDENTIFIED WITH mysql_native_password BY '" + dbPass + "'; " +
                "GRANT ALL PRIVILEGES ON \\`" + dbName + "\\`.* TO '" + dbUser + "'@'localhost'; ";
            
            if (isPublic) {
                sqlCommands += 
                "CREATE USER IF NOT EXISTS '" + dbUser + "'@'%' IDENTIFIED BY '" + dbPass + "'; " +
                "ALTER USER '" + dbUser + "'@'%' IDENTIFIED WITH mysql_native_password BY '" + dbPass + "'; " +
                "GRANT ALL PRIVILEGES ON \\`" + dbName + "\\`.* TO '" + dbUser + "'@'%'; ";
            }
            sqlCommands += "FLUSH PRIVILEGES;";
            
            String createDbCmd = 
                "sudo mysql -e \"" + sqlCommands + "\" || " +
                "sudo mysql -u root -p'" + dbPass + "' -e \"" + sqlCommands + "\"";
            executeCommand(config.getVpsIp(), config.getVpsUser(), config.getVpsPassword(), createDbCmd, logger);
            
            // 3. Configure Remote Access if requested
            if (isPublic) {
                logger.accept("Đang mở Port 3306 và cấu hình Remote Access cho MySQL...\n");
                String remoteCmd = 
                    "sudo sed -i 's/bind-address.*/bind-address = 0.0.0.0/' /etc/mysql/mysql.conf.d/mysqld.cnf && " +
                    "sudo sed -i 's/mysqlx-bind-address.*/mysqlx-bind-address = 0.0.0.0/' /etc/mysql/mysql.conf.d/mysqld.cnf || true && " +
                    "sudo ufw allow 3306/tcp || true && " +
                    "sudo systemctl restart mysql";
                executeCommand(config.getVpsIp(), config.getVpsUser(), config.getVpsPassword(), remoteCmd, logger);
                logger.accept("Đã mở Port 3306 thành công!\n");
            }
            logger.accept("\nThiết lập MySQL hoàn tất!\n");
        } else {
            logger.accept("Hệ thống hiện tại chỉ hỗ trợ cài đặt tự động cho MySQL. Sẽ bỏ qua quá trình cài đặt " + config.getDbType() + ".\n");
        }
    }

    public void deployApplication(com.smm.panel.entity.ProjectConfig config, java.util.function.Consumer<String> logger) throws Exception {
        String repoName = config.getRepoFullName().split("/")[1];
        String targetDir = "/var/www/" + repoName;
        String repoUrl = "git@github.com:" + config.getRepoFullName() + ".git";
        String branch = config.getRepoBranch();
        
        String safeName = config.getRepoFullName().replace("/", "_").replaceAll("[^a-zA-Z0-9_]", "");
        String keyPath = "~/.ssh/deploy_" + safeName;
        String gitSshCmd = "GIT_SSH_COMMAND='ssh -i " + keyPath + " -o StrictHostKeyChecking=no'";

        // Clone or Pull repository
        logger.accept("Đang dọn dẹp và cập nhật mã nguồn (Clone/Pull)...\n");
        String cloneCmd = 
            "if [ -d " + targetDir + "/.git ]; then " +
            "  echo 'Thư mục mã nguồn đã tồn tại, đang thực hiện cập nhật (git pull)...' && " +
            "  cd " + targetDir + " && " + gitSshCmd + " git fetch origin && git reset --hard && git checkout -B " + branch + " origin/" + branch + " && " + gitSshCmd + " git pull origin " + branch + "; " +
            "else " +
            "  echo 'Đang clone mã nguồn mới...' && " +
            "  mkdir -p /var/www && rm -rf " + targetDir + " && " + gitSshCmd + " git clone -b " + branch + " " + repoUrl + " " + targetDir + "; " +
            "fi";
        executeCommand(config.getVpsIp(), config.getVpsUser(), config.getVpsPassword(), cloneCmd, logger);
        
        // Build & Start based on platform
        String workingDir = targetDir;
        if (config.getRepoPath() != null && !config.getRepoPath().isEmpty()) {
            workingDir = targetDir + "/" + config.getRepoPath();
        }
        
        PlatformDeployStrategy strategy = getStrategy(config.getPlatform());
        if (strategy == null) {
            throw new Exception("Không tìm thấy cấu hình Deploy cho nền tảng: " + config.getPlatform());
        }

        String deployCmd = strategy.buildDeployCommand(config, workingDir, repoName);
        
        logger.accept("Đang thực thi các lệnh Deploy...\n");
        logger.accept("=== DEBUG LỆNH SẼ CHẠY ===\n" + deployCmd + "\n=========================\n");
        executeCommand(config.getVpsIp(), config.getVpsUser(), config.getVpsPassword(), deployCmd, logger);
        logger.accept("\nHoàn tất quá trình Deploy mã nguồn!\n");
    }

    public void stopApplication(com.smm.panel.entity.ProjectConfig config, java.util.function.Consumer<String> logger) throws Exception {
        String repoName = config.getRepoFullName().split("/")[1];
        
        PlatformDeployStrategy strategy = getStrategy(config.getPlatform());
        if (strategy == null) {
            throw new Exception("Không tìm thấy cấu hình Stop cho nền tảng: " + config.getPlatform());
        }

        logger.accept("Đang dừng ứng dụng...\n");
        String stopCmd = strategy.buildStopCommand(config, repoName);
        
        executeCommand(config.getVpsIp(), config.getVpsUser(), config.getVpsPassword(), stopCmd, logger);
        logger.accept("Đã dừng ứng dụng thành công!\n");
    }
}
