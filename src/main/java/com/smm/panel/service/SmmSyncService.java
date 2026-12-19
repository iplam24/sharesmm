package com.smm.panel.service;

import com.smm.panel.entity.SmmProvider;
import com.smm.panel.repository.SmmProviderRepository;
import com.smm.panel.repository.ServiceRepository;
import com.smm.panel.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SmmSyncService {

    private final SmmProviderRepository providerRepository;
    private final ServiceRepository serviceRepository;
    private final com.smm.panel.repository.NetworkRepository networkRepository;
    private final com.smm.panel.repository.CategoryRepository categoryRepository;
    private final SystemConfigService configService;
    private final NotificationRepository notificationRepository;
    private final RestTemplate restTemplate = new RestTemplate();
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    @Scheduled(fixedDelay = 3600000) // 1 hour
    @Transactional
    public void syncAllServices() {
        List<SmmProvider> activeProviders = providerRepository.findAll().stream()
                .filter(SmmProvider::isActive)
                .toList();

        BigDecimal usdRate = configService.getUsdToVndRate();
        BigDecimal margin = configService.getProfitPercentage().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);

        for (SmmProvider provider : activeProviders) {
            try {
                syncProviderServices(provider, usdRate, margin);
            } catch (Exception e) {
                System.err.println("Failed to sync provider " + provider.getName() + ": " + e.getMessage());
            }
        }
    }

    @Transactional
    public void syncProviderServices(SmmProvider provider, BigDecimal usdRate, BigDecimal margin) throws Exception {
        List<String> changes = new java.util.ArrayList<>();
        String url = provider.getApiUrl().trim();
        
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED);
        headers.add("User-Agent", "Mozilla/5.0"); // Some APIs block default Java user agents
        
        org.springframework.util.MultiValueMap<String, String> map= new org.springframework.util.LinkedMultiValueMap<>();
        map.add("key", provider.getApiKey());
        map.add("action", "services");
        
        org.springframework.http.HttpEntity<org.springframework.util.MultiValueMap<String, String>> request = new org.springframework.http.HttpEntity<>(map, headers);
        
        String rawResponse = restTemplate.postForObject(url, request, String.class);
        if (rawResponse == null || rawResponse.trim().isEmpty()) return;

        // In case the API returns an error object like {"error": "Incorrect API key"}
        if (rawResponse.trim().startsWith("{")) {
            System.err.println("API Error for provider " + provider.getName() + ": " + rawResponse);
            return;
        }

        List<Map<String, Object>> response = objectMapper.readValue(
            rawResponse, 
            new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {}
        );

        for (Map<String, Object> item : response) {
            String originalId = item.get("service").toString();
            
            // Check if already synced, if so, update rate
            // To be robust, we'd find by originalId and providerId. But for simplicity let's do a naive save.
            // Wait, we need to avoid duplicates.
            com.smm.panel.entity.Service service = serviceRepository.findAll().stream()
                    .filter(s -> s.getProvider().getId().equals(provider.getId()) && s.getOriginalId().equals(originalId))
                    .findFirst()
                    .orElse(null);

            boolean isNewService = false;
            BigDecimal oldSellRate = null;

            if (service == null) {
                service = new com.smm.panel.entity.Service();
                isNewService = true;
            } else {
                oldSellRate = service.getSellRate();
            }

            service.setProvider(provider);
            service.setOriginalId(originalId);
            service.setOriginalName(item.get("name").toString());
            service.setOriginalCategory(item.get("category").toString());
            
            if (item.get("type") != null) {
                service.setType(item.get("type").toString());
            } else {
                service.setType("Default");
            }
            
            // Parse Rate
            BigDecimal originalRate = new BigDecimal(item.get("rate").toString());
            // Cap originalRate to prevent DECIMAL(10,4) overflow
            if (originalRate.compareTo(new BigDecimal("999999")) > 0) {
                originalRate = new BigDecimal("999999");
            }
            service.setOriginalRate(originalRate);
            
            // Calculate Sell Rate in VND
            BigDecimal sellRate = originalRate.multiply(usdRate)
                    .multiply(BigDecimal.ONE.add(margin))
                    .setScale(0, RoundingMode.HALF_UP);
            // Cap sellRate to prevent DECIMAL(15,2) overflow
            if (sellRate.compareTo(new BigDecimal("9999999999999")) > 0) {
                sellRate = new BigDecimal("9999999999999");
            }
            service.setSellRate(sellRate);

            if (isNewService) {
                changes.add("➕ Dịch vụ mới: " + item.get("name").toString());
            } else if (oldSellRate != null && oldSellRate.compareTo(sellRate) != 0) {
                changes.add("💰 Đổi giá: " + service.getName() + " (" + String.format("%,d", oldSellRate.longValue()) + "đ -> " + String.format("%,d", sellRate.longValue()) + "đ)");
            }

            // Parse Min and Max safely
            try {
                service.setMinQuantity(Integer.parseInt(String.valueOf(item.get("min"))));
            } catch (Exception e) {
                service.setMinQuantity(0);
            }
            
            try {
                service.setMaxQuantity(Integer.parseInt(String.valueOf(item.get("max"))));
            } catch (Exception e) {
                service.setMaxQuantity(Integer.MAX_VALUE); // Set to max integer if it overflows
            }
            
            // Boolean parsing logic can depend on the provider, usually it's "true" / "false" or boolean
            if (item.get("refill") != null) {
                service.setRefill(Boolean.parseBoolean(item.get("refill").toString()));
            }

            // Luôn cập nhật lại Network bằng thuật toán động mới nhất để gom nhóm chính xác
            String networkName = parseNetwork(service.getOriginalCategory(), service.getOriginalName());
            service.setNetwork(networkName);
            
            // Tự động tạo Network nếu chưa có
            networkRepository.findByName(networkName).orElseGet(() -> {
                com.smm.panel.entity.Network nw = new com.smm.panel.entity.Network();
                nw.setName(networkName);
                nw.setSortOrder(0);
                return networkRepository.save(nw);
            });
            
            // Ép cập nhật tên dịch vụ theo định dạng ĐẸP MỚI
            service.setName(formatServiceName(service.getOriginalName(), service.getNetwork()));
            
            // Translation & Categorization (only set Category if it's new to not overwrite manual admin edits)
            if (service.getId() == null) {
                service.setCategory(translate(service.getOriginalCategory()));
            }

            // Tự động tạo Category (Đề mục) nếu chưa có
            String categoryName = service.getCategory();
            categoryRepository.findByName(categoryName).orElseGet(() -> {
                com.smm.panel.entity.Category cat = new com.smm.panel.entity.Category();
                cat.setName(categoryName);
                cat.setNetworkName(networkName);
                cat.setSortOrder(0);
                cat.setActive(true);
                return categoryRepository.save(cat);
            });

            serviceRepository.save(service);
        }

        if (!changes.isEmpty()) {
            com.smm.panel.entity.Notification notification = new com.smm.panel.entity.Notification();
            notification.setTitle("Cập nhật dịch vụ hệ thống");
            notification.setType("SERVICE_UPDATE");
            StringBuilder content = new StringBuilder();
            content.append("Hệ thống vừa cập nhật mới nhất ").append(changes.size()).append(" thay đổi:\n\n");
            
            // Limit to max 50 items to prevent huge notification contents
            int count = 0;
            for (String change : changes) {
                if (count >= 50) {
                    content.append("... và ").append(changes.size() - 50).append(" thay đổi khác.\n");
                    break;
                }
                content.append("- ").append(change).append("\n");
                count++;
            }
            notification.setContent(content.toString());
            notificationRepository.save(notification);
        }
    }

    private String parseNetwork(String category, String name) {
        if (category == null || category.trim().isEmpty()) return "Chưa phân loại";
        
        String lowerCat = category.toLowerCase();
        
        // 1. Phân loại chuẩn hóa cho các mạng xã hội phổ biến
        if (lowerCat.contains("facebook") || lowerCat.contains(" fb ") || lowerCat.startsWith("fb ")) return "Facebook";
        if (lowerCat.contains("tiktok") || lowerCat.contains("tik tok")) return "TikTok";
        if (lowerCat.contains("instagram") || lowerCat.contains(" ig ") || lowerCat.startsWith("ig ")) return "Instagram";
        if (lowerCat.contains("youtube") || lowerCat.contains(" yt ") || lowerCat.startsWith("yt ")) return "YouTube";
        if (lowerCat.contains("twitter") || lowerCat.contains("x.com") || lowerCat.contains(" x ")) return "Twitter/X";
        if (lowerCat.contains("telegram") || lowerCat.contains(" tg ") || lowerCat.startsWith("tg ")) return "Telegram";
        if (lowerCat.contains("shopee")) return "Shopee";
        if (lowerCat.contains("lazada")) return "Lazada";
        if (lowerCat.contains("google")) return "Google";
        if (lowerCat.contains("spotify")) return "Spotify";
        if (lowerCat.contains("discord")) return "Discord";
        if (lowerCat.contains("twitch")) return "Twitch";
        if (lowerCat.contains("linkedin")) return "LinkedIn";
        if (lowerCat.contains("pinterest")) return "Pinterest";
        if (lowerCat.contains("reddit")) return "Reddit";
        if (lowerCat.contains("snapchat")) return "Snapchat";
        if (lowerCat.contains("soundcloud")) return "SoundCloud";
        if (lowerCat.contains("website") || lowerCat.contains("traffic") || lowerCat.contains("seo")) return "Website Traffic";

        // 2. Nếu không thuộc mạng phổ biến, tự động trích xuất từ tên Category gốc
        // Thử tách theo dấu gạch ngang, gạch chéo, dấu hai chấm (VD: "Kwai - Likes" -> "Kwai")
        String[] parts = category.split("[-|/:]");
        if (parts.length > 1) {
            String firstPart = parts[0].replaceAll("[^a-zA-Z0-9\\s]", "").trim();
            if (!firstPart.isEmpty() && firstPart.length() <= 25) {
                return firstPart;
            }
        }
        
        // 3. Nếu không có dấu phân cách, lấy từ đầu tiên (VD: "Vimeo Views" -> "Vimeo")
        String cleanCat = category.replaceAll("[^a-zA-Z0-9\\s]", "").trim();
        String[] words = cleanCat.split("\\s+");
        if (words.length > 0 && !words[0].isEmpty()) {
            return words[0];
        }
        
        return category.trim(); // Fallback cuối cùng
    }

    private String formatServiceName(String name, String network) {
        if (name == null) return "";
        
        // Nếu tên đã chứa tiếng Việt có dấu thì giữ nguyên, không format lại
        if (name.matches(".*[àáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ].*")) {
            return name;
        }

        String lowerName = name.toLowerCase();
        
        // 1. Action & Emoji
        String action = "💎 Dịch vụ";
        if (lowerName.contains("like") || lowerName.contains("heart") || lowerName.contains("favorite")) {
            action = "❤️ Lượt thích";
        } else if (lowerName.contains("follow") || lowerName.contains("sub") || lowerName.contains("member")) {
            action = "👥 Người theo dõi";
        } else if (lowerName.contains("view") || lowerName.contains("play") || lowerName.contains("impression") || lowerName.contains("reach")) {
            action = "👁️ Lượt xem";
        } else if (lowerName.contains("comment")) {
            action = "💬 Bình luận";
        } else if (lowerName.contains("share") || lowerName.contains("retweet")) {
            action = "🔄 Chia sẻ";
        }
        
        // 2. Guarantee
        String guarantee = "";
        if (lowerName.contains("no refill") || (lowerName.contains("drop") && !lowerName.contains("no drop") && !lowerName.contains("non drop"))) {
            guarantee = "Không Bảo Hành";
        } else if (lowerName.contains("refill") || lowerName.contains("guarantee") || lowerName.contains("no drop") || lowerName.contains("non drop")) {
            guarantee = "Có Bảo Hành";
        }
        
        // 3. Quality/Speed
        String quality = "";
        if (lowerName.contains("fast") || lowerName.contains("instant") || lowerName.contains("quick") || lowerName.contains("speed")) {
            quality = "Siêu Tốc";
        } else if (lowerName.contains("real") || lowerName.contains("active") || lowerName.contains("organic")) {
            quality = "Tài khoản Thật";
        } else if (lowerName.contains("bot") || lowerName.contains("fake")) {
            quality = "Clone/Ảo";
        } else if (lowerName.contains("cheap")) {
            quality = "Giá Rẻ";
        } else if (lowerName.contains("hq") || lowerName.contains("high quality")) {
            quality = "Chất Lượng Cao";
        } else if (lowerName.contains("vn") || lowerName.contains("vietnam")) {
            quality = "Việt Nam";
        } else {
            quality = "Server Chuẩn";
        }
        
        // 4. Metrics (Bóc tách TẤT CẢ các thông số còn sót lại từ tên gốc để không bị mất dữ liệu)
        String metrics = extractMetrics(name, network);
        
        // Ráp nối thành chuỗi
        StringBuilder sb = new StringBuilder();
        sb.append(action);
        if (network != null && !network.equals("Chưa phân loại") && !network.equals("Khác")) {
            sb.append(" ").append(network);
        }
        if (!quality.isEmpty()) sb.append(" | ").append(quality);
        if (!guarantee.isEmpty()) sb.append(" | ").append(guarantee);
        if (!metrics.isEmpty()) sb.append(metrics);
        
        return sb.toString();
    }

    private String extractMetrics(String name, String network) {
        String leftover = name;
        
        // Remove Network
        if (network != null && !network.equals("Khác") && !network.equals("Chưa phân loại")) {
            leftover = java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(network), java.util.regex.Pattern.CASE_INSENSITIVE)
                        .matcher(leftover).replaceAll("");
        }
        
        // Remove common keywords that are already mapped
        String[] actions = {"followers?", "likes?", "views?", "comments?", "shares?", "retweets?", "subscribers?", "members?", "plays?", "impressions?", "reach"};
        for (String a : actions) {
            leftover = leftover.replaceAll("(?i)\\b" + a + "\\b", "");
        }
        
        String[] qualities = {"fast", "instant", "quick", "speed", "real", "active", "organic", "bot", "fake", "cheap", "hq", "high quality", "vietnam", "vn"};
        for (String q : qualities) {
            leftover = leftover.replaceAll("(?i)\\b" + q + "\\b", "");
        }
        
        String[] guarantees = {"no refill", "no drop", "non drop", "refill", "guarantee", "guaranteed", "drop"};
        for (String g : guarantees) {
            leftover = leftover.replaceAll("(?i)\\b" + g + "\\b", "");
        }
        
        // Dọn dẹp các ký tự thừa
        leftover = leftover.replaceAll("[\\[\\]()|:]", " - ");
        leftover = leftover.replaceAll("-+", "-");
        leftover = leftover.replaceAll("\\s+", " ");
        leftover = leftover.replaceAll("^[-\\s]+", "");
        leftover = leftover.replaceAll("[-\\s]+$", "");
        
        // Vietsub các thông số còn lại
        leftover = leftover.replaceAll("(?i)\\bmax\\b", "Tối đa")
                           .replaceAll("(?i)\\bmin\\b", "Tối thiểu")
                           .replaceAll("(?i)\\bday\\b", "Ngày")
                           .replaceAll("(?i)\\bdays\\b", "Ngày")
                           .replaceAll("(?i)\\bhour\\b", "Giờ")
                           .replaceAll("(?i)\\bhours\\b", "Giờ")
                           .replaceAll("(?i)\\bmonth\\b", "Tháng")
                           .replaceAll("(?i)\\blifetime\\b", "Trọn đời")
                           .replaceAll("(?i)\\bstart\\b", "Bắt đầu");
                           
        if (leftover.isEmpty() || leftover.equals("-")) return "";
        return " | " + leftover;
    }

    private String translate(String text) {
        if (text == null) return "";
        String translated = text;
        translated = translated.replaceAll("(?i)facebook", "Facebook");
        translated = translated.replaceAll("(?i)tiktok", "TikTok");
        translated = translated.replaceAll("(?i)instagram", "Instagram");
        translated = translated.replaceAll("(?i)youtube", "YouTube");
        
        translated = translated.replaceAll("(?i)followers?", "Người theo dõi");
        translated = translated.replaceAll("(?i)likes?", "Lượt thích");
        translated = translated.replaceAll("(?i)views?", "Lượt xem");
        translated = translated.replaceAll("(?i)comments?", "Bình luận");
        return translated;
    }
}
