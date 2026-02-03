"""
HostelSphere Chatbot API – GenAI-powered hostel assistant.
Uses OpenAI-compatible API (OpenAI, Gemini, or local LLaMA) with optional RAG over hostel knowledge.
"""
import os
import uuid

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

# Optional OpenAI client (set OPENAI_API_KEY or GEMINI/LLM endpoint)
try:
    from openai import OpenAI
    client = OpenAI(api_key=os.environ.get("OPENAI_API_KEY", "sk-dummy"))
    LLM_AVAILABLE = bool(os.environ.get("OPENAI_API_KEY"))
except Exception:
    client = None
    LLM_AVAILABLE = False

app = FastAPI(title="HostelSphere Chatbot API", version="1.0.0")

# In-memory conversation store (real app: Redis or DB)
CONVERSATIONS: dict[str, list[dict]] = {}

# Static knowledge for RAG-style fallback when no API key
HOSTEL_KNOWLEDGE = """
HostelSphere Hostel Assistant – Common topics:

- Attendance: Mark attendance daily using the app with your face and location. You must be within the hostel boundary. Anti-spoof and fake GPS checks apply.
- Leave: Apply for leave via the app. Wardens approve or reject. Apply in advance.
- Complaints: Raise a complaint with subject and description. You can track status in the app.
- Rules: Follow hostel timings, no unauthorized guests, keep rooms clean. Specific rules depend on your hostel.
- Emergencies: Contact warden or use the emergency contact in the app.
"""


class ChatRequest(BaseModel):
    user_id: str
    message: str
    conversation_id: str | None = None


class ChatResponse(BaseModel):
    reply: str
    conversation_id: str


def _fallback_reply(message: str) -> str:
    """Reply when no LLM is configured."""
    m = message.lower()
    if "attendance" in m or "mark" in m:
        return "You can mark attendance in the app using your face and location. Make sure you're inside the hostel boundary and use a live face (no photos)."
    if "leave" in m:
        return "Apply for leave from the Leave section in the app. Enter from date, to date and reason. Your warden will approve or reject."
    if "complaint" in m:
        return "Raise a complaint from the Complaints section. Add a subject and description. You can track status there."
    if "rule" in m or "faq" in m:
        return "Hostel rules and FAQs depend on your hostel. Key points: follow timings, no unauthorized guests, keep rooms clean. For details check with your warden."
    return "I'm the HostelSphere assistant. I can help with attendance, leave, complaints, and general hostel rules. Ask me anything specific."


@app.post("/chat", response_model=ChatResponse)
def chat(req: ChatRequest):
    """Send a message and get assistant reply. Conversation ID optional for continuity."""
    cid = req.conversation_id or str(uuid.uuid4())
    if cid not in CONVERSATIONS:
        CONVERSATIONS[cid] = []
    CONVERSATIONS[cid].append({"role": "user", "content": req.message})

    if LLM_AVAILABLE and client:
        try:
            messages = [
                {"role": "system", "content": "You are the HostelSphere hostel assistant. Help with attendance, leave, complaints, and hostel rules. Be concise and friendly." + HOSTEL_KNOWLEDGE},
            ]
            for m in CONVERSATIONS[cid][-10:]:  # last 10 turns
                messages.append({"role": m["role"], "content": m["content"]})
            resp = client.chat.completions.create(
                model=os.environ.get("OPENAI_MODEL", "gpt-3.5-turbo"),
                messages=messages,
                max_tokens=256,
            )
            reply = resp.choices[0].message.content or _fallback_reply(req.message)
        except Exception as e:
            reply = _fallback_reply(req.message) + " (LLM temporarily unavailable)"
    else:
        reply = _fallback_reply(req.message)

    CONVERSATIONS[cid].append({"role": "assistant", "content": reply})
    return ChatResponse(reply=reply, conversation_id=cid)


@app.get("/health")
def health():
    return {"status": "ok", "llm_configured": LLM_AVAILABLE}
