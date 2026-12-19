package com.smm.panel.controller;

import com.smm.panel.entity.User;
import com.smm.panel.repository.UserRepository;
import com.smm.panel.service.SmmOrderService;
import com.smm.panel.service.SystemConfigService;
import com.smm.panel.service.TelegramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v2")
@RequiredArgsConstructor
@Tag(name = "SMM API v2", description = "Standard SMM API for resellers and automated platforms")
public class SmmApiController {

    private final UserRepository userRepository;
    private final com.smm.panel.repository.ServiceRepository serviceRepository;
    private final SmmOrderService smmOrderService;
    private final com.smm.panel.repository.NetworkRepository networkRepository;
    private final com.smm.panel.repository.CategoryRepository categoryRepository;
    private final SystemConfigService configService;
    private final TelegramService telegramService;

    private User getAuthenticatedUser(String key) {
        if (key != null && !key.trim().isEmpty()) {
            return userRepository.findByApiKey(key.trim()).orElse(null);
        } else {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
                return null;
            }

            String username;
            Object principal = authentication.getPrincipal();
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else {
                username = principal.toString();
            }
            return userRepository.findByUsername(username).orElse(null);
        }
    }

    private ResponseEntity<?> checkUser(User user) {
        if (user == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid API key or user not found"));
        }
        if (!user.isActive()) {
            return ResponseEntity.status(403).body(Map.of("error", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Admin."));
        }
        return null;
    }

    @Operation(summary = "Service List", description = "Lấy danh sách dịch vụ")
    @PostMapping(params = "action=services", consumes = {"application/x-www-form-urlencoded", "application/json"})
    public ResponseEntity<?> getServices(
            @Parameter(description = "Your API key") @RequestParam(required = false) String key,
            @Parameter(description = "Action name", example = "services") @RequestParam String action) {

        User user = getAuthenticatedUser(key);
        ResponseEntity<?> userCheck = checkUser(user);
        if (userCheck != null) return userCheck;

        List<com.smm.panel.entity.Service> dbServices = serviceRepository.findByProviderIsActiveTrueAndActiveTrue();
        List<Map<String, Object>> services = new java.util.ArrayList<>();
        
        List<com.smm.panel.entity.Network> networks = networkRepository.findAll();
        Map<String, com.smm.panel.entity.Network> netMap = new HashMap<>();
        for(com.smm.panel.entity.Network n : networks) {
            netMap.put(n.getName(), n);
        }
        
        List<com.smm.panel.entity.Category> categories = categoryRepository.findAll();
        Map<String, com.smm.panel.entity.Category> catMap = new HashMap<>();
        for(com.smm.panel.entity.Category c : categories) {
            catMap.put(c.getName(), c);
        }
        
        for (com.smm.panel.entity.Service s : dbServices) {
            com.smm.panel.entity.Category cat = catMap.get(s.getCategory());
            if (cat != null && !cat.isActive()) continue;
            
            String rate;
            if (key != null && !key.trim().isEmpty()) {
                BigDecimal usdRate = configService.getUsdToVndRate();
                rate = s.getSellRate().divide(usdRate, 4, java.math.RoundingMode.HALF_UP).toString();
            } else {
                rate = s.getSellRate().toString();
            }

            com.smm.panel.entity.Network nw = netMap.get(s.getNetwork());
            Map<String, Object> svcMap = createServiceMap(
                    s.getId().intValue(),
                    s.getName(),
                    s.getType() != null ? s.getType() : "Default",
                    s.getNetwork() + " | " + s.getCategory(),
                    rate,
                    s.getMinQuantity() != null ? s.getMinQuantity() : 0,
                    s.getMaxQuantity() != null ? s.getMaxQuantity() : 0,
                    s.isRefill()
            );
            
            svcMap.put("networkSort", nw != null ? nw.getSortOrder() : 0);
            svcMap.put("networkImage", nw != null && nw.getImageUrl() != null ? nw.getImageUrl() : "");
            svcMap.put("categorySort", cat != null ? cat.getSortOrder() : 0);
            
            services.add(svcMap);
        }
        return ResponseEntity.ok(services);
    }

    @Operation(summary = "Add Order", description = "Tạo một đơn hàng mới")
    @PostMapping(params = "action=add", consumes = {"application/x-www-form-urlencoded", "application/json"})
    public ResponseEntity<?> addOrder(
            @Parameter(description = "Your API key") @RequestParam(required = false) String key,
            @Parameter(description = "Action name", example = "add") @RequestParam String action,
            @Parameter(description = "Service ID") @RequestParam String service,
            @Parameter(description = "Link to page") @RequestParam String link,
            @Parameter(description = "Needed quantity") @RequestParam(required = false) Integer quantity,
            @Parameter(description = "Comments for custom comments service") @RequestParam(required = false) String comments,
            @Parameter(description = "Reaction type") @RequestParam(required = false) String reaction) {

        User user = getAuthenticatedUser(key);
        ResponseEntity<?> userCheck = checkUser(user);
        if (userCheck != null) return userCheck;

        if (service == null || link == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing parameters"));
        }
        try {
            Long serviceId = Long.parseLong(service);
            Map<String, Object> result = smmOrderService.placeOrder(user, serviceId, link, quantity, comments, reaction);
            
            if (!result.containsKey("error")) {
                try {
                    java.math.BigDecimal charge = (java.math.BigDecimal) result.get("charge");
                    if (charge != null && charge.compareTo(new java.math.BigDecimal("10000")) > 0) {
                        telegramService.sendMessage("🚀 <b>Đơn Hàng Mới</b>\n" +
                                "👤 Username: " + user.getUsername() + "\n" +
                                "💎 ID Dịch vụ: " + serviceId + "\n" +
                                "🔗 Link: " + link + "\n" +
                                "💰 Trị giá: " + String.format("%,d", charge.longValue()) + " VNĐ");
                    }
                } catch (Exception e) {}
            }

            if (result.containsKey("error")) {
                return ResponseEntity.badRequest().body(result);
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid service ID"));
        }
    }

    @Operation(summary = "Order Status", description = "Kiểm tra trạng thái đơn hàng (đơn lẻ hoặc nhiều đơn cách nhau bằng dấu phẩy)")
    @RequestMapping(method = {RequestMethod.GET, RequestMethod.POST}, params = "action=status")
    public ResponseEntity<?> orderStatus(
            @Parameter(description = "Your API key") @RequestParam(required = false) String key,
            @Parameter(description = "Action name", example = "status") @RequestParam String action,
            @Parameter(description = "Order ID") @RequestParam(required = false) String order,
            @Parameter(description = "Multiple Order IDs separated by comma") @RequestParam(required = false) String orders) {

        User user = getAuthenticatedUser(key);
        ResponseEntity<?> userCheck = checkUser(user);
        if (userCheck != null) return userCheck;

        if (order != null) {
            try {
                Long orderId = Long.parseLong(order);
                Map<String, Object> result = smmOrderService.checkStatus(user, orderId);
                if (result.containsKey("error")) {
                    return ResponseEntity.badRequest().body(result);
                }
                
                // Convert charge to USD if it's an external API request
                if (key != null && !key.trim().isEmpty() && result.containsKey("charge")) {
                    try {
                        BigDecimal usdRate = configService.getUsdToVndRate();
                        BigDecimal charge = new BigDecimal(result.get("charge").toString());
                        result.put("charge", charge.divide(usdRate, 4, java.math.RoundingMode.HALF_UP).toString());
                        result.put("currency", "USD");
                    } catch (Exception ignored) {}
                }
                
                return ResponseEntity.ok(result);
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid order ID"));
            }
        } else if (orders != null) {
            String[] orderIdsArray = orders.split(",");
            Map<String, Object> result = new HashMap<>();
            for (String orderIdStr : orderIdsArray) {
                try {
                    Long orderId = Long.parseLong(orderIdStr.trim());
                    Map<String, Object> singleResult = smmOrderService.checkStatus(user, orderId);
                    
                    if (singleResult.containsKey("error")) {
                        result.put(orderIdStr.trim(), Map.of("error", singleResult.get("error")));
                    } else {
                        // Convert charge to USD if it's an external API request
                        if (key != null && !key.trim().isEmpty() && singleResult.containsKey("charge")) {
                            try {
                                BigDecimal usdRate = configService.getUsdToVndRate();
                                BigDecimal charge = new BigDecimal(singleResult.get("charge").toString());
                                singleResult.put("charge", charge.divide(usdRate, 4, java.math.RoundingMode.HALF_UP).toString());
                                singleResult.put("currency", "USD");
                            } catch (Exception ignored) {}
                        }
                        result.put(orderIdStr.trim(), singleResult);
                    }
                } catch (Exception e) {
                    result.put(orderIdStr.trim(), Map.of("error", "Invalid order ID"));
                }
            }
            return ResponseEntity.ok(result);
        }

        return ResponseEntity.badRequest().body(Map.of("error", "Missing order ID"));
    }

    @Operation(summary = "User balance", description = "Kiểm tra số dư tài khoản")
    @PostMapping(params = "action=balance", consumes = {"application/x-www-form-urlencoded", "application/json"})
    public ResponseEntity<?> userBalance(
            @Parameter(description = "Your API key") @RequestParam(required = false) String key,
            @Parameter(description = "Action name", example = "balance") @RequestParam String action) {

        User user = getAuthenticatedUser(key);
        ResponseEntity<?> userCheck = checkUser(user);
        if (userCheck != null) return userCheck;

        if (key != null && !key.trim().isEmpty()) {
            BigDecimal usdRate = configService.getUsdToVndRate();
            String balanceInUsd = user.getWallet().getBalance().divide(usdRate, 4, java.math.RoundingMode.HALF_UP).toString();
            return ResponseEntity.ok(Map.of(
                    "balance", balanceInUsd,
                    "currency", "USD"
            ));
        } else {
            return ResponseEntity.ok(Map.of(
                    "balance", user.getWallet().getBalance().toString(),
                    "currency", user.getWallet().getCurrency()
            ));
        }
    }

    @Operation(summary = "Create refill", description = "Tạo yêu cầu bảo hành (refill)")
    @PostMapping(params = "action=refill", consumes = {"application/x-www-form-urlencoded", "application/json"})
    public ResponseEntity<?> createRefill(
            @Parameter(description = "Your API key") @RequestParam(required = false) String key,
            @Parameter(description = "Action name", example = "refill") @RequestParam String action,
            @Parameter(description = "Order ID") @RequestParam(required = false) String order,
            @Parameter(description = "Multiple Order IDs") @RequestParam(required = false) String orders) {
        return ResponseEntity.badRequest().body(Map.of("error", "Refill feature is currently under development"));
    }

    @Operation(summary = "Get refill status", description = "Kiểm tra trạng thái bảo hành")
    @PostMapping(params = "action=refill_status", consumes = {"application/x-www-form-urlencoded", "application/json"})
    public ResponseEntity<?> refillStatus(
            @Parameter(description = "Your API key") @RequestParam(required = false) String key,
            @Parameter(description = "Action name", example = "refill_status") @RequestParam String action,
            @Parameter(description = "Refill ID") @RequestParam(required = false) String refill,
            @Parameter(description = "Multiple Refill IDs") @RequestParam(required = false) String refills) {
        return ResponseEntity.badRequest().body(Map.of("error", "Refill feature is currently under development"));
    }

    @Operation(summary = "Create cancel", description = "Hủy đơn hàng")
    @PostMapping(params = "action=cancel", consumes = {"application/x-www-form-urlencoded", "application/json"})
    public ResponseEntity<?> cancelOrder(
            @Parameter(description = "Your API key") @RequestParam(required = false) String key,
            @Parameter(description = "Action name", example = "cancel") @RequestParam String action,
            @Parameter(description = "Multiple Order IDs") @RequestParam(required = false) String orders) {
        return ResponseEntity.badRequest().body(Map.of("error", "Cancel feature is currently under development"));
    }

    @io.swagger.v3.oas.annotations.Hidden
    @PostMapping(consumes = {"application/x-www-form-urlencoded", "application/json"})
    public ResponseEntity<?> fallback(@RequestParam(required = false) String action) {
        return ResponseEntity.badRequest().body(Map.of("error", "Invalid action"));
    }

    private Map<String, Object> createServiceMap(int id, String name, String type, String category, String rate, int min, int max, boolean refill) {
        Map<String, Object> map = new HashMap<>();
        map.put("service", id);
        map.put("name", name);
        map.put("type", type);
        map.put("category", category);
        map.put("rate", rate);
        map.put("min", String.valueOf(min));
        map.put("max", String.valueOf(max));
        map.put("refill", refill);
        return map;
    }
}

