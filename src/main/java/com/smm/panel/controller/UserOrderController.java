package com.smm.panel.controller;

import com.smm.panel.entity.Order;
import com.smm.panel.entity.User;
import com.smm.panel.repository.OrderRepository;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.service.TelegramService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user/orders")
@RequiredArgsConstructor
public class UserOrderController {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final TelegramService telegramService;
    private final com.smm.panel.repository.ServiceRepository serviceRepository;
    private final com.smm.panel.repository.WalletRepository walletRepository;
    private final com.smm.panel.repository.TransactionRepository transactionRepository;
    private final com.smm.panel.service.SmmOrderService smmOrderService;

    @GetMapping
    public ResponseEntity<?> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String category) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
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
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders;
        
        if (category != null && !category.trim().isEmpty()) {
            if ("⭐ Danh sách yêu thích".equals(category)) {
                java.util.List<Long> serviceIds = new java.util.ArrayList<>(user.getFavoriteServices());
                if (serviceIds.isEmpty()) {
                    orders = org.springframework.data.domain.Page.empty(pageable);
                } else {
                    orders = orderRepository.findByUserAndServiceIdIn(user, serviceIds, pageable);
                }
            } else {
                String actualCategory = category.contains(" | ") ? category.substring(category.indexOf(" | ") + 3) : category;
                java.util.List<com.smm.panel.entity.Service> catServices = serviceRepository.findByCategory(actualCategory);
                java.util.List<Long> serviceIds = catServices.stream().map(com.smm.panel.entity.Service::getId).collect(java.util.stream.Collectors.toList());
                if (serviceIds.isEmpty()) {
                    orders = org.springframework.data.domain.Page.empty(pageable);
                } else {
                    orders = orderRepository.findByUserAndServiceIdIn(user, serviceIds, pageable);
                }
            }
        } else {
            orders = orderRepository.findByUser(user, pageable);
        }
        
        Page<Map<String, Object>> dtoPage = orders.map(order -> {
            com.smm.panel.entity.Service svc = serviceRepository.findById(order.getServiceId()).orElse(null);
            return Map.of(
                "id", order.getId(),
                "link", order.getLink(),
                "quantity", order.getQuantity(),
                "chargeAmount", order.getCharge(),
                "status", order.getStatus(),
                "remains", order.getRemains() != null ? order.getRemains() : 0,
                "createdAt", order.getCreatedAt(),
                "service", svc != null ? Map.of("name", svc.getName(), "network", svc.getNetwork()) : Map.of("name", "Dịch vụ đã xóa", "network", "N/A")
            );
        });
        
        return ResponseEntity.ok(dtoPage);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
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

        try {
            Map<String, Object> result = smmOrderService.cancelOrder(user, id);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
