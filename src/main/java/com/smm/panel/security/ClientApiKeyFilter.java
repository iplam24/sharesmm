package com.smm.panel.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class ClientApiKeyFilter extends OncePerRequestFilter {

    @Value("${system.client.api-key:subvippro_client_secret_key_2026}")
    private String systemClientApiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();

        // Always allow CORS preflight requests (OPTIONS) to pass through without checks
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        // Yêu cầu API Key đã được gỡ bỏ theo yêu cầu của user

        filterChain.doFilter(request, response);
    }
}
