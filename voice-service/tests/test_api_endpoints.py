import pytest
from unittest.mock import patch, AsyncMock
from httpx import AsyncClient, ASGITransport
from app.main import app
import app.api.health as health_module


@pytest.mark.asyncio
async def test_health_endpoint():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        with patch.object(health_module.spring_client, "check_health", new=AsyncMock(return_value=True)):
            res = await client.get("/health")
            assert res.status_code == 200
            data = res.json()
            assert data["status"] == "UP"
            assert data["spring_boot_connected"] is True
            assert "vad_model" in data
            assert "memory" in data


@pytest.mark.asyncio
async def test_languages_endpoint():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        res = await client.get("/languages")
        assert res.status_code == 200
        data = res.json()
        assert data["total"] == 23
        assert len(data["languages"]) == 23


@pytest.mark.asyncio
async def test_speak_endpoint():
    transport = ASGITransport(app=app)
    async with AsyncClient(transport=transport, base_url="http://test") as client:
        res = await client.post(
            "/api/v1/voice/speak",
            json={"text": "बाढ़ की स्थिति में ऊंचे स्थान पर जाएं।", "language": "hi", "speed": 1.0},
        )
        assert res.status_code == 200
        assert res.headers["content-type"] == "audio/wav"
        assert res.content.startswith(b"RIFF")
