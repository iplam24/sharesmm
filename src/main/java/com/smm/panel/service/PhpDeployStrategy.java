package com.smm.panel.service;

import com.smm.panel.entity.ProjectConfig;
import org.springframework.stereotype.Service;

@Service
public class PhpDeployStrategy implements PlatformDeployStrategy {

    @Override
    public boolean supports(String platform) {
        String p = platform.toLowerCase();
        return p.contains("php") || p.contains("laravel");
    }

    @Override
    public String getSetupEnvironmentCommand(String version) {
        String phpVersion = version;
        if (phpVersion == null || phpVersion.trim().isEmpty()) {
            phpVersion = "8.2";
        }

        return "export DEBIAN_FRONTEND=noninteractive\n" +
               "REQ_VER=\"" + phpVersion + "\"\n" +
               "if command -v php >/dev/null 2>&1; then\n" +
               "    CUR_VER=$(php -v | head -n 1 | cut -d \" \" -f 2 | cut -d \".\" -f 1,2)\n" +
               "    if [ \"$CUR_VER\" = \"$REQ_VER\" ]; then\n" +
               "        echo \"PHP v$CUR_VER đã được cài đặt. Bỏ qua bước cài đặt PHP.\"\n" +
               "        if ! command -v pm2 >/dev/null 2>&1; then\n" +
               "            echo \"Cài đặt PM2...\"\n" +
               "            curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash - && sudo apt-get install -y nodejs && sudo npm install -g pm2\n" +
               "        fi\n" +
               "        exit 0\n" +
               "    fi\n" +
               "fi\n" +
               "echo \"Tiến hành tải và cài đặt PHP v$REQ_VER và các extensions...\"\n" +
               "sudo apt-get update\n" +
               "sudo apt-get install -y software-properties-common\n" +
               "sudo add-apt-repository -y ppa:ondrej/php\n" +
               "sudo apt-get update\n" +
               "sudo apt-get install -y php$REQ_VER php$REQ_VER-cli php$REQ_VER-fpm php$REQ_VER-mysql php$REQ_VER-xml php$REQ_VER-curl php$REQ_VER-mbstring php$REQ_VER-zip unzip curl\n" +
               "if ! command -v composer >/dev/null 2>&1; then\n" +
               "    echo \"Cài đặt Composer...\"\n" +
               "    curl -sS https://getcomposer.org/installer | php\n" +
               "    sudo mv composer.phar /usr/local/bin/composer\n" +
               "fi\n" +
               "if ! command -v pm2 >/dev/null 2>&1; then\n" +
               "    echo \"Cài đặt PM2...\"\n" +
               "    curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash - && sudo apt-get install -y nodejs && sudo npm install -g pm2\n" +
               "fi";
    }

    @Override
    public String buildDeployCommand(ProjectConfig config, String workingDir, String repoName) {
        String deployCmd = "set -e; cd " + workingDir + "; ";
        
        // Dừng tiến trình cũ
        deployCmd += "pm2 delete " + repoName + " 2>/dev/null || true; ";

        // Cài đặt dependencies (Composer)
        deployCmd += "if [ -f \"composer.json\" ]; then " +
                     "    echo \"Tìm thấy composer.json, đang chạy composer install...\"; " +
                     "    composer install --no-dev --optimize-autoloader || echo \"[WARNING] Composer install có lỗi nhưng vẫn tiếp tục...\"; " +
                     "fi; ";

        // Thiết lập .env nếu có .env.example
        deployCmd += "if [ ! -f \".env\" ] && [ -f \".env.example\" ]; then " +
                     "    echo \"Tạo file .env từ .env.example...\"; " +
                     "    cp .env.example .env; " +
                     "fi; ";

        // Laravel: Sinh key, migrate
        deployCmd += "if [ -f \"artisan\" ]; then " +
                     "    echo \"Phát hiện dự án Laravel. Đang thiết lập...\"; " +
                     "    php artisan key:generate --force || true; " +
                     "    php artisan config:cache || true; " +
                     "    php artisan route:cache || true; " +
                     "    php artisan view:cache || true; " +
                     "    chmod -R 775 storage bootstrap/cache 2>/dev/null || true; " +
                     "fi; ";

        // Port
        String port = config.getAppPort() != null ? String.valueOf(config.getAppPort()) : "8000";

        // Khởi động bằng PM2
        deployCmd += "echo \"Khởi động ứng dụng qua PM2 ở port " + port + "...\"; ";
        deployCmd += "if [ -f \"artisan\" ]; then " +
                     "    pm2 start \"php artisan serve --host=0.0.0.0 --port=" + port + "\" --name \"" + repoName + "\"; " +
                     "elif [ -d \"public\" ] && [ -f \"public/index.php\" ]; then " +
                     "    pm2 start \"php -S 0.0.0.0:" + port + " -t public\" --name \"" + repoName + "\"; " +
                     "else " +
                     "    pm2 start \"php -S 0.0.0.0:" + port + "\" --name \"" + repoName + "\"; " +
                     "fi; ";

        // Kiểm tra log
        deployCmd += "echo \"\\n--- LOG KHỞI ĐỘNG ỨNG DỤNG ---\"; " +
                     "sleep 5; pm2 logs \"" + repoName + "\" --lines 50 --nostream || true; " +
                     "if pm2 describe \"" + repoName + "\" | grep -w \"status\" | grep -q \"online\"; then " +
                     "    echo \"\\n[THÀNH CÔNG] Ứng dụng PHP/Laravel đã khởi chạy (Online) tại Port " + port + "!\"; " +
                     "else " +
                     "    echo \"\\n[LỖI] Ứng dụng PHP/Laravel thất bại hoặc Crash (Not Online)!\"; exit 1; " +
                     "fi";

        return deployCmd;
    }

    @Override
    public String buildStopCommand(ProjectConfig config, String repoName) {
        return "pm2 stop " + repoName + " 2>/dev/null || pm2 delete " + repoName + " 2>/dev/null || true";
    }
}
