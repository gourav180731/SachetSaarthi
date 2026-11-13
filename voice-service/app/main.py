"""
SachetSaarthi Voice Gateway Main Application Entrypoint.
Production-oriented, local-first, privacy-preserving speech processing service.
"""

import logging
from contextlib import asynccontextmanager
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.config import settings
from app.api import health, transcription, synthesis, websocket

# Configure structured logging
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(levelname)s] %(name)s: %(message)s",
)
logger = logging.getLogger("sachetsaarthi-voice-gateway")


@asynccontextmanager
async def lifespan(app: FastAPI):
    logger.info(f"Starting {settings.APP_NAME} v{settings.VERSION} on port {settings.PORT}...")
    logger.info(f"Spring Boot target URL: {settings.SPRING_BOOT_URL}")
    logger.info(f"Silero VAD model: {settings.SILERO_MODEL_PATH}")
    logger.info(f"Default ASR: {settings.DEFAULT_ASR_PROVIDER}")
    logger.info(f"Default TTS: {settings.DEFAULT_TTS_PROVIDER}")
    yield
    logger.info(f"Shutting down {settings.APP_NAME}...")


app = FastAPI(
    title=settings.APP_NAME,
    version=settings.VERSION,
    description="Real-time Multilingual Speech Gateway for SachetSaarthi Emergency Assistance System",
    lifespan=lifespan,
)

# Cross-Origin Resource Sharing (CORS)
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Register routers
app.include_router(health.router)
app.include_router(transcription.router)
app.include_router(synthesis.router)
app.include_router(websocket.router)


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("app.main:app", host=settings.HOST, port=settings.PORT, reload=False)
