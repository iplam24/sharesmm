package com.smm.panel.service;

import com.smm.panel.entity.Order;
import com.smm.panel.entity.Service;
import com.smm.panel.entity.SmmProvider;
import com.smm.panel.entity.Transaction;
import com.smm.panel.entity.User;
import com.smm.panel.repository.OrderRepository;
import com.smm.panel.repository.ServiceRepository;
import com.smm.panel.repository.TransactionRepository;
import com.smm.panel.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SmmOrderService {

    private final ServiceRepository serviceRepository;
    private final OrderRepository orderRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final com.smm.panel.repository.CategoryRepository categoryRepository;
    private final com.smm.panel.repository.UserRepository userRepository;
    private final com.smm.panel.service.SystemConfigService configService;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public Map<String, Object> placeOrder(User user, Long serviceId, String link, Integer quantity, String comments, String reaction) {
        Optional<Service> serviceOpt = serviceRepository.findById(serviceId);
        if (serviceOpt.isEmpty()) {
            return Map.of("error", "Service not found");
        }
        
        Service service = serviceOpt.get();

        if (comments != null && !comments.isEmpty() && quantity == null) {
            quantity = comments.split("\\r?\\n").length;
        }

        if (quantity == null) {
            return Map.of("error", "Missing quantity");
        }
        
        // Kiểm tra Category có bị ẩn không
        com.smm.panel.entity.Category category = categoryRepository.findByName(service.getCategory()).orElse(null);
        if (category != null && !category.isActive()) {
            return Map.of("error", "Service is currently unavailable (Category is hidden)");
        }
        
        if (!service.isActive() || !service.getProvider().isActive()) {
            return Map.of("error", "Service is currently unavailable");
        }

        if (quantity < service.getMinQuantity() || quantity > service.getMaxQuantity()) {
            return Map.of("error", "Quantity out of bounds");
        }

        BigDecimal charge = service.getSellRate().multiply(new BigDecimal(quantity)).divide(new BigDecimal("1000"), 2, RoundingMode.HALF_UP);
        
        // Áp dụng giảm giá từ Cấp Bậc (UserRank)
        if (user.getRank() != null && user.getRank().getDiscountPercent() != null && user.getRank().getDiscountPercent().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountFactor = BigDecimal.ONE.subtract(user.getRank().getDiscountPercent().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
            charge = charge.multiply(discountFactor).setScale(2, RoundingMode.HALF_UP);
        }
        
        // Cập nhật lại Currency thành VND nếu chưa đúng
        if (!"VND".equals(user.getWallet().getCurrency())) {
            user.getWallet().setCurrency("VND");
        }

        // --- PESSIMISTIC LOCKING WALLET ---
        com.smm.panel.entity.Wallet lockedWallet = walletRepository.findByIdForUpdate(user.getWallet().getId())
            .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (lockedWallet.getBalance().compareTo(charge) < 0) {
            return Map.of("error", "Not enough funds");
        }

        // Deduct balance
        lockedWallet.setBalance(lockedWallet.getBalance().subtract(charge));
        walletRepository.save(lockedWallet);
        // Sync user's reference
        user.setWallet(lockedWallet);

        // Create Transaction
        Transaction tx = new Transaction();
        tx.setWallet(user.getWallet());
        tx.setAmount(charge.negate()); // Negative for deduction
        tx.setType("ORDER_PAYMENT");
        tx.setDescription("Payment for service ID: " + serviceId + ", qty: " + quantity);
        tx.setBalanceAfter(lockedWallet.getBalance());
        transactionRepository.save(tx);

        // Save Order as Pending locally
        Order order = new Order();
        order.setUser(user);
        order.setProvider(service.getProvider());
        order.setServiceId(serviceId);
        order.setLink(link);
        order.setQuantity(quantity);
        order.setCharge(charge);
        order.setStatus("Pending");
        order = orderRepository.save(order);

        // Affiliate logic removed (moved to deposit logic)

        // Forward to provider
        SmmProvider provider = service.getProvider();
        String apiUrl = provider.getApiUrl().trim();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.add("User-Agent", "Mozilla/5.0");

        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("key", provider.getApiKey());
        map.add("action", "add");
        map.add("service", service.getOriginalId());
        map.add("link", link);
        map.add("quantity", quantity.toString());
        if (comments != null && !comments.isEmpty()) map.add("comments", comments);
        if (reaction != null && !reaction.isEmpty()) map.add("reaction", reaction);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
        
        try {
            String responseStr = restTemplate.postForObject(apiUrl, request, String.class);
            Map<String, Object> response = objectMapper.readValue(responseStr, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>(){});
            
            if (response.containsKey("error")) {
                // Provider returned an error -> Rollback everything
                throw new RuntimeException("Provider Error: " + response.get("error"));
            }
            
            if (response.containsKey("order")) {
                order.setProviderOrderId(response.get("order").toString());
                orderRepository.save(order);
                return Map.of("order", order.getId());
            }
            
            throw new RuntimeException("Unknown response from provider: " + responseStr);
            
        } catch (Exception e) {
            // Rollback order and refund
            order.setStatus("Canceled");
            orderRepository.save(order);
            
            com.smm.panel.entity.Wallet lockedRefundWallet = walletRepository.findByIdForUpdate(user.getWallet().getId())
                .orElse(user.getWallet());
            lockedRefundWallet.setBalance(lockedRefundWallet.getBalance().add(charge));
            walletRepository.save(lockedRefundWallet);
            user.setWallet(lockedRefundWallet);
            
            String errorMsg = e.getMessage();
            if (e instanceof org.springframework.web.client.HttpStatusCodeException) {
                String responseBody = ((org.springframework.web.client.HttpStatusCodeException) e).getResponseBodyAsString();
                try {
                    Map<String, Object> errResp = objectMapper.readValue(responseBody, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>(){});
                    if (errResp.containsKey("error")) {
                        errorMsg = errResp.get("error").toString();
                    }
                } catch (Exception ex) {
                    errorMsg = "Lỗi từ hệ thống nhà cung cấp SMM";
                }
            } else if (e.getMessage() != null && e.getMessage().contains("Provider Error:")) {
                errorMsg = e.getMessage().replace("Provider Error: ", "").trim();
            } else {
                errorMsg = "Lỗi kết nối tới nhà cung cấp SMM";
            }
            
            Transaction refund = new Transaction();
            refund.setWallet(user.getWallet());
            refund.setAmount(charge);
            refund.setType("REFUND");
            refund.setDescription("Hoàn tiền đơn lỗi: " + errorMsg);
            refund.setBalanceAfter(lockedRefundWallet.getBalance());
            transactionRepository.save(refund);
            
            return Map.of("error", errorMsg);
        }
    }

    private String normalizeStatus(String status) {
        if (status == null) return "Pending";
        String s = status.trim().toLowerCase();
        if (s.equals("in progress") || s.equals("inprogress") || s.equals("in_progress")) return "In progress";
        if (s.equals("completed") || s.equals("complete")) return "Completed";
        if (s.equals("partial") || s.equals("partially")) return "Partial";
        if (s.equals("canceled") || s.equals("cancel") || s.equals("cancelled")) return "Canceled";
        if (s.equals("processing")) return "Processing";
        if (s.equals("pending")) return "Pending";
        
        if (s.length() > 0) {
            return s.substring(0, 1).toUpperCase() + s.substring(1);
        }
        return "Pending";
    }

    @Transactional
    public Map<String, Object> checkStatus(User user, Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty() || !orderOpt.get().getUser().getId().equals(user.getId())) {
            return Map.of("error", "Order not found");
        }
        
        Order order = orderOpt.get();
        if (order.getProviderOrderId() == null || order.getProvider() == null) {
            Map<String, Object> returnData = new HashMap<>();
            returnData.put("charge", order.getCharge() != null ? order.getCharge().toString() : "0");
            returnData.put("start_count", order.getStartCount() != null ? order.getStartCount().toString() : "0");
            returnData.put("status", normalizeStatus(order.getStatus()));
            returnData.put("remains", order.getRemains() != null ? order.getRemains().toString() : "0");
            returnData.put("currency", user.getWallet() != null && user.getWallet().getCurrency() != null ? user.getWallet().getCurrency() : "USD");
            return returnData;
        }

        SmmProvider provider = order.getProvider();

        String apiUrl = provider.getApiUrl().trim();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.add("User-Agent", "Mozilla/5.0");

        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("key", provider.getApiKey());
        map.add("action", "status");
        map.add("order", order.getProviderOrderId());

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(map, headers);
        
        try {
            String responseStr = restTemplate.postForObject(apiUrl, request, String.class);
            Map<String, Object> response = objectMapper.readValue(responseStr, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>(){});
            
            if (response.containsKey("error")) {
                return Map.of("error", response.get("error"));
            }
            
            // Update local order
            if (response.containsKey("status") && response.get("status") != null) {
                order.setStatus(normalizeStatus(response.get("status").toString()));
            }
            if (response.containsKey("start_count") && response.get("start_count") != null) {
                try {
                    order.setStartCount(Integer.parseInt(response.get("start_count").toString()));
                } catch (Exception ignored){}
            }
            if (response.containsKey("remains") && response.get("remains") != null) {
                try {
                    order.setRemains(Integer.parseInt(response.get("remains").toString()));
                } catch (Exception ignored){}
            }
            orderRepository.save(order);
            
            // Return to user mapped data
            Map<String, Object> returnData = new HashMap<>();
            returnData.put("charge", order.getCharge().toString());
            returnData.put("start_count", order.getStartCount() != null ? order.getStartCount().toString() : "0");
            returnData.put("status", normalizeStatus(order.getStatus()));
            returnData.put("remains", order.getRemains() != null ? order.getRemains().toString() : "0");
            returnData.put("currency", user.getWallet().getCurrency());
            return returnData;
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Provider status check error: " + e.getMessage());
            Map<String, Object> returnData = new HashMap<>();
            returnData.put("charge", order.getCharge() != null ? order.getCharge().toString() : "0");
            returnData.put("start_count", order.getStartCount() != null ? order.getStartCount().toString() : "0");
            returnData.put("status", order.getStatus() != null ? order.getStatus() : "Pending");
            returnData.put("remains", order.getRemains() != null ? order.getRemains().toString() : "0");
            returnData.put("currency", user.getWallet() != null && user.getWallet().getCurrency() != null ? user.getWallet().getCurrency() : "USD");
            return returnData;
        }
    }

    @Transactional
    public Map<String, Object> cancelOrder(User user, Long orderId) {
        Order lockedOrder = orderRepository.findByIdForUpdate(orderId).orElse(null);
        if (lockedOrder == null || !lockedOrder.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Order not found or access denied");
        }

        if (!"Pending".equalsIgnoreCase(lockedOrder.getStatus()) && !"In progress".equalsIgnoreCase(lockedOrder.getStatus())) {
            throw new RuntimeException("Chỉ có thể hủy đơn đang chờ hoặc đang chạy.");
        }

        // Calculate refund
        int remains = lockedOrder.getRemains() != null ? lockedOrder.getRemains() : lockedOrder.getQuantity();
        if (remains <= 0) remains = lockedOrder.getQuantity(); // fallback

        // Refund = (remains / quantity) * charge * 80% (20% penalty)
        java.math.BigDecimal ratio = new java.math.BigDecimal(remains).divide(new java.math.BigDecimal(lockedOrder.getQuantity()), 4, java.math.RoundingMode.HALF_UP);
        java.math.BigDecimal rawRefund = lockedOrder.getCharge().multiply(ratio);
        java.math.BigDecimal refundAmount = rawRefund.multiply(new java.math.BigDecimal("0.80")).setScale(2, java.math.RoundingMode.HALF_UP);

        lockedOrder.setStatus("Canceled");
        orderRepository.save(lockedOrder);

        com.smm.panel.entity.Wallet lockedWallet = walletRepository.findByIdForUpdate(user.getWallet().getId())
            .orElseThrow(() -> new RuntimeException("Wallet not found"));

        lockedWallet.setBalance(lockedWallet.getBalance().add(refundAmount));
        walletRepository.save(lockedWallet);
        
        com.smm.panel.entity.Transaction tx = new com.smm.panel.entity.Transaction();
        tx.setWallet(lockedWallet);
        tx.setAmount(refundAmount);
        tx.setType("REFUND_CANCELED");
        tx.setDescription("Khách tự hủy đơn #" + lockedOrder.getId() + " - Khấu trừ 20% phí.");
        tx.setBalanceAfter(lockedWallet.getBalance());
        transactionRepository.save(tx);
        
        return Map.of("success", true, "refunded", refundAmount);
    }
}
