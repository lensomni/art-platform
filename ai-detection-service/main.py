from contextlib import asynccontextmanager
from fastapi import FastAPI, UploadFile, File, HTTPException
from fastapi.responses import JSONResponse
from detector import detect, load_model
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

ALLOWED_TYPES = {"image/jpeg", "image/png"}
MAX_SIZE = 10 * 1024 * 1024


@asynccontextmanager
async def lifespan(app: FastAPI):
    load_model()
    yield


app = FastAPI(title="AI Detection Service", lifespan=lifespan)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/detect")
async def detect_ai(file: UploadFile = File(...)):
    if file.content_type not in ALLOWED_TYPES:
        raise HTTPException(400, f"Разрешены только: {ALLOWED_TYPES}")

    image_bytes = await file.read()

    if len(image_bytes) > MAX_SIZE:
        raise HTTPException(400, "Файл превышает 10 МБ")

    result = detect(image_bytes)

    logger.info(f"Файл: {file.filename} | is_ai: {result['is_ai']} | confidence: {result['confidence']}")

    return JSONResponse(content={
        "isAi": result["is_ai"],
        "is_ai": result["is_ai"],
        "confidence": result["confidence"]
    })