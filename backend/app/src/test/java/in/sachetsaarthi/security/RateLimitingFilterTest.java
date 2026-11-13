package in.sachetsaarthi.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RateLimitingFilterTest {

    private RateLimitingFilter rateLimitingFilter;
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        // Small bucket: 3 requests per 60 seconds
        rateLimitingFilter = new RateLimitingFilter(3, 60_000L);
        filterChain = mock(FilterChain.class);
    }

    @Test
    @DisplayName("Requests within burst limit pass through successfully")
    void testRequestsWithinLimitPass() throws ServletException, IOException {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/v1/conversations");
        req.setRemoteAddr("192.168.1.10");
        MockHttpServletResponse res = new MockHttpServletResponse();

        rateLimitingFilter.doFilter(req, res, filterChain);
        assertThat(res.getStatus()).isEqualTo(200);
        verify(filterChain, times(1)).doFilter(req, res);
    }

    @Test
    @DisplayName("Exceeding bucket limit returns HTTP 429 Too Many Requests")
    void testExceedingLimitReturns429() throws ServletException, IOException {
        String ip = "192.168.1.20";

        // Consume 3 allowed tokens
        for (int i = 0; i < 3; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/v1/voice/transcribe");
            req.setRemoteAddr(ip);
            MockHttpServletResponse res = new MockHttpServletResponse();
            rateLimitingFilter.doFilter(req, res, filterChain);
            assertThat(res.getStatus()).isEqualTo(200);
        }

        // 4th request exceeds limit
        MockHttpServletRequest req4 = new MockHttpServletRequest("POST", "/api/v1/voice/transcribe");
        req4.setRemoteAddr(ip);
        MockHttpServletResponse res4 = new MockHttpServletResponse();
        rateLimitingFilter.doFilter(req4, res4, filterChain);

        assertThat(res4.getStatus()).isEqualTo(429);
        assertThat(res4.getHeader("Retry-After")).isEqualTo("60");
        assertThat(res4.getContentAsString()).contains("Too Many Requests");
        verify(filterChain, times(3)).doFilter(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("Exempt paths like /actuator and /index.html bypass rate limiting")
    void testExemptPathsBypassRateLimiter() throws ServletException, IOException {
        String ip = "192.168.1.30";
        // Exhaust tokens on API
        for (int i = 0; i < 3; i++) {
            MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/v1/ai/ask");
            req.setRemoteAddr(ip);
            MockHttpServletResponse res = new MockHttpServletResponse();
            rateLimitingFilter.doFilter(req, res, filterChain);
        }

        // Request to actuator health must still pass
        MockHttpServletRequest healthReq = new MockHttpServletRequest("GET", "/actuator/health");
        healthReq.setRemoteAddr(ip);
        MockHttpServletResponse healthRes = new MockHttpServletResponse();
        rateLimitingFilter.doFilter(healthReq, healthRes, filterChain);

        assertThat(healthRes.getStatus()).isEqualTo(200);
    }
}
