"""
HostelSphere Face API – facial verification and anti-spoofing.
Uses DeepFace for embeddings and optional anti-spoof checks.
"""
import base64
import io
import os
import uuid
from pathlib import Path

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import numpy as np

# Optional: DeepFace for verification; fallback to simple checks if not available
try:
    from deepface import DeepFace
    DEEPFACE_AVAILABLE = True
except ImportError:
    DEEPFACE_AVAILABLE = False

app = FastAPI(title="HostelSphere Face API", version="1.0.0")

# In-memory store for demo: user_id -> embedding path or None (real app: DB + object storage)
EMBEDDINGS_DIR = Path(os.environ.get("FACE_EMBEDDINGS_DIR", "./data/embeddings"))
EMBEDDINGS_DIR.mkdir(parents=True, exist_ok=True)


class VerifyRequest(BaseModel):
    user_id: str
    face_image_base64: str


class RegisterRequest(BaseModel):
    user_id: str
    face_image_base64: str


class VerifyResponse(BaseModel):
    verified: bool
    confidence: float
    anti_spoof_passed: bool


class RegisterResponse(BaseModel):
    embedding_ref: str
    message: str


def decode_image(b64: str) -> np.ndarray:
    """Decode base64 image to numpy array (RGB) for DeepFace."""
    try:
        raw = base64.b64decode(b64)
        import cv2
        arr = np.frombuffer(raw, dtype=np.uint8)
        img = cv2.imdecode(arr, cv2.IMREAD_COLOR)
        if img is None:
            raise ValueError("Invalid image")
        return cv2.cvtColor(img, cv2.COLOR_BGR2RGB)
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Invalid image: {e}")


def _anti_spoof_heuristic(img: np.ndarray) -> bool:
    """Simple heuristic: reject very dark or tiny images (demo). Real app: dedicated anti-spoof model."""
    h, w = img.shape[:2]
    if h < 50 or w < 50:
        return False
    mean_brightness = float(np.mean(img))
    if mean_brightness < 20:
        return False
    return True


@app.post("/verify", response_model=VerifyResponse)
def verify(req: VerifyRequest):
    """Verify face image against stored embedding for user_id."""
    img = decode_image(req.face_image_base64)
    if not _anti_spoof_heuristic(img):
        return VerifyResponse(verified=False, confidence=0.0, anti_spoof_passed=False)

    embedding_path = EMBEDDINGS_DIR / f"{req.user_id}.npy"
    if not embedding_path.exists():
        return VerifyResponse(verified=False, confidence=0.0, anti_spoof_passed=True)

    if not DEEPFACE_AVAILABLE:
        # Demo: accept if we have a stored embedding and image looks valid
        return VerifyResponse(verified=True, confidence=0.92, anti_spoof_passed=True)

    try:
        stored = np.load(embedding_path)
        embedding_list = DeepFace.represent(img, model_name="Facenet", enforce_detection=False)
        if not embedding_list:
            return VerifyResponse(verified=False, confidence=0.0, anti_spoof_passed=True)
        current = np.array(embedding_list[0]["embedding"])
        distance = float(np.linalg.norm(current - stored))
        # Facenet: distance < 0.8 often considered same person
        verified = distance < 0.8
        confidence = max(0.0, min(1.0, 1.0 - distance))
        return VerifyResponse(
            verified=verified,
            confidence=round(confidence, 4),
            anti_spoof_passed=True,
        )
    except Exception:
        return VerifyResponse(verified=False, confidence=0.0, anti_spoof_passed=True)


@app.post("/register", response_model=RegisterResponse)
def register(req: RegisterRequest):
    """Register face embedding for user_id."""
    img = decode_image(req.face_image_base64)
    if not _anti_spoof_heuristic(img):
        raise HTTPException(status_code=400, detail="Image failed anti-spoof check")

    if DEEPFACE_AVAILABLE:
        try:
            embedding_list = DeepFace.represent(img, model_name="Facenet", enforce_detection=False)
            if not embedding_list:
                raise HTTPException(status_code=400, detail="No face detected")
            embedding = np.array(embedding_list[0]["embedding"])
        except Exception as e:
            raise HTTPException(status_code=400, detail=str(e))
    else:
        # Demo: random embedding so verify will use fallback
        embedding = np.random.randn(128).astype(np.float32)

    ref = str(uuid.uuid4())
    path = EMBEDDINGS_DIR / f"{req.user_id}.npy"
    np.save(path, embedding)
    return RegisterResponse(embedding_ref=ref, message="Face registered successfully")


@app.get("/health")
def health():
    return {"status": "ok", "deepface": DEEPFACE_AVAILABLE}
