package com.smm.panel.controller;

import com.smm.panel.entity.SmmProvider;
import com.smm.panel.entity.User;
import com.smm.panel.repository.SmmProviderRepository;
import com.smm.panel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final SmmProviderRepository smmProviderRepository;
    private final com.smm.panel.repository.ServiceRepository serviceRepository;
    private final com.smm.panel.repository.OrderRepository orderRepository;
    private final com.smm.panel.service.SystemConfigService configService;
    private final com.smm.panel.service.SmmSyncService smmSyncService;
    private final com.smm.panel.repository.TransactionRepository transactionRepo;
    private final com.smm.panel.repository.WalletRepository walletRepo;
    private final com.smm.panel.repository.PremiumTransactionRepository premiumTransactionRepository;
    private final com.smm.panel.service.PremiumService premiumService;

    private final com.smm.panel.repository.UserRankRepository rankRepo;
    private final com.smm.panel.repository.NotificationRepository notificationRepo;

    // --- USER MANAGEMENT ---

    @GetMapping("/users")
    public ResponseEntity<org.springframework.data.domain.Page<User>> getAllUsers(org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(userRepository.findAll(pageable));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        userRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/users/{id}/toggle-ban")
    public ResponseEntity<?> toggleBanUser(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            user.setActive(!user.isActive());
            userRepository.save(user);
            return ResponseEntity.ok(java.util.Map.of("active", user.isActive()));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/users/{id}/generate-apikey")
    public ResponseEntity<?> generateApiKeyForUser(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            user.setApiKey(java.util.UUID.randomUUID().toString().replace("-", ""));
            userRepository.save(user);
            return ResponseEntity.ok(java.util.Map.of("apiKey", user.getApiKey()));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/users/{id}/apikey")
    public ResponseEntity<?> getApiKeyForUser(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            return ResponseEntity.ok(java.util.Map.of("apiKey", user.getApiKey() != null ? user.getApiKey() : ""));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/users/{id}/bonus")
    public ResponseEntity<?> updateUserBonus(@PathVariable Long id, @RequestBody java.util.Map<String, Object> req) {
        return userRepository.findById(id).map(user -> {
            try {
                int percent = Integer.parseInt(req.get("percent").toString());
                user.setDepositBonusPercent(percent);
                userRepository.save(user);
                return ResponseEntity.ok(java.util.Map.of("success", true, "depositBonusPercent", percent));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Invalid percent value"));
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/users/{id}/orders")
    public ResponseEntity<?> getUserOrders(@PathVariable Long id, org.springframework.data.domain.Pageable pageable, @org.springframework.beans.factory.annotation.Autowired com.smm.panel.repository.OrderRepository orderRepository) {
        return userRepository.findById(id).map(user -> {
            return ResponseEntity.ok(orderRepository.findByUser(user, pageable));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/users/{id}/balance")
    @org.springframework.transaction.annotation.Transactional
    public ResponseEntity<?> modifyBalance(@PathVariable Long id, @RequestBody java.util.Map<String, Object> req) {
        
        return userRepository.findById(id).map(user -> {
            try {
                java.math.BigDecimal amount = new java.math.BigDecimal(req.get("amount").toString());
                String type = req.get("type").toString(); // "ADD" or "DEDUCT"
                String description = req.containsKey("description") ? req.get("description").toString() : "Admin thay đổi số dư";
                boolean isDeposit = req.containsKey("isDeposit") && Boolean.parseBoolean(req.get("isDeposit").toString());

                com.smm.panel.entity.Wallet wallet = walletRepo.findByIdForUpdate(user.getWallet().getId())
                    .orElseThrow(() -> new RuntimeException("Wallet not found"));
                
                if ("ADD".equals(type)) {
                    wallet.setBalance(wallet.getBalance().add(amount));
                    if (isDeposit) {
                        wallet.setTotalDeposit(wallet.getTotalDeposit().add(amount));
                        
                        // --- DEPOSIT BONUS LOGIC ---
                        java.math.BigDecimal bonusPercent = java.math.BigDecimal.ZERO;
                        String globalBonusStr = configService.getConfig("GLOBAL_DEPOSIT_BONUS", "0");
                        if (globalBonusStr != null && !globalBonusStr.isEmpty()) {
                            try {
                                bonusPercent = new java.math.BigDecimal(globalBonusStr);
                            } catch (Exception ignored) {}
                        }
                        if (user.getDepositBonusPercent() != null && user.getDepositBonusPercent() > 0) {
                            bonusPercent = new java.math.BigDecimal(user.getDepositBonusPercent()); // Override with user's specific bonus
                        }
                        
                        if (bonusPercent.compareTo(new java.math.BigDecimal("0")) > 0) {
                            java.math.BigDecimal bonusAmount = amount.multiply(bonusPercent).divide(new java.math.BigDecimal("100"));
                            wallet.setBalance(wallet.getBalance().add(bonusAmount));
                            
                            com.smm.panel.entity.Transaction bonusTx = new com.smm.panel.entity.Transaction();
                            bonusTx.setWallet(wallet);
                            bonusTx.setAmount(bonusAmount);
                            bonusTx.setType("BONUS");
                            bonusTx.setDescription("Tiền thưởng nạp " + bonusPercent + "%");
                            bonusTx.setBalanceAfter(wallet.getBalance());
                            transactionRepo.save(bonusTx);
                        }

                        // --- AFFILIATE COMMISSION LOGIC (Progressive) ---
                        if (amount.compareTo(new java.math.BigDecimal("10000")) >= 0 && user.getReferredById() != null) {
                            userRepository.findById(user.getReferredById()).ifPresent(referrer -> {
                                long totalInvites = userRepository.countByReferredById(referrer.getId());
                                
                                java.math.BigDecimal commPercent = configService.getAffiliateCommissionPercent(totalInvites);

                                java.math.BigDecimal commAmount = amount.multiply(commPercent).setScale(2, java.math.RoundingMode.HALF_UP);
                                if (commAmount.compareTo(java.math.BigDecimal.ZERO) > 0) {
                                    if (referrer.getPendingCommission() == null) {
                                        referrer.setPendingCommission(java.math.BigDecimal.ZERO);
                                    }
                                    referrer.setPendingCommission(referrer.getPendingCommission().add(commAmount));
                                    userRepository.save(referrer);
                                }
                            });
                        }// ---------------------------

                        // Check Rank Upgrade
                        java.util.List<com.smm.panel.entity.UserRank> ranks = rankRepo.findAllByOrderByMinDepositDesc();
                        for (com.smm.panel.entity.UserRank r : ranks) {
                            if (wallet.getTotalDeposit().compareTo(r.getMinDeposit()) >= 0) {
                                user.setRank(r);
                                break;
                            }
                        }
                    }
                } else if ("DEDUCT".equals(type)) {
                    wallet.setBalance(wallet.getBalance().subtract(amount));
                }

                walletRepo.save(wallet);
                userRepository.save(user);

                com.smm.panel.entity.Transaction tx = new com.smm.panel.entity.Transaction();
                tx.setWallet(wallet);
                tx.setAmount("ADD".equals(type) ? amount : amount.negate());
                tx.setType(isDeposit ? "ADMIN_DEPOSIT" : "ADMIN_ADJUST");
                tx.setDescription(description);
                tx.setBalanceAfter(wallet.getBalance());
                transactionRepo.save(tx);

                return ResponseEntity.ok(java.util.Map.of("success", true, "balance", wallet.getBalance(), "totalDeposit", wallet.getTotalDeposit(), "rank", user.getRank() != null ? user.getRank().getName() : "N/A"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    // --- PREMIUM MANAGEMENT ---

    @GetMapping("/premium/pricing")
    public ResponseEntity<?> getPremiumPricing() {
        return ResponseEntity.ok(java.util.Map.of(
                "proPrice", configService.getConfig("PREMIUM_PRICE_PRO", "69000"),
                "enterprisePrice", configService.getConfig("PREMIUM_PRICE_ENTERPRISE", "199000")
        ));
    }

    @PutMapping("/premium/pricing")
    public ResponseEntity<?> updatePremiumPricing(@RequestBody java.util.Map<String, Object> req) {
        if (req.containsKey("proPrice")) {
            configService.updateConfig("PREMIUM_PRICE_PRO", req.get("proPrice").toString());
        }
        if (req.containsKey("enterprisePrice")) {
            configService.updateConfig("PREMIUM_PRICE_ENTERPRISE", req.get("enterprisePrice").toString());
        }
        return ResponseEntity.ok(java.util.Map.of("success", true));
    }

    @GetMapping("/premium/users")
    public ResponseEntity<?> getPremiumUsers() {
        java.util.List<java.util.Map<String, Object>> users = userRepository.findAll().stream().map(user -> {
            java.util.Map<String, Object> item = new java.util.HashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("email", user.getEmail());
            item.put("tier", user.getTier());
            item.put("pendingTier", user.getPendingTier());
            item.put("premiumExpiresAt", user.getPremiumExpiresAt());
            item.put("dailyDeployUsed", user.getDailyAutoDeployUsed());
            item.put("dailyDeployLimit", premiumService.getDailyManualDeployLimit(user));
            item.put("walletBalance", user.getWallet() != null ? user.getWallet().getBalance() : java.math.BigDecimal.ZERO);
            return item;
        }).toList();
        return ResponseEntity.ok(users);
    }

    @PostMapping("/premium/users/{id}/tier")
    public ResponseEntity<?> setUserPremiumTier(@PathVariable Long id, @RequestBody java.util.Map<String, Object> req) {
        return userRepository.findById(id).map(user -> {
            String tier = req.get("tier") == null ? "free" : req.get("tier").toString().toLowerCase();
            if (!java.util.List.of("free", "pro", "enterprise").contains(tier)) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Invalid tier"));
            }
            int days = 30;
            if (req.get("days") != null) {
                try { days = Integer.parseInt(req.get("days").toString()); } catch (Exception ignored) {}
            }
            user.setTier(tier);
            user.setPendingTier(null);
            user.setPremiumExpiresAt("free".equals(tier) ? null : java.time.LocalDateTime.now().plusDays(days));
            userRepository.save(user);
            return ResponseEntity.ok(java.util.Map.of(
                    "success", true,
                    "userId", user.getId(),
                    "tier", user.getTier(),
                    "premiumExpiresAt", user.getPremiumExpiresAt()
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/premium/transactions")
    public ResponseEntity<?> getPremiumTransactions() {
        return ResponseEntity.ok(premiumTransactionRepository.findAll());
    }

    @PostMapping("/premium/transactions/{id}/approve")
    public ResponseEntity<?> approvePremiumTransaction(@PathVariable Long id, @RequestBody(required = false) java.util.Map<String, Object> req) {
        return premiumTransactionRepository.findById(id).map(tx -> {
            User user = tx.getUser();
            int days = 30;
            if (req != null && req.get("days") != null) {
                try { days = Integer.parseInt(req.get("days").toString()); } catch (Exception ignored) {}
            }
            tx.setStatus("paid");
            tx.setReviewedAt(java.time.LocalDateTime.now());
            premiumTransactionRepository.save(tx);
            user.setTier(tx.getTier());
            user.setPendingTier(null);
            user.setPremiumExpiresAt(java.time.LocalDateTime.now().plusDays(days));
            userRepository.save(user);
            return ResponseEntity.ok(java.util.Map.of("success", true, "tier", user.getTier(), "premiumExpiresAt", user.getPremiumExpiresAt()));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/premium/transactions/{id}/reject")
    public ResponseEntity<?> rejectPremiumTransaction(@PathVariable Long id, @RequestBody(required = false) java.util.Map<String, Object> req) {
        return premiumTransactionRepository.findById(id).map(tx -> {
            tx.setStatus("rejected");
            tx.setNote(req != null && req.get("note") != null ? req.get("note").toString() : "Rejected by admin");
            tx.setReviewedAt(java.time.LocalDateTime.now());
            premiumTransactionRepository.save(tx);
            User user = tx.getUser();
            if (tx.getTier() != null && tx.getTier().equals(user.getPendingTier())) {
                user.setPendingTier(null);
                userRepository.save(user);
            }
            return ResponseEntity.ok(java.util.Map.of("success", true));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/premium/stats")
    public ResponseEntity<?> getPremiumStats() {
        java.util.List<com.smm.panel.entity.PremiumTransaction> all = premiumTransactionRepository.findAll();
        java.math.BigDecimal revenue = all.stream()
                .filter(tx -> "paid".equalsIgnoreCase(tx.getStatus()))
                .map(tx -> tx.getAmount() == null ? java.math.BigDecimal.ZERO : tx.getAmount())
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        long paidCount = all.stream().filter(tx -> "paid".equalsIgnoreCase(tx.getStatus())).count();
        long pendingCount = all.stream().filter(tx -> "pending".equalsIgnoreCase(tx.getStatus())).count();
        long proUsers = userRepository.findAll().stream().filter(u -> "pro".equalsIgnoreCase(u.getTier())).count();
        long enterpriseUsers = userRepository.findAll().stream().filter(u -> "enterprise".equalsIgnoreCase(u.getTier())).count();
        return ResponseEntity.ok(java.util.Map.of(
                "revenue", revenue,
                "paidTransactions", paidCount,
                "pendingTransactions", pendingCount,
                "proUsers", proUsers,
                "enterpriseUsers", enterpriseUsers
        ));
    }

    // --- SMM PROVIDER MANAGEMENT ---

    @GetMapping("/providers")
    public ResponseEntity<org.springframework.data.domain.Page<SmmProvider>> getAllProviders(org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(smmProviderRepository.findAll(pageable));
    }

    @PostMapping("/providers")
    public ResponseEntity<SmmProvider> addProvider(@RequestBody SmmProvider provider) {
        return ResponseEntity.ok(smmProviderRepository.save(provider));
    }

    @PutMapping("/providers/{id}")
    public ResponseEntity<SmmProvider> updateProvider(@PathVariable Long id, @RequestBody SmmProvider providerDetails) {
        return smmProviderRepository.findById(id).map(provider -> {
            provider.setName(providerDetails.getName());
            provider.setApiUrl(providerDetails.getApiUrl());
            if (providerDetails.getApiKey() != null && !providerDetails.getApiKey().trim().isEmpty() && !providerDetails.getApiKey().equals("••••••••••••••••")) {
                provider.setApiKey(providerDetails.getApiKey().trim());
            }
            provider.setActive(providerDetails.isActive());
            return ResponseEntity.ok(smmProviderRepository.save(provider));
        }).orElse(ResponseEntity.notFound().build());
    }

    @org.springframework.transaction.annotation.Transactional
    @DeleteMapping("/providers/{id}")
    public ResponseEntity<?> deleteProvider(@PathVariable Long id) {
        if (!smmProviderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        smmProviderRepository.findById(id).ifPresent(p -> {
            orderRepository.setProviderToNullForProvider(p);
            serviceRepository.deleteByProvider(p);
            smmProviderRepository.deleteById(id);
        });
        return ResponseEntity.ok().build();
    }

    @GetMapping("/providers/{id}/balance")
    public ResponseEntity<?> getProviderBalance(@PathVariable Long id) {
        return smmProviderRepository.findById(id).map(provider -> {
            try {
                org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
                org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                headers.setContentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED);
                
                org.springframework.util.MultiValueMap<String, String> map = new org.springframework.util.LinkedMultiValueMap<>();
                map.add("key", provider.getApiKey());
                map.add("action", "balance");
                
                org.springframework.http.HttpEntity<org.springframework.util.MultiValueMap<String, String>> request = new org.springframework.http.HttpEntity<>(map, headers);
                String responseStr = restTemplate.postForObject(provider.getApiUrl().trim(), request, String.class);
                
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                java.util.Map<String, Object> response = mapper.readValue(responseStr, new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, Object>>(){});
                
                if (response.containsKey("balance")) {
                    return ResponseEntity.ok(response);
                } else if (response.containsKey("error")) {
                    return ResponseEntity.badRequest().body(java.util.Map.of("error", response.get("error")));
                }
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Invalid response from provider"));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(java.util.Map.of("error", "Error connecting to provider: " + e.getMessage()));
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    // --- SYSTEM CONFIG MANAGEMENT ---

    @GetMapping("/configs")
    public ResponseEntity<?> getConfigs() {
        java.util.Map<String, String> configsMap = new java.util.HashMap<>();
        configService.getAllConfigs().forEach(c -> configsMap.put(c.getKey(), c.getValue()));
        return ResponseEntity.ok(configsMap);
    }

    @PutMapping("/configs")
    public ResponseEntity<?> updateConfigs(@RequestBody java.util.Map<String, String> payload) {
        payload.forEach((key, value) -> configService.updateConfig(key, value));
        return ResponseEntity.ok().build();
    }

    // --- SERVICE MANAGEMENT ---

    @PostMapping("/services/sync")
    public ResponseEntity<?> forceSyncServices() {
        smmSyncService.syncAllServices();
        return ResponseEntity.ok(java.util.Map.of("message", "Sync triggered successfully"));
    }

    @DeleteMapping("/system/notifications/clear")
    public ResponseEntity<?> clearNotifications() {
        notificationRepo.deleteAll();
        return ResponseEntity.ok(java.util.Map.of("message", "Đã xóa toàn bộ thông báo cũ"));
    }

    @GetMapping("/services/networks")
    public ResponseEntity<java.util.List<String>> getNetworks() {
        return ResponseEntity.ok(serviceRepository.findDistinctNetworks());
    }

    @GetMapping("/services/categories")
    public ResponseEntity<java.util.List<String>> getCategories(@RequestParam String network) {
        return ResponseEntity.ok(serviceRepository.findDistinctCategoriesByNetwork(network));
    }

    @GetMapping("/services")
    public ResponseEntity<org.springframework.data.domain.Page<com.smm.panel.entity.Service>> getServices(
            @RequestParam(required = false) String network,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            org.springframework.data.domain.Pageable pageable) {
        
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(serviceRepository.findByProviderIsActiveTrueAndNameContainingIgnoreCase(search, pageable));
        } else if (network != null && !network.isEmpty() && category != null && !category.isEmpty()) {
            return ResponseEntity.ok(serviceRepository.findByProviderIsActiveTrueAndNetworkAndCategoryContainingIgnoreCase(network, category, pageable));
        } else if (network != null && !network.isEmpty()) {
            return ResponseEntity.ok(serviceRepository.findByProviderIsActiveTrueAndNetworkContainingIgnoreCase(network, pageable));
        } else if (category != null && !category.isEmpty()) {
            return ResponseEntity.ok(serviceRepository.findByProviderIsActiveTrueAndCategoryContainingIgnoreCase(category, pageable));
        }
        return ResponseEntity.ok(serviceRepository.findByProviderIsActiveTrue(pageable));
    }

    @PutMapping("/services/{id}")
    public ResponseEntity<com.smm.panel.entity.Service> updateService(@PathVariable Long id, @RequestBody com.smm.panel.entity.Service serviceDetails) {
        return serviceRepository.findById(id).map(service -> {
            service.setName(serviceDetails.getName());
            service.setCategory(serviceDetails.getCategory());
            service.setSellRate(serviceDetails.getSellRate());
            service.setActive(serviceDetails.isActive());
            return ResponseEntity.ok(serviceRepository.save(service));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/services/bulk-update")
    public ResponseEntity<?> bulkUpdateServices(@RequestBody java.util.Map<String, Object> req, @org.springframework.beans.factory.annotation.Autowired com.smm.panel.repository.ActivityLogRepository logRepo) {
        try {
            java.util.List<Integer> ids = (java.util.List<Integer>) req.get("ids");
            String action = (String) req.get("action");
            
            java.util.List<Long> longIds = ids.stream().map(Integer::longValue).collect(java.util.stream.Collectors.toList());
            java.util.List<com.smm.panel.entity.Service> services = serviceRepository.findAllById(longIds);
            
            for (com.smm.panel.entity.Service s : services) {
                if ("ENABLE".equals(action)) s.setActive(true);
                else if ("DISABLE".equals(action)) s.setActive(false);
            }
            serviceRepository.saveAll(services);

            com.smm.panel.entity.ActivityLog log = new com.smm.panel.entity.ActivityLog();
            log.setAction("BULK_" + action + "_SERVICES");
            log.setDetails("Cập nhật " + services.size() + " dịch vụ");
            log.setUsername("ADMIN");
            logRepo.save(log);

            return ResponseEntity.ok(java.util.Map.of("success", true, "message", "Cập nhật " + services.size() + " dịch vụ thành công"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
