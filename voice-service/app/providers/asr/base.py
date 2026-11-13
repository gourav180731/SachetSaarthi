from abc import ABC, abstractmethod
from typing import Optional
from pydantic import BaseModel
import numpy as np


class TranscriptionResult(BaseModel):
    text: str
    language: str
    confidence: float
    latency_ms: float
    low_confidence: bool
    provider: str


class BaseASRProvider(ABC):
    @abstractmethod
    def transcribe(
        self,
        audio_pcm: np.ndarray,
        sample_rate: int = 16000,
        language_hint: Optional[str] = None,
    ) -> TranscriptionResult:
        """Transcribe normalized 16 kHz mono float32 PCM audio."""
        pass

    @abstractmethod
    def health(self) -> bool:
        """Returns provider readiness and health status."""
        pass

    @property
    @abstractmethod
    def name(self) -> str:
        """Provider identifier."""
        pass
