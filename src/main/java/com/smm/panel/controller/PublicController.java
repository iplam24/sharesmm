package com.smm.panel.controller;

import com.smm.panel.service.SystemConfigService;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.UserRankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {

    private final SystemConfigService configService;
    private final UserRankRepository userRankRepository;
    private final TransactionRepository transactionRepository;

    @GetMapping("/configs")
    public ResponseEntity<?> getPublicConfigs() {
        Map<String, String> configsMap = new HashMap<>();
        configService.getAllConfigs().forEach(c -> {
            // Only expose non-sensitive configs
            if (c.getKey().equals("MAINTENANCE_MODE") || 
                c.getKey().equals("ALLOW_REGISTRATION") ||
                c.getKey().equals("ENABLE_CAPTCHA") ||
                c.getKey().equals("THEME_COLOR") ||
                c.getKey().equals("CUSTOM_JS") ||
                c.getKey().equals("MARQUEE_TEXT") ||
                c.getKey().equals("POPUP_CONTENT") ||
                c.getKey().equals("SITE_NAME") ||
                c.getKey().equals("SITE_LOGO") ||
                c.getKey().equals("SITE_FAVICON") ||
                c.getKey().equals("CONTACT_EMAIL") ||
                c.getKey().equals("CONTACT_PHONE") ||
                c.getKey().equals("CONTACT_FACEBOOK") ||
                c.getKey().equals("CONTACT_TELEGRAM") ||
                c.getKey().equals("CONTACT_ZALO") ||
                c.getKey().equals("SEO_TITLE") ||
                c.getKey().equals("SEO_DESCRIPTION") ||
                c.getKey().equals("SEO_KEYWORDS") ||
                c.getKey().equals("HOME_NOTICE_PINNED") ||
                c.getKey().equals("HOME_NOTICE_RECENT")) {
                configsMap.put(c.getKey(), c.getValue());
            }
        });
        return ResponseEntity.ok(configsMap);
    }

    @GetMapping("/ranks")
    public ResponseEntity<?> getPublicRanks() {
        return ResponseEntity.ok(userRankRepository.findAllByOrderByMinDepositDesc());
    }

    @GetMapping("/top-deposits-monthly")
    public ResponseEntity<?> getPublicTopDepositsMonthly(
        @RequestParam(required = false) Integer year,
        @RequestParam(required = false) Integer month,
        @RequestParam(defaultValue = "10") Integer limit
    ) {
        int safeLimit = (limit == null || limit <= 0) ? 10 : Math.min(limit, 30);
        LocalDate now = LocalDate.now();
        int safeYear = (year == null || year < 2000 || year > 2100) ? now.getYear() : year;
        int safeMonth = (month == null || month < 1 || month > 12) ? now.getMonthValue() : month;

        YearMonth targetMonth = YearMonth.of(safeYear, safeMonth);
        LocalDateTime startAt = targetMonth.atDay(1).atStartOfDay();
        LocalDateTime endAt = targetMonth.plusMonths(1).atDay(1).atStartOfDay();

        List<TransactionRepository.TopDepositSummary> rows = transactionRepository.findTopDepositorsByDateRange(
            Set.of("DEPOSIT", "ADMIN_DEPOSIT"),
            startAt,
            endAt,
            org.springframework.data.domain.PageRequest.of(0, safeLimit)
        );

        BigDecimal monthTotalDeposit = rows.stream()
            .map(TransactionRepository.TopDepositSummary::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Map<String, Object>> items = new ArrayList<>();
        int rank = 1;
        for (TransactionRepository.TopDepositSummary row : rows) {
            Map<String, Object> item = new HashMap<>();
            item.put("rank", rank++);
            item.put("username", maskUsername(row.getUsername()));
            item.put("totalAmount", row.getTotalAmount());
            item.put("transactionCount", row.getTransactionCount());
            items.add(item);
        }

        return ResponseEntity.ok(Map.of(
            "year", safeYear,
            "month", safeMonth,
            "limit", safeLimit,
            "monthTotalDeposit", monthTotalDeposit,
            "items", items
        ));
    }

    private String maskUsername(String username) {
        if (username == null || username.isBlank()) {
            return "User";
        }
        if (username.length() <= 2) {
            return username.charAt(0) + "*";
        }
        if (username.length() <= 4) {
            return username.substring(0, 1) + "**" + username.substring(username.length() - 1);
        }
        return username.substring(0, 2) + "***" + username.substring(username.length() - 2);
    }
}
