package com.smm.panel.service;

import com.smm.panel.entity.LicenseKey;
import com.smm.panel.entity.LicenseMachine;
import com.smm.panel.entity.SoftwareTool;
import com.smm.panel.entity.Transaction;
import com.smm.panel.entity.User;
import com.smm.panel.entity.Wallet;
import com.smm.panel.repository.LicenseKeyRepository;
import com.smm.panel.repository.LicenseMachineRepository;
import com.smm.panel.repository.SoftwareToolRepository;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SoftwareToolService {

    private final SoftwareToolRepository toolRepository;
    private final LicenseKeyRepository keyRepository;
    private final LicenseMachineRepository machineRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public LicenseKey buyLicenseKey(User user, Long toolId) {
        SoftwareTool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new RuntimeException("Tool không tồn tại"));

        if (!tool.isActive()) {
            throw new RuntimeException("Tool đang tạm khóa");
        }

        // Use pessimistic locking to grab 1 available key
        List<LicenseKey> availableKeys = keyRepository.findAvailableKeysForUpdate(tool, PageRequest.of(0, 1));
        if (availableKeys.isEmpty()) {
            throw new RuntimeException("Đã hết Key cho Tool này, vui lòng liên hệ Admin");
        }

        LicenseKey keyToSell = availableKeys.get(0);

        // Deduct money with pessimistic locking on wallet
        Wallet wallet = walletRepository.findByIdForUpdate(user.getWallet().getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy ví"));

        if (wallet.getBalance().compareTo(tool.getPrice()) < 0) {
            throw new RuntimeException("Số dư không đủ. Vui lòng nạp thêm tiền.");
        }

        wallet.setBalance(wallet.getBalance().subtract(tool.getPrice()));
        walletRepository.save(wallet);

        // Record transaction
        Transaction tx = new Transaction();
        tx.setWallet(wallet);
        tx.setAmount(tool.getPrice().negate());
        tx.setType("BUY_TOOL_KEY");
        tx.setDescription("Mua Key cho Tool: " + tool.getName());
        tx.setBalanceAfter(wallet.getBalance());
        transactionRepository.save(tx);

        // Assign key to user
        keyToSell.setStatus("SOLD");
        keyToSell.setUser(user);
        keyToSell.setPurchasedAt(LocalDateTime.now());
        keyToSell.setExpiresAt(LocalDateTime.now().plusDays(keyToSell.getDurationDays()));
        
        return keyRepository.save(keyToSell);
    }

    @Transactional
    public void generateKeys(Long toolId, int quantity, int durationDays, int maxMachines) {
        SoftwareTool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new RuntimeException("Tool không tồn tại"));

        for (int i = 0; i < quantity; i++) {
            LicenseKey key = new LicenseKey();
            key.setTool(tool);
            key.setKeyString("TOOL-" + UUID.randomUUID().toString().toUpperCase());
            key.setStatus("AVAILABLE");
            key.setDurationDays(durationDays);
            key.setMaxMachines(maxMachines);
            keyRepository.save(key);
        }
    }

    @Transactional
    public void resetHwid(Long keyId) {
        LicenseKey key = keyRepository.findById(keyId)
                .orElseThrow(() -> new RuntimeException("Key không tồn tại"));
        machineRepository.deleteByLicenseKey(key);
    }

    @Transactional
    public boolean verifyKey(String keyString, String hwid) {
        return verifyKey(keyString, hwid, false, null);
    }

    @Transactional
    public boolean verifyKey(String keyString, String hwid, boolean isSimulation, java.util.List<String> simulatedHwids) {
        LicenseKey key = keyRepository.findByKeyString(keyString)
                .orElseThrow(() -> new RuntimeException("Key không hợp lệ"));

        if (!"SOLD".equals(key.getStatus())) {
            throw new RuntimeException("Key chưa được kích hoạt hoặc bị khóa");
        }

        if (key.getExpiresAt() != null && key.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Key đã hết hạn");
        }

        // Check if HWID is already registered
        boolean isRegistered;
        if (isSimulation) {
            isRegistered = simulatedHwids != null && simulatedHwids.contains(hwid);
        } else {
            isRegistered = machineRepository.findByLicenseKeyAndHwid(key, hwid).isPresent();
        }
        
        if (isRegistered) {
            return true; // Already registered, valid
        }

        // New HWID, check limit
        long currentMachines;
        if (isSimulation) {
            currentMachines = simulatedHwids != null ? simulatedHwids.size() : 0;
        } else {
            currentMachines = machineRepository.countByLicenseKey(key);
        }

        if (currentMachines >= key.getMaxMachines()) {
            throw new RuntimeException("Key đã đạt giới hạn thiết bị (" + key.getMaxMachines() + " máy)");
        }

        // Register new HWID (skip if simulation)
        if (!isSimulation) {
            LicenseMachine newMachine = new LicenseMachine();
            newMachine.setLicenseKey(key);
            newMachine.setHwid(hwid);
            machineRepository.save(newMachine);
        }

        return true;
    }

    @Transactional(readOnly = true)
    public java.util.Map<String, Object> checkKeyStatus(String keyString, String hwid) {
        LicenseKey key = keyRepository.findByKeyString(keyString)
                .orElseThrow(() -> new RuntimeException("Key không tồn tại"));

        java.util.Map<String, Object> info = new java.util.HashMap<>();
        info.put("status", key.getStatus());
        info.put("expiresAt", key.getExpiresAt());
        info.put("maxMachines", key.getMaxMachines());
        
        long currentMachines = machineRepository.countByLicenseKey(key);
        info.put("currentMachines", currentMachines);

        if (key.getExpiresAt() != null) {
            long remainingMinutes = java.time.Duration.between(LocalDateTime.now(), key.getExpiresAt()).toMinutes();
            info.put("remainingMinutes", remainingMinutes > 0 ? remainingMinutes : 0);
            info.put("isExpired", remainingMinutes <= 0);
        } else {
            info.put("remainingMinutes", 0);
            info.put("isExpired", false);
        }

        boolean hwidRegistered = machineRepository.findByLicenseKeyAndHwid(key, hwid).isPresent();
        info.put("hwidRegistered", hwidRegistered);

        return info;
    }

    @Transactional(readOnly = true)
    public LicenseKey getLicenseKey(String keyString) {
        return keyRepository.findByKeyString(keyString).orElse(null);
    }

    @Transactional(readOnly = true)
    public java.util.Optional<SoftwareTool> getToolBySlug(String slug) {
        return toolRepository.findBySlug(slug);
    }
}
