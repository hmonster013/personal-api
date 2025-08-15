package com.example.personalapi.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

/**
 * RequestLoggingFilter
 * - Gắn X-Correlation-Id cho mọi request (đọc từ header nếu có, nếu không thì sinh mới)
 * - Đưa correlationId vào MDC để các log khác có thể in kèm
 * - Thêm lại logging tối giản cho request/response (1-2 dòng), và cảnh báo slow-request theo ngưỡng cấu hình
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    private static final String MDC_KEY = "correlationId";

    @Value("${app.logging.slow-threshold-ms:500}")
    private long slowThresholdMs;

    // Những path ít quan trọng sẽ log ở DEBUG để giảm nhiễu
    private static final Set<String> QUIET_PATH_PREFIXES = Set.of(
            "/actuator", "/swagger-ui", "/v3/api-docs", "/webjars", "/health", "/error", "/favicon.ico"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String correlationId = resolveCorrelationId(request);
        MDC.put(MDC_KEY, correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        long startNs = System.nanoTime();
        String method = request.getMethod();
        String uri = buildUri(request);
        String userAgent = firstOrDefault(request.getHeader("User-Agent"), "-");
        String clientIp = extractClientIp(request);
        String principal = resolvePrincipal();

        boolean quiet = isQuietPath(uri);
        if (quiet) {
            if (log.isDebugEnabled()) {
                log.debug("req method={} uri={} ip={} ua={} principal={} cid={}", method, uri, clientIp, userAgent, principal, correlationId);
            }
        } else {
            log.info("req method={} uri={} ip={} ua={} principal={} cid={}", method, uri, clientIp, userAgent, principal, correlationId);
        }

        int status = 500;
        try {
            filterChain.doFilter(request, response);
            status = response.getStatus();
        } finally {
            long tookMs = (System.nanoTime() - startNs) / 1_000_000L;
            if (quiet) {
                if (log.isDebugEnabled()) {
                    log.debug("res method={} uri={} status={} tookMs={} cid={}", method, uri, status, tookMs, correlationId);
                }
            } else {
                log.info("res method={} uri={} status={} tookMs={} cid={}", method, uri, status, tookMs, correlationId);
            }

            if (tookMs >= slowThresholdMs) {
                log.warn("slow-request method={} uri={} status={} tookMs={} cid={}", method, uri, status, tookMs, correlationId);
            }

            MDC.remove(MDC_KEY);
        }
    }

    private static String resolveCorrelationId(HttpServletRequest request) {
        String headerVal = request.getHeader(CORRELATION_ID_HEADER);
        if (headerVal != null && !headerVal.isBlank()) {
            return headerVal;
        }
        return UUID.randomUUID().toString();
    }

    private static String buildUri(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String qs = request.getQueryString();
        return qs == null ? uri : uri + '?' + qs;
    }

    private static String extractClientIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            int comma = xf.indexOf(',');
            return comma > 0 ? xf.substring(0, comma).trim() : xf.trim();
        }
        String xr = request.getHeader("X-Real-IP");
        if (xr != null && !xr.isBlank()) return xr;
        return request.getRemoteAddr();
    }

    private static String resolvePrincipal() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                Object name = auth.getName();
                return name != null ? name.toString() : "anonymous";
            }
        } catch (Exception ignored) { }
        return "anonymous";
    }

    private static boolean isQuietPath(String uri) {
        for (String prefix : QUIET_PATH_PREFIXES) {
            if (uri.startsWith(prefix)) return true;
        }
        return false;
    }

    private static String firstOrDefault(String value, String def) {
        return (value == null || value.isBlank()) ? def : value;
    }
}

