package com.smm.panel.controller;

import com.smm.panel.entity.Role;
import com.smm.panel.entity.User;
import com.smm.panel.entity.Wallet;
import com.smm.panel.repository.RoleRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.UserRankRepository;

import com.smm.panel.service.EmailService;
import com.smm.panel.service.TelegramService;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TransactionRepository transactionRepository;
    private final UserRankRepository userRankRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final EmailService emailService;
    private final TelegramService telegramService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByUsername(username).orElse(null);
        if (user != null && !user.isActive()) {
            return ResponseEntity.status(403).body(Map.of("error", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Admin."));
        }

        String jwt = jwtUtils.generateJwtToken(authentication);

        return ResponseEntity.ok(Map.of("token", jwt, "username", username));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> signUpRequest) {
        String username = signUpRequest.get("username");
        String password = signUpRequest.get("password");
        String email = signUpRequest.get("email");

        if (username == null || username.length() < 6 || username.length() > 12) {
            return ResponseEntity.badRequest().body(Map.of("error", "Tài khoản phải dài từ 6 đến 12 ký tự!"));
        }

        if (!username.matches("^[a-z0-9]+$")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Tài khoản chỉ được chứa chữ cái viết thường và số, không chứa dấu cách hoặc ký tự tiếng Việt!"));
        }

        if (password == null || password.contains(" ")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Mật khẩu không được chứa khoảng trắng!"));
        }

        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng cung cấp địa chỉ Email đúng định dạng!"));
        }

        if (userRepository.findByEmail(email.trim()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email này đã được sử dụng. Vui lòng chọn Email khác!"));
        }

        if (userRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Tên tài khoản này đã tồn tại!"));
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email.trim());
        user.setApiKey(UUID.randomUUID().toString());

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
        user.getRoles().add(userRole);

        // Assign default rank "Thành Viên"
        com.smm.panel.entity.UserRank defaultRank = userRankRepository.findByName("Nhân Viên");
        if (defaultRank != null) {
            user.setRank(defaultRank);
        }

        Wallet wallet = new Wallet();
        user.setWallet(wallet);

        String refCode = signUpRequest.get("refCode");
        if (refCode != null && !refCode.trim().isEmpty()) {
            User referrer = userRepository.findByReferralCode(refCode.trim().toUpperCase()).orElse(null);
            if (referrer != null) {
                user.setReferredById(referrer.getId());
            }
        }

        userRepository.save(user);

        // Send Telegram notification
        telegramService.sendMessage("🎉 <b>New User Registered</b>\n" +
                "👤 Username: " + username + "\n" +
                "📧 Email: " + email);

        return ResponseEntity.ok(Map.of(
                "message", "Đăng ký thành công",
                "username", username,
                "email", email
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getMe() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }
        String username;
        Object principal = auth.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not found"));
        }
        
        java.math.BigDecimal totalDeposit = java.math.BigDecimal.ZERO;
        java.math.BigDecimal monthDeposit = java.math.BigDecimal.ZERO;
        if (user.getWallet() != null) {
            totalDeposit = user.getWallet().getTotalDeposit();
            monthDeposit = transactionRepository.getMonthDeposit(user.getWallet().getId());
        }
        
        String rankName = user.getRank() != null ? user.getRank().getName() : "Thành Viên";
        java.math.BigDecimal discountPercent = user.getRank() != null && user.getRank().getDiscountPercent() != null ? user.getRank().getDiscountPercent() : java.math.BigDecimal.ZERO;

        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());
        response.put("hasApiKey", user.getApiKey() != null && !user.getApiKey().trim().isEmpty());
        response.put("balance", user.getWallet() != null && user.getWallet().getBalance() != null ? user.getWallet().getBalance() : java.math.BigDecimal.ZERO);
        response.put("totalDeposit", totalDeposit);
        response.put("monthDeposit", monthDeposit);
        response.put("rank", rankName);
        response.put("discountPercent", discountPercent);
        response.put("favoriteServices", user.getFavoriteServices());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        
        return userRepository.findByUsername(username).map(user -> {
            if (user.getEmail() == null || user.getEmail().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Tài khoản này chưa có email."));
            }

            String otp = String.format("%06d", new java.security.SecureRandom().nextInt(999999));
            user.setResetCode(otp);
            user.setResetCodeExpiry(LocalDateTime.now().plusMinutes(15));
            userRepository.save(user);

            emailService.sendResetPasswordEmail(user.getEmail(), otp);
            
            return ResponseEntity.ok(Map.of("message", "Mã xác minh (OTP) đã được gửi đến email của bạn."));
        }).orElse(ResponseEntity.badRequest().body(Map.of("error", "Tên đăng nhập không tồn tại.")));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        if (username == null || otp == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng nhập đầy đủ thông tin."));
        }

        return userRepository.findByUsername(username).map(user -> {
            if (user.getResetCode() == null || !user.getResetCode().equals(otp)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Mã xác minh (OTP) không chính xác."));
            }
            if (user.getResetCodeExpiry() == null || user.getResetCodeExpiry().isBefore(LocalDateTime.now())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Mã xác minh (OTP) đã hết hạn."));
            }

            user.setPassword(passwordEncoder.encode(newPassword));
            user.setResetCode(null);
            user.setResetCodeExpiry(null);
            userRepository.save(user);

            return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công. Vui lòng đăng nhập lại."));
        }).orElse(ResponseEntity.badRequest().body(Map.of("error", "Tên đăng nhập không tồn tại.")));
    }
}
