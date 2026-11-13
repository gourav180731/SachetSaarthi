import psutil
from fastapi import APIRouter
from app.config import settings
from app.core.language_registry import LanguageRegistry
from app.integration.spring_boot_client import SpringBootClient

router = APIRouter(tags=["Health & Capabilities"])
spring_client = SpringBootClient()


@router.get("/health")
async def get_health():
    mem = psutil.virtual_memory() if hasattr(psutil, "virtual_memory") else None
    spring_ok = await spring_client.check_health()

    return {
        "status": "UP",
        "service": settings.APP_NAME,
        "version": settings.VERSION,
        "spring_boot_connected": spring_ok,
        "vad_model": "Silero VAD (ONNX CPU)",
        "default_asr": settings.DEFAULT_ASR_PROVIDER,
        "default_tts": settings.DEFAULT_TTS_PROVIDER,
        "memory": {
            "total_gb": round(mem.total / 1e9, 2) if mem else None,
            "available_gb": round(mem.available / 1e9, 2) if mem else None,
            "percent_used": mem.percent if mem else None,
        },
    }


@router.get("/languages")
async def get_languages():
    """Returns the central 23-language registry with independent capability levels."""
    return {
        "total": len(LanguageRegistry.list_all()),
        "languages": [lang.model_dump() for lang in LanguageRegistry.list_all()],
    }
