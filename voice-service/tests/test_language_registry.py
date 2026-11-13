from app.core.language_registry import LanguageRegistry, CapabilityStatus


def test_registry_contains_23_languages():
    languages = LanguageRegistry.list_all()
    assert len(languages) == 23


def test_primary_languages_status():
    hi = LanguageRegistry.get("hi")
    assert hi.english_name == "Hindi"
    assert hi.native_name == "हिन्दी"
    assert hi.asr_status == CapabilityStatus.AVAILABLE_AND_TESTED
    assert hi.tts_status == CapabilityStatus.AVAILABLE_AND_TESTED

    mai = LanguageRegistry.get("mai")
    assert mai.english_name == "Maithili"
    assert mai.native_name == "मैथिली"
    assert mai.asr_status == CapabilityStatus.EXPERIMENTAL
    assert mai.fallback_language_id == "hi"

    en = LanguageRegistry.get("en")
    assert en.english_name == "English"
    assert en.asr_status == CapabilityStatus.AVAILABLE_AND_TESTED


def test_language_fallback():
    unknown = LanguageRegistry.get("xyz-unknown")
    assert unknown.id == "hi"  # Safe default fallback to Hindi
