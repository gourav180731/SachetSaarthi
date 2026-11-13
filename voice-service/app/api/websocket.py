"""
Real-Time Full-Duplex WebSocket Endpoint for SachetSaarthi Voice Conversations.
Supports live audio streaming, Silero VAD turn detection, barge-in interruption,
Spring Boot EmergencySafetyEngine integration, and chunked audio response streaming.
"""

import base64
import json
import logging
import uuid
import numpy as np
from fastapi import APIRouter, WebSocket, WebSocketDisconnect

from app.core.audio_normalizer import AudioNormalizer
from app.core.turn_manager import TurnDetector, VoiceState
from app.core.interruption_manager import InterruptionManager
from app.core.session_manager import SessionManager
from app.providers.asr.indic_conformer import IndicConformerASRProvider
from app.providers.tts.indic_parler import IndicParlerTTSProvider
from app.integration.spring_boot_client import SpringBootClient

logger = logging.getLogger(__name__)
router = APIRouter(tags=["Real-time Voice WebSocket"])

session_manager = SessionManager()
interruption_manager = InterruptionManager()
asr_provider = IndicConformerASRProvider()
tts_provider = IndicParlerTTSProvider()
spring_client = SpringBootClient()


@router.websocket("/ws/voice")
async def voice_websocket_endpoint(websocket: WebSocket):
    await websocket.accept()
    session_id = str(uuid.uuid4())
    turn_detector = TurnDetector()
    current_session = None

    try:
        while True:
            raw_msg = await websocket.receive_text()
            try:
                event = json.loads(raw_msg)
            except Exception:
                await websocket.send_json({"type": "session.error", "error": "Invalid JSON format."})
                continue

            event_type = event.get("type")
            data = event.get("data", {})

            # 1. Start Session
            if event_type == "session.start":
                conversation_id = data.get("conversation_id", "")
                conversation_token = data.get("conversation_token", "")
                language = data.get("language", "hi")

                current_session = session_manager.create_session(
                    session_id=session_id,
                    conversation_id=conversation_id,
                    conversation_token=conversation_token,
                    language=language,
                )
                turn_detector.reset()

                await websocket.send_json({
                    "type": "session.started",
                    "session_id": session_id,
                    "state": VoiceState.LISTENING.value,
                    "language": language,
                })
                continue

            if not current_session:
                await websocket.send_json({
                    "type": "session.error",
                    "error": "Session not initialized. Send 'session.start' first.",
                })
                continue

            # 2. Interruption from client (Manual Barge-In)
            if event_type == "session.interrupt":
                current_session.is_speaking = False
                turn_seq = interruption_manager.interrupt(session_id)
                await websocket.send_json({
                    "type": "response.interrupted",
                    "turn_sequence": turn_seq,
                    "state": VoiceState.INTERRUPTED.value,
                })
                continue

            # 3. Streamed Audio Input
            if event_type == "audio.input":
                audio_b64 = data.get("audio_base64", "")
                if not audio_b64:
                    continue

                try:
                    raw_audio_bytes = base64.b64decode(audio_b64)
                    pcm_chunk, _ = AudioNormalizer.validate_and_normalize(raw_audio_bytes)
                except Exception:
                    # Ignore corrupted partial packets without crashing
                    continue

                # Check if citizen started speaking while assistant is speaking (Acoustic Barge-in)
                if current_session.is_speaking:
                    is_speech, prob = turn_detector.vad.is_speech(pcm_chunk[:512])
                    if is_speech and prob > 0.65:
                        current_session.is_speaking = False
                        turn_seq = interruption_manager.interrupt(session_id)
                        await websocket.send_json({
                            "type": "response.interrupted",
                            "turn_sequence": turn_seq,
                            "reason": "acoustic_barge_in_detected",
                            "state": VoiceState.INTERRUPTED.value,
                        })

                # Feed chunk into Turn Detector
                state, turn_done, completed_audio = turn_detector.process_pcm_chunk(pcm_chunk)

                if state == VoiceState.SPEECH_DETECTED:
                    await websocket.send_json({
                        "type": "speech.started",
                        "state": VoiceState.SPEECH_DETECTED.value,
                    })

                if turn_done and completed_audio is not None and len(completed_audio) > 0:
                    await websocket.send_json({
                        "type": "speech.stopped",
                        "state": VoiceState.PROCESSING_AUDIO.value,
                    })
                    # Process completed turn automatically
                    await _execute_voice_turn(
                        websocket=websocket,
                        session=current_session,
                        audio_pcm=completed_audio,
                    )

            # 4. Explicit Turn Submit (Push-to-talk stop or edited transcript submission)
            elif event_type == "turn.submit":
                text_input = data.get("text", "").strip()
                audio_b64 = data.get("audio_base64", "")

                if text_input:
                    # Citizen reviewed/edited transcript or typed query
                    await _execute_text_turn(
                        websocket=websocket,
                        session=current_session,
                        text=text_input,
                    )
                elif audio_b64:
                    raw_bytes = base64.b64decode(audio_b64)
                    pcm_data, _ = AudioNormalizer.validate_and_normalize(raw_bytes)
                    await _execute_voice_turn(
                        websocket=websocket,
                        session=current_session,
                        audio_pcm=pcm_data,
                    )

    except WebSocketDisconnect:
        logger.info(f"WebSocket client disconnected: {session_id}")
    except Exception as e:
        logger.error(f"WebSocket error: {e}")
    finally:
        session_manager.remove_session(session_id)
        interruption_manager.clear_session(session_id)


