from abc import ABC, abstractmethod
from typing import AsyncGenerator
from pydantic import BaseModel


class SynthesisResult(BaseModel):
    audio_bytes: bytes
    mime_type: str = "audio/wav"
    duration_ms: int
    provider: str


class BaseTTSProvider(ABC):
    @abstractmethod
    def synthesize(
        self,
        text: str,
        language: str = "hi",
        speed: float = 1.0,
    ) -> SynthesisResult:
        """Synthesizes text into complete audio WAV bytes."""
        pass

    @abstractmethod
    async def synthesize_stream(
        self,
        text: str,
        language: str = "hi",
        speed: float = 1.0,
    ) -> AsyncGenerator[bytes, None]:
        """Synthesizes text in streaming audio chunks (sentence by sentence)."""
        pass

    @abstractmethod
    def health(self) -> bool:
        """Provider status."""
        pass

    @property
    @abstractmethod
    def name(self) -> str:
        """Provider name."""
        pass
