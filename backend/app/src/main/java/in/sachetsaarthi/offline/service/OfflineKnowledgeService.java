package in.sachetsaarthi.offline.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.sachetsaarthi.offline.domain.AnswerCard;
import in.sachetsaarthi.offline.domain.OfflineKnowledgeMatch;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Verified Offline Emergency Knowledge Base Retrieval Service.
 * Implements Layer 1 (Curated deterministic Answer Cards), Layer 2 (Lexical retrieval with multilingual synonyms),
 * and Layer 5 (Safe live-fact abstention & universal emergency guidance).
 *
 * Grounded in official NDMA, NIDM, IMD, and ERSS 112 Standard Operating Procedures.
 */
@Service
public class OfflineKnowledgeService {

    private static final Logger log = LoggerFactory.getLogger(OfflineKnowledgeService.class);

    private static final Set<String> STOP_WORDS = Set.of(
            "what", "should", "could", "would", "you", "they", "this", "that", "with", "from",
            "have", "been", "were", "when", "where", "which", "about", "there", "their", "will",
            "your", "during", "the", "and", "for", "are", "but", "not", "any", "all", "our",
            "क्या", "करें", "चाहिए", "पर", "में", "से", "को", "का", "की", "के", "है", "हैं", "हूँ",
            "था", "थी", "थे", "हम", "आप", "तऽ", "रहल", "आ", "गया", "कर", "हो", "गई", "हुए"
    );

    private final ObjectMapper objectMapper;
    private final List<AnswerCard> cards = new ArrayList<>();
    private final Map<String, AnswerCard> cardsById = new HashMap<>();
    private final Map<String, Set<String>> hazardToSynonyms = new HashMap<>();
    private String knowledgeVersion = "2026.11-rc1";

    // Patterns for dynamic live facts that must NEVER be fabricated when offline
    private static final List<Pattern> LIVE_FACT_PATTERNS = List.of(
            Pattern.compile(".*(road|highway|nh|expressway|bridge|route|path).*(open|closed|blocked|submerged|clear|safe|passable).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(is|are).*(road|highway|bridge|route).*(open|passable|closed|clear).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(रास्ता|सड़क|हाइवे|पुल|मार्ग).*(खुला|बंद|डूबा|चालू|साफ|सुरक्षित).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(डगर|सड़क|पुल).*(खुलल|बन्द|डूबल|साफ).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(water level|river level|gauge|meter|feet|danger mark|cwc).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(नदी का जलस्तर|जलस्तर|खतरे के निशान|कितना पानी).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(पानिक स्तर|जलस्तर|नदी मे पानि).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(shelter|camp|relief center|relief camp).*(vacant|beds|space|capacity|open|full).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(राहत शिविर|कैंप|आश्रय स्थल).*(जगह खाली|बिस्तर|खुला|भरा).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(alert cancelled|rain stop|when will rain stop|when will storm end).*", Pattern.CASE_INSENSITIVE),
            Pattern.compile(".*(चेतावनी रद्द|बारिश कब रुकेगी|तूफान कब खत्म).*", Pattern.CASE_INSENSITIVE)
    );

