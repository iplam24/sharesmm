package com.smm.panel.config;

import com.smm.panel.entity.User;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.service.PremiumService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Scheduled maintenance for premium features:
 * 1. Reset daily auto-deploy counters at midnight (for all users with pending resets).
 * 2. Downgrade expired premium users every hour.
 */
@Component
@RequiredArgsConstructor
public class ScheduledTasks {

    private final UserRepository userRepository;
    private final PremiumService premiumService;

    // Runs at midnight every day — reset daily auto-deploy counters
    @Scheduled(cron = "0 0 0 * * *")
    public void resetDailyLimits() {
        System.out.println("[SCHEDULED] Starting daily auto-deploy counter reset...");
        int count = 0;
        for (User u : userRepository.findAll()) {
            try {
                premiumService.resetDailyCounterIfNeeded(u);
                count++;
            } catch (Exception e) {
                System.err.println("[SCHEDULED] Failed to reset counter for user " + u.getId() + ": " + e.getMessage());
            }
        }
        System.out.println("[SCHEDULED] Daily counter reset done for " + count + " users.");
    }

    // Runs every hour — downgrade users whose premium has expired
    @Scheduled(cron = "0 0 * * * *")
    public void downgradeExpiredPremium() {
        LocalDateTime now = LocalDateTime.now();
        int downgraded = 0;
        for (User u : userRepository.findAll()) {
            try {
                if (u.getPremiumExpiresAt() != null
                        && u.getPremiumExpiresAt().isBefore(now)
                        && !"free".equalsIgnoreCase(u.getTier())) {
                    System.out.println("[SCHEDULED] Downgrading user " + u.getId()
                            + " from tier '" + u.getTier() + "' to 'free' (expired at " + u.getPremiumExpiresAt() + ")");
                    u.setTier("free");
                    u.setPendingTier(null);
                    userRepository.save(u);
                    downgraded++;
                }
            } catch (Exception e) {
                System.err.println("[SCHEDULED] Failed to check premium for user " + u.getId() + ": " + e.getMessage());
            }
        }
        if (downgraded > 0) {
            System.out.println("[SCHEDULED] Expired premium downgrade complete: " + downgraded + " users downgraded.");
        }
    }
}
