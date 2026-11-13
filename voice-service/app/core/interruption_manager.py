"""
Interruption (Barge-In) Manager.
Prevents stale audio playback by invalidating in-flight TTS generation and streaming chunks
whenever new citizen speech is detected during assistant playback.
"""

import logging
from typing import Dict

logger = logging.getLogger(__name__)


class InterruptionManager:
    def __init__(self):
        # Maps session_id -> current valid response turn sequence ID
        self._active_turn_ids: Dict[str, int] = {}

    def start_new_turn(self, session_id: str) -> int:
        """Starts a new response sequence turn, incrementing sequence counter."""
        current_seq = self._active_turn_ids.get(session_id, 0) + 1
        self._active_turn_ids[session_id] = current_seq
        return current_seq

    def interrupt(self, session_id: str) -> int:
        """
        Triggers barge-in interruption.
        Immediately increments the turn ID so that any pending audio chunks
        associated with the previous turn are recognized as invalid and dropped.
        """
        new_seq = self._active_turn_ids.get(session_id, 0) + 1
        self._active_turn_ids[session_id] = new_seq
        logger.info(f"Barge-in: Session {session_id} interrupted. Turn sequence advanced to {new_seq}")
        return new_seq

    def is_chunk_valid(self, session_id: str, turn_sequence: int) -> bool:
        """Checks if a queued or generated audio chunk belongs to the current non-interrupted turn."""
        active = self._active_turn_ids.get(session_id, 0)
        return active == turn_sequence

    def clear_session(self, session_id: str):
        if session_id in self._active_turn_ids:
            del self._active_turn_ids[session_id]
