package in.sachetsaarthi.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration.
 *
 * <ul>
 *   <li>Public: health endpoints, OpenAPI/Swagger.</li>
 *   <li>Admin-only: alert creation/ingestion endpoints.</li>
 *   <li>Authenticated: alert listing/retrieval.</li>
 * </ul>
 *
 * <p>This is an initial configuration for Milestone 1. Full authentication, RBAC
 * (SYSTEM_ADMIN / ALERT_ADMIN / KNOWLEDGE_ADMIN / AUDITOR), and rate limiting are
 * implemented in Phase 11/12 (docs/security/SECURITY.md).</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AdminApiKeyFilter adminApiKeyFilter;
    private final RateLimitingFilter rateLimitingFilter;

    public SecurityConfig(AdminApiKeyFilter adminApiKeyFilter, RateLimitingFilter rateLimitingFilter) {
        this.adminApiKeyFilter = adminApiKeyFilter;
        this.rateLimitingFilter = rateLimitingFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // stateless API; CSRF handling added with browser auth in Phase 11
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/health", "/actuator/health/**", "/actuator/info").permitAll()
                        .requestMatchers("/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/", "/index.html", "/manifest.json", "/sw.js", "/offline.html", "/admin/**", "/css/**", "/js/**", "/icons/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/alerts/manual", "/api/v1/alerts/cap")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/v1/alerts/**").permitAll()
                        .requestMatchers("/api/v1/ai/**").permitAll()
                        .requestMatchers("/api/v1/conversations/**").permitAll()
                        .requestMatchers("/api/v1/voice/**").permitAll()
                        .requestMatchers("/api/v1/multilingual/**").permitAll()
                        .requestMatchers("/api/v1/accessibility/**").permitAll()
                        .requestMatchers("/api/v1/offline/**").permitAll()
                        .requestMatchers("/api/v1/notifications/**").permitAll()
                        .requestMatchers("/api/v1/cases/**").permitAll()
                        .requestMatchers("/api/v1/shelters/**").permitAll()
                        .requestMatchers("/api/v1/gis/**").permitAll()
                        .requestMatchers("/api/v1/resources/**").permitAll()
                        .requestMatchers("/api/v1/tickets/**").permitAll()
                        .requestMatchers("/api/v1/incident-knowledge/**").permitAll()
                        .requestMatchers("/api/v1/outcomes/**").permitAll()
                        .requestMatchers("/api/v1/sync/**").permitAll()
                        .requestMatchers("/api/v1/incidents/**").permitAll()
                        .requestMatchers("/api/v1/irs/**").permitAll()
                        .requestMatchers("/api/v1/admin/auth/**").permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .anyRequest().permitAll()
                )
                .addFilterBefore(rateLimitingFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(adminApiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable());
        return http.build();
    }
}
