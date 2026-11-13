import io
import pytest
import numpy as np
import soundfile as sf
from app.core.audio_normalizer import AudioNormalizer, AudioValidationError


def test_empty_audio_raises():
    with pytest.raises(AudioValidationError, match="Audio data is empty"):
        AudioNormalizer.validate_and_normalize(b"")


def test_valid_wav_normalized_to_16khz():
    # Generate 1.0 second 44.1 kHz stereo sine wave
    sr = 44100
    t = np.linspace(0, 1.0, sr, endpoint=False)
    wave_stereo = np.column_stack([0.3 * np.sin(2 * np.pi * 440 * t), 0.3 * np.sin(2 * np.pi * 440 * t)])
    buf = io.BytesIO()
    sf.write(buf, wave_stereo, sr, format="WAV")
    raw_bytes = buf.getvalue()

    pcm, duration = AudioNormalizer.validate_and_normalize(raw_bytes)

    assert isinstance(pcm, np.ndarray)
    assert pcm.ndim == 1  # Converted to mono
    assert len(pcm) == 16000  # Resampled to 16 kHz
    assert abs(duration - 1.0) < 0.05


def test_pcm_to_wav_roundtrip():
    pcm = np.sin(2 * np.pi * 440 * np.linspace(0, 0.5, 8000)).astype(np.float32)
    wav_bytes = AudioNormalizer.pcm_to_wav_bytes(pcm, 16000)
    assert wav_bytes.startswith(b"RIFF")
