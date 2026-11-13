import time
import logging
from typing import Optional
import numpy as np
from faster_whisper import WhisperModel

from app.config import settings
from app.providers.asr.base import BaseASRProvider, TranscriptionResult

logger = logging.getLogger(__name__)


class FasterWhisperASRProvider(BaseASRProvider):
    def __init__(
        self,
        model_size: str = None,
        compute_type: str = None,
        beam_size: int = None,
        cpu_threads: int = None,
    ):
        self._model_size = model_size or settings.WHISPER_MODEL_SIZE
        self._compute_type = compute_type or settings.WHISPER_COMPUTE_TYPE
        self._beam_size = beam_size or settings.WHISPER_BEAM_SIZE
        self._cpu_threads = cpu_threads or settings.WHISPER_CPU_THREADS
        self._model: Optional[WhisperModel] = None

    def _get_model(self) -> WhisperModel:
        """Lazy model initialization on first transcription request."""
        if self._model is None:
            logger.info(
                f"Loading faster-whisper model '{self._model_size}' on CPU "
                f"(compute_type={self._compute_type}, cpu_threads={self._cpu_threads})..."
            )
            start_t = time.time()
            self._model = WhisperModel(
                self._model_size,
                device="cpu",
                compute_type=self._compute_type,
                cpu_threads=self._cpu_threads,
            )
            logger.info(f"faster-whisper model loaded in {time.time() - start_t:.2f}s")
        return self._model

    @property
    def name(self) -> str:
        return f"faster-whisper-{self._model_size}"

    def health(self) -> bool:
        try:
            _ = self._get_model()
            return True
        except Exception as e:
            logger.error(f"faster-whisper health check failed: {e}")
            return False

    def transcribe(
        self,
        audio_pcm: np.ndarray,
        sample_rate: int = 16000,
        language_hint: Optional[str] = None,
    ) -> TranscriptionResult:
        start_t = time.time()
        model = self._get_model()

        # Map language hint
        effective_lang = None
        if language_hint and language_hint.lower() not in ("auto", "unknown", ""):
            effective_lang = language_hint.lower().split("-")[0]
            # If Maithili is requested, note that standard Whisper maps to hi/ne
            if effective_lang == "mai":
                effective_lang = "hi"

        try:
            segments, info = model.transcribe(
                audio_pcm,
                beam_size=self._beam_size,
                language=effective_lang,
                vad_filter=False,  # Handled by our dedicated Silero VAD
                word_timestamps=False,
            )

            text_segments = [s.text.strip() for s in segments]
            full_text = " ".join(text_segments).strip()
            detected_lang = info.language if info and info.language else (effective_lang or "hi")
            prob = info.language_probability if info else 0.90
            latency = (time.time() - start_t) * 1000.0

            # Low confidence check
            is_low_conf = prob < 0.50 or len(full_text) == 0

            return TranscriptionResult(
                text=full_text,
                language=detected_lang,
                confidence=round(prob, 2),
                latency_ms=round(latency, 2),
                low_confidence=is_low_conf,
                provider=self.name,
            )
        except Exception as e:
            logger.error(f"Transcription failed: {e}")
            latency = (time.time() - start_t) * 1000.0
            return TranscriptionResult(
                text="",
                language=language_hint or "unknown",
                confidence=0.0,
                latency_ms=round(latency, 2),
                low_confidence=True,
                provider=self.name,
            )
