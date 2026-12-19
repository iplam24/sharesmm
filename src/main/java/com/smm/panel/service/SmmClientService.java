package com.smm.panel.service;

import com.smm.panel.entity.SmmProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class SmmClientService {

    private final RestTemplate restTemplate;

    public Object getServices(SmmProvider provider) {
        return sendRequest(provider, "services", new LinkedMultiValueMap<>());
    }

    public Object addOrder(SmmProvider provider, String serviceId, String link, int quantity) {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("service", serviceId);
        body.add("link", link);
        body.add("quantity", String.valueOf(quantity));
        return sendRequest(provider, "add", body);
    }

    public Object getOrderStatus(SmmProvider provider, String orderId) {
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("order", orderId);
        return sendRequest(provider, "status", body);
    }

    public Object getBalance(SmmProvider provider) {
        return sendRequest(provider, "balance", new LinkedMultiValueMap<>());
    }

    private Object sendRequest(SmmProvider provider, String action, MultiValueMap<String, String> body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        body.add("key", provider.getApiKey());
        body.add("action", action);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            return restTemplate.postForObject(provider.getApiUrl(), request, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Error communicating with SMM provider: " + provider.getName(), e);
        }
    }
}
