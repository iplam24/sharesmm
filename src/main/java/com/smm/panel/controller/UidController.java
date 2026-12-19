package com.smm.panel.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

@RestController
@RequestMapping("/api/v2/tools")
public class UidController {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/uid")
    public ResponseEntity<?> getUid(@RequestParam String link) {
        if (link == null || link.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Link is empty"));
        }

        // 1. Try TraoDoiSub API
        try {
            String url = "https://id.traodoisub.com/api.php?link=" + link;
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            String response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class).getBody();
            
            if (response != null && response.contains("\"id\":\"")) {
                String uid = response.split("\"id\":\"")[1].split("\"")[0];
                if (!uid.isEmpty() && uid.matches("\\d+")) {
                    return ResponseEntity.ok(Map.of("uid", uid));
                }
            }
        } catch (Exception e) {
            // Ignore and fallback
        }
        
        // 2. Fallback to Facebook scraping
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
            headers.set("Accept-Language", "en-US,en;q=0.9");
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            String fbHtml = restTemplate.exchange(link, HttpMethod.GET, entity, String.class).getBody();
            
            if (fbHtml != null) {
                // Try "userID":"..."
                Pattern p = Pattern.compile("\"userID\":\"(\\d+)\"");
                Matcher m = p.matcher(fbHtml);
                if (m.find()) {
                    return ResponseEntity.ok(Map.of("uid", m.group(1)));
                }
                
                // Try entity_id=...
                Pattern p2 = Pattern.compile("entity_id=(\\d+)");
                Matcher m2 = p2.matcher(fbHtml);
                if (m2.find()) {
                    return ResponseEntity.ok(Map.of("uid", m2.group(1)));
                }
            }
        } catch (Exception e) {}

        return ResponseEntity.badRequest().body(Map.of("error", "Không thể lấy UID từ link này"));
    }
}
