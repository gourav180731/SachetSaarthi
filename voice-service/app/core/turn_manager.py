"""
Conversational Turn Manager.
Manages the 17 explicit voice interaction states and tracks speech activity over time
to detect natural turn completion without cutting off slow speakers.
"""

from enum import Enum
import time
import numpy as np
from typing import Optional, Tuple

from app.config import settings
from app.providers.vad.silero import SileroVAD


class VoiceState(str, Enum):
    IDLE = "IDLE"
    REQUESTING_MICROPHONE = "REQUESTING_MICROPHONE"
    LISTENING = "LISTENING"
    SPEECH_DETECTED = "SPEECH_DETECTED"
    PROCESSING_AUDIO = "PROCESSING_AUDIO"
    TRANSCRIBING = "TRANSCRIBING"
    TRANSCRIPT_REVIEW = "TRANSCRIPT_REVIEW"
    PROCESSING_QUESTION = "PROCESSING_QUESTION"
    VALIDATING_RESPONSE = "VALIDATING_RESPONSE"
    GENERATING_SPEECH = "GENERATING_SPEECH"
    SPEAKING = "SPEAKING"
    INTERRUPTED = "INTERRUPTED"
    WAITING_FOR_FOLLOWUP = "WAITING_FOR_FOLLOWUP"
    NETWORK_DEGRADED = "NETWORK_DEGRADED"
    SERVICE_UNAVAILABLE = "SERVICE_UNAVAILABLE"
    FALLBACK_GUIDANCE = "FALLBACK_GUIDANCE"
    SESSION_ENDED = "SESSION_ENDED"


class TurnDetector:
    def __init__(
        self,
        vad: Optional[SileroVAD] = None,
        min_speech_ms: int = None,
        min_silence_ms: int = None,
    ):
        self.vad = vad or SileroVAD()
        self.min_speech_ms = min_speech_ms or settings.VAD_MIN_SPEECH_DURATION_MS
        self.min_silence_ms = min_silence_ms or settings.VAD_MIN_SILENCE_DURATION_MS

        self.state = VoiceState.IDLE
        self.speech_start_time: Optional[float] = None
        self.last_speech_time: Optional[float] = None
        self.audio_buffer: list[np.ndarray] = []

    def reset(self):
        self.state = VoiceState.LISTENING
        self.speech_start_time = None
        self.last_speech_time = None
        self.audio_buffer.clear()
        self.vad.reset_states()

    def process_pcm_chunk(self, chunk: np.ndarray) -> Tuple[VoiceState, bool, Optional[np.ndarray]]:
        """
        Processes incoming 16 kHz audio chunk (typically 512 samples / 32ms).
        Returns (current_state, turn_completed_flag, completed_audio_if_turn_done).
        """
        now = time.time()
        is_speech, prob = self.vad.is_speech(chunk)

        if is_speech:
            if self.speech_start_time is None:
                self.speech_start_time = now
            self.last_speech_time = now
            self.audio_buffer.append(chunk)

            # Check if minimum speech duration reached
            speech_duration_ms = (now - self.speech_start_time) * 1000.0
            if speech_duration_ms >= self.min_speech_ms:
                self.state = VoiceState.SPEECH_DETECTED
        else:
            if self.speech_start_time is not None:
                # We were in speech, now experiencing silence
                self.audio_buffer.append(chunk)
                silence_duration_ms = (now - self.last_speech_time) * 1000.0

                if silence_duration_ms >= self.min_silence_ms:
                    # Turn complete!
                    self.state = VoiceState.PROCESSING_AUDIO
                    full_audio = np.concatenate(self.audio_buffer) if self.audio_buffer else np.array([], dtype=np.float32)
                    self.reset()
                    return VoiceState.PROCESSING_AUDIO, True, full_audio

        return self.state, False, None
