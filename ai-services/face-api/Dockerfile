FROM python:3.11-slim
WORKDIR /app
RUN pip install --no-cache-dir fastapi uvicorn numpy opencv-python-headless Pillow pydantic pydantic-settings
# Optional: add deepface for production
# RUN pip install --no-cache-dir deepface
COPY main.py .
ENV FACE_EMBEDDINGS_DIR=/app/data/embeddings
EXPOSE 8001
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8001"]
