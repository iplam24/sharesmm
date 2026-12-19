package com.smm.panel.controller;

import com.smm.panel.entity.Transaction;
import com.smm.panel.entity.User;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.repository.UserRankRepository;
import com.smm.panel.repository.WalletRepository;
import com.smm.panel.service.SystemConfigService;
import com.smm.panel.service.TelegramService;
import com.smm.panel.service.WalletService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final UserRankRepository userRankRepository;
    private final WalletRepository walletRepository;
    private final SystemConfigService configService;
    private final WalletService walletService;
    private final TelegramService telegramService;

    // PayOS configurations will now be fetched dynamically from DB via SystemConfigService

    private String createHmacSHA256(String data, String key) throws Exception {
        javax.crypto.Mac sha256_HMAC = javax.crypto.Mac.getInstance("HmacSHA256");
        javax.crypto.spec.SecretKeySpec secret_key = new javax.crypto.spec.SecretKeySpec(key.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secret_key);
        byte[] hash = sha256_HMAC.doFinal(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    @PostMapping("/create-link")
    public ResponseEntity<?> createPaymentLink(@RequestBody Map<String, Object> request, jakarta.servlet.http.HttpServletRequest httpRequest) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username;
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }
        
        Integer amount = (Integer) request.get("amount");
        
        long orderCode = System.currentTimeMillis() / 1000; // Unix timestamp
        String description = "NAP " + username;
        if (description.length() > 25) {
            description = description.substring(0, 25); // PayOS max 25 chars
        }
        
        String baseUrl = httpRequest.getScheme() + "://" + httpRequest.getServerName() + ":" + httpRequest.getServerPort();
        String returnUrl = baseUrl + "/topup";
        String cancelUrl = baseUrl + "/topup";
        
        long expiredAt = (System.currentTimeMillis() / 1000) + (15 * 60);
        
        try {
            String clientId = configService.getConfig("PAYOS_CLIENT_ID", "");
            String apiKey = configService.getConfig("PAYOS_API_KEY", "");
            String checksumKey = configService.getConfig("PAYOS_CHECKSUM_KEY", "");

            if (clientId.isEmpty() || apiKey.isEmpty() || checksumKey.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Chưa cấu hình cổng thanh toán PayOS."));
            }

            String signatureData = "amount=" + amount + "&cancelUrl=" + cancelUrl + "&description=" + description + "&orderCode=" + orderCode + "&returnUrl=" + returnUrl;
            String signature = createHmacSHA256(signatureData, checksumKey);
            
            Map<String, Object> body = Map.of(
                "orderCode", orderCode,
                "amount", amount,
                "description", description,
                "cancelUrl", cancelUrl,
                "returnUrl", returnUrl,
                "signature", signature
            );
            
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            headers.set("x-client-id", clientId);
            headers.set("x-api-key", apiKey);
            
            org.springframework.http.HttpEntity<Map<String, Object>> entity = new org.springframework.http.HttpEntity<>(body, headers);
            org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
            
            ResponseEntity<Map> response = restTemplate.postForEntity("https://api-merchant.payos.vn/v2/payment-requests", entity, Map.class);
            Map<String, Object> resBody = response.getBody();
            if (resBody != null && "00".equals(resBody.get("code"))) {
                Map<String, Object> data = (Map<String, Object>) resBody.get("data");
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "bin", data.get("bin"),
                    "accountNumber", data.get("accountNumber"),
                    "accountName", data.get("accountName"),
                    "amount", data.get("amount"),
                    "description", data.get("description"),
                    "orderCode", data.get("orderCode"),
                    "qrCode", data.get("qrCode"),
                    "expiredAt", expiredAt
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Lỗi từ PayOS: " + (resBody != null ? resBody.get("desc") : "Unknown")));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "Không thể tạo mã thanh toán: " + e.getMessage()));
        }
    }

    @PostMapping("/payos-webhook")
    public ResponseEntity<?> handlePayosWebhook(@RequestBody Map<String, Object> payload) {
        try {
            Map<String, Object> data = (Map<String, Object>) payload.get("data");
            if (data == null) {
                return ResponseEntity.badRequest().body("No data");
            }
            String checksumKey = configService.getConfig("PAYOS_CHECKSUM_KEY", "");
            if (checksumKey.isEmpty()) {
                return ResponseEntity.badRequest().body("PayOS not configured");
            }
            
            String description = (String) data.get("description");
            Integer amountInt = (Integer) data.get("amount");
            if (description == null || amountInt == null) {
                return ResponseEntity.badRequest().body("Invalid data");
            }

            // Verify Signature
            String providedSignature = (String) payload.get("signature");
            if (providedSignature != null && !providedSignature.isEmpty()) {
                java.util.TreeMap<String, Object> sortedData = new java.util.TreeMap<>(data);
                StringBuilder dataStr = new StringBuilder();
                for (Map.Entry<String, Object> entry : sortedData.entrySet()) {
                    if (dataStr.length() > 0) dataStr.append("&");
                    dataStr.append(entry.getKey()).append("=").append(entry.getValue());
                }
                String computedSignature = createHmacSHA256(dataStr.toString(), checksumKey);
                if (!computedSignature.equals(providedSignature)) {
                    return ResponseEntity.status(401).body("Invalid Signature");
                }
            } else {
                return ResponseEntity.status(401).body("Missing Signature");
            }
            
            // Extract username from description "NAP username"
            if (!description.startsWith("NAP ")) {
                return ResponseEntity.ok(Map.of("success", true, "msg", "Not a topup transaction"));
            }
            String username = description.substring(4).trim();
            BigDecimal amount = new BigDecimal(amountInt);

            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                walletService.processDepositLogic(user, amount, data.get("orderCode").toString());
                return ResponseEntity.ok(Map.of("success", true, "message", "Webhook verified and processed successfully"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Webhook processing failed");
        }

        return ResponseEntity.ok(Map.of("success", true));
    }

    @GetMapping("/check-status/{orderCode}")
    public ResponseEntity<?> checkPaymentStatus(@PathVariable String orderCode, java.security.Principal principal) {
        boolean paid = transactionRepository.existsByDescriptionContaining("Order: " + orderCode);
        if (paid) {
            return ResponseEntity.ok(Map.of("paid", true));
        }

        try {
            String clientId = configService.getConfig("PAYOS_CLIENT_ID", "");
            String apiKey = configService.getConfig("PAYOS_API_KEY", "");

            if (clientId.isEmpty() || apiKey.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Chưa cấu hình PayOS"));
            }

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set("x-client-id", clientId);
            headers.set("x-api-key", apiKey);
            org.springframework.http.HttpEntity<String> entity = new org.springframework.http.HttpEntity<>(headers);
            org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

            ResponseEntity<Map> response = restTemplate.exchange("https://api-merchant.payos.vn/v2/payment-requests/" + orderCode, org.springframework.http.HttpMethod.GET, entity, Map.class);
            Map<String, Object> resBody = response.getBody();
            if (resBody != null && "00".equals(resBody.get("code"))) {
                Map<String, Object> data = (Map<String, Object>) resBody.get("data");
                if ("PAID".equals(data.get("status"))) {
                    Integer amountInt = (Integer) data.get("amount");
                    BigDecimal amount = new BigDecimal(amountInt);

                    Optional<User> userOpt = userRepository.findByUsername(principal.getName());
                    if (userOpt.isPresent()) {
                        User user = userOpt.get();
                        walletService.processDepositLogic(user, amount, orderCode);
                        return ResponseEntity.ok(Map.of("paid", true, "message", "Thanh toán thành công!"));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok(Map.of("paid", false));
    }

}
