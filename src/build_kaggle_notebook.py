"""Kaggle'da tek başına çalışan eğitim defterini üretir: notebooks/pawsafe_kaggle_convnext.ipynb

Eğitim ve doğrulama bölmeleri deftere gömülür; TEST bölmesi ve telefon fotoğrafları bilerek konmaz.
"""
import base64
import json
import zlib

import pandas as pd

from config import PROJECT_ROOT as ROOT

S = ROOT / "data" / "splits"
paket = {k: pd.read_csv(S / f"{k}.csv")[["rel_path", "label_idx"]].values.tolist() for k in ("train", "val")}
paket["labels"] = (S / "labels.txt").read_text(encoding="utf-8").splitlines()
b64 = base64.b64encode(zlib.compress(json.dumps(paket, ensure_ascii=False).encode("utf-8"), 9)).decode()
satirlar = "\n".join(b64[i:i + 2000] for i in range(0, len(b64), 2000))

GIRIS = """# PawSafe Plants – ConvNeXt-Tiny eğitimi (Kaggle)
**Başlamadan önce sağ panelden:**
1. *Accelerator* → GPU T4 x2 (tek GPU kullanılır)
2. *Internet* → On (hazır ağırlıklar iner)
3. *Add Input* → arama kutusuna `https://www.kaggle.com/datasets/kacpergregorowicz/house-plant-species` yapıştırıp **+** ile ekle. Zorunlu: *Save & Run All* sırasında Kaggle yeni veri seti eklenmesine izin vermiyor.

Sonra **Save Version → Save & Run All (Commit)**. Bilgisayarı kapatabilirsin.

Seçim yalnızca doğrulama kümesiyle yapılır; test kümesi ve telefon fotoğrafları bu defterde yoktur."""

H1 = '''# K1 - Bölmeler: Colab'daki eğitim ve doğrulama listelerinin aynısı (sıkıştırılmış olarak gömülü)
import base64, json, zlib
PAKET = """
''' + satirlar + '''
"""
paket = json.loads(zlib.decompress(base64.b64decode("".join(PAKET.split()))).decode("utf-8"))
class_names = paket["labels"]
assert len(class_names) == 47 and len(paket["train"]) == 10284 and len(paket["val"]) == 2204
print("Eğitim:", len(paket["train"]), "| Doğrulama:", len(paket["val"]))'''

H2 = '''# K2 - Görüntüleri modelin biçimine getir: RGB, 224x224, ortadan kırpılmış (Colab hücre 4.1 ile aynı adımlar)
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from PIL import Image, ImageOps

GIRDI, CIKTI, PROC, IMG = Path("/kaggle/input"), Path("/kaggle/working"), Path("/tmp/proc224"), 224
ilk = paket["train"][0][0]


def bul(kok):
    return [p.parent.parent for p in Path(kok).rglob(Path(ilk).name) if p.parent.name == Path(ilk).parent.name]


bulunan = bul(GIRDI)
assert bulunan, "Veri seti bulunamadı: Add Input ile House Plant Species ekleyin."
DATA_DIR = bulunan[0]


def to_model_square(im, size=IMG):
    im = ImageOps.exif_transpose(im)
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        im = im.convert("RGBA")
        bg = Image.new("RGB", im.size, (255, 255, 255))
        bg.paste(im, mask=im.getchannel("A"))
        im = bg
    else:
        im = im.convert("RGB")
    w, h = im.size
    s = size / min(w, h)
    nw, nh = max(size, round(w * s)), max(size, round(h * s))
    im = im.resize((nw, nh), Image.BILINEAR)
    left, top = (nw - size) // 2, (nh - size) // 2
    return im.crop((left, top, left + size, top + size))


def hedef(rel):
    return PROC / Path(rel).with_suffix(".jpg")


def convert(rel):
    out = hedef(rel)
    out.parent.mkdir(parents=True, exist_ok=True)
    with Image.open(DATA_DIR / rel) as im:
        im.draft("RGB", (2 * IMG, 2 * IMG))
        to_model_square(im).save(out, quality=95)


tum = [r for k in ("train", "val") for r, _ in paket[k]]
with ThreadPoolExecutor(8) as ex:
    list(ex.map(convert, tum))
n = sum(1 for _ in PROC.rglob("*.jpg"))
assert n == len(tum) == 12488, n
print("Hazırlanan görüntü:", n, "| kaynak:", DATA_DIR)'''

