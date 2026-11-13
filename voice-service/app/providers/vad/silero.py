"""
Silero VAD ONNX Implementation for Real-Time Speech Activity Detection.
Optimized for low-latency CPU inference via ONNX Runtime.
"""

import os
from typing import Tuple
import numpy as np
import onnxruntime as ort

from app.config import settings


class SileroVAD:
    def __init__(self, model_path: str = None, threshold: float = None):
        self.model_path = model_path or settings.SILERO_MODEL_PATH
        self.threshold = threshold or settings.VAD_THRESHOLD
        self.sample_rate = 16000

        if not os.path.exists(self.model_path):
            raise FileNotFoundError(f"Silero VAD ONNX model not found at: {self.model_path}")

        opts = ort.SessionOptions()
        opts.inter_op_num_threads = 1
        opts.intra_op_num_threads = 1
        opts.graph_optimization_level = ort.GraphOptimizationLevel.ORT_ENABLE_ALL

        self.session = ort.InferenceSession(
            self.model_path,
            sess_options=opts,
            providers=["CPUExecutionProvider"],
        )
        self.reset_states()

    def reset_states(self):
        """Resets hidden recurrent states for a new voice session."""
        self._state = np.zeros((2, 1, 128), dtype=np.float32)

    def is_speech(self, audio_chunk: np.ndarray) -> Tuple[bool, float]:
        """
        Processes a chunk of 16 kHz audio (recommended 512 samples / 32ms).
        Returns (is_speech_flag, speech_probability).
        """
        if len(audio_chunk) != 512:
            # Pad or trim to exactly 512 samples for Silero VAD v4/v5 ONNX contract
            if len(audio_chunk) < 512:
                chunk = np.pad(audio_chunk, (0, 512 - len(audio_chunk)), mode="constant")
            else:
                chunk = audio_chunk[:512]
        else:
            chunk = audio_chunk

        if chunk.dtype != np.float32:
            chunk = chunk.astype(np.float32)

        # Reshape to (1, 512)
        tensor_chunk = np.expand_dims(chunk, axis=0)
        sr_tensor = np.array(self.sample_rate, dtype=np.int64)

        ort_inputs = {
            "input": tensor_chunk,
            "state": self._state,
            "sr": sr_tensor,
        }

        out, new_state = self.session.run(None, ort_inputs)
        self._state = new_state
        prob = float(out[0][0])
        return prob >= self.threshold, prob
