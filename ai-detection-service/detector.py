import io
import logging
from PIL import Image

logger = logging.getLogger(__name__)

MODEL_NAME = "Organika/sdxl-detector"
AI_THRESHOLD = 0.15          # ← сильно снизили
AI_LABEL = "artificial"

detector = None

def load_model():
    global detector
    try:
        logger.info(f"Загрузка модели {MODEL_NAME}...")
        from transformers import pipeline
        detector = pipeline("image-classification", model=MODEL_NAME)
        logger.info("Модель загружена успешно")
    except Exception as e:
        logger.error(f"Ошибка загрузки модели: {e}")
        detector = None

def detect(image_bytes: bytes) -> dict:
    if detector is None:
        logger.warning("Модель не загружена, возвращаем fallback")
        return {"is_ai": False, "confidence": 0.0}

    try:
        image = Image.open(io.BytesIO(image_bytes)).convert("RGB")
        results = detector(image)
        logger.info(f"Сырые результаты модели: {results}")

        # Ищем score для artificial
        ai_score = next(
            (r["score"] for r in results if r["label"] == AI_LABEL), 0.0
        )

        # Дополнительная логика: если artificial > human — тоже считаем ИИ
        human_score = next(
            (r["score"] for r in results if r["label"] == "human"), 0.0
        )

        is_ai = (ai_score > AI_THRESHOLD) or (ai_score > human_score)

        return {
            "is_ai": is_ai,
            "confidence": round(ai_score, 4)
        }

    except Exception as e:
        logger.error(f"Ошибка детекции: {e}")
        return {"is_ai": False, "confidence": 0.0}