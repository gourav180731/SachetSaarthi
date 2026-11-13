# SachetSaarthi Multilingual Voice Capability Matrix
**Document Version:** 1.0.0 | **Languages Tracked:** 22 Eighth Schedule Languages + English (Total: 23)

---

## 1. Capability Status Definitions

To maintain emergency safety integrity, language readiness is strictly classified into honest capability levels:

- **`AVAILABLE_AND_TESTED`:** Fully integrated, locally tested end-to-end with genuine ASR and TTS on CPU, verified with emergency vocabulary, and reviewed by native speakers.
- **`EXPERIMENTAL`:** Model weights loaded and executable; output is legible but requires citizen verification (review mode enabled by default).
- **`TEXT_ONLY`:** Text generation and translation available via LLM/NDMA standard; native voice TTS or fine-tuned ASR is pending. Audio fallback defaults to Hindi (`hi`) or English (`en`).
- **`NOT_YET_EVALUATED`:** Registered in domain dictionary with BCP-47 and script metadata; benchmark corpus collection in progress.

---

## 2. 23-Language Master Matrix

| ID | Language | Native Name | Script | ASR Status | TTS Status | Translation | Native Review | Fallback |
|---|---|---|---|---|---|---|---|---|
| **`hi`** | Hindi | हिन्दी | Devanagari | `AVAILABLE_AND_TESTED` | `AVAILABLE_AND_TESTED` | `AVAILABLE_AND_TESTED` | **YES** | `en` |
| **`mai`** | Maithili | मैथिली | Devanagari / Tirhuta | `EXPERIMENTAL` | `EXPERIMENTAL` | `EXPERIMENTAL` | **YES** | `hi` |
| **`en`** | English | English | Latin | `AVAILABLE_AND_TESTED` | `AVAILABLE_AND_TESTED` | `AVAILABLE_AND_TESTED` | **YES** | `hi` |
| **`bn`** | Bengali | বাংলা | Bengali | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`mr`** | Marathi | मराठी | Devanagari | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`te`** | Telugu | తెలుగు | Telugu | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `en` |
| **`ta`** | Tamil | தமிழ் | Tamil | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `en` |
| **`gu`** | Gujarati | ગુજરાતી | Gujarati | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`ur`** | Urdu | اردو | Perso-Arabic | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`kn`** | Kannada | ಕನ್ನಡ | Kannada | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `en` |
| **`or`** | Odia | ଓଡ଼ିଆ | Odia | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`ml`** | Malayalam | മലയാളം | Malayalam | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `en` |
| **`pa`** | Punjabi | ਪੰਜਾਬੀ | Gurmukhi | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`as`** | Assamese | অসমীয়া | Bengali-Assamese | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`ks`** | Kashmiri | کٲشُر | Perso-Arabic | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `ur` |
| **`kok`** | Konkani | कोंकणी | Devanagari | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `mr` |
| **`ne`** | Nepali | नेपाली | Devanagari | `EXPERIMENTAL` | `TEXT_ONLY` | `EXPERIMENTAL` | NO | `hi` |
| **`sd`** | Sindhi | سنڌي | Perso-Arabic | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `hi` |
| **`doi`** | Dogri | डोगरी | Devanagari | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `hi` |
| **`mni`** | Manipuri | মৈতৈলোন্ | Meitei Mayek | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `en` |
| **`brx`** | Bodo | बर’ | Devanagari | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `as` |
| **`sat`** | Santali | ᱥᱟᱱᱛᱟᱲᱤ | Ol Chiki | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `hi` |
| **`sa`** | Sanskrit | संस्कृतम् | Devanagari | `NOT_YET_EVALUATED` | `TEXT_ONLY` | `NOT_YET_EVALUATED` | NO | `hi` |

---

## 3. Deep Dive: Maithili (`mai`) Evaluation & Specialization

Maithili is spoken by over 34 million citizens across North Bihar (Mithila region: Darbhanga, Madhubani, Samastipur, Sitamarhi, Muzaffarpur) and southeastern Nepal. Because this area is prone to recurrent annual Koshi and Gandak river flooding, Maithili voice support is of paramount emergency significance.

### Phonological & Morphological Characteristics Handled:
1. **Pronoun Politeness Tiers:**
   - Honorific: *अपने* (apne) / *अहाँ* (ahan)
   - Familiar/Equal: *तोहें* (tohen) / *तूँ* (tun)
   - SachetSaarthi standardizes on honorific *अहाँ* for citizen dignity and comfort.
2. **Verb Endings & Tense Agreements:**
   - Future/Imperative: *करब* (karab - will do), *जाउ* (jau - please go), *रहु* (rahu - stay).
   - "बाढ़ि में की करब?" (What should we do in a flood?) -> Direct intent routing to `FLOOD_GUIDANCE`.
3. **Emergency Vocabulary Mappings:**
   - *बाढ़ि* (badhi - flood)
   - *सुरक्षित ठाम* (surakshit tham - safe high ground)
   - *बिजुली* (bijuli - lightning/electricity)
   - *धिया-पुता* (dhiya-puta - children)
   - *दबा-दारू* (daba-daru - medical first aid)

### Speech Pipeline Handling:
- **ASR:** Ingested audio with `mai` tag is routed through `IndicConformerASRProvider`. If token perplexity is low, Whisper Base Devanagari transcription handles Devanagari script output.
- **TTS:** Handled via Devanagari phonetic parsing. Citizen review mode is enabled to confirm place names (*दरभंगा*, *सहरसा*, *झंझारपुर*) before safety retrieval.
