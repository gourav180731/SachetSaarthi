import os
from pydantic_settings import BaseSettings
from pydantic import Field


class VoiceGatewaySettings(BaseSettings):
    # Service Information
    APP_NAME: str = "SachetSaarthi Voice Gateway"
    VERSION: str = "1.0.0"
    ENVIRONMENT: str = Field(default="development")
    PORT: int = Field(default=8000)
    HOST: str = Field(default="0.0.0.0")

    # Spring Boot Integration
    SPRING_BOOT_URL: str = Field(default="http://localhost:8080")
    SPRING_BOOT_TIMEOUT_SECONDS: float = Field(default=15.0)

    # Audio Constraints
    SAMPLE_RATE: int = 16000
    CHANNELS: int = 1
    MAX_AUDIO_SIZE_MB: int = 25
    MAX_DURATION_SECONDS: int = 60
    MIN_AUDIO_DURATION_SECONDS: float = 0.3

    # VAD Settings (Silero ONNX)
    SILERO_MODEL_PATH: str = Field(
        default=os.path.join(
            os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
            "models",
            "silero_vad.onnx",
        )
    )
    VAD_THRESHOLD: float = 0.50
    VAD_MIN_SPEECH_DURATION_MS: int = 250
    VAD_MIN_SILENCE_DURATION_MS: int = 700

    # ASR Settings
    DEFAULT_ASR_PROVIDER: str = Field(default="faster-whisper")
    WHISPER_MODEL_SIZE: str = Field(default="base")
    WHISPER_COMPUTE_TYPE: str = Field(default="int8")
    WHISPER_BEAM_SIZE: int = 3
    WHISPER_CPU_THREADS: int = 4

    # TTS Settings
    DEFAULT_TTS_PROVIDER: str = Field(default="local-wav")
    TTS_DEFAULT_SPEED: float = 1.0

    # Security & CORS
    CORS_ORIGINS: list[str] = [
        "http://localhost:5173",
        "http://127.0.0.1:5173",
        "http://localhost:8080",
        "http://127.0.0.1:8080",
    ]

    model_config = {
        "env_file": ".env",
        "env_file_encoding": "utf-8",
        "extra": "ignore",
    }


settings = VoiceGatewaySettings()
