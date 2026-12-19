package com.smm.panel.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcraft.jsch.ChannelExec;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;
import com.smm.panel.entity.NginxConfig;
import com.smm.panel.entity.User;
import com.smm.panel.repository.NginxConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NginxService {

    private final NginxConfigRepository nginxConfigRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private String executeCommand(String host, String user, String password, String command) throws Exception {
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
        InputStream err = channel.getErrStream();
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
                readAnything = true;
            }
            while (err != null && err.available() > 0) {
                int i = err.read(tmp, 0, 1024);
                if (i < 0) break;
                String chunk = new String(tmp, 0, i);
                output.append(chunk);
                readAnything = true;
            }
            if (channel.isClosed()) {
                if (in.available() > 0 || (err != null && err.available() > 0)) continue;
                int exitStatus = channel.getExitStatus();
                if (exitStatus != 0) {
                    throw new RuntimeException("Command failed with exit code " + exitStatus + ": " + output.toString());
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

    public List<Map<String, String>> listConfigs(String host, String user, String password) throws Exception {
        // Install Nginx if not exists. We run it separately so its output doesn't mix with ls
        String installCmd = "if ! command -v nginx >/dev/null 2>&1; then " +
                          "sudo apt-get update && sudo DEBIAN_FRONTEND=noninteractive apt-get install -y nginx; " +
                          "fi && sudo mkdir -p /etc/nginx/sites-available /etc/nginx/sites-enabled";
        executeCommand(host, user, password, installCmd);
        
        // List configs
        String lsCmd = "ls -1 /etc/nginx/sites-enabled/ 2>/dev/null || echo ''";
        String output = executeCommand(host, user, password, lsCmd);
        
        List<Map<String, String>> configs = new ArrayList<>();
        String[] lines = output.split("\\r?\\n");
        
        for (String domain : lines) {
            domain = domain.trim();
            if (domain.isEmpty() || domain.equals("default")) continue;
            
            try {
                // Extract port from config
                String getPortCmd = "grep 'proxy_pass http' /etc/nginx/sites-enabled/" + domain + " | grep -oE '[0-9]+' | head -1";
                String portOutput = executeCommand(host, user, password, getPortCmd).trim();
                
                Map<String, String> config = new HashMap<>();
                config.put("domain", domain);
                config.put("port", portOutput.isEmpty() ? "Unknown" : portOutput);
                configs.add(config);
            } catch (Exception e) {
                System.err.println("Failed to parse config for " + domain + ": " + e.getMessage());
            }
        }
        
        return configs;
    }

    @Transactional
    public void addConfig(User userObj, String host, String user, String password, String domain, List<Map<String, Object>> routes, boolean enableSsl) throws Exception {
        String installCmd = "if ! command -v nginx >/dev/null 2>&1; then " +
                          "sudo apt-get update && sudo DEBIAN_FRONTEND=noninteractive apt-get install -y nginx; " +
                          "fi && sudo mkdir -p /etc/nginx/sites-available /etc/nginx/sites-enabled";
        executeCommand(host, user, password, installCmd);

        String safeDomain = domain.replaceAll("[^a-zA-Z0-9.-]", "");
        
        StringBuilder locations = new StringBuilder();
        for (Map<String, Object> route : routes) {
            String path = (String) route.get("path");
            String port = String.valueOf(route.get("port"));
            boolean isSocket = route.containsKey("isSocket") && (Boolean) route.get("isSocket");
            
            if (path == null || path.isEmpty()) path = "/";
            if (!path.startsWith("/")) path = "/" + path;
            String safePort = port.replaceAll("[^0-9]", "");
            
            String proxyPassUrl = "http://127.0.0.1:" + safePort;
            
            locations.append("    location ").append(path).append(" {\\n")
                     .append("        proxy_pass ").append(proxyPassUrl).append(";\\n")
                     .append("        proxy_set_header Host \\$host;\\n")
                     .append("        proxy_set_header X-Real-IP \\$remote_addr;\\n")
                     .append("        proxy_set_header X-Forwarded-For \\$proxy_add_x_forwarded_for;\\n")
                     .append("        proxy_set_header X-Forwarded-Proto \\$scheme;\\n");

            if (isSocket) {
                locations.append("        proxy_http_version 1.1;\\n")
                         .append("        proxy_set_header Upgrade \\$http_upgrade;\\n")
                         .append("        proxy_set_header Connection \"upgrade\";\\n");
            }
            
            boolean isCors = route.containsKey("isCors") && (Boolean) route.get("isCors");
            if (isCors) {
                locations.append("        add_header 'Access-Control-Allow-Origin' '*' always;\\n")
                         .append("        add_header 'Access-Control-Allow-Methods' 'GET, POST, OPTIONS, PUT, DELETE, PATCH' always;\\n")
                         .append("        add_header 'Access-Control-Allow-Headers' 'DNT,User-Agent,X-Requested-With,If-Modified-Since,Cache-Control,Content-Type,Range,Authorization' always;\\n")
                         .append("        add_header 'Access-Control-Expose-Headers' 'Content-Length,Content-Range' always;\\n")
                         .append("        if (\\$request_method = 'OPTIONS') {\\n")
                         .append("            add_header 'Access-Control-Allow-Origin' '*';\\n")
                         .append("            add_header 'Access-Control-Allow-Methods' 'GET, POST, OPTIONS, PUT, DELETE, PATCH';\\n")
                         .append("            add_header 'Access-Control-Allow-Headers' 'DNT,User-Agent,X-Requested-With,If-Modified-Since,Cache-Control,Content-Type,Range,Authorization';\\n")
                         .append("            add_header 'Access-Control-Max-Age' 1728000;\\n")
                         .append("            add_header 'Content-Type' 'text/plain; charset=utf-8';\\n")
                         .append("            add_header 'Content-Length' 0;\\n")
                         .append("            return 204;\\n")
                         .append("        }\\n");
            }
            
            locations.append("    }\\n\\n");
        }
        
        String confContent = 
            "server {\\n" +
            "    listen 80;\\n" +
            "    server_name " + safeDomain + ";\\n\\n" +
            locations.toString() +
            "}";
            
        String cmd = 
            "echo -e \"" + confContent + "\" | sudo tee /etc/nginx/sites-available/" + safeDomain + " > /dev/null && " +
            "sudo ln -sf /etc/nginx/sites-available/" + safeDomain + " /etc/nginx/sites-enabled/ && " +
            "sudo systemctl reload nginx";
            
        executeCommand(host, user, password, cmd);
        
        if (enableSsl) {
            String sslCmd = 
                "if ! command -v certbot >/dev/null 2>&1; then " +
                "sudo apt-get update && sudo DEBIAN_FRONTEND=noninteractive apt-get install -y certbot python3-certbot-nginx; " +
                "fi && " +
                "sudo certbot --nginx -d " + safeDomain + " --non-interactive --agree-tos -m admin@" + safeDomain + " --redirect";
            executeCommand(host, user, password, sslCmd);
        }

        // Save to DB
        Optional<NginxConfig> existing = nginxConfigRepository.findByDomainAndUser(safeDomain, userObj);
        NginxConfig configEntity = existing.orElse(new NginxConfig());
        configEntity.setUser(userObj);
        configEntity.setDomain(safeDomain);
        configEntity.setVpsIp(host);
        configEntity.setVpsUser(user);
        configEntity.setVpsPassword(password);
        configEntity.setRoutes(objectMapper.writeValueAsString(routes));
        configEntity.setSslEnabled(enableSsl);
        nginxConfigRepository.save(configEntity);
    }
    
    @Transactional
    public void deleteConfig(User userObj, String host, String user, String password, String domain) throws Exception {
        String safeDomain = domain.replaceAll("[^a-zA-Z0-9.-]", "");
        String cmd = 
            "sudo rm -f /etc/nginx/sites-available/" + safeDomain + " && " +
            "sudo rm -f /etc/nginx/sites-enabled/" + safeDomain + " && " +
            "sudo systemctl reload nginx || true";
            
        executeCommand(host, user, password, cmd);
        nginxConfigRepository.deleteByDomainAndUser(safeDomain, userObj);
    }

    public List<NginxConfig> getSavedConfigs(User user) {
        return nginxConfigRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
