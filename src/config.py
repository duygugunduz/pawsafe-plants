"""PawSafe Plants – ortak ayarlar.

Tüm defterler ve betikler ayarları buradan okur; böylece seed, görüntü boyutu
ve klasör yolları tek bir yerde tanımlı olur.
"""

import os
import random
from pathlib import Path

import numpy as np

# ---------------------------------------------------------------------------
# 1) Tekrarlanabilirlik: sabit seed
# ---------------------------------------------------------------------------
SEED = 42


def set_seed(seed: int = SEED) -> None:
    """Python, NumPy ve TensorFlow'un rastgele sayı üreticilerini sabitler.

    Aynı seed ile kod her çalıştığında veri bölme, karıştırma ve ağırlıkların
    başlangıç değerleri aynı olur.
    """
    os.environ["PYTHONHASHSEED"] = str(seed)  # Python'un hash rastgeleliği
    random.seed(seed)                          # Python'un random modülü
    np.random.seed(seed)                       # NumPy (ör. karıştırma)
    try:
        import tensorflow as tf
        tf.random.set_seed(seed)               # TensorFlow (ağırlık başlatma, dropout)
    except ImportError:
        pass  # TensorFlow kurulu değilse (ör. yalnızca veri adımları) sorun değil


# ---------------------------------------------------------------------------
# 2) Klasör yolları
# ---------------------------------------------------------------------------
# PROJECT_ROOT ortam değişkeni verilirse onu kullan (Colab için),
# verilmezse bu dosyanın bir üst klasörünü proje kökü say.
PROJECT_ROOT = Path(os.environ.get("PROJECT_ROOT", Path(__file__).resolve().parents[1]))

DATA_RAW = PROJECT_ROOT / "data" / "raw"
DATA_SPLITS = PROJECT_ROOT / "data" / "splits"
FIGURES = PROJECT_ROOT / "outputs" / "figures"
REPORTS = PROJECT_ROOT / "outputs" / "reports"
MODELS = PROJECT_ROOT / "outputs" / "models"
KNOWLEDGE = PROJECT_ROOT / "knowledge"

# ---------------------------------------------------------------------------
# 3) Veri ve model sabitleri
# ---------------------------------------------------------------------------
KAGGLE_DATASET = "kacpergregorowicz/house-plant-species"
NUM_CLASSES = 47          # Aşama 1'de klasörlerden sayıp doğrulayacağız
IMG_SIZE = (224, 224)     # MobileNetV2 giriş boyutu
SPLIT_RATIOS = (0.70, 0.15, 0.15)  # eğitim / doğrulama / test


def ensure_dirs() -> None:
    """Çıktı klasörleri yoksa oluşturur."""
    for d in (DATA_RAW, DATA_SPLITS, FIGURES, REPORTS, MODELS, KNOWLEDGE):
        d.mkdir(parents=True, exist_ok=True)
