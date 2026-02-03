"""
HostelSphere Geo API – geo-fencing and fake GPS detection.
Validates user location against hostel boundary and applies heuristics for fake GPS.
"""
import math
import os

from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="HostelSphere Geo API", version="1.0.0")

# Haversine distance in meters
def haversine_meters(lat1: float, lon1: float, lat2: float, lon2: float) -> float:
    R = 6371000  # Earth radius in meters
    phi1 = math.radians(lat1)
    phi2 = math.radians(lat2)
    dphi = math.radians(lat2 - lat1)
    dlam = math.radians(lon2 - lon1)
    a = math.sin(dphi / 2) ** 2 + math.cos(phi1) * math.cos(phi2) * math.sin(dlam / 2) ** 2
    c = 2 * math.atan2(math.sqrt(a), math.sqrt(1 - a))
    return R * c


class ValidateRequest(BaseModel):
    center_lat: float
    center_lng: float
    radius_meters: int
    user_lat: float
    user_lng: float


class ValidateResponse(BaseModel):
    within_fence: bool
    suspected_fake_gps: bool


def _suspected_fake_gps(user_lat: float, user_lng: float) -> bool:
    """
    Heuristics for fake GPS:
    - Exact integer or round coordinates (e.g. 28.0, 77.0)
    - Zero altitude / mock locations often at 0,0 or round numbers
    - Speed/accuracy can be passed from client in a real impl
    """
    if abs(user_lat) < 1e-6 and abs(user_lng) < 1e-6:
        return True
    # Round coordinates (e.g. 28.0, 77.0) often used in mock locations
    if user_lat == round(user_lat) and user_lng == round(user_lng):
        return True
    # Impossible locations
    if abs(user_lat) > 90 or abs(user_lng) > 180:
        return True
    return False


@app.post("/validate", response_model=ValidateResponse)
def validate(req: ValidateRequest):
    """Validate user location: within geo-fence and not suspected fake GPS."""
    distance = haversine_meters(
        req.center_lat, req.center_lng,
        req.user_lat, req.user_lng,
    )
    within_fence = distance <= req.radius_meters
    suspected_fake_gps = _suspected_fake_gps(req.user_lat, req.user_lng)
    return ValidateResponse(
        within_fence=within_fence,
        suspected_fake_gps=suspected_fake_gps,
    )


@app.get("/health")
def health():
    return {"status": "ok"}
