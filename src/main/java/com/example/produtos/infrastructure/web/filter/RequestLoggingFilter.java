package com.example.produtos.infrastructure.web.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro para logging detalhado de requisições e respostas HTTP.
 * 
 * Registra:
 * - Correlation ID único por requisição
 * - Payload completo de request/response
 * - Tempo de execução
 * - Método HTTP, URI, status code
 * 
 * Conforme NFR-001: Logging detalhado para debugging e monitoramento operacional.
 * 
 * IMPORTANTE: Usa CachedBodyHttpServletRequest para requisições JSON para garantir
 * que o body possa ser lido múltiplas vezes (pelo filtro e pelo Spring para binding).
 */
@Component
@Order(1)
public class RequestLoggingFilter extends OncePerRequestFilter {
    
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {
        
        String contentType = request.getContentType();
        String method = request.getMethod();
        boolean isPostPutPatch = "POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method);
        boolean isJsonRequest = contentType != null && contentType.toLowerCase().contains("application/json");
        
        // Para requisições JSON POST/PUT/PATCH, pular o filtro completamente
        // para evitar qualquer interferência no binding do Spring
        if (isPostPutPatch && isJsonRequest) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);
        
        long startTime = System.currentTimeMillis();
        
        HttpServletRequest requestToUse = request;
        HttpServletResponse responseToUse = response;
        
        // Para requisições não-JSON, usar wrappers para logging
        if (!isJsonRequest) {
            ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
            requestToUse = wrappedRequest;
            responseToUse = wrappedResponse;
        }
        
        try {
            // Log da requisição recebida
            log.info("Incoming request: {} {} | Content-Type: {} | Content-Length: {} | Correlation ID: {}", 
                request.getMethod(), 
                request.getRequestURI(),
                request.getContentType(),
                request.getContentLength(),
                correlationId);
            
            // Processa a requisição
            filterChain.doFilter(requestToUse, responseToUse);
            
        } finally {
            // Calcula tempo de execução
            long duration = System.currentTimeMillis() - startTime;
            
            // Log da resposta
            int status = responseToUse instanceof ContentCachingResponseWrapper 
                ? ((ContentCachingResponseWrapper) responseToUse).getStatus() 
                : response.getStatus();
            
            log.info("Outgoing response: {} {} | Status: {} | Duration: {}ms | Correlation ID: {}", 
                request.getMethod(),
                request.getRequestURI(),
                status,
                duration,
                correlationId);
            
            // Log do payload da resposta apenas se não for JSON request
            if (responseToUse instanceof ContentCachingResponseWrapper wrappedResponse) {
                byte[] responseBody = wrappedResponse.getContentAsByteArray();
                if (responseBody.length > 0 && !isJsonRequest) {
                    log.debug("Response payload: {} | Correlation ID: {}", 
                        new String(responseBody, StandardCharsets.UTF_8), 
                        correlationId);
                }
                wrappedResponse.copyBodyToResponse();
            }
            
            // Remove correlation ID do MDC
            MDC.remove("correlationId");
        }
    }
}
