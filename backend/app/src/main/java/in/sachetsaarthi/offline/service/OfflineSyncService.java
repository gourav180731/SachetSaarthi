package in.sachetsaarthi.offline.service;

import in.sachetsaarthi.offline.domain.OfflineEmergencyPack;
import in.sachetsaarthi.offline.domain.OfflineEmergencyRule;
import in.sachetsaarthi.offline.domain.OfflinePackManifest;
import in.sachetsaarthi.safety.domain.EmergencyCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service for managing, verifying, and synchronizing offline emergency knowledge packs.
 */
@Service
public class OfflineSyncService {

    private static final Logger log = LoggerFactory.getLogger(OfflineSyncService.class);
    private final Map<String, OfflineEmergencyPack> packRegistry = new LinkedHashMap<>();
    private final Instant baseTimestamp = Instant.parse("2026-01-01T00:00:00Z");

    public OfflineSyncService() {
        initializeStandardPacks();
    }

    private void initializeStandardPacks() {
        // Standard helplines across all packs
        Map<String, String> contacts = Map.of(
                "National Emergency", "112",
                "State Disaster Control Room (SEOC)", "1070",
                "NDMA National Helpline", "1078",
                "Ambulance", "108",
                "Fire", "101"
        );

        // 1. FLOOD PACK
        List<OfflineEmergencyRule> floodRules = List.of(
                new OfflineEmergencyRule("DO",
                        "Move immediately to higher ground or upper floor with essential supplies.",
                        "तुरंत आवश्यक वस्तुओं के साथ किसी ऊंचे स्थान या ऊपरी मंजिल पर जाएं।",
                        "तुरंत जरूरी सामानक संग कोनो ऊंच ठाम वा ऊपरी तल्ला पर जाऊ।"),
                new OfflineEmergencyRule("DO_NOT",
                        "Never walk, swim, or drive through flowing floodwaters (Turn Around, Don't Drown).",
                        "बहते पानी में कभी न चलें, तैरें या गाड़ी न चलाएं।",
                        "बहैत पानी मे कहियो नहि चलू, तैरू वा गाड़ी चलाउ।"),
                new OfflineEmergencyRule("PREPARE",
                        "Turn off main electricity breaker and domestic gas valve before evacuating.",
                        "घर खाली करने से पहले मुख्य बिजली स्विच और घरेलू गैस सिलेंडर बंद करें।",
                        "घर छोड़य सं पहिने मुख्य बिजलीक स्विच आर गैस सिलिंडर बंद करू।"),
                new OfflineEmergencyRule("SUPPLIES",
                        "Keep dry rations, torch, battery radio, clean drinking water, and ORS packets.",
                        "सूखा राशन, टॉर्च, बैटरी रेडियो, पीने का साफ पानी और ओआरएस पैकेट साथ रखें।",
                        "सूखा राशन, टॉर्च, बैटरी रेडियो, साफ पियय बला पानी आर ओआरएस पैकेट राखू।")
        );
        registerPack(buildPack("PACK-FLOOD-V1", EmergencyCategory.FLOOD, "1.0.0", 48, floodRules, contacts,
                Map.of("en", "Official Flood Safety Pack", "hi", "बाढ़ आपातकालीन सुरक्षा पैक", "mai", "बाढ़ आपातकालीन सुरक्षा पैक")));

        // 2. CYCLONE PACK
        List<OfflineEmergencyRule> cycloneRules = List.of(
                new OfflineEmergencyRule("DO",
                        "Remain indoors away from glass windows and tin roofs until official 'All Clear'.",
                        "खिड़कियों और टिन की छतों से दूर कमरे के अंदर रहें जब तक आधिकारिक सूचना न मिले।",
                        "खिड़की आर टिनक छत सं दूरि भीतर रहु जब धरि आधिकारिक सूचना नहि भेटय।"),
                new OfflineEmergencyRule("DO_NOT",
                        "Do not venture out during the 'eye of the storm' lull, as destructive winds reverse rapidly.",
                        "तूफ़ान के केंद्र के शांत होने पर बाहर न निकलें, क्योंकि तेज हवाएं अचानक विपरीत दिशा से आती हैं।",
                        "तूफानक बीच मे शांत होयबा पर बाहर नहि निकलू।"),
                new OfflineEmergencyRule("PREPARE",
                        "Secure loose outdoor objects and inspect emergency radio batteries.",
                        "खुले में रखी वस्तुओं को बांधकर सुरक्षित करें और रेडियो बैटरी जांच लें।",
                        "बाहर राखल सामान के बांधू आर रेडियोक बैटरी जांचू।")
        );
        registerPack(buildPack("PACK-CYCLONE-V1", EmergencyCategory.CYCLONE, "1.0.0", 36, cycloneRules, contacts,
                Map.of("en", "Official Cyclone & Storm Safety Pack", "hi", "चक्रवात एवं आंधी सुरक्षा पैक", "mai", "चक्रवात सुरक्षा पैक")));

        // 3. EARTHQUAKE PACK
        List<OfflineEmergencyRule> earthquakeRules = List.of(
                new OfflineEmergencyRule("DO",
                        "Drop, Cover, and Hold On under a sturdy table or desk until shaking stops.",
                        "झुकें, मजबूत मेज के नीचे ढकें और पकड़ें (Drop, Cover, Hold On) जब तक कंपन न रुके।",
                        "झुकू, मजबूत मेजक तर मे नुकाउ आर पकडू जब धरि कंपन नहि रुकय।"),
                new OfflineEmergencyRule("DO_NOT",
                        "Never use elevators or rush toward stairwells during shaking.",
                        "भूकंप के दौरान कभी भी लिफ्ट का उपयोग न करें और सीढ़ियों की तरफ न भागें।",
                        "भूकंपक समय मे लिफ्टक प्रयोग कहियो नहि करू।"),
                new OfflineEmergencyRule("PREPARE",
                        "Identify safe interior spots away from glass, mirrors, and unanchored tall furniture.",
                        "शीशे, भारी अलमारी और लटकती वस्तुओं से दूर सुरक्षित स्थान पहले से तय करें।",
                        "शीशा आर भारी अलमारी सं दूरि सुरक्षित ठाम तय करू।")
        );
        registerPack(buildPack("PACK-EARTHQUAKE-V1", EmergencyCategory.EARTHQUAKE, "1.0.0", 72, earthquakeRules, contacts,
                Map.of("en", "Official Earthquake Safety Pack", "hi", "भूकंप आपातकालीन सुरक्षा पैक", "mai", "भूकंप सुरक्षा पैक")));

        // 4. FIRE PACK
        List<OfflineEmergencyRule> fireRules = List.of(
                new OfflineEmergencyRule("DO",
                        "Crawl low under smoke toward the nearest marked emergency exit.",
                        "धुएं से बचने के लिए फर्श के पास झुककर चलें और निकटतम आपात निकास की ओर जाएं।",
                        "धुँआ सं बचबाक लेल नीचा झुकिकय चलू आर आपातकालीन निकास दिस जाऊ।"),
                new OfflineEmergencyRule("DO_NOT",
                        "Never open doors that feel hot to the touch; never re-enter a burning structure.",
                        "जो दरवाजा छूने पर गर्म लगे उसे कभी न खोलें; जलती हुई इमारत में कभी दोबारा न जाएं।",
                        "गरम लगय बला किवाड़ कतौ नहि खोलू; जरैत घर मे पुनः नहि जाऊ।"),
                new OfflineEmergencyRule("PREPARE",
                        "Know two escape routes from every room and test smoke alarms regularly.",
                        "प्रत्येक कमरे से बाहर निकलने के दो रास्ते जानें और अग्निशमन नंबर 101 याद रखें।",
                        "बचबाक दू टा रस्ता पहिने सं बुझि राखू आर 101 नंबर मोन राखू।")
        );
        registerPack(buildPack("PACK-FIRE-V1", EmergencyCategory.FIRE, "1.0.0", 72, fireRules, contacts,
                Map.of("en", "Official Fire Safety Pack", "hi", "अग्निकांड आपातकालीन सुरक्षा पैक", "mai", "आगि सुरक्षा पैक")));
    }

