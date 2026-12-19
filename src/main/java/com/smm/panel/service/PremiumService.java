package com.smm.panel.service;

import com.smm.panel.entity.PremiumTransaction;
import com.smm.panel.entity.Transaction;
import com.smm.panel.entity.UsageLog;
import com.smm.panel.entity.User;
import com.smm.panel.entity.Wallet;
import com.smm.panel.repository.PremiumTransactionRepository;
import com.smm.panel.repository.SystemConfigRepository;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.UsageLogRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PremiumService {
    public static final int FREE_DAILY_DEPLOY_LIMIT = 5;

    private final UserRepository userRepository;
    private final UsageLogRepository usageLogRepository;
    private final PremiumTransactionRepository premiumTransactionRepository;
    private final SystemConfigRepository systemConfigRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    public boolean isPremium(User user) {
        return user != null && user.getTier() != null && !"free".equalsIgnoreCase(user.getTier());
    }

    /**
     * Daily free limit only applies to manual deploys, not CI/CD auto-deploys.
     */
    public int getDailyManualDeployLimit(User user) {
        return isPremium(user) ? Integer.MAX_VALUE : FREE_DAILY_DEPLOY_LIMIT;
    }

    @Transactional
    public void resetDailyCounterIfNeeded(User user) {
        LocalDate today = LocalDate.now();
        if (user.getDailyAutoDeployResetAt() == null || user.getDailyAutoDeployResetAt().isBefore(today)) {
            user.setDailyAutoDeployUsed(0);
            user.setDailyAutoDeployResetAt(today);
            userRepository.save(user);
        }
    }

    @Transactional
    public Map<String, Object> getStatus(User user) {
        resetDailyCounterIfNeeded(user);
        Map<String, Object> paymentInfo = new HashMap<>();
        BigDecimal proPrice = parseAmountAsDecimal(getConfig("PREMIUM_PRICE_PRO", "69000"));
        BigDecimal entPrice = parseAmountAsDecimal(getConfig("PREMIUM_PRICE_ENTERPRISE", "199000"));
        paymentInfo.put("walletBalance", user.getWallet() == null ? BigDecimal.ZERO : user.getWallet().getBalance());
        paymentInfo.put("proPrice", proPrice);
        paymentInfo.put("enterprisePrice", entPrice);
        return Map.of(
                "tier", user.getTier() == null ? "free" : user.getTier(),
                "dailyDeployUsed", user.getDailyAutoDeployUsed() == null ? 0 : user.getDailyAutoDeployUsed(),
                "dailyDeployLimit", getDailyManualDeployLimit(user),
                "nextBillingDate", user.getPremiumExpiresAt() == null ? "" : user.getPremiumExpiresAt().toString(),
                "pendingTier", user.getPendingTier() == null ? "" : user.getPendingTier(),
                "paymentInfo", paymentInfo
        );
    }

    /**
     * Upgrade premium by deducting from the user's wallet immediately.
     * No pending / bank transfer. Frontend sends {tier, transactionId?, amount?}.
     */
    @Transactional
    public Map<String, Object> requestUpgrade(User user, String tier, String transactionId, BigDecimal amount) {
        if (tier == null || (!tier.equalsIgnoreCase("pro") && !tier.equalsIgnoreCase("enterprise"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid tier");
        }
        String tierLower = tier.toLowerCase();

        // Resolve price from system config if not provided
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            String cfgKey = tierLower.equals("pro") ? "PREMIUM_PRICE_PRO" : "PREMIUM_PRICE_ENTERPRISE";
            amount = parseAmountAsDecimal(getConfig(cfgKey, tierLower.equals("pro") ? "69000" : "199000"));
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be > 0");
        }

        if (user.getWallet() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wallet not initialized for user");
        }

        // Lock wallet row to avoid race conditions
        Wallet wallet = walletRepository.findByIdForUpdate(user.getWallet().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wallet not found"));

        if (wallet.getBalance() == null || wallet.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Số dư ví không đủ. Vui lòng nạp thêm trước khi nâng cấp.");
        }

        // Deduct from wallet
        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);

        // Wallet ledger entry
        Transaction walletTx = new Transaction();
        walletTx.setWallet(wallet);
        walletTx.setAmount(amount);
        walletTx.setType("PURCHASE");
        walletTx.setDescription("Nâng cấp lên gói " + tierLower);
        walletTx.setBalanceAfter(wallet.getBalance());
        transactionRepository.save(walletTx);

        // Upgrade user
        user.setTier(tierLower);
        user.setPendingTier(null);
        user.setPremiumExpiresAt(LocalDateTime.now().plusDays(30));
        userRepository.save(user);

        // Audit record
        PremiumTransaction ptx = new PremiumTransaction();
        ptx.setUser(user);
        ptx.setTier(tierLower);
        ptx.setAmount(amount);
        ptx.setTransactionId(transactionId == null || transactionId.isBlank()
                ? ("WALLET-" + System.currentTimeMillis())
                : transactionId.trim());
        ptx.setStatus("paid");
        ptx.setReviewedAt(LocalDateTime.now());
        premiumTransactionRepository.save(ptx);

        return Map.of(
                "success", true,
                "message", "Nâng cấp thành công!",
                "newTier", user.getTier(),
                "walletBalance", wallet.getBalance(),
                "premiumExpiresAt", user.getPremiumExpiresAt().toString()
        );
    }

    /**
     * Counts toward the free 5/day limit. Throws 429 when exceeded for non-premium users.
     */
    @Transactional
    public Map<String, Object> incrementManualDeploy(User user) {
        resetDailyCounterIfNeeded(user);
        int used = user.getDailyAutoDeployUsed() == null ? 0 : user.getDailyAutoDeployUsed();
        int limit = getDailyManualDeployLimit(user);
        if (!isPremium(user) && used >= limit) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Bạn đã dùng hết " + FREE_DAILY_DEPLOY_LIMIT + " lượt deploy miễn phí trong ngày. Vui lòng nâng cấp.");
        }
        user.setDailyAutoDeployUsed(used + 1);
        userRepository.save(user);
        UsageLog log = new UsageLog();
        log.setUser(user);
        log.setType("manualDeploy");
        log.setCreatedAt(LocalDateTime.now());
        usageLogRepository.save(log);
        return Map.of("success", true, "dailyDeployUsed", user.getDailyAutoDeployUsed(), "dailyDeployLimit", limit);
    }

    /**
     * CI/CD auto-deploy does NOT consume free quota. Free users are blocked entirely.
     */
    public boolean isAutoDeployAllowed(User user) {
        return isPremium(user);
    }

    private String getConfig(String key, String defaultValue) {
        return systemConfigRepository.findById(key).map(c -> c.getValue()).orElse(defaultValue);
    }

    private int parseAmount(String amount) {
        try { return Integer.parseInt(amount); } catch (Exception ignored) { return 69000; }
    }

    private BigDecimal parseAmountAsDecimal(String amount) {
        try { return new BigDecimal(amount); } catch (Exception ignored) { return BigDecimal.ZERO; }
    }
}
