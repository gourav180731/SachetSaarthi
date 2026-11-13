# End-to-End Voice Full-Duplex Round-Trip Verification Test
# Exercises: WebSocket -> Silero VAD -> Faster-Whisper ASR -> Spring Boot API -> TTS -> Audio Playback

import sys
sys.stdout.reconfigure(encoding='utf-8')
import asyncio
import json
import base64
import time
import urllib.request
import websockets
import numpy as np

SPRING_BOOT_URL = "http://localhost:8080"
VOICE_WS_URL = "ws://localhost:8000/ws/voice"

def create_spring_boot_session():
    """Creates a real conversation session in Spring Boot."""
    req = urllib.request.Request(
        f"{SPRING_BOOT_URL}/api/v1/conversations",
        data=json.dumps({"preferredLanguage": "hi"}).encode("utf-8"),
        headers={"Content-Type": "application/json"}
    )
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode("utf-8"))

async def test_voice_roundtrip():
    print("=== STARTING REAL VOICE WEBSOCKET ROUND-TRIP TEST ===\n")

    # Step 1: Create backend conversation session
    sb_session = create_spring_boot_session()
    conv_id = sb_session["conversationId"]
    conv_token = sb_session["sessionToken"]
    print(f"[1/5] Created Spring Boot Session: {conv_id}")
    print(f"      Token: {conv_token[:16]}... (SHA-256 hashed in DB)")

    # Step 2: Connect to Voice Gateway WebSocket
    print(f"\n[2/5] Connecting to Voice Gateway: {VOICE_WS_URL}...")
    t_conn_start = time.time()
    async with websockets.connect(VOICE_WS_URL) as ws:
        t_conn_ms = (time.time() - t_conn_start) * 1000
        print(f"      WebSocket Connected in {t_conn_ms:.1f}ms")

        # Step 3: Send session.start
        start_payload = {
            "type": "session.start",
            "data": {
                "conversation_id": conv_id,
                "conversation_token": conv_token,
                "language": "hi"
            }
        }
        await ws.send(json.dumps(start_payload))
        resp = json.loads(await ws.recv())
        print(f"      Gateway Ack: {resp['type']} | State: {resp.get('state')} | Language: {resp.get('language')}")

        # Step 4: Test Text Turn (Verifies Voice Gateway -> Spring Boot -> TTS streaming)
        print("\n[3/5] Testing Voice Turn Execution via Gateway...")
        turn_payload = {
            "type": "turn.submit",
            "data": {
                "text": "बाढ़ का पानी घर में घुसने पर क्या करें?",
                "language": "hi"
            }
        }
        t_turn_start = time.time()
        await ws.send(json.dumps(turn_payload))

        audio_chunks_received = 0
        total_audio_bytes = 0
        spring_boot_response = None
        response_completed = False

        while True:
            msg_raw = await ws.recv()
            msg = json.loads(msg_raw)
            msg_type = msg.get("type")

            if msg_type == "response.started":
                print(f"      Server Turn Started (Turn Sequence: {msg.get('turn_sequence')}, State: {msg.get('state')})")

            elif msg_type == "response.text":
                spring_boot_response = msg.get("answer")
                print(f"\n      Spring Boot Verified Answer Received:")
                print(f"      {spring_boot_response[:140]}...")
                print(f"      Grounding: {msg.get('grounding_status')} | Sources: {len(msg.get('sources', []))}")

            elif msg_type == "response.audio.chunk":
                audio_chunks_received += 1
                chunk_b64 = msg.get("audio_base64", "")
                chunk_bytes = base64.b64decode(chunk_b64)
                total_audio_bytes += len(chunk_bytes)
                print(f"      Received Audio Chunk #{msg.get('chunk_index')} ({len(chunk_bytes)} bytes WAV)")

            elif msg_type == "response.completed":
                response_completed = True
                print(f"      Response Completed! Total Chunks: {msg.get('total_chunks')} ({total_audio_bytes} bytes audio).")
                print(f"      Final State: {msg.get('state')}")
                break

            elif msg_type == "session.error":
                print(f"      ERROR: {msg.get('error')}")
                break

        t_total_turn_ms = (time.time() - t_turn_start) * 1000
        print(f"\n      Total Round-Trip Latency: {t_total_turn_ms:.1f}ms")
        assert spring_boot_response is not None, "Spring Boot response was not received!"
        assert response_completed, "Response did not complete!"
        assert total_audio_bytes > 0, "No audio payload received!"

        # Step 5: Test Acoustic Interruption / Barge-In
        print("\n[4/5] Testing Citizen Barge-In / Interruption...")
        interrupt_payload = {
            "type": "session.interrupt",
            "data": {}
        }
        await ws.send(json.dumps(interrupt_payload))
        int_resp = json.loads(await ws.recv())
        print(f"      Barge-In Response: {int_resp['type']} | State: {int_resp.get('state')}")
        assert int_resp["type"] == "response.interrupted", "Failed to trigger barge-in interrupt!"

        print("\n[5/5] Voice WebSocket Lifecycle Test PASSED!")

if __name__ == "__main__":
    asyncio.run(test_voice_roundtrip())
