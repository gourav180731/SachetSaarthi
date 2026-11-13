package in.sachetsaarthi.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Token-bucket rate limiter filter protecting emergency conversational and voice endpoints from flooding.
 */
@Component
@Order(1)
public class RateLimitingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitingFilter.class);

    private final int maxRequestsPerWindow;
    private final long windowMillis;
    private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();

    public RateLimitingFilter() {
        this(60, 60_000L); // 60 requests per minute default
    }

    public RateLimitingFilter(int maxRequestsPerWindow, long windowMillis) {
        this.maxRequestsPerWindow = maxRequestsPerWindow;
        this.windowMillis = windowMillis;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String uri = request.getRequestURI();

        // Exempt health, swagger, and static shell assets from rate limiting
        if (isExempt(uri)) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = resolveClientIp(request);
        TokenBucket bucket = buckets.computeIfAbsent(clientIp, k -> new TokenBucket(maxRequestsPerWindow, windowMillis));

        if (!bucket.tryConsume()) {
            log.warn("Rate limit exceeded for client IP: {}, uri={}", clientIp, uri);
            response.setStatus(429); // Too Many Requests
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Too Many Requests\",\"message\":\"Request limit exceeded. Please wait before retrying.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isExempt(String uri) {
        return uri.startsWith("/actuator") ||
                uri.startsWith("/css") ||
                uri.startsWith("/js") ||
                uri.startsWith("/icons") ||
                uri.equals("/") ||
                uri.equals("/index.html") ||
                uri.equals("/offline.html") ||
                uri.equals("/manifest.json") ||
                uri.equals("/sw.js") ||
                uri.startsWith("/api-docs") ||
                uri.startsWith("/swagger-ui");
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }

    public void reset() {
        buckets.clear();
    }

    public static class TokenBucket {
        private final int capacity;
        private final long windowMillis;
        private final AtomicInteger tokens;
        private volatile long lastRefillTime;

        public TokenBucket(int capacity, long windowMillis) {
            this.capacity = capacity;
            this.windowMillis = windowMillis;
            this.tokens = new AtomicInteger(capacity);
            this.lastRefillTime = System.currentTimeMillis();
        }

        public synchronized boolean tryConsume() {
            refill();
            if (tokens.get() > 0) {
                tokens.decrementAndGet();
                return true;
            }
            return false;
        }

        private void refill() {
            long now = System.currentTimeMillis();
            if (now - lastRefillTime >= windowMillis) {
                tokens.set(capacity);
                lastRefillTime = now;
            }
        }
    }
}