    public OfflineKnowledgeService() {
        this(new ObjectMapper());
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public OfflineKnowledgeService(ObjectMapper objectMapper) {
        this.objectMapper = (objectMapper != null) ? objectMapper : new ObjectMapper();
    }

    @PostConstruct
    public synchronized void initialize() {
        log.info("Initializing SachetSaarthi Offline Knowledge Base...");
        try {
            loadManifest();
            loadGlossary();
            loadAnswerCards();
            log.info("Successfully loaded {} offline emergency answer cards (version: {})", cards.size(), knowledgeVersion);
        } catch (Exception e) {
            log.error("Failed to initialize offline emergency knowledge base from resources: {}", e.getMessage(), e);
        }
    }

    private void loadManifest() {
        try (InputStream is = getResourceStream("knowledge-base/manifest.json")) {
            if (is != null) {
                JsonNode root = objectMapper.readTree(is);
                if (root.has("knowledge_version")) {
                    this.knowledgeVersion = root.get("knowledge_version").asText();
                }
            }
        } catch (Exception e) {
            log.warn("Could not load knowledge-base/manifest.json: {}", e.getMessage());
        }
    }

    private void loadGlossary() {
        try (InputStream is = getResourceStream("knowledge-base/translations/glossary.json")) {
            if (is != null) {
                JsonNode root = objectMapper.readTree(is);
                JsonNode terms = root.get("terms");
                if (terms != null && terms.isArray()) {
                    for (JsonNode term : terms) {
                        String concept = term.get("concept").asText();
                        Set<String> syns = hazardToSynonyms.computeIfAbsent(concept, k -> new HashSet<>());
                        syns.add(normalize(concept));

                        collectTokens(term, "canonical_en", syns);
                        collectTokens(term, "canonical_hi", syns);
                        collectTokens(term, "canonical_mai", syns);
                        collectArrayTokens(term, "synonyms_en", syns);
                        collectArrayTokens(term, "synonyms_hi", syns);
                        collectArrayTokens(term, "synonyms_mai", syns);
                        collectArrayTokens(term, "romanized", syns);
                        collectArrayTokens(term, "asr_confusion_variants", syns);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not load glossary.json: {}", e.getMessage());
        }
    }

    private void collectTokens(JsonNode node, String field, Set<String> target) {
        if (node.has(field) && !node.get(field).isNull()) {
            target.add(normalize(node.get(field).asText()));
        }
    }

    private void collectArrayTokens(JsonNode node, String field, Set<String> target) {
        if (node.has(field) && node.get(field).isArray()) {
            for (JsonNode elem : node.get(field)) {
                target.add(normalize(elem.asText()));
            }
        }
    }

    private void loadAnswerCards() {
        try (InputStream is = getResourceStream("knowledge-base/answer-cards/master-cards.json")) {
            if (is == null) {
                log.error("Resource knowledge-base/answer-cards/master-cards.json not found!");
                return;
            }
            JsonNode root = objectMapper.readTree(is);
            JsonNode cardsNode = root.get("cards");
            if (cardsNode != null && cardsNode.isArray()) {
                List<AnswerCard> loaded = objectMapper.convertValue(cardsNode, new TypeReference<List<AnswerCard>>() {});
                this.cards.clear();
                this.cards.addAll(loaded);
                this.cardsById.clear();
                for (AnswerCard card : loaded) {
                    this.cardsById.put(card.cardId(), card);
                }
            }
        } catch (Exception e) {
            log.error("Error reading master-cards.json: {}", e.getMessage(), e);
        }
    }

    private InputStream getResourceStream(String resourcePath) throws Exception {
        ClassPathResource cpr = new ClassPathResource(resourcePath);
        if (cpr.exists()) {
            return cpr.getInputStream();
        }
        // Fallback: check workspace direct file paths
        Path directPath = Path.of(resourcePath);
        if (Files.exists(directPath)) {
            return Files.newInputStream(directPath);
        }
        Path backendPath = Path.of("backend", "app", "src", "main", "resources", resourcePath);
        if (Files.exists(backendPath)) {
            return Files.newInputStream(backendPath);
        }
        return null;
    }

    /**
     * Checks if a user's question is requesting real-time live dynamic facts
     * (e.g. road status, river gauge height, shelter vacancy, alert cancellation)
     * which cannot be safely answered from static offline data.
     */
    public boolean isLiveFactQuery(String question) {
        if (question == null || question.isBlank()) {
            return false;
        }
        String normalized = question.trim();
        for (Pattern p : LIVE_FACT_PATTERNS) {
            if (p.matcher(normalized).matches()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Core retrieval engine: Layer 1 (deterministic cards) -> Layer 2 (lexical / synonym scoring) -> Layer 5 (abstention).
     */
    public OfflineKnowledgeMatch findBestAnswer(String query, String langCode, String intentCategory, boolean isVoice) {
        String lang = normalizeLang(langCode);

        // 1. Check for live dynamic facts (ROAD, GAUGE, SHELTER, CANCELLATION)
        if (isLiveFactQuery(query)) {
            AnswerCard liveCard = cardsById.get("CARD-OFFLINE-LIVE-FACT-01");
            if (liveCard != null) {
                return createMatch(liveCard, lang, 1.0, "LAYER_5_ABSTENTION", isVoice, true);
            }
        }

        if (query == null || query.isBlank()) {
            AnswerCard emergencyCard = cardsById.getOrDefault("CARD-EMERGENCY-BASICS-112-01", cards.isEmpty() ? null : cards.get(0));
            if (emergencyCard != null) {
                return createMatch(emergencyCard, lang, 0.5, "LAYER_5_ABSTENTION", isVoice, false);
            }
            return OfflineKnowledgeMatch.empty();
        }

        String normQuery = normalize(query);

        // 2. Layer 1: Curated Deterministic Answer Cards Matcher
        AnswerCard bestDeterministicCard = null;
        double bestDeterministicScore = 0.0;

        for (AnswerCard card : cards) {
            // Check canonical question
            if (card.canonicalQuestion() != null) {
                double sim = stringSimilarity(normQuery, normalize(card.canonicalQuestion()));
                if (sim > bestDeterministicScore) {
                    bestDeterministicScore = sim;
                    bestDeterministicCard = card;
                }
            }

            // Check variants across languages
            if (card.variants() != null) {
                List<String> langVariants = card.variants().get(lang);
                if (langVariants != null) {
                    for (String variant : langVariants) {
                        String normVar = normalize(variant);
                        if (normQuery.equals(normVar)) {
                            return createMatch(card, lang, 1.0, "LAYER_1_DETERMINISTIC", isVoice, false);
                        }
                        if (normQuery.contains(normVar) || normVar.contains(normQuery)) {
                            double sim = (double) Math.min(normQuery.length(), normVar.length()) / Math.max(normQuery.length(), normVar.length());
                            if (sim > 0.60 && sim > bestDeterministicScore) {
                                bestDeterministicScore = sim;
                                bestDeterministicCard = card;
                            }
                        } else {
                            double sim = stringSimilarity(normQuery, normVar);
                            if (sim > bestDeterministicScore) {
                                bestDeterministicScore = sim;
                                bestDeterministicCard = card;
                            }
                        }
                    }
                }

                // Check other language variants as cross-lingual fallback
                for (Map.Entry<String, List<String>> entry : card.variants().entrySet()) {
                    if (entry.getKey().equalsIgnoreCase(lang)) continue;
                    for (String variant : entry.getValue()) {
                        String normVar = normalize(variant);
                        if (normQuery.equals(normVar)) {
                            return createMatch(card, lang, 0.95, "LAYER_1_DETERMINISTIC", isVoice, false);
                        }
                    }
                }
            }
        }

        if (bestDeterministicCard != null && bestDeterministicScore >= 0.58) {
            return createMatch(bestDeterministicCard, lang, bestDeterministicScore, "LAYER_1_DETERMINISTIC", isVoice, false);
        }

        // 3. Layer 2: Lexical Matcher with Multilingual Synonyms & ASR Typo Tolerance
        AnswerCard bestLexicalCard = null;
        double bestLexicalScore = 0.0;
        Set<String> queryTokens = extractTokens(normQuery);

        // Detect hazard category from query tokens using glossary
        Set<String> detectedHazards = detectHazards(normQuery, queryTokens);
        if (intentCategory != null && !intentCategory.isBlank()) {
            detectedHazards.add(intentCategory.toUpperCase(Locale.ROOT));
        }

        for (AnswerCard card : cards) {
            double score = computeLexicalScore(card, queryTokens, detectedHazards, lang);
            if (score > bestLexicalScore) {
                bestLexicalScore = score;
                bestLexicalCard = card;
            }
        }

        if (bestLexicalCard != null && bestLexicalScore >= 0.25) {
            return createMatch(bestLexicalCard, lang, bestLexicalScore, "LAYER_2_LEXICAL", isVoice, false);
        }

        // 4. Layer 5: Safe Fallback / Universal Emergency Advice
        AnswerCard emergencyCard = cardsById.get("CARD-EMERGENCY-BASICS-112-01");
        if (emergencyCard != null) {
            return createMatch(emergencyCard, lang, 0.40, "LAYER_5_ABSTENTION", isVoice, false);
        }

        return OfflineKnowledgeMatch.empty();
    }

    private double computeLexicalScore(AnswerCard card, Set<String> queryTokens, Set<String> detectedHazards, String lang) {
        if (queryTokens.isEmpty()) return 0.0;

        double score = 0.0;
        // Hazard alignment bonus
        if (card.hazard() != null && detectedHazards.contains(card.hazard().toUpperCase(Locale.ROOT))) {
            score += 0.40;
        }

        // Token match against card canonical question and variants
        Set<String> cardTokens = new HashSet<>();
        if (card.canonicalQuestion() != null) {
            cardTokens.addAll(extractTokens(normalize(card.canonicalQuestion())));
        }
        if (card.variants() != null) {
            List<String> vars = card.variants().get(lang);
            if (vars != null) {
                for (String v : vars) {
                    cardTokens.addAll(extractTokens(normalize(v)));
                }
            }
        }

        long overlap = queryTokens.stream().filter(cardTokens::contains).count();
        double tokenScore = (double) overlap / Math.max(1, queryTokens.size());
        score += tokenScore * 0.60;

        return score;
    }

    private Set<String> detectHazards(String normQuery, Set<String> tokens) {
        Set<String> hazards = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : hazardToSynonyms.entrySet()) {
            for (String syn : entry.getValue()) {
                if (tokens.contains(syn) || (!syn.isBlank() && normQuery.contains(syn))) {
                    hazards.add(entry.getKey());
                    break;
                }
            }
        }
        return hazards;
    }

    private OfflineKnowledgeMatch createMatch(AnswerCard card, String lang, double score, String layer, boolean isVoice, boolean isLiveFact) {
        String answer;
        if (isVoice) {
            answer = getLocalizedText(card.answerShort(), lang);
            if (answer == null || answer.isBlank()) {
                answer = getLocalizedText(card.answerDetailed(), lang);
            }
        } else {
            answer = getLocalizedText(card.answerDetailed(), lang);
            if (answer == null || answer.isBlank()) {
                answer = getLocalizedText(card.answerShort(), lang);
            }
        }

        List<String> steps = List.of();
        if (card.steps() != null) {
            steps = card.steps().getOrDefault(lang, card.steps().getOrDefault("en", List.of()));
        }

        String warning = null;
        if (card.criticalWarnings() != null) {
            warning = card.criticalWarnings().getOrDefault(lang, card.criticalWarnings().get("en"));
        }

        Map<String, Object> escalation = new HashMap<>();
        if (card.escalationRule() != null) {
            escalation.put("required", card.escalationRule().required());
            escalation.put("trigger", card.escalationRule().trigger());
            escalation.put("contact", card.escalationRule().contact());
            escalation.put("authority", card.escalationRule().authority());
        }

        return new OfflineKnowledgeMatch(
                card,
                lang,
                score,
                layer,
                answer,
                steps,
                warning,
                escalation,
                isLiveFact
        );
    }

    private String getLocalizedText(Map<String, String> map, String lang) {
        if (map == null || map.isEmpty()) return null;
        if (map.containsKey(lang) && map.get(lang) != null && !map.get(lang).isBlank()) {
            return map.get(lang);
        }
        if (map.containsKey("en")) {
            return map.get("en");
        }
        return map.values().iterator().next();
    }

    private String normalizeLang(String code) {
        if (code == null) return "en";
        String lower = code.trim().toLowerCase(Locale.ROOT);
        if (lower.startsWith("hi")) return "hi";
        if (lower.startsWith("mai") || lower.startsWith("ma")) return "mai";
        return "en";
    }

    private String normalize(String input) {
        if (input == null) return "";
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("[\\p{Punct}\\p{Cntrl}]", " ")
                .replaceAll("\\s+", " ")
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private Set<String> extractTokens(String text) {
        if (text == null || text.isBlank()) return Set.of();
        String[] parts = text.split("\\s+");
        Set<String> set = new HashSet<>();
        for (String p : parts) {
            String lower = p.toLowerCase(Locale.ROOT);
            if (lower.length() > 1 && !STOP_WORDS.contains(lower)) {
                set.add(lower);
            }
        }
        return set;
    }

    private double stringSimilarity(String s1, String s2) {
        if (s1.equals(s2)) return 1.0;
        if (s1.isEmpty() || s2.isEmpty()) return 0.0;

        Set<String> t1 = extractTokens(s1);
        Set<String> t2 = extractTokens(s2);
        if (t1.isEmpty() || t2.isEmpty()) return 0.0;

        Set<String> intersection = new HashSet<>(t1);
        intersection.retainAll(t2);

        Set<String> union = new HashSet<>(t1);
        union.addAll(t2);

        double jaccard = (double) intersection.size() / union.size();
        double overlap = (double) intersection.size() / Math.min(t1.size(), t2.size());
        return Math.max(jaccard, overlap * 0.85);
    }

    public List<AnswerCard> getAllCards() {
        return Collections.unmodifiableList(cards);
    }

    public Optional<AnswerCard> getCardById(String id) {
        return Optional.ofNullable(cardsById.get(id));
    }

    public String getKnowledgeVersion() {
        return knowledgeVersion;
    }

    public int getCardCount() {
        return cards.size();
    }
}
