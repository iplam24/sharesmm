package com.smm.panel.service;

import com.smm.panel.entity.Transaction;
import com.smm.panel.entity.User;
import com.smm.panel.entity.Wallet;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.UserRankRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final SystemConfigService configService;
    private final UserRankRepository userRankRepository;
    private final UserRepository userRepository;
    private final TelegramService telegramService;

    @Transactional
    public void processDepositLogic(User user, BigDecimal amount, String orderCodeStr) {
        // Double check to prevent race condition if webhook comes twice
        boolean paid = transactionRepository.existsByDescriptionContaining("Order: " + orderCodeStr);
        if (paid) return;

        Wallet lockedWallet = walletRepository.findByIdForUpdate(user.getWallet().getId())
            .orElseThrow(() -> new RuntimeException("Wallet not found"));

        lockedWallet.setBalance(lockedWallet.getBalance().add(amount));
        if (lockedWallet.getTotalDeposit() == null) lockedWallet.setTotalDeposit(BigDecimal.ZERO);
        lockedWallet.setTotalDeposit(lockedWallet.getTotalDeposit().add(amount));
        
        // Record deposit transaction
        Transaction tx = new Transaction();
        tx.setWallet(lockedWallet);
        tx.setAmount(amount);
        tx.setType("DEPOSIT");
        tx.setDescription("Nạp tiền tự động qua PayOS (Order: " + orderCodeStr + ")");
        tx.setBalanceAfter(lockedWallet.getBalance());
        transactionRepository.save(tx);
        
        // --- DEPOSIT BONUS LOGIC ---
        BigDecimal bonusPercent = BigDecimal.ZERO;
        String globalBonusStr = configService.getConfig("GLOBAL_DEPOSIT_BONUS", "0");
        if (globalBonusStr != null && !globalBonusStr.isEmpty()) {
            try {
                bonusPercent = new BigDecimal(globalBonusStr);
            } catch (Exception ignored) {}
        }
        if (user.getDepositBonusPercent() != null && user.getDepositBonusPercent() > 0) {
            bonusPercent = new BigDecimal(user.getDepositBonusPercent()); // Override with user's specific bonus
        }

        // --- AFFILIATE COMMISSION LOGIC (Progressive) ---
        if (amount.compareTo(new BigDecimal("10000")) >= 0 && user.getReferredById() != null) {
            userRepository.findById(user.getReferredById()).ifPresent(referrer -> {
                long totalInvites = userRepository.countByReferredById(referrer.getId());
                
                // Calculate percentage based on tiers
                BigDecimal commPercent = configService.getAffiliateCommissionPercent(totalInvites);

                BigDecimal commAmount = amount.multiply(commPercent).setScale(2, java.math.RoundingMode.HALF_UP);
                if (commAmount.compareTo(BigDecimal.ZERO) > 0) {
                    if (referrer.getPendingCommission() == null) {
                        referrer.setPendingCommission(BigDecimal.ZERO);
                    }
                    referrer.setPendingCommission(referrer.getPendingCommission().add(commAmount));
                    userRepository.save(referrer);
                }
            });
        }
        
        if (bonusPercent.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal bonusAmount = amount.multiply(bonusPercent).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
            lockedWallet.setBalance(lockedWallet.getBalance().add(bonusAmount));
            
            Transaction bonusTx = new Transaction();
            bonusTx.setWallet(lockedWallet);
            bonusTx.setAmount(bonusAmount);
            bonusTx.setType("BONUS");
            bonusTx.setDescription("Tiền thưởng nạp (" + bonusPercent + "%)");
            bonusTx.setBalanceAfter(lockedWallet.getBalance());
            transactionRepository.save(bonusTx);
        }
        // ---------------------------
        
        walletRepository.save(lockedWallet);

        // Check Rank Upgrade
        java.util.List<com.smm.panel.entity.UserRank> ranks = userRankRepository.findAllByOrderByMinDepositDesc();
        for (com.smm.panel.entity.UserRank r : ranks) {
            if (lockedWallet.getTotalDeposit().compareTo(r.getMinDeposit()) >= 0) {
                user.setRank(r);
                break;
            }
        }
        
        telegramService.sendMessage("💰 <b>Nạp Tiền Thành Công</b>\n" +
                "👤 Username: " + user.getUsername() + "\n" +
                "💵 Số tiền: " + String.format("%,d", amount.longValue()) + " VNĐ\n" +
                "📝 Mã đơn: " + orderCodeStr);

        userRepository.save(user);
    }
}
