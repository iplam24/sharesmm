package com.smm.panel.controller;

import com.smm.panel.repository.OrderRepository;
import com.smm.panel.repository.ServiceRepository;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminDashboardController {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ServiceRepository serviceRepository;
    private final TransactionRepository transactionRepository;

    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalOrders = orderRepository.count();
        long activeServices = serviceRepository.countByProviderIsActiveTrueAndActiveTrue();
        
        BigDecimal totalRevenue = transactionRepository.calculateTotalDeposit(Set.of("DEPOSIT", "ADMIN_DEPOSIT"));
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        // Chart data: Last 7 days revenue (deposits)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(6).withHour(0).withMinute(0).withSecond(0);
        List<com.smm.panel.entity.Transaction> recentDeposits = transactionRepository.findDepositsSince(Set.of("DEPOSIT", "ADMIN_DEPOSIT"), sevenDaysAgo);

        Map<String, BigDecimal> revenueByDay = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            revenueByDay.put(date.format(formatter), BigDecimal.ZERO);
        }

        for (com.smm.panel.entity.Transaction tx : recentDeposits) {
            String day = tx.getCreatedAt().format(formatter);
            if (revenueByDay.containsKey(day)) {
                revenueByDay.put(day, revenueByDay.get(day).add(tx.getAmount() != null ? tx.getAmount() : BigDecimal.ZERO));
            }
        }

        List<String> chartLabels = new ArrayList<>();
        List<BigDecimal> chartData = new ArrayList<>();
        
        for (int i = 6; i >= 0; i--) {
            String day = LocalDate.now().minusDays(i).format(formatter);
            chartLabels.add(day);
            chartData.add(revenueByDay.get(day));
        }

        return ResponseEntity.ok(Map.of(
            "totalUsers", totalUsers,
            "totalOrders", totalOrders,
            "activeServices", activeServices,
            "totalRevenue", totalRevenue,
            "chartLabels", chartLabels,
            "chartData", chartData
        ));
    }

    @GetMapping("/top-deposits-monthly")
    public ResponseEntity<?> getTopDepositsMonthly(
        @org.springframework.web.bind.annotation.RequestParam(required = false) Integer year,
        @org.springframework.web.bind.annotation.RequestParam(required = false) Integer month,
        @org.springframework.web.bind.annotation.RequestParam(defaultValue = "10") Integer limit
    ) {
        int safeLimit = (limit == null || limit <= 0) ? 10 : Math.min(limit, 100);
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

        List<Map<String, Object>> items = rows.stream().map(row -> {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", row.getUserId());
            item.put("username", row.getUsername());
            item.put("totalAmount", row.getTotalAmount());
            item.put("transactionCount", row.getTransactionCount());
            return item;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
            "year", safeYear,
            "month", safeMonth,
            "limit", safeLimit,
            "monthTotalDeposit", monthTotalDeposit,
            "items", items
        ));
    }
}
