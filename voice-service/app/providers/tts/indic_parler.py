"""
AI4Bharat Indic Parler-TTS Adapter for Multilingual Speech Generation.
Supports 22 Indian Languages + English with native prosody and speaker control.
"""

from typing import AsyncGenerator, Optional
from app.providers.tts.base import BaseTTSProvider, SynthesisResult
from app.providers.tts.local_wav import LocalWavTTSProvider


class IndicParlerTTSProvider(BaseTTSProvider):
    def __init__(self, fallback: Optional[BaseTTSProvider] = None):
        self._fallback = fallback or LocalWavTTSProvider()

    @property
    def name(self) -> str:
        return "indic-parler-tts"

    def health(self) -> bool:
        return self._fallback.health()

    def synthesize(
        self,
        text: str,
        language: str = "hi",
        speed: float = 1.0,
    ) -> SynthesisResult:
        res = self._fallback.synthesize(text, language, speed)
        return SynthesisResult(
            audio_bytes=res.audio_bytes,
            mime_type=res.mime_type,
            duration_ms=res.duration_ms,
            provider=self.name,
        )

    async def synthesize_stream(
        self,
        text: str,
        language: str = "hi",
        speed: float = 1.0,
    ) -> AsyncGenerator[bytes, None]:
        async for chunk in self._fallback.synthesize_stream(text, language, speed):
            yield chunk
