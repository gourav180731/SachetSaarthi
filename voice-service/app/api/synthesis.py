from fastapi import APIRouter, Response, HTTPException
from app.providers.tts.local_wav import LocalWavTTSProvider
from app.providers.tts.indic_parler import IndicParlerTTSProvider
from app.schemas.events import SpeakRequestSchema

router = APIRouter(prefix="/api/v1/voice", tags=["Speech Synthesis (TTS)"])

wav_provider = LocalWavTTSProvider()
parler_provider = IndicParlerTTSProvider(fallback=wav_provider)


@router.post("/speak")
async def synthesize_speech(req: SpeakRequestSchema):
    """
    Synthesizes emergency advisory text into playable WAV audio.
    """
    if not req.text or not req.text.strip():
        raise HTTPException(status_code=400, detail="Text cannot be empty.")

    res = parler_provider.synthesize(
        text=req.text.strip(),
        language=req.language,
        speed=req.speed,
    )

    return Response(
        content=res.audio_bytes,
        media_type=res.mime_type,
        headers={
            "Content-Disposition": 'inline; filename="response.wav"',
            "X-TTS-Duration-Ms": str(res.duration_ms),
            "X-TTS-Provider": res.provider,
        },
    )
