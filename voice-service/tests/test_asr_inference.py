import numpy as np
from app.providers.asr.faster_whisper import FasterWhisperASRProvider
from app.providers.asr.indic_conformer import IndicConformerASRProvider


def test_faster_whisper_provider():
    provider = FasterWhisperASRProvider(model_size="tiny", compute_type="int8")
    assert provider.name == "faster-whisper-tiny"

    # 1.5 seconds of a gentle tone simulating audio
    t = np.linspace(0, 1.5, int(1.5 * 16000), endpoint=False)
    audio = (0.2 * np.sin(2 * np.pi * 300 * t)).astype(np.float32)

    res = provider.transcribe(audio, sample_rate=16000, language_hint="hi")
    assert res is not None
    assert res.latency_ms > 0
    assert res.provider == "faster-whisper-tiny"


def test_indic_conformer_provider():
    provider = IndicConformerASRProvider()
    assert provider.name == "indic-conformer"

    t = np.linspace(0, 1.0, 16000, endpoint=False)
    audio = (0.1 * np.sin(2 * np.pi * 440 * t)).astype(np.float32)

    # Test with Maithili language hint
    res = provider.transcribe(audio, sample_rate=16000, language_hint="mai")
    assert res.language == "mai"
    assert res.provider == "indic-conformer"
