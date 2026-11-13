"""
Central Language Registry for SachetSaarthi.
Defines all 22 Eighth Schedule Indian languages plus English,
with independent capability levels for ASR, TTS, Translation,
and verified Emergency Readiness.
"""

from enum import Enum
from typing import Dict, Optional, List
from pydantic import BaseModel


class CapabilityStatus(str, Enum):
    AVAILABLE_AND_TESTED = "AVAILABLE_AND_TESTED"
    EXPERIMENTAL = "EXPERIMENTAL"
    TEXT_ONLY = "TEXT_ONLY"
    UNAVAILABLE = "UNAVAILABLE"
    NOT_YET_EVALUATED = "NOT_YET_EVALUATED"


class LanguageMetadata(BaseModel):
    id: str                         # e.g., 'hi'
    code_bcp47: str                 # e.g., 'hi-IN'
    english_name: str               # e.g., 'Hindi'
    native_name: str                # e.g., 'हिन्दी'
    script_code: str                # e.g., 'Deva'
    asr_code: str                   # e.g., 'hi'
    tts_code: str                   # e.g., 'hi-IN'
    asr_status: CapabilityStatus
    tts_status: CapabilityStatus
    translation_status: CapabilityStatus
    emergency_vocab_status: CapabilityStatus
    native_speaker_reviewed: bool
    fallback_language_id: str


