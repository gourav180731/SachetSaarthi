package in.sachetsaarthi.common.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

/**
 * Simple application health endpoint in addition to the Actuator health endpoint.
 * Provides a versioned, stable health contract for clients.
 */
@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Health", description = "Application health")
public class HealthController {

    @GetMapping
    @Operation(summary = "Application health status")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "sachetsaarthi",
                "timestamp", Instant.now().toString()
        );
    }
}
