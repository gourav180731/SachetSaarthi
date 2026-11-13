package in.sachetsaarthi.multilingual.api;

import in.sachetsaarthi.multilingual.domain.LanguageDetectionResult;
import in.sachetsaarthi.multilingual.domain.SupportedLanguage;
import in.sachetsaarthi.multilingual.service.LanguageEvaluationService;
import in.sachetsaarthi.multilingual.service.MultilingualQuestionAnalyzer;
import in.sachetsaarthi.multilingual.service.SimpleLanguageFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * REST controller for multilingual intelligence, language detection, and quality benchmarks.
 */
@RestController
@RequestMapping("/api/v1/multilingual")
@Tag(name = "Multilingual Engine", description = "Regional language intelligence, code-switching detection, and language benchmarks")
public class MultilingualController {

    private final MultilingualQuestionAnalyzer analyzer;
    private final SimpleLanguageFilter simplifier;
    private final LanguageEvaluationService evaluationService;

    public MultilingualController(
            MultilingualQuestionAnalyzer analyzer,
            SimpleLanguageFilter simplifier,
            LanguageEvaluationService evaluationService
    ) {
        this.analyzer = analyzer;
        this.simplifier = simplifier;
        this.evaluationService = evaluationService;
    }

    @PostMapping("/detect")
    @Operation(summary = "Detect language, script, and code-switching in emergency queries")
    public ResponseEntity<LanguageDetectionResult> detect(@RequestBody Map<String, String> request) {
        String text = request.getOrDefault("text", "");
        return ResponseEntity.ok(analyzer.analyze(text));
    }

    @PostMapping("/simplify")
    @Operation(summary = "Simplify technical or bureaucratic emergency jargon into plain citizen language")
    public ResponseEntity<Map<String, String>> simplify(@RequestBody Map<String, String> request) {
        String text = request.getOrDefault("text", "");
        String language = request.getOrDefault("language", "en");
        String simplified = simplifier.simplify(text, language);
        return ResponseEntity.ok(Map.of("original", text, "simplified", simplified, "language", language));
    }

    @GetMapping("/evaluate")
    @Operation(summary = "Execute curated multilingual benchmark suite and return verified accuracy metrics")
    public ResponseEntity<LanguageEvaluationService.BenchmarkReport> evaluate() {
        return ResponseEntity.ok(evaluationService.runBenchmark());
    }

    @GetMapping("/languages")
    @Operation(summary = "List all supported Indian regional languages and their operational readiness levels")
    public ResponseEntity<List<LanguageInfoResponse>> listLanguages() {
        List<LanguageInfoResponse> list = Arrays.stream(SupportedLanguage.values())
                .map(l -> new LanguageInfoResponse(
                        l.getCode(), l.getEnglishName(), l.getNativeName(),
                        l.isActive(), l.getReadinessLevel().name()
                ))
                .toList();
        return ResponseEntity.ok(list);
    }

    public record LanguageInfoResponse(
            String code,
            String englishName,
            String nativeName,
            boolean active,
            String readinessLevel
    ) {}
}
