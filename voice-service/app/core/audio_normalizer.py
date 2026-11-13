"""
Audio Normalization and Format Validation Pipeline for SachetSaarthi.
Converts incoming audio (WebM, WAV, OGG, MP3) into standardized 16 kHz mono PCM.
"""

import io
import math
from typing import Tuple
import numpy as np
import soundfile as sf
from scipy.signal import resample_poly

from app.config import settings


class AudioValidationError(Exception):
    """Raised when uploaded or streamed audio fails security or formatting validation."""
    pass


class AudioNormalizer:
    TARGET_SR = settings.SAMPLE_RATE  # 16000 Hz
    MAX_BYTES = settings.MAX_AUDIO_SIZE_MB * 1024 * 1024
    MAX_DURATION = settings.MAX_DURATION_SECONDS
    MIN_DURATION = settings.MIN_AUDIO_DURATION_SECONDS

    @classmethod
    def validate_and_normalize(cls, raw_bytes: bytes) -> Tuple[np.ndarray, float]:
        """
        Validates audio bytes, reads through soundfile/PyAV, resamples to 16kHz mono float32,
        and returns (normalized_audio_array, duration_seconds).
        """
        if not raw_bytes or len(raw_bytes) == 0:
            raise AudioValidationError("Audio data is empty.")

        if len(raw_bytes) > cls.MAX_BYTES:
            raise AudioValidationError(
                f"Audio payload size ({len(raw_bytes)} bytes) exceeds maximum permitted limit ({cls.MAX_BYTES} bytes)."
            )

        # Inspect binary magic signatures
        is_wav = raw_bytes.startswith(b"RIFF")
        is_webm = raw_bytes.startswith(b"\x1a\x45\xdf\xa3")
        is_ogg = raw_bytes.startswith(b"OggS")
        is_mp3 = raw_bytes.startswith(b"\xff\xfb") or raw_bytes.startswith(b"ID3")

        if not (is_wav or is_webm or is_ogg or is_mp3):
            # Allow fallback if soundfile can decode it, otherwise fail
            pass

        try:
            with io.BytesIO(raw_bytes) as bio:
                data, sr = sf.read(bio, dtype="float32", always_2d=True)
        except Exception as e:
            raise AudioValidationError(f"Could not decode audio stream: {str(e)}")

        if data.size == 0:
            raise AudioValidationError("Decoded audio contains 0 samples.")

        # Convert stereo/multichannel to mono
        if data.shape[1] > 1:
            mono_data = np.mean(data, axis=1)
        else:
            mono_data = data[:, 0]

        # Resample to 16 kHz if necessary
        if sr != cls.TARGET_SR:
            gcd = math.gcd(sr, cls.TARGET_SR)
            up = cls.TARGET_SR // gcd
            down = sr // gcd
            mono_data = resample_poly(mono_data, up, down).astype(np.float32)

        duration_sec = len(mono_data) / float(cls.TARGET_SR)

        if duration_sec < cls.MIN_DURATION:
            raise AudioValidationError(
                f"Audio duration ({duration_sec:.2f}s) is shorter than minimum threshold ({cls.MIN_DURATION}s)."
            )

        if duration_sec > cls.MAX_DURATION:
            raise AudioValidationError(
                f"Audio duration ({duration_sec:.2f}s) exceeds maximum permitted threshold ({cls.MAX_DURATION}s)."
            )

        # Handle extreme clipping or DC offset
        mono_data = np.clip(mono_data, -1.0, 1.0)
        mean_offset = np.mean(mono_data)
        if abs(mean_offset) > 0.05:
            mono_data = mono_data - mean_offset

        # Check for near-total silence
        rms = np.sqrt(np.mean(mono_data**2))
        if rms < 1e-4:
            # Low volume warning or silence
            pass

        return mono_data, duration_sec

    @classmethod
    def pcm_to_wav_bytes(cls, pcm_data: np.ndarray, sample_rate: int = 16000) -> bytes:
        """Converts normalized float32 PCM numpy array into playable WAV bytes."""
        buffer = io.BytesIO()
        sf.write(buffer, pcm_data, sample_rate, format="WAV", subtype="PCM_16")
        return buffer.getvalue()
