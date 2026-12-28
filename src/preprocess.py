"""PawSafe Plants – görüntü ön işleme (tek kaynak).

Bu adımlar eğitimde (Colab, hücre 4.1) ve telefon uygulamasında (Aşama 10)
BİREBİR aynı uygulanmalıdır; aksi hâlde model telefonda farklı bir girdi görür.

Sıra:
  1) EXIF yönünü uygula (telefon fotoğrafı yan durmasın)
  2) Saydam alanları beyaza boya; CMYK / palet / gri -> RGB
  3) Kısa kenarı 224 piksel yap (en-boy oranı korunur, çift doğrusal / bilinear)
  4) Ortadan 224x224 kare kes (merkezden kırpma)
  5) Modele vermeden önce: x / 127.5 - 1  ->  [-1, 1] aralığı (float32)
"""

import numpy as np
from PIL import Image, ImageOps

IMG_SIZE = 224


def to_model_square(im: Image.Image, size: int = IMG_SIZE) -> Image.Image:
    """1–4. adımlar: herhangi bir PIL görüntüsünü 224x224 RGB kareye çevirir."""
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


def normalize(rgb_uint8: np.ndarray) -> np.ndarray:
    """5. adım: MobileNetV2 ölçeklemesi, [0, 255] -> [-1, 1]."""
    return rgb_uint8.astype(np.float32) / 127.5 - 1.0
