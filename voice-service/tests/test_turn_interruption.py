from app.core.interruption_manager import InterruptionManager
from app.core.turn_manager import TurnDetector, VoiceState
import numpy as np


def test_interruption_bumping():
    mgr = InterruptionManager()
    session_id = "test-session-123"

    turn_1 = mgr.start_new_turn(session_id)
    assert turn_1 == 1
    assert mgr.is_chunk_valid(session_id, turn_1) is True

    # Interruption occurs
    turn_2 = mgr.interrupt(session_id)
    assert turn_2 == 2
    # Turn 1 chunk is now invalidated!
    assert mgr.is_chunk_valid(session_id, turn_1) is False
    assert mgr.is_chunk_valid(session_id, turn_2) is True


def test_turn_detector_initial_state():
    td = TurnDetector()
    td.reset()
    assert td.state == VoiceState.LISTENING

    # Feed silence chunk (512 samples of zeros)
    silence = np.zeros(512, dtype=np.float32)
    state, turn_done, _ = td.process_pcm_chunk(silence)
    assert state == VoiceState.LISTENING
    assert turn_done is False
