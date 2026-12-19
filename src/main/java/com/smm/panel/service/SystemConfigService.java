package com.smm.panel.service;

import com.smm.panel.entity.SystemConfig;
import com.smm.panel.repository.SystemConfigRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SystemConfigService {

    private final SystemConfigRepository repository;

    @PostConstruct
    public void init() {
        if (!repository.existsById("USD_TO_VND_RATE")) {
            SystemConfig usdRate = new SystemConfig();
            usdRate.setKey("USD_TO_VND_RATE");
            usdRate.setValue("25500");
            repository.save(usdRate);
        }
        if (!repository.existsById("PROFIT_PERCENTAGE")) {
            SystemConfig profit = new SystemConfig();
            profit.setKey("PROFIT_PERCENTAGE");
            profit.setValue("20");
            repository.save(profit);
        }
        if (!repository.existsById("AFFILIATE_TIERS")) {
            SystemConfig tiers = new SystemConfig();
            tiers.setKey("AFFILIATE_TIERS");
            // Default: 0-4: 2%, 5-24: 5%, 25-99: 7%, 100+: 10%
            tiers.setValue("[{\"min\":100,\"pct\":10},{\"min\":25,\"pct\":7},{\"min\":5,\"pct\":5},{\"min\":0,\"pct\":2}]");
            repository.save(tiers);
        }
    }

    public BigDecimal getUsdToVndRate() {
        return repository.findById("USD_TO_VND_RATE")
                .map(c -> new BigDecimal(c.getValue()))
                .orElse(new BigDecimal("25500"));
    }

    public BigDecimal getProfitPercentage() {
        return repository.findById("PROFIT_PERCENTAGE")
                .map(c -> new BigDecimal(c.getValue()))
                .orElse(new BigDecimal("20"));
    }

    public String getConfig(String key, String defaultValue) {
        return repository.findById(key)
                .map(SystemConfig::getValue)
                .orElse(defaultValue);
    }

    public void updateConfig(String key, String value) {
        SystemConfig config = repository.findById(key).orElse(new SystemConfig());
        config.setKey(key);
        config.setValue(value);
        repository.save(config);
    }

    public java.util.List<SystemConfig> getAllConfigs() {
        return repository.findAll();
    }

    public BigDecimal getAffiliateCommissionPercent(long totalInvites) {
        String json = getConfig("AFFILIATE_TIERS", "[{\"min\":100,\"pct\":10},{\"min\":25,\"pct\":7},{\"min\":5,\"pct\":5},{\"min\":0,\"pct\":2}]");
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(json);
            if (root.isArray()) {
                // Assuming tiers are sorted descending by 'min' in the JSON, or we can just iterate and find the first match
                // Let's sort it in code to be safe
                java.util.List<com.fasterxml.jackson.databind.JsonNode> nodes = new java.util.ArrayList<>();
                for (com.fasterxml.jackson.databind.JsonNode node : root) nodes.add(node);
                nodes.sort((a, b) -> Integer.compare(b.get("min").asInt(), a.get("min").asInt())); // Descending

                for (com.fasterxml.jackson.databind.JsonNode node : nodes) {
                    if (totalInvites >= node.get("min").asLong()) {
                        return new BigDecimal(node.get("pct").asText()).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new BigDecimal("0.02"); // fallback 2%
    }
}
