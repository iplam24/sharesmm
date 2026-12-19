package com.smm.panel.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class SecurityUtils {
    // Lưu ý: Bí mật này phải khớp chính xác với HMAC_SECRET trong main.js của Tool
    public static final String HMAC_SECRET = "YOUR_SUPER_SECRET_HMAC_KEY_HERE";

    public static boolean verifyToolSignature(String key, String hwid, String timestampStr, String clientSignature) {
        if (timestampStr == null || clientSignature == null) return false;
        try {
            long timestamp = Long.parseLong(timestampStr);
            // Nếu timestamp gửi lên là số giây (10 chữ số) thì nhân 1000 để thành milliseconds
            if (timestampStr.length() == 10) {
                timestamp *= 1000;
            }
            
            // 1. Chống Replay Attack: Chặn request quá cũ (quá 5 phút = 300,000 ms) hoặc đến từ tương lai quá xa
            long currentTime = System.currentTimeMillis();
            if (Math.abs(currentTime - timestamp) > 300000) {
                System.out.println("HMAC Error: Replay attack detected. ServerTime=" + currentTime + ", ClientTime=" + timestamp);
                return false; 
            }
            
            // 2. Chống Fake API: Tự tính lại Signature ở phía Server
            String payload = key + hwid + timestampStr;
            Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
            SecretKeySpec secret_key = new SecretKeySpec(HMAC_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            sha256_HMAC.init(secret_key);
            byte[] bytes = sha256_HMAC.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            
            // Chuyển byte array sang Hex string
            StringBuilder builder = new StringBuilder();
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            String serverSignature = builder.toString();
            
            // 3. So sánh: Nếu không khớp tức là Request bị giả mạo!
            if (!serverSignature.equals(clientSignature)) {
                System.out.println("HMAC Error: Signature mismatch!");
                System.out.println("Expected (Server): " + serverSignature);
                System.out.println("Received (Client): " + clientSignature);
                System.out.println("Payload used for hash: " + payload);
                return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
