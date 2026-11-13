package in.sachetsaarthi.security;

import in.sachetsaarthi.admin.service.AdminSessionManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Administrative authentication filter.
 *
 * <p>Supports both the static pre-shared key (supplied via {@code X-Admin-Api-Key})
 * and dynamic issued session tokens (via {@code X-Admin-Api-Key}, {@code X-Admin-Session-Token},
 * or {@code Authorization: Bearer <token>}).</p>
 */
@Component
public class AdminApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Admin-Api-Key";
    public static final String SESSION_HEADER = "X-Admin-Session-Token";

    private final String adminApiKey;
    private final ObjectProvider<AdminSessionManager> sessionManagerProvider;

    public AdminApiKeyFilter(
            @Value("${sachetsaarthi.security.admin-api-key:}") String adminApiKey,
            ObjectProvider<AdminSessionManager> sessionManagerProvider
    ) {
        this.adminApiKey = adminApiKey;
        this.sessionManagerProvider = sessionManagerProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);

        if (token != null && !token.isBlank()) {
            // 1. Check static configured admin API key with constant-time comparison
            boolean staticKeyMatch = false;
            if (adminApiKey != null && !adminApiKey.isBlank()) {
                byte[] inputBytes = token.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                byte[] expectedBytes = adminApiKey.getBytes(java.nio.charset.StandardCharsets.UTF_8);
                staticKeyMatch = java.security.MessageDigest.isEqual(inputBytes, expectedBytes);
            }

            if (staticKeyMatch) {
                var auth = new UsernamePasswordAuthenticationToken(
                        "admin",
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_ADMIN"),
                                new SimpleGrantedAuthority("ROLE_SUPER_ADMIN")
                        )
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            } else {
                // 2. Check dynamic session manager
                AdminSessionManager sessionManager = sessionManagerProvider.getIfAvailable();
                if (sessionManager != null) {
                    var sessionOpt = sessionManager.validateSession(token);
                    if (sessionOpt.isPresent()) {
                        var session = sessionOpt.get();
                        var auth = new UsernamePasswordAuthenticationToken(
                                session.username(),
                                null,
                                List.of(
                                        new SimpleGrantedAuthority("ROLE_ADMIN"),
                                        new SimpleGrantedAuthority("ROLE_" + session.role().name())
                                )
                        );
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String key = request.getHeader(HEADER);
        if (key != null && !key.isBlank()) {
            return key.trim();
        }

        String sessionToken = request.getHeader(SESSION_HEADER);
        if (sessionToken != null && !sessionToken.isBlank()) {
            return sessionToken.trim();
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return authHeader.substring(7).trim();
        }

        return null;
    }
}
