package com.smm.panel.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class TelegramService {

    private final SystemConfigService configService;
    private final RestTemplate restTemplate = new RestTemplate();

    @Async
    public void sendMessage(String text) {
        try {
            String token = configService.getConfig("TELEGRAM_BOT_TOKEN", "").trim();
            String chatId = configService.getConfig("TELEGRAM_CHAT_ID", "").trim();

            if (token.isEmpty() || chatId.isEmpty()) {
                return; // Not configured
            }

            String url = "https://api.telegram.org/bot" + token + "/sendMessage";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> body = Map.of(
                    "chat_id", chatId,
                    "text", text,
                    "parse_mode", "HTML"
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            restTemplate.postForEntity(url, entity, String.class);
        } catch (Exception e) {
            System.err.println("Failed to send Telegram message: " + e.getMessage());
        }
    }
}
