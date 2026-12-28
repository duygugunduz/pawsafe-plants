# PawSafe Plants

Ev bitkisinin türünü fotoğraftan tanıyan ve bu türün **kedi ile köpek için zehirli olup olmadığını** gösteren, çevrimdışı çalışan Android uygulaması.

Giresun Üniversitesi, Bilgisayarla Görü ve Görüntü İşleme dersi final projesi – Duygu Gündüz

> Uygulama bilgilendirme amaçlıdır, veteriner tavsiyesi yerine geçmez. Hayvanınız bir bitki yediyse veterinere başvurun.

## Nasıl çalışır?
1. Fotoğrafın parlaklığı ve netliği denetlenir.
2. Model fotoğrafta bitki olup olmadığına bakar ve 47 türden birini tahmin eder.
3. Güven %85'in altındaysa ilk üç tür gösterilir; biri bile riskliyse uyarı verilir.
4. Zehirlilik bilgisi modelden değil, `knowledge/plants.json` tablosundan okunur (kaynaklar: ASPCA, NC State Extension).

## Sonuçlar
| Model | Doğrulama | Test | Test makro F1 |
|---|---|---|---|
| HSV + HOG + SVM | %40,2 | %39,0 | 0,387 |
| MobileNetV2 (E0) | %83,8 | %82,7 | 0,819 |
| MobileNetV2, güçlü artırma (E1) | %89,2 | %87,3 | 0,866 |
| EfficientNetV2-B0 (E2) | %88,8 | ölçülmedi | – |
| **ConvNeXt-Tiny (E3, uygulamadaki)** | **%94,6** | **%93,5** | **0,932** |

Telefonla çekilen, 9 türden 502 fotoğrafta doğruluk %71,5'tir. Gerçek kullanımda başarı test kümesindekinden düşüktür.

![Öğrenme eğrileri](outputs/figures/29_ogrenme_egrileri_rapor.png)

## Klasörler
| Klasör | İçerik |
|---|---|
| `notebooks/` | Açıklamalı eğitim defteri (Colab) ve ConvNeXt eğitimi (Kaggle) |
| `src/` | Ön işleme, karşılaştırma ve değerlendirme kodları |
| `data/splits/` | Eğitim, doğrulama ve test listeleri (yalnızca dosya adları) |
| `knowledge/` | Zehirlilik bilgi tablosu |
| `outputs/` | Grafikler ve ölçüm sonuçları |
| `android/` | Kotlin / Jetpack Compose uygulaması ve TFLite modeli |

## Çalıştırma
- **Uygulama:** `android/` klasörünü Android Studio ile açın ve Android 8.0 veya üzeri bir cihazda çalıştırın. Model dosyası depoda vardır.
- **Eğitim:** Defteri Colab'da açın. Kaggle anahtarı koda yazılmaz, Colab Secrets'ta `KAGGLE_API_TOKEN` adıyla saklanır.

## Veri seti
[House Plant Species](https://www.kaggle.com/datasets/kacpergregorowicz/house-plant-species) (Kaggle, CC BY-NC-SA 4.0). Görüntüler telif nedeniyle bu depoda **yer almaz**; bu nedenle görüntü içeren çıktılar ve Python–telefon eşleşme testinin referans fotoğrafları da eklenmemiştir. Proje ticari amaç taşımaz.
