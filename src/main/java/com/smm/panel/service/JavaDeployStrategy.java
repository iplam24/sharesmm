package com.smm.panel.service;

import com.smm.panel.entity.ProjectConfig;
import org.springframework.stereotype.Service;

@Service
public class JavaDeployStrategy implements PlatformDeployStrategy {

    @Override
    public boolean supports(String platform) {
        String p = platform.toLowerCase();
        return p.contains("spring") || p.contains("java");
    }

    @Override
    public String getSetupEnvironmentCommand(String version) {
        return "REQ_VER=\"" + version + "\"\n" +
               "if command -v java >/dev/null 2>&1; then\n" +
               "    CUR_VER=$(java -version 2>&1 | awk -F '\"' '/version/ {print $2}' | cut -d'.' -f1)\n" +
               "    if [ \"$CUR_VER\" = \"1\" ]; then CUR_VER=$(java -version 2>&1 | awk -F '\"' '/version/ {print $2}' | cut -d'.' -f2); fi\n" +
               "    if [ \"$CUR_VER\" -ge \"$REQ_VER\" ]; then\n" +
               "        echo \"Java $CUR_VER đã được cài đặt (đáp ứng yêu cầu tối thiểu Java $REQ_VER). Bỏ qua bước tải Java mới.\"\n" +
               "        sudo apt-get update && sudo DEBIAN_FRONTEND=noninteractive apt-get install -y maven || true\n" +
               "        if ! command -v mvn >/dev/null 2>&1; then\n" +
               "            echo \"Cài đặt Maven qua apt thất bại, đang cài đặt thủ công Maven 3.9.6...\"\n" +
               "            cd /tmp && wget -q https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz && tar -xzf apache-maven-3.9.6-bin.tar.gz && sudo rm -rf /opt/maven && sudo mv apache-maven-3.9.6 /opt/maven && sudo ln -sf /opt/maven/bin/mvn /usr/bin/mvn\n" +
               "        fi\n" +
               "        exit 0\n" +
               "    fi\n" +
               "fi\n" +
               "echo \"Tiến hành tải và cài đặt OpenJDK $REQ_VER và Maven...\"\n" +
               "sudo apt-get update && sudo DEBIAN_FRONTEND=noninteractive apt-get install -y openjdk-" + version + "-jdk maven || true\n" +
               "if ! command -v mvn >/dev/null 2>&1; then\n" +
               "    echo \"Cài đặt Maven qua apt thất bại, đang cài đặt thủ công Maven 3.9.6...\"\n" +
               "    cd /tmp && wget -q https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz && tar -xzf apache-maven-3.9.6-bin.tar.gz && sudo rm -rf /opt/maven && sudo mv apache-maven-3.9.6 /opt/maven && sudo ln -sf /opt/maven/bin/mvn /usr/bin/mvn\n" +
               "fi";
    }