H3 = '''# K3 - ConvNeXt-Tiny eğitimi (Colab hücre 14.2 ile aynı ayarlar)
import time
import numpy as np, pandas as pd, tensorflow as tf, keras
from sklearn.utils.class_weight import compute_class_weight

print("TensorFlow", tf.__version__, "| Keras", keras.__version__, "| GPU:", tf.config.list_physical_devices("GPU"))
assert tf.config.list_physical_devices("GPU"), "GPU kapalı: sağ panelden Accelerator -> GPU T4 x2 seçin."
SEED, BATCH, AUTOTUNE = 42, 32, tf.data.AUTOTUNE
AD, AGIRLIK = "E3_convnexttiny", str(CIKTI / "E3_convnexttiny_ara.weights.h5")
keras.utils.set_random_seed(SEED)
y_tr = np.array([y for _, y in paket["train"]], "int32")
class_weight = {i: float(v) for i, v in enumerate(compute_class_weight("balanced", classes=np.arange(47), y=y_tr))}


def make_ds(liste, training):
    ds = tf.data.Dataset.from_tensor_slices(([str(hedef(r)) for r, _ in liste], np.array([y for _, y in liste], "int32")))
    if training:
        ds = ds.shuffle(len(liste), seed=SEED, reshuffle_each_iteration=True)

    def oku(yol, y):
        x = tf.ensure_shape(tf.io.decode_jpeg(tf.io.read_file(yol), channels=3), (IMG, IMG, 3))
        return tf.cast(x, tf.float32) / 127.5 - 1.0, y                    # [0, 255] -> [-1, 1]
    return ds.map(oku, num_parallel_calls=AUTOTUNE).batch(BATCH).prefetch(AUTOTUNE)


train_ds, val_ds = make_ds(paket["train"], True), make_ds(paket["val"], False)
guclu_artirma = keras.Sequential([                                        # yalnızca eğitimde
    keras.layers.RandomFlip("horizontal"), keras.layers.RandomRotation(0.08, fill_mode="reflect"),
    keras.layers.RandomZoom((-0.30, 0.35), fill_mode="reflect"),
    keras.layers.RandomTranslation(0.15, 0.15, fill_mode="reflect"),
    keras.layers.RandomBrightness(0.3, value_range=(-1, 1)),
    keras.layers.RandomContrast(0.3, value_range=(-1, 1))], name="guclu_artirma")


def kur(agirlik):
    inp = keras.Input((IMG, IMG, 3), name="image")
    x = keras.layers.Rescaling(127.5, offset=127.5)(inp)
    govde = keras.applications.ConvNeXtTiny(input_shape=(IMG, IMG, 3), include_top=False, weights=agirlik)
    x = govde(x, training=False)
    x = keras.layers.GlobalAveragePooling2D()(x)
    x = keras.layers.Dropout(0.3)(x)
    out = keras.layers.Dense(47, activation="softmax", dtype="float32", name="probs")(x)
    return keras.Model(inp, out, name=AD), govde


t = time.time()
keras.mixed_precision.set_global_policy("mixed_float16")
model, govde = kur("imagenet")
giris = keras.Input((IMG, IMG, 3))
egitilen = keras.Model(giris, model(guclu_artirma(giris)))


def asama(lr, ilk, son, etiket):
    egitilen.compile(optimizer=keras.optimizers.Adam(lr), loss="sparse_categorical_crossentropy", metrics=["accuracy"])
    h = egitilen.fit(train_ds, validation_data=val_ds, initial_epoch=ilk, epochs=son, verbose=2, class_weight=class_weight,
                     callbacks=[keras.callbacks.EarlyStopping(monitor="val_loss", patience=4),
                                keras.callbacks.ReduceLROnPlateau(monitor="val_loss", factor=0.3, patience=2, verbose=1),
                                keras.callbacks.ModelCheckpoint(AGIRLIK, monitor="val_loss", save_best_only=True, save_weights_only=True),
                                keras.callbacks.CSVLogger(str(CIKTI / f"history_{AD}_{etiket}.csv"))])
    egitilen.load_weights(AGIRLIK)
    return ilk + len(h.history["loss"])


govde.trainable = False
n = asama(1e-3, 0, 5, "a")                                               # yalnızca yeni katman
govde.trainable = True
asama(3e-5, n, n + 20, "b")                                              # ince ayar

agirliklar = model.get_weights()
keras.mixed_precision.set_global_policy("float32")
son, _ = kur(None)
son.set_weights(agirliklar)
son.save(CIKTI / f"{AD}.keras")
print(f"Eğitim bitti: {(time.time() - t) / 60:.1f} dk")'''

H4 = '''# K4 - Doğrulama sonucu (E1 ile kesin karşılaştırma Colab'da, aynı ortamda yapılacak)
from sklearn.metrics import accuracy_score, f1_score
p = son.predict(val_ds, verbose=0)
y_va = np.array([y for _, y in paket["val"]])
print(f"E3 doğrulama doğruluğu: {accuracy_score(y_va, p.argmax(1)):.4f} | makro F1: {f1_score(y_va, p.argmax(1), average='macro'):.4f}")
print("Karşılaştırma: E1 doğrulama doğruluğu 0.8925")
Path(AGIRLIK).unlink(missing_ok=True)                                    # .keras yeterli; indirme küçülsün
print("KAGGLE TAMAM")'''

md = lambda s, i: {"cell_type": "markdown", "id": f"k{i}", "metadata": {}, "source": s.splitlines(True)}
kod = lambda s, i: {"cell_type": "code", "id": f"k{i}", "metadata": {}, "execution_count": None, "outputs": [], "source": s.splitlines(True)}
nb = {"cells": [md(GIRIS, 0)] + [kod(h, i + 1) for i, h in enumerate((H1, H2, H3, H4))],
      "metadata": {"kernelspec": {"display_name": "Python 3", "language": "python", "name": "python3"},
                   "language_info": {"name": "python"}}, "nbformat": 4, "nbformat_minor": 5}
out = ROOT / "notebooks" / "pawsafe_kaggle_convnext.ipynb"
out.write_text(json.dumps(nb, ensure_ascii=False, indent=1), encoding="utf-8")
print(out, f"{out.stat().st_size / 1024:.0f} KB")
