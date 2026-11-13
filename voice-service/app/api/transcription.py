from fastapi import APIRouter, UploadFile, File, Form, HTTPException
from typing import Optional

from app.core.audio_normalizer import AudioNormalizer, AudioValidationError
from app.providers.asr.faster_whisper import FasterWhisperASRProvider
from app.providers.asr.indic_conformer import IndicConformerASRProvider
from app.schemas.events import TranscriptionResponseSchema

router = APIRouter(prefix="/api/v1/voice", tags=["Speech Recognition (ASR)"])

whisper_provider = FasterWhisperASRProvider()
indic_provider = IndicConformerASRProvider(fallback_provider=whisper_provider)


@router.post("/transcribe", response_model=TranscriptionResponseSchema)
async def transcribe_audio(
    file: UploadFile = File(...),
    language: Optional[str] = Form(None),
    provider: Optional[str] = Form("auto"),
):
    """
    Validates uploaded audio (WAV, WebM, OGG, MP3), resamples to 16 kHz mono PCM,
    and performs speech recognition.
    """
    raw_bytes = await file.read()
    try:
        pcm_data, _ = AudioNormalizer.validate_and_normalize(raw_bytes)
    except AudioValidationError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        raise HTTPException(status_code=422, detail=f"Audio processing error: {str(e)}")

    # Route based on language preference or provider flag
    lang_clean = (language or "hi").lower().split("-")[0]
    if provider == "indic-conformer" or lang_clean in ("mai", "hi"):
        result = indic_provider.transcribe(pcm_data, language_hint=lang_clean)
    else:
        result = whisper_provider.transcribe(pcm_data, language_hint=lang_clean)

    return TranscriptionResponseSchema(
        text=result.text,
        language=result.language,
        confidence=result.confidence,
        latency_ms=result.latency_ms,
        low_confidence=result.low_confidence,
        provider=result.provider,
    )