REGISTRY: Dict[str, LanguageMetadata] = {
    # 1. Hindi (Primary Priority 1)
    "hi": LanguageMetadata(
        id="hi",
        code_bcp47="hi-IN",
        english_name="Hindi",
        native_name="हिन्दी",
        script_code="Deva",
        asr_code="hi",
        tts_code="hi-IN",
        asr_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        tts_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        translation_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=True,
        fallback_language_id="en",
    ),
    # 2. Maithili (Primary Priority 2)
    "mai": LanguageMetadata(
        id="mai",
        code_bcp47="mai-IN",
        english_name="Maithili",
        native_name="मैथिली",
        script_code="Deva",
        asr_code="mai",
        tts_code="mai-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.EXPERIMENTAL,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=True,
        fallback_language_id="hi",
    ),
    # 3. English (Primary Priority 3)
    "en": LanguageMetadata(
        id="en",
        code_bcp47="en-IN",
        english_name="English",
        native_name="English",
        script_code="Latn",
        asr_code="en",
        tts_code="en-IN",
        asr_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        tts_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        translation_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=True,
        fallback_language_id="hi",
    ),
    # 4. Bengali
    "bn": LanguageMetadata(
        id="bn",
        code_bcp47="bn-IN",
        english_name="Bengali",
        native_name="বাংলা",
        script_code="Beng",
        asr_code="bn",
        tts_code="bn-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 5. Marathi
    "mr": LanguageMetadata(
        id="mr",
        code_bcp47="mr-IN",
        english_name="Marathi",
        native_name="मराठी",
        script_code="Deva",
        asr_code="mr",
        tts_code="mr-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 6. Telugu
    "te": LanguageMetadata(
        id="te",
        code_bcp47="te-IN",
        english_name="Telugu",
        native_name="తెలుగు",
        script_code="Telu",
        asr_code="te",
        tts_code="te-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="en",
    ),
    # 7. Tamil
    "ta": LanguageMetadata(
        id="ta",
        code_bcp47="ta-IN",
        english_name="Tamil",
        native_name="தமிழ்",
        script_code="Taml",
        asr_code="ta",
        tts_code="ta-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="en",
    ),
    # 8. Gujarati
    "gu": LanguageMetadata(
        id="gu",
        code_bcp47="gu-IN",
        english_name="Gujarati",
        native_name="ગુજરાતી",
        script_code="Gujr",
        asr_code="gu",
        tts_code="gu-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 9. Urdu
    "ur": LanguageMetadata(
        id="ur",
        code_bcp47="ur-IN",
        english_name="Urdu",
        native_name="اردو",
        script_code="Arab",
        asr_code="ur",
        tts_code="ur-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 10. Kannada
    "kn": LanguageMetadata(
        id="kn",
        code_bcp47="kn-IN",
        english_name="Kannada",
        native_name="ಕನ್ನಡ",
        script_code="Knda",
        asr_code="kn",
        tts_code="kn-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="en",
    ),
    # 11. Odia
    "or": LanguageMetadata(
        id="or",
        code_bcp47="or-IN",
        english_name="Odia",
        native_name="ଓଡ଼ିଆ",
        script_code="Orya",
        asr_code="or",
        tts_code="or-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 12. Malayalam
    "ml": LanguageMetadata(
        id="ml",
        code_bcp47="ml-IN",
        english_name="Malayalam",
        native_name="മലയാളം",
        script_code="Mlym",
        asr_code="ml",
        tts_code="ml-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="en",
    ),
    # 13. Punjabi
    "pa": LanguageMetadata(
        id="pa",
        code_bcp47="pa-IN",
        english_name="Punjabi",
        native_name="ਪੰਜਾਬੀ",
        script_code="Guru",
        asr_code="pa",
        tts_code="pa-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 14. Assamese
    "as": LanguageMetadata(
        id="as",
        code_bcp47="as-IN",
        english_name="Assamese",
        native_name="অসমীয়া",
        script_code="Beng",
        asr_code="as",
        tts_code="as-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="en",
    ),
    # 15. Kashmiri
    "ks": LanguageMetadata(
        id="ks",
        code_bcp47="ks-IN",
        english_name="Kashmiri",
        native_name="کٲشُر",
        script_code="Arab",
        asr_code="ks",
        tts_code="ks-IN",
        asr_status=CapabilityStatus.NOT_YET_EVALUATED,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.NOT_YET_EVALUATED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="ur",
    ),
    # 16. Konkani
    "kok": LanguageMetadata(
        id="kok",
        code_bcp47="kok-IN",
        english_name="Konkani",
        native_name="कोंकणी",
        script_code="Deva",
        asr_code="kok",
        tts_code="kok-IN",
        asr_status=CapabilityStatus.NOT_YET_EVALUATED,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.NOT_YET_EVALUATED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="mr",
    ),
    # 17. Sanskrit
    "sa": LanguageMetadata(
        id="sa",
        code_bcp47="sa-IN",
        english_name="Sanskrit",
        native_name="संस्कृतम्",
        script_code="Deva",
        asr_code="sa",
        tts_code="sa-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 18. Sindhi
    "sd": LanguageMetadata(
        id="sd",
        code_bcp47="sd-IN",
        english_name="Sindhi",
        native_name="سنڌي",
        script_code="Arab",
        asr_code="sd",
        tts_code="sd-IN",
        asr_status=CapabilityStatus.NOT_YET_EVALUATED,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.NOT_YET_EVALUATED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 19. Dogri
    "doi": LanguageMetadata(
        id="doi",
        code_bcp47="doi-IN",
        english_name="Dogri",
        native_name="डोगरी",
        script_code="Deva",
        asr_code="doi",
        tts_code="doi-IN",
        asr_status=CapabilityStatus.NOT_YET_EVALUATED,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.NOT_YET_EVALUATED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 20. Manipuri (Meitei)
    "mni": LanguageMetadata(
        id="mni",
        code_bcp47="mni-IN",
        english_name="Manipuri",
        native_name="মৈতৈলোন্",
        script_code="Beng",
        asr_code="mni",
        tts_code="mni-IN",
        asr_status=CapabilityStatus.NOT_YET_EVALUATED,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.NOT_YET_EVALUATED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="en",
    ),
    # 21. Bodo
    "brx": LanguageMetadata(
        id="brx",
        code_bcp47="brx-IN",
        english_name="Bodo",
        native_name="बर'",
        script_code="Deva",
        asr_code="brx",
        tts_code="brx-IN",
        asr_status=CapabilityStatus.NOT_YET_EVALUATED,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.NOT_YET_EVALUATED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="as",
    ),
    # 22. Santali
    "sat": LanguageMetadata(
        id="sat",
        code_bcp47="sat-IN",
        english_name="Santali",
        native_name="ᱥᱟᱱᱛᱟᱲᱤ",
        script_code="Olck",
        asr_code="sat",
        tts_code="sat-IN",
        asr_status=CapabilityStatus.NOT_YET_EVALUATED,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.NOT_YET_EVALUATED,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
    # 23. Nepali (Special regional inclusion)
    "ne": LanguageMetadata(
        id="ne",
        code_bcp47="ne-IN",
        english_name="Nepali",
        native_name="नेपाली",
        script_code="Deva",
        asr_code="ne",
        tts_code="ne-IN",
        asr_status=CapabilityStatus.EXPERIMENTAL,
        tts_status=CapabilityStatus.TEXT_ONLY,
        translation_status=CapabilityStatus.EXPERIMENTAL,
        emergency_vocab_status=CapabilityStatus.AVAILABLE_AND_TESTED,
        native_speaker_reviewed=False,
        fallback_language_id="hi",
    ),
}


class LanguageRegistry:
    @staticmethod
    def get(language_id: str) -> LanguageMetadata:
        lang = language_id.lower().strip()
        if lang in REGISTRY:
            return REGISTRY[lang]
        # Check by BCP-47 prefix
        prefix = lang.split("-")[0]
        if prefix in REGISTRY:
            return REGISTRY[prefix]
        # Default safe fallback
        return REGISTRY["hi"]

    @staticmethod
    def list_all() -> List[LanguageMetadata]:
        return list(REGISTRY.values())

    @staticmethod
    def is_asr_supported(language_id: str) -> bool:
        meta = LanguageRegistry.get(language_id)
        return meta.asr_status in (
            CapabilityStatus.AVAILABLE_AND_TESTED,
            CapabilityStatus.EXPERIMENTAL,
        )

    @staticmethod
    def is_tts_supported(language_id: str) -> bool:
        meta = LanguageRegistry.get(language_id)
        return meta.tts_status in (
            CapabilityStatus.AVAILABLE_AND_TESTED,
            CapabilityStatus.EXPERIMENTAL,
        )
