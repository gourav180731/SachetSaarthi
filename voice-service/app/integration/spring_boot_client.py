"""
Spring Boot Backend Integration Client.
Submits transcribed citizen questions to Spring Boot's authoritative conversation API
where RAG, Alert Context Resolution, and EmergencySafetyEngine validation occur.
"""

import logging
from typing import Optional, List
from pydantic import BaseModel
import httpx

from app.config import settings

logger = logging.getLogger(__name__)


class DialogueResponse(BaseModel):
    conversation_id: str
    answer: str
    language: str
    grounding_status: str
    sequence_number: int
    sources: List[dict] = []
    limitations: List[str] = []
    is_safe: bool = True
    error_message: Optional[str] = None


class SpringBootClient:
    def __init__(self, base_url: str = None, timeout: float = None):
        self.base_url = (base_url or settings.SPRING_BOOT_URL).rstrip("/")
        self.timeout = timeout or settings.SPRING_BOOT_TIMEOUT_SECONDS

    async def check_health(self) -> bool:
        """Check if Spring Boot backend is healthy."""
        try:
            async with httpx.AsyncClient(timeout=1.0) as client:
                res = await client.get(f"{self.base_url}/api/v1/health")
                return res.status_code == 200
        except Exception as e:
            logger.warning(f"Spring Boot health check failed: {e}")
            return False

    async def create_conversation(self, initial_language: str = "hi") -> Optional[dict]:
        """Creates a conversation session on Spring Boot, returning conversationId and X-Conversation-Token."""
        url = f"{self.base_url}/api/v1/conversations"
        payload = {
            "preferredLanguage": initial_language,
            "initialLanguage": initial_language
        }
        try:
            async with httpx.AsyncClient(timeout=self.timeout) as client:
                res = await client.post(url, json=payload)
                if res.status_code == 201:
                    return res.json()
                logger.error(f"Failed to create conversation on Spring Boot: HTTP {res.status_code}")
                return None
        except Exception as e:
            logger.error(f"Error calling Spring Boot create conversation: {e}")
            return None

    async def send_message(
        self,
        conversation_id: str,
        token: str,
        question: str,
        language: str = "hi",
    ) -> DialogueResponse:
        """
        Sends recognized citizen speech to Spring Boot.
        Spring Boot verifies token ownership, resolves CAP alert context, retrieves approved knowledge,
        generates response with Ollama, validates with EmergencySafetyEngine, and commits the message turn.
        """
        url = f"{self.base_url}/api/v1/conversations/{conversation_id}/messages"
        headers = {
            "Content-Type": "application/json",
            "X-Conversation-Token": token,
        }
        payload = {
            "message": question,
            "question": question,
            "preferredLanguage": language,
        }

        try:
            async with httpx.AsyncClient(timeout=self.timeout) as client:
                res = await client.post(url, json=payload, headers=headers)

                if res.status_code == 200:
                    data = res.json()
                    return DialogueResponse(
                        conversation_id=str(data.get("conversationId", conversation_id)),
                        answer=data.get("answer", ""),
                        language=data.get("language", language),
                        grounding_status=data.get("groundingStatus", "GROUNDED"),
                        sequence_number=data.get("sequenceNumber", 1),
                        sources=data.get("sources", []),
                        limitations=data.get("limitations", []),
                        is_safe=True,
                    )
                elif res.status_code == 403:
                    logger.error("Session token validation failed on Spring Boot.")
                    return DialogueResponse(
                        conversation_id=conversation_id,
                        answer="सत्र अनधिकृत है। कृपया नया वार्तालाप सत्र प्रारंभ करें। (Session unauthorized. Please start a new session.)",
                        language=language,
                        grounding_status="UNAUTHORIZED",
                        sequence_number=0,
                        is_safe=False,
                        error_message="Unauthorized conversation token.",
                    )
                else:
                    logger.error(f"Spring Boot returned HTTP {res.status_code}: {res.text}")
                    return DialogueResponse(
                        conversation_id=conversation_id,
                        answer="आपातकालीन सुरक्षा सेवा से जुड़ने में समस्या हुई। कृपया आधिकारिक हेल्पलाइन 112 पर संपर्क करें।",
                        language=language,
                        grounding_status="SERVICE_ERROR",
                        sequence_number=0,
                        is_safe=False,
                        error_message=f"Backend HTTP error: {res.status_code}",
                    )
        except Exception as e:
            logger.error(f"Could not connect to Spring Boot backend: {e}")
            return DialogueResponse(
                conversation_id=conversation_id,
                answer="आपातकालीन बैकएंड अनुपलब्ध है। सुरक्षित स्थान पर रहें और स्थानीय प्रशासन के निर्देशों का पालन करें। आपातकालीन नंबर 112 डायल करें।",
                language=language,
                grounding_status="BACKEND_UNAVAILABLE",
                sequence_number=0,
                is_safe=False,
                error_message=str(e),
            )
