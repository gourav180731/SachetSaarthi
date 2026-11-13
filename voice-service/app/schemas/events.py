"""
Pydantic Schemas for WebSocket Events and REST payloads.
"""

from typing import Optional, List, Any
from pydantic import BaseModel, Field


class WebSocketEvent(BaseModel):
    type: str
    session_id: Optional[str] = None
    data: Optional[Any] = None
    error: Optional[str] = None


class StartSessionPayload(BaseModel):
    conversation_id: str
    conversation_token: str
    language: str = "hi"


class AudioInputPayload(BaseModel):
    audio_base64: str
    is_final_turn: bool = False


class TranscriptionResponseSchema(BaseModel):
    text: str
    language: str
    confidence: float
    latency_ms: float
    low_confidence: bool
    provider: str


class SpeakRequestSchema(BaseModel):
    text: str
    language: str = "hi"
    speed: float = 1.0


class VoiceTurnRequestSchema(BaseModel):
    language: str = "hi"
    speed: float = 1.0
