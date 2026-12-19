package com.smm.panel.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final SystemConfigService configService;

    private JavaMailSenderImpl getMailSender() {
        String host = configService.getConfig("SMTP_HOST", "smtp.gmail.com");
        int port = Integer.parseInt(configService.getConfig("SMTP_PORT", "587"));
        String username = configService.getConfig("SMTP_USERNAME", "");
        String password = configService.getConfig("SMTP_PASSWORD", "");

        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(username);
        mailSender.setPassword(password);

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "false");

        return mailSender;
    }

    @Async
    public void sendResetPasswordEmail(String toEmail, String otpCode) {
        String username = configService.getConfig("SMTP_USERNAME", "");
        if (username.isEmpty()) {
            System.err.println("SMTP is not configured. Cannot send email.");
            return;
        }

        try {
            JavaMailSenderImpl mailSender = getMailSender();
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(username, configService.getConfig("SITE_NAME", "SMM Panel"));
            helper.setTo(toEmail);
            helper.setSubject("Mã xác minh khôi phục mật khẩu");

            String htmlMsg = "<div style='font-family: Arial, sans-serif; padding: 20px; color: #333;'>"
                    + "<h2 style='color: #0ea5e9;'>Khôi phục mật khẩu</h2>"
                    + "<p>Xin chào,</p>"
                    + "<p>Bạn đã yêu cầu khôi phục mật khẩu cho tài khoản của mình.</p>"
                    + "<p>Mã xác minh (OTP) của bạn là:</p>"
                    + "<h1 style='background: #f1f5f9; padding: 10px 20px; display: inline-block; letter-spacing: 5px; color: #334155; border-radius: 8px;'>" + otpCode + "</h1>"
                    + "<p>Mã này có hiệu lực trong 15 phút.</p>"
                    + "<p>Nếu bạn không yêu cầu điều này, vui lòng bỏ qua email này.</p>"
                    + "<hr style='border: none; border-top: 1px solid #e2e8f0; margin: 20px 0;' />"
                    + "<p style='font-size: 12px; color: #94a3b8;'>Hệ thống SMM Panel Tự Động</p>"
                    + "</div>";

            helper.setText(htmlMsg, true);
            mailSender.send(message);

            System.out.println("Reset password email sent to " + toEmail);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }
}
