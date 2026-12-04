package com.gustavo.minicrm.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Profile("demo")
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RateLimitAndPayloadFilter implements Filter {

    private final int requestsPerMinute;
    private final long maxBodyBytes;
    private final ObjectMapper objectMapper;
    private final ConcurrentMap<String, IpWindow> ipMap = new ConcurrentHashMap<>();

    public RateLimitAndPayloadFilter(
            @Value("${demo.rate-limit.requests-per-minute:60}") int requestsPerMinute,
            @Value("${demo.rate-limit.max-body-bytes:10240}") long maxBodyBytes,
            ObjectMapper objectMapper
    ) {
        this.requestsPerMinute = requestsPerMinute;
        this.maxBodyBytes = maxBodyBytes;
        this.objectMapper = objectMapper;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String method = request.getMethod();
        String uri = request.getRequestURI();

        // /health e OPTIONS ficam isentos
        if ("OPTIONS".equalsIgnoreCase(method) || "/health".equals(uri)) {
            chain.doFilter(request, response);
            return;
        }

        // Limite de payload: rejeitar body com mais de 10 KB com 413 em ProblemDetail
        long contentLength = request.getContentLengthLong();
        if (contentLength > maxBodyBytes) {
            sendPayloadTooLargeResponse(response);
            return;
        }

        // Rate limiting por IP: 60 req/min no geral (ou configurável)
        String clientIp = extractClientIp(request);
        long now = System.currentTimeMillis();

        IpWindow window = ipMap.compute(clientIp, (ip, currentWindow) -> {
            if (currentWindow == null || now - currentWindow.windowStartMs >= 60_000) {
                return new IpWindow(now, 1);
            }
            currentWindow.requestCount.incrementAndGet();
            return currentWindow;
        });

        if (window.requestCount.get() > requestsPerMinute) {
            long elapsed = now - window.windowStartMs;
            long retryAfterSec = Math.max(1, (60_000 - elapsed) / 1000);
            sendRateLimitResponse(response, retryAfterSec);
            return;
        }

        // Verifica stream caso Content-Length não tenha sido informado
        if (contentLength < 0 && ("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method) || "PATCH".equalsIgnoreCase(method))) {
            LimitedPayloadRequestWrapper wrappedRequest = new LimitedPayloadRequestWrapper(request, maxBodyBytes);
            try {
                chain.doFilter(wrappedRequest, response);
            } catch (PayloadTooLargeException e) {
                sendPayloadTooLargeResponse(response);
            }
            return;
        }

        chain.doFilter(request, response);
    }

    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void sendPayloadTooLargeResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.PAYLOAD_TOO_LARGE.value());
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "O tamanho do corpo da requisição excede o limite máximo permitido de 10 KB."
        );
        problem.setTitle("Payload Too Large");
        problem.setType(URI.create("https://httpstatuses.com/413"));
        objectMapper.writeValue(response.getWriter(), problem);
    }

    private void sendRateLimitResponse(HttpServletResponse response, long retryAfterSec) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", String.valueOf(retryAfterSec));
        response.setContentType("application/problem+json");
        response.setCharacterEncoding("UTF-8");

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.TOO_MANY_REQUESTS,
                "Limite de requisições excedido. Tente novamente em " + retryAfterSec + " segundos."
        );
        problem.setTitle("Too Many Requests");
        problem.setType(URI.create("https://httpstatuses.com/429"));
        objectMapper.writeValue(response.getWriter(), problem);
    }

    @Scheduled(fixedDelay = 60000)
    public void cleanupExpiredEntries() {
        long now = System.currentTimeMillis();
        ipMap.entrySet().removeIf(entry -> now - entry.getValue().windowStartMs > 120_000);
    }

    private static class IpWindow {
        final long windowStartMs;
        final AtomicInteger requestCount;

        IpWindow(long windowStartMs, int initialCount) {
            this.windowStartMs = windowStartMs;
            this.requestCount = new AtomicInteger(initialCount);
        }
    }
}
