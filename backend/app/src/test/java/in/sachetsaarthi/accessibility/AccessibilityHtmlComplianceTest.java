package in.sachetsaarthi.accessibility;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class AccessibilityHtmlComplianceTest {

    @Test
    @DisplayName("index.html satisfies WCAG 2.1 AA bypass blocks, landmarks, and ARIA requirements")
    void testIndexHtmlCompliance() throws Exception {
        ClassPathResource resource = new ClassPathResource("static/index.html");
        assertThat(resource.exists()).isTrue();

        String html;
        try (InputStream in = resource.getInputStream()) {
            html = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        // 1. Bypass blocks (WCAG 2.4.1): Skip link must exist
        assertThat(html).contains("class=\"skip-link\"");
        assertThat(html).contains("href=\"#main-content\"");

        // 2. Main landmark
        assertThat(html).contains("id=\"main-content\"");
        assertThat(html).contains("role=\"main\"");

        // 3. Emergency Alert ARIA live region (WCAG 4.1.3)
        assertThat(html).contains("role=\"alert\"");
        assertThat(html).contains("aria-live=\"assertive\"");

        // 4. Conversation log ARIA live region
        assertThat(html).contains("role=\"log\"");
        assertThat(html).contains("aria-live=\"polite\"");

        // 5. Accessible input and buttons (WCAG 4.1.2)
        assertThat(html).contains("aria-label=\"Press to record voice question\"");
        assertThat(html).contains("aria-label=\"Type question\"");

        // 6. Viewport must not disable user zoom (WCAG 1.4.4)
        assertThat(html).doesNotContain("user-scalable=no");
        assertThat(html).doesNotContain("user-scalable=0");
    }

    @Test
    @DisplayName("offline.html satisfies WCAG 2.1 AA bypass blocks and landmarks")
    void testOfflineHtmlCompliance() throws Exception {
        ClassPathResource resource = new ClassPathResource("static/offline.html");
        assertThat(resource.exists()).isTrue();

        String html;
        try (InputStream in = resource.getInputStream()) {
            html = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        assertThat(html).contains("class=\"skip-link\"");
        assertThat(html).contains("role=\"main\"");
        assertThat(html).contains("role=\"alert\"");
        assertThat(html).doesNotContain("user-scalable=no");
    }

    @Test
    @DisplayName("app.css includes visible focus indicator and reduced motion query")
    void testCssAccessibilityRules() throws Exception {
        ClassPathResource resource = new ClassPathResource("static/css/app.css");
        assertThat(resource.exists()).isTrue();

        String css;
        try (InputStream in = resource.getInputStream()) {
            css = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        // High-contrast visible focus (WCAG 2.4.7)
        assertThat(css).contains(":focus-visible");

        // Reduced motion preference (WCAG 2.3.3)
        assertThat(css).contains("prefers-reduced-motion: reduce");

        // High contrast mode variables
        assertThat(css).contains("body.high-contrast");
    }
}
