import sys
sys.stdout.reconfigure(encoding='utf-8')
import asyncio
import json
import base64
import time
import urllib.request
import websockets

SPRING_BOOT_URL = "http://localhost:8080"
VOICE_WS_URL = "ws://localhost:8000/ws/voice"

def create_spring_boot_session():
    req = urllib.request.Request(
        f"{SPRING_BOOT_URL}/api/v1/conversations",
        data=json.dumps({"preferredLanguage": "en"}).encode("utf-8"),
        headers={"Content-Type": "application/json"}
    )
    with urllib.request.urlopen(req) as resp:
        return json.loads(resp.read().decode("utf-8"))

async def test_voice_english():
    print("=== STARTING ENGLISH VOICE WEBSOCKET ROUND-TRIP TEST ===\n")
    sb_session = create_spring_boot_session()
    conv_id = sb_session["conversationId"]
    conv_token = sb_session["sessionToken"]
    print(f"Session: {conv_id}")

    async with websockets.connect(VOICE_WS_URL) as ws:
        await ws.send(json.dumps({
            "type": "session.start",
            "data": {
                "conversation_id": conv_id,
                "conversation_token": conv_token,
                "language": "en"
            }
        }))
        ack = json.loads(await ws.recv())
        print(f"Gateway Ack: {ack['type']} | Language: {ack.get('language')}")

        t_start = time.time()
        await ws.send(json.dumps({
            "type": "turn.submit",
            "data": {
                "text": "What should I do if floodwater is entering my home?",
                "language": "en"
            }
        }))

        chunks = 0
        total_bytes = 0
        answer = None
        while True:
            msg = json.loads(await ws.recv())
            mtype = msg.get("type")
            if mtype == "response.text":
                answer = msg.get("answer")
                print(f"Answer: {answer[:100]}...")
            elif mtype == "response.audio.chunk":
                chunks += 1
                total_bytes += len(base64.b64decode(msg.get("audio_base64", "")))
            elif mtype == "response.completed":
                print(f"Completed! Received {chunks} audio chunks ({total_bytes} bytes).")
                break

        latency_ms = (time.time() - t_start) * 1000
        print(f"Round-Trip Latency: {latency_ms:.1f}ms")
        assert answer is not None
        assert total_bytes > 0
        print("English Voice Round-Trip Test PASSED!\n")

if __name__ == "__main__":
    asyncio.run(test_voice_english())
