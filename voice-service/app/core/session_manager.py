"""
Session Manager for SachetSaarthi Voice Gateway.
Maintains active voice sessions, conversation tokens, and timeout expiration.
"""

import time
from typing import Dict, Optional
from pydantic import BaseModel


class VoiceSession(BaseModel):
    session_id: str
    conversation_id: str
    conversation_token: str
    language: str = "hi"
    is_speaking: bool = False
    turn_sequence: int = 0
    created_at: float
    last_activity: float


class SessionManager:
    SESSION_TIMEOUT_SECONDS = 3600  # 1 hour

    def __init__(self):
        self._sessions: Dict[str, VoiceSession] = {}

    def create_session(
        self,
        session_id: str,
        conversation_id: str,
        conversation_token: str,
        language: str = "hi",
    ) -> VoiceSession:
        now = time.time()
        session = VoiceSession(
            session_id=session_id,
            conversation_id=conversation_id,
            conversation_token=conversation_token,
            language=language,
            created_at=now,
            last_activity=now,
        )
        self._sessions[session_id] = session
        return session

    def get_session(self, session_id: str) -> Optional[VoiceSession]:
        session = self._sessions.get(session_id)
        if session:
            if time.time() - session.last_activity > self.SESSION_TIMEOUT_SECONDS:
                del self._sessions[session_id]
                return None
            session.last_activity = time.time()
        return session

    def remove_session(self, session_id: str):
        if session_id in self._sessions:
            del self._sessions[session_id]
