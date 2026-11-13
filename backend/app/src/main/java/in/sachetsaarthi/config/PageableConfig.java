package in.sachetsaarthi.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

/**
 * Enables a stable DTO-based representation for Spring Data {@code Page} responses.
 * Without this, {@code PageImpl} is serialized as-is, which Spring Data explicitly
 * warns is unstable. With {@code VIA_DTO}, list endpoints return a stable
 * {@code PagedModel} JSON shape (see docs/backend/API_DESIGN.md).
 */
@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class PageableConfig {
}