    @Override
    public String buildDeployCommand(ProjectConfig config, String workingDir, String repoName) {
        String portArg = config.getAppPort() != null ? " -Dserver.port=" + config.getAppPort() : "";
        String dbArgs = "";
        if (config.getDbType() != null && !config.getDbType().equalsIgnoreCase("none")) {
            String dbHost = "localhost";
            String dbPort = "3306";
            if (config.getDbType().equalsIgnoreCase("postgresql")) dbPort = "5432";
            
            String jdbcUrl = "jdbc:mysql://" + dbHost + ":" + dbPort + "/" + config.getDbName() + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            if (config.getDbType().equalsIgnoreCase("postgresql")) {
                jdbcUrl = "jdbc:postgresql://" + dbHost + ":" + dbPort + "/" + config.getDbName();
            }
            
            String pass = config.getDbPassword().replace("'", "'\\''"); // Escape single quotes for bash
            dbArgs = " -Dspring.datasource.url='" + jdbcUrl + "' " +
                     " -Dspring.datasource.username='" + config.getDbUsername() + "' " +
                     " -Dspring.datasource.password='" + pass + "' ";
        }
        
        return "set -e; echo \"[BẮT ĐẦU] Đang chuẩn bị thư mục: " + workingDir + "\"; cd " + workingDir + "; " +
               "echo \"[TIẾN TRÌNH] Đang tắt tiến trình cũ...\"; " +
               "if [ -f app.pid ]; then kill -9 $(cat app.pid) 2>/dev/null || true; rm -f app.pid; fi; " +
               "for pid in $(pgrep -f java); do " +
               "  if [ \"$(readlink -f /proc/$pid/cwd 2>/dev/null)\" = \"$PWD\" ]; then " +
               "    kill -9 $pid 2>/dev/null || true; " +
               "  fi; " +
               "done; " +
               "echo \"[TIẾN TRÌNH] Đang chạy Maven Build...\"; mvn clean package -DskipTests; " +
               "TOTAL_RAM=$(awk '/MemTotal/ {printf \"%d\", $2/1024}' /proc/meminfo); " +
               "XMX_VAL=$((TOTAL_RAM / 2)); " +
               "if [ $XMX_VAL -lt 256 ]; then XMX_VAL=256; fi; " +
               "echo \"Tối ưu RAM: Hệ thống có ${TOTAL_RAM}MB RAM, cấp phát tối đa -Xmx${XMX_VAL}m cho Java.\"; " +
               "nohup java -Xmx${XMX_VAL}m" + portArg + dbArgs + " -jar target/*.jar > app.log 2>&1 & " +
               "APP_PID=$!; " +
               "echo $APP_PID > app.pid; " +
               "echo \"\\n--- ĐANG CHỜ ỨNG DỤNG KHỞI ĐỘNG (Tối đa 180s) ---\"; " +
               "tail -f app.log & TAIL_PID=$!; " +
               "WAIT_TIME=0; MAX_WAIT=180; SUCCESS=false; " +
               "while [ $WAIT_TIME -lt $MAX_WAIT ]; do " +
               "    if ! kill -0 $APP_PID 2>/dev/null; then " +
               "        echo \"\\n[LỖI] Ứng dụng Java đã dừng đột ngột (Crash)!\"; " +
               "        kill $TAIL_PID 2>/dev/null || true; exit 1; " +
               "    fi; " +
               "    if grep -q \"Started .* in .* seconds\" app.log || grep -q \"Tomcat started on port\" app.log || grep -q \"Netty started on port\" app.log; then " +
               "        SUCCESS=true; break; " +
               "    fi; " +
               "    sleep 2; WAIT_TIME=$((WAIT_TIME + 2)); " +
               "done; " +
               "kill $TAIL_PID 2>/dev/null || true; " +
               "if [ \"$SUCCESS\" = \"true\" ]; then " +
               "    echo \"\\n[THÀNH CÔNG] Ứng dụng Java đã khởi chạy và sẵn sàng!\"; " +
               "else " +
               "    echo \"\\n[LỖI] Quá thời gian chờ ($MAX_WAIT s), ứng dụng có thể chưa sẵn sàng hoặc log không theo chuẩn!\"; exit 1; " +
               "fi";
    }

    @Override
    public String buildStopCommand(ProjectConfig config, String repoName) {
        String targetDir = "/var/www/" + repoName;
        String workingDir = targetDir;
        if (config.getRepoPath() != null && !config.getRepoPath().isEmpty()) {
            workingDir = targetDir + "/" + config.getRepoPath();
        }
        return "cd " + workingDir + " 2>/dev/null || true; " +
               "if [ -f app.pid ]; then kill -9 $(cat app.pid) 2>/dev/null || true; rm -f app.pid; fi; " +
               "for pid in $(pgrep -f java); do " +
               "  if [ \"$(readlink -f /proc/$pid/cwd 2>/dev/null)\" = \"$PWD\" ]; then " +
               "    kill -9 $pid 2>/dev/null || true; " +
               "  fi; " +
               "done;";
    }
}
