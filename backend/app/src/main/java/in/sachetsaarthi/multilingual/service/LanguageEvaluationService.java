package in.sachetsaarthi.multilingual.service;

import in.sachetsaarthi.multilingual.domain.LanguageDetectionResult;
import in.sachetsaarthi.multilingual.domain.SupportedLanguage;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Benchmark evaluation service executing curated disaster queries to report actual multilingual accuracy.
 */
@Service
public class LanguageEvaluationService {

    private final MultilingualQuestionAnalyzer analyzer;
    private final EmergencyTerminologyPreserver preserver;

    public LanguageEvaluationService(
            MultilingualQuestionAnalyzer analyzer,
            EmergencyTerminologyPreserver preserver
    ) {
        this.analyzer = analyzer;
        this.preserver = preserver;
    }

    public record BenchmarkCase(
            String query,
            SupportedLanguage expectedLanguage,
            boolean expectedCodeSwitching
    ) {}

    public record BenchmarkReport(
            int totalCases,
            int languageMatches,
            double languageAccuracyPercent,
            int codeSwitchingMatches,
            double codeSwitchingAccuracyPercent,
            boolean helplinePreservationVerified
    ) {}

    private static final List<BenchmarkCase> BENCHMARK_SUITE = List.of(
            new BenchmarkCase("Where is the flood shelter located?", SupportedLanguage.EN, false),
            new BenchmarkCase("What is the emergency helpline number?", SupportedLanguage.EN, false),
            new BenchmarkCase("बाढ़ में हम अपने परिवार को कैसे सुरक्षित रखें?", SupportedLanguage.HI, false),
            new BenchmarkCase("अगर पानी घर में घुस जाए तो बिजली बंद करनी चाहिए?", SupportedLanguage.HI, false),
            new BenchmarkCase("हमर घर में छोट बच्चा अछि। आबि की करी?", SupportedLanguage.MAI, false),
            new BenchmarkCase("बाढ़िक पानि बढ़ि रहल अछि, कतय जाउ?", SupportedLanguage.MAI, false),
            new BenchmarkCase("flood situation me bacha ke leke kaha jaye?", SupportedLanguage.HI, true),
            new BenchmarkCase("alert kab tak valid hai?", SupportedLanguage.HI, true),
            new BenchmarkCase("hamar ghar me paani ghus gaya hai", SupportedLanguage.MAI, true)
    );

    public BenchmarkReport runBenchmark() {
        int langMatches = 0;
        int csMatches = 0;

        for (BenchmarkCase testCase : BENCHMARK_SUITE) {
            LanguageDetectionResult res = analyzer.analyze(testCase.query());
            if (res.primaryLanguage() == testCase.expectedLanguage()) {
                langMatches++;
            }
            if (res.codeSwitching() == testCase.expectedCodeSwitching()) {
                csMatches++;
            }
        }

        // Test helpline preservation test
        String sampleSource = "Call 112 or SEOC at 1070 immediately.";
        String sampleTarget = "तुरंत 112 अथवा 1070 पर कॉल करें।";
        boolean preservationOk = preserver.verifyPreservation(sampleSource, sampleTarget);

        double langAccuracy = ((double) langMatches / BENCHMARK_SUITE.size()) * 100.0;
        double csAccuracy = ((double) csMatches / BENCHMARK_SUITE.size()) * 100.0;

        return new BenchmarkReport(
                BENCHMARK_SUITE.size(),
                langMatches,
                Math.round(langAccuracy * 10.0) / 10.0,
                csMatches,
                Math.round(csAccuracy * 10.0) / 10.0,
                preservationOk
        );
    }
}