async def _execute_voice_turn(
    websocket: WebSocket,
    session,
    audio_pcm: np.ndarray,
):
    """Executes full voice turn: ASR -> Spring Boot Dialogue -> Safety -> TTS Streaming."""
    await websocket.send_json({
        "type": "transcription.started",
        "state": VoiceState.TRANSCRIBING.value,
    })

    # 1. Automatic Speech Recognition
    asr_res = asr_provider.transcribe(audio_pcm, language_hint=session.language)

    if not asr_res.text:
        await websocket.send_json({
            "type": "transcription.final",
            "text": "",
            "language": asr_res.language,
            "error": "Speech could not be recognized. Please speak clearly or use text input.",
            "state": VoiceState.WAITING_FOR_FOLLOWUP.value,
        })
        return

    await websocket.send_json({
        "type": "transcription.final",
        "text": asr_res.text,
        "language": asr_res.language,
        "confidence": asr_res.confidence,
        "latency_ms": asr_res.latency_ms,
        "state": VoiceState.PROCESSING_QUESTION.value,
    })

    # 2. Forward to Spring Boot & Synthesize response
    await _execute_text_turn(websocket, session, asr_res.text)


async def _execute_text_turn(
    websocket: WebSocket,
    session,
    text: str,
):
    """Submits question to Spring Boot RAG & Safety Engine, then streams synthesized audio chunks."""
    turn_seq = interruption_manager.start_new_turn(session.session_id)
    session.turn_sequence = turn_seq
    session.is_speaking = True

    await websocket.send_json({
        "type": "response.started",
        "turn_sequence": turn_seq,
        "state": VoiceState.VALIDATING_RESPONSE.value,
    })

    # 1. Authoritative dialogue turn via Spring Boot
    dialogue_res = await spring_client.send_message(
        conversation_id=session.conversation_id,
        token=session.conversation_token,
        question=text,
        language=session.language,
    )

    if not interruption_manager.is_chunk_valid(session.session_id, turn_seq):
        logger.info("Turn was interrupted during Spring Boot evaluation; dropping response.")
        return

    # Broadcast approved grounded answer text
    await websocket.send_json({
        "type": "response.text",
        "turn_sequence": turn_seq,
        "answer": dialogue_res.answer,
        "language": dialogue_res.language,
        "grounding_status": dialogue_res.grounding_status,
        "sources": dialogue_res.sources,
        "limitations": dialogue_res.limitations,
        "state": VoiceState.SPEAKING.value,
    })

    # 2. Synthesize audio stream (sentence by sentence)
    chunk_index = 0
    try:
        async for chunk_bytes in tts_provider.synthesize_stream(
            text=dialogue_res.answer,
            language=dialogue_res.language,
            speed=1.0,
        ):
            # Verify interruption status before sending each chunk
            if not interruption_manager.is_chunk_valid(session.session_id, turn_seq):
                logger.info(f"Chunk {chunk_index} cancelled due to barge-in.")
                return

            chunk_b64 = base64.b64encode(chunk_bytes).decode("utf-8")
            await websocket.send_json({
                "type": "response.audio.chunk",
                "turn_sequence": turn_seq,
                "chunk_index": chunk_index,
                "audio_base64": chunk_b64,
                "mime_type": "audio/wav",
            })
            chunk_index += 1

        if interruption_manager.is_chunk_valid(session.session_id, turn_seq):
            session.is_speaking = False
            await websocket.send_json({
                "type": "response.completed",
                "turn_sequence": turn_seq,
                "total_chunks": chunk_index,
                "state": VoiceState.WAITING_FOR_FOLLOWUP.value,
            })
    except Exception as e:
        logger.error(f"Error during TTS streaming: {e}")
        session.is_speaking = False
        await websocket.send_json({
            "type": "response.completed",
            "turn_sequence": turn_seq,
            "error": "TTS synthesis partially failed; response text preserved.",
            "state": VoiceState.WAITING_FOR_FOLLOWUP.value,
        })
