package in.sachetsaarthi.knowledge.api;

import in.sachetsaarthi.knowledge.domain.KnowledgeCategory;
import in.sachetsaarthi.knowledge.repository.KnowledgeCategoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Knowledge category management (Milestone 3).
 */
@RestController
@RequestMapping("/api/v1/knowledge/categories")
@Tag(name = "Knowledge Categories", description = "Knowledge category management")
public class KnowledgeCategoryController {

    private final KnowledgeCategoryRepository categoryRepository;

    public KnowledgeCategoryController(KnowledgeCategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public record CategoryRequest(String name, String description, String disasterType, String language) {
    }

    public record CategoryResponse(UUID id, String name, String description, String disasterType,
                                   String language, boolean active) {
    }

    @GetMapping
    @Operation(summary = "List active knowledge categories")
    public ResponseEntity<List<CategoryResponse>> list() {
        List<CategoryResponse> result = categoryRepository.findByActiveTrue().stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName(), c.getDescription(),
                        c.getDisasterType(), c.getLanguage(), c.isActive()))
                .toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @Operation(summary = "Create a knowledge category")
    public ResponseEntity<CategoryResponse> create(@RequestBody CategoryRequest request) {
        KnowledgeCategory cat = new KnowledgeCategory(UUID.randomUUID(), request.name());
        cat.setDescription(request.description());
        cat.setDisasterType(request.disasterType());
        cat.setLanguage(request.language());
        categoryRepository.save(cat);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new CategoryResponse(cat.getId(), cat.getName(), cat.getDescription(),
                        cat.getDisasterType(), cat.getLanguage(), cat.isActive()));
    }
}