    private OfflineEmergencyPack buildPack(
            String packId,
            EmergencyCategory category,
            String version,
            int staleAfterHours,
            List<OfflineEmergencyRule> rules,
            Map<String, String> contacts,
            Map<String, String> titles
    ) {
        String contentToHash = packId + ":" + category.name() + ":" + version + ":" + rules.size();
        String checksum = computeSha256(contentToHash);
        return new OfflineEmergencyPack(
                packId,
                category,
                version,
                checksum,
                baseTimestamp,
                staleAfterHours,
                rules,
                contacts,
                titles
        );
    }

    private void registerPack(OfflineEmergencyPack pack) {
        packRegistry.put(pack.packId(), pack);
    }

    public OfflinePackManifest getManifest() {
        List<OfflinePackManifest.PackSummary> summaries = new ArrayList<>();
        for (OfflineEmergencyPack pack : packRegistry.values()) {
            summaries.add(new OfflinePackManifest.PackSummary(
                    pack.packId(),
                    pack.category().name(),
                    pack.version(),
                    pack.sha256Checksum(),
                    pack.rules().size(),
                    pack.staleAfterHours()
            ));
        }
        return new OfflinePackManifest("1.0.0", Instant.now(), Collections.unmodifiableList(summaries));
    }

    public Optional<OfflineEmergencyPack> getPack(String packId) {
        return Optional.ofNullable(packRegistry.get(packId));
    }

    public List<OfflineEmergencyPack> getAllPacks() {
        return List.copyOf(packRegistry.values());
    }

    public PackVerificationStatus verifyClientPack(String packId, String clientChecksum, Instant clientDownloadedAt) {
        OfflineEmergencyPack serverPack = packRegistry.get(packId);
        if (serverPack == null) {
            return PackVerificationStatus.NOT_FOUND;
        }

        if (clientChecksum == null || !clientChecksum.equalsIgnoreCase(serverPack.sha256Checksum())) {
            return PackVerificationStatus.CHECKSUM_MISMATCH;
        }

        if (clientDownloadedAt != null && serverPack.isStale(clientDownloadedAt)) {
            return PackVerificationStatus.STALE;
        }

        return PackVerificationStatus.UP_TO_DATE;
    }

    public enum PackVerificationStatus {
        UP_TO_DATE,
        STALE,
        CHECKSUM_MISMATCH,
        NOT_FOUND
    }

    private String computeSha256(String data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm missing", e);
        }
    }
}
