# Aşama 7 (Aşama 8 ile birlikte) – Kritik hata oranı
# Test kümesi YENİDEN DEĞERLENDİRİLMEZ: Aşama 7.2'de kaydedilen olasılıklar (test_probs_mobilenet.npy) okunur.
# Kritik hata = gerçek türü seçili hayvan için ZEHİRLİ olan bir fotoğrafa uygulamanın "güvenli" demesi.
import json
import sys
import numpy as np
import pandas as pd
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ESIK = 0.85                                     # doğrulama kümesinde seçildi (Aşama 7.1)

labels = (ROOT / "data/splits/labels.txt").read_text(encoding="utf-8").splitlines()
plants = json.loads((ROOT / "knowledge/plants.json").read_text(encoding="utf-8"))
test = pd.read_csv(ROOT / "data/splits/test.csv")
# v2 = E1 modeli (TFLite), v4 = E3 ConvNeXt-Tiny; hepsi aynı test kümesi
EK, OLASILIK = {"v2": ("_v2", "test_probs_e1_tflite.npy"), "v4": ("_v4", "test_probs_e3.npy")}.get(
    sys.argv[1] if len(sys.argv) > 1 else "", ("", "test_probs_mobilenet.npy"))
P = np.load(ROOT / "outputs/reports" / OLASILIK)
y = test["label_idx"].values
assert P.shape == (len(test), 47)

top1, conf = P.argmax(1), P.max(1)
top3 = np.argsort(-P, 1)[:, :3]

rows = []
for hayvan in ["cat", "dog"]:
    tox = np.array([plants[c][hayvan]["toxic"] for c in labels], dtype=object)   # True / False / None
    # "uyarı" = zehirli YA DA bilinmiyor (bilgi yok -> dikkat). Uygulama yalnızca False için "güvenli" der.
    uyari = np.array([t is not False for t in tox])
    gercek_zehirli = np.array([tox[i] is True for i in y])
    gercek_guvenli = np.array([tox[i] is False for i in y])

    # 1) Kuralsız: yalnızca ilk tahmin
    uyar_1 = uyari[top1]
    # 2) Güvenlik kuralı: güven >= eşik -> ilk tahmin; değilse ilk 3'ten biri bile uyarı gerektiriyorsa uyar
    uyar_k = np.where(conf >= ESIK, uyari[top1], uyari[top3].any(1))

    for ad, u in [("Yalnızca ilk tahmin", uyar_1), (f"Güvenlik kuralı (eşik {ESIK})", uyar_k)]:
        rows.append(dict(hayvan="kedi" if hayvan == "cat" else "köpek", yontem=ad,
                         zehirli_goruntu=int(gercek_zehirli.sum()),
                         kritik_hata=int((gercek_zehirli & ~u).sum()),
                         kritik_hata_orani=(gercek_zehirli & ~u).sum() / gercek_zehirli.sum(),
                         guvenli_goruntu=int(gercek_guvenli.sum()),
                         gereksiz_uyari_orani=(gercek_guvenli & u).sum() / gercek_guvenli.sum()))

    # Hangi kritik hatalar kural sonrası kaldı? (rapor için)
    kalan = np.where(gercek_zehirli & ~uyar_k)[0]
    for i in kalan:
        print(f"[{hayvan}] kalan kritik hata: gerçek={labels[y[i]]} -> tahmin={labels[top1[i]]} (güven {conf[i]:.2f})")

res = pd.DataFrame(rows)
res.to_csv(ROOT / "outputs" / "reports" / f"critical_error_test{EK}.csv", index=False)
print(res.round(4).to_string(index=False))
print("\nBilinmeyen sınıflardaki test görüntüsü (oranlara dahil değil):",
      int(sum(plants[labels[i]]["cat"]["toxic"] is None for i in y)))
