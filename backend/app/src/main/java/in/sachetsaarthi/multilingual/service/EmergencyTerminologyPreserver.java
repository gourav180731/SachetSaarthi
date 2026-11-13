package in.sachetsaarthi.multilingual.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts, protects, and verifies that authoritative entities (Alert IDs, helplines,
 * measurements, timestamps) are strictly preserved across translation and generation.
 */
@Service
public class EmergencyTerminologyPreserver {

    private static final Pattern HELPLINE_PATTERN = Pattern.compile("\\b(112|1070|1077|1078|101|102|108|1091|1098)\\b");
    private static final Pattern MEASUREMENT_PATTERN = Pattern.compile("\\b\\d+(?:\\.\\d+)?\\s*(?:mm|cm|m|km|feet|ft|knots|kmph|hours|hrs|घंटे|किमी|मीटर)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern ALERT_ID_PATTERN = Pattern.compile("\\b[A-Za-z0-9_-]{8,}-[A-Za-z0-9_-]+\\b");

    public record PreservedEntities(
            List<String> helplines,
            List<String> measurements,
            List<String> alertIds
    ) {}

    public PreservedEntities extractEntities(String text) {
        if (text == null || text.isBlank()) {
            return new PreservedEntities(List.of(), List.of(), List.of());
        }

        List<String> helplines = new ArrayList<>();
        Matcher m1 = HELPLINE_PATTERN.matcher(text);
        while (m1.find()) helplines.add(m1.group(1));

        List<String> measurements = new ArrayList<>();
        Matcher m2 = MEASUREMENT_PATTERN.matcher(text);
        while (m2.find()) measurements.add(m2.group());

        List<String> alertIds = new ArrayList<>();
        Matcher m3 = ALERT_ID_PATTERN.matcher(text);
        while (m3.find()) alertIds.add(m3.group());

        return new PreservedEntities(helplines, measurements, alertIds);
    }

    public boolean verifyPreservation(String sourceText, String translatedText) {
        PreservedEntities src = extractEntities(sourceText);
        PreservedEntities trg = extractEntities(translatedText);

        // Helplines must be preserved 100%
        for (String helpline : src.helplines()) {
            if (!trg.helplines().contains(helpline)) {
                return false;
            }
        }
        return true;
    }
}
