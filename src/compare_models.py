"""Denenen bütün modelleri tek yerde karşılaştırır (rapor için).

Yeni bir ölçüm YAPMAZ: kayıtlı sonuç dosyalarını okur, tek tablo ve iki grafik üretir.
Çalıştırma:  python src/compare_models.py
Çıktılar:    outputs/reports/model_karsilastirma.{csv,md}
             outputs/figures/13_model_karsilastirma.png
             outputs/figures/14_ogrenme_egrileri_karsilastirma.png
"""

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd

from config import DATA_SPLITS, FIGURES, NUM_CLASSES, REPORTS

SVM, E0, E1, E2, E3 = "HSV+HOG+SVM", "E0 MobileNetV2", "E1 MobileNetV2", "E2 EfficientNetV2-B0", "E3 ConvNeXt-Tiny"
UYGULAMADA = E3
MODELLER = [SVM, E0, E1, E2, E3]
MAVI, TURUNCU, ACIK, GRI = "#2a78d6", "#eb6834", "#a9c9ef", "#666666"


def olcutler(p, y):
    """Olasılık matrisinden doğruluk, makro F1 ve top-3 (sklearn gerektirmez)."""
    t = p.argmax(1)
    f1 = []
    for k in range(NUM_CLASSES):
        dogru = ((t == k) & (y == k)).sum()
        payda = (t == k).sum() + (y == k).sum()
        f1.append(2 * dogru / payda if payda else 0.0)
    ilk3 = np.argsort(-p, axis=1)[:, :3]
    return (t == y).mean(), float(np.mean(f1)), (ilk3 == y[:, None]).any(1).mean()


def tabloyu_kur():
    """Dağınık sonuç dosyalarını model başına tek satırda toplar."""
    t = pd.DataFrame(index=MODELLER, dtype=float)

    # Doğrulama: SVM kendi dosyasından, üç derin model 12.2 karşılaştırmasından
    svm = pd.read_csv(REPORTS / "baseline_val.csv").sort_values("dogruluk").iloc[-1]
    t.loc[SVM, ["val_dogruluk", "val_makro_f1", "val_top3"]] = [svm.dogruluk, svm.makro_f1, svm.top3]
    iy = pd.read_csv(REPORTS / "iyilestirme_val.csv", index_col=0)
    for ad, sutun in {E0: "E0_mevcut", E1: "E1_mobilenetv2", E2: "E2_efficientnetv2b0"}.items():
        for olcut in ["parametre", "val_dogruluk", "val_makro_f1", "val_top3",
                      "zor_dogruluk", "zor_makro_f1", "secim_puani"]:
            t.loc[ad, olcut] = iy.loc[olcut, sutun]

    e3 = pd.read_csv(REPORTS / "e3_val.csv", index_col=0).loc["E3_convnexttiny"]      # 14.2 karşılaştırması
    for olcut in ["parametre", "val_dogruluk", "val_makro_f1", "val_top3", "zor_dogruluk", "zor_makro_f1", "secim_puani"]:
        t.loc[E3, olcut] = e3[olcut]

    # Test: SVM ve E0 tablodan; E1 ve E3 kayıtlı olasılıklardan. E2 seçilmediği için testte ölçülmedi.
    te = pd.read_csv(REPORTS / "test_results.csv", index_col=0)
    test_sutun = ["test_dogruluk", "test_makro_f1", "test_top3"]
    y = pd.read_csv(DATA_SPLITS / "test.csv")["label_idx"].to_numpy()
    e0_p = np.load(REPORTS / "test_probs_mobilenet.npy")
    e0 = te.loc["MobileNetV2", ["dogruluk", "makro_f1", "top3"]].to_numpy(float)
    # Kontrol: kendi hesabımız, Colab'daki sklearn sonucuyla aynı mı?
    assert np.allclose(olcutler(e0_p, y), e0, atol=1e-6), "Ölçüt hesabı kayıtlı sonuçla uyuşmuyor"
    t.loc[SVM, test_sutun] = te.loc["HSV + HOG + SVM", ["dogruluk", "makro_f1", "top3"]].to_numpy(float)
    t.loc[E0, test_sutun] = e0
    t.loc[E1, test_sutun] = olcutler(np.load(REPORTS / "test_probs_e1_tflite.npy"), y)
    t.loc[E3, test_sutun] = olcutler(np.load(REPORTS / "test_probs_e3.npy"), y)

    # Güvenlik (internet testi) ve telefon fotoğrafları: yalnızca telefona konan üç model
    for ad, ek in {E0: "", E1: "_v2", E3: "_v4"}.items():
        k = pd.read_csv(REPORTS / f"critical_error_test{ek}.csv")
        k = k[k.yontem.str.startswith("Güvenlik")].set_index("hayvan").kritik_hata_orani
        r = pd.read_csv(REPORTS / f"real_world_summary{ek}.csv", index_col=0).deger
        t.loc[ad, ["test_kritik_kedi", "test_kritik_kopek"]] = [k["kedi"], k["köpek"]]
        t.loc[ad, ["telefon_dogruluk", "telefon_top3", "telefon_makro_f1", "telefon_kritik_kedi",
                   "telefon_kritik_kopek"]] = [r.top1, r.top3, r.makro_f1, r.kedi_kritik_kuralli,
                                               r.kopek_kritik_kuralli]
        t.attrs.setdefault("diger", {})[ad] = r.diger_emin_yanilgi
        t.attrs["diger_foto"] = r.diger_foto
    return t


def gecmisler():
    """Dört derin modelin epoch kayıtları (epoch 1'den başlar)."""
    e0 = pd.concat([pd.read_csv(REPORTS / f"history_6{a}.csv") for a in "ab"], ignore_index=True)
    iy = pd.read_csv(REPORTS / "history_iyilestirme.csv")
    e3 = pd.concat([pd.read_csv(REPORTS / f"history_E3_convnexttiny_{a}.csv") for a in "ab"], ignore_index=True)
    e3["epoch"] = range(len(e3))
    g = {E0: e0, E1: iy[iy.model == "E1"], E2: iy[iy.model == "E2"], E3: e3}
    return {ad: d.assign(epoch=d.epoch + 1).reset_index(drop=True) for ad, d in g.items()}


def sade(ax):
    ax.spines[["top", "right"]].set_visible(False)
    ax.tick_params(length=0)


def cubuk_grafik(t):
    paneller = [("val_dogruluk", "Doğrulama"), ("zor_dogruluk", "Zorlaştırılmış doğrulama"),
                ("test_dogruluk", "Test (internet)"), ("telefon_dogruluk", "Telefon fotoğrafları (9 tür)")]
    fig, axes = plt.subplots(1, 4, figsize=(14, 4), sharey=True)
    for ax, (sutun, baslik) in zip(axes, paneller):
        for i, ad in enumerate(MODELLER):
            v = t.loc[ad, sutun]
            if np.isnan(v):
                ax.text(2, i, "ölçülmedi", va="center", color=GRI, fontsize=9, style="italic")
                continue
            ax.barh(i, v * 100, height=0.55, color=MAVI if ad == UYGULAMADA else ACIK)
            ax.text(v * 100 + 1.5, i, f"%{v * 100:.1f}".replace(".", ","), va="center", fontsize=10)
        ax.set_title(baslik, fontsize=11)
        ax.set_xlim(0, 112)
        ax.set_xticks([0, 50, 100])
        sade(ax)
    axes[0].set_yticks(range(len(MODELLER)), [m + ("\n(uygulamada)" if m == UYGULAMADA else "") for m in MODELLER])
    axes[0].invert_yaxis()
    fig.suptitle("Denenen modellerin ilk tahmin doğruluğu (%)", fontsize=13)
    fig.tight_layout()
    fig.savefig(FIGURES / "13_model_karsilastirma.png", dpi=160)
    plt.close(fig)


def egri_grafik(g):
    fig, axes = plt.subplots(2, 4, figsize=(16, 6.6), sharex=True, sharey="row")
    for j, (ad, d) in enumerate(g.items()):
        en_iyi = d.epoch[d.val_loss.idxmin()]
        for i, (egitim, dogr, etiket) in enumerate([("accuracy", "val_accuracy", "Doğruluk"),
                                                    ("loss", "val_loss", "Kayıp")]):
            ax = axes[i, j]
            ax.plot(d.epoch, d[egitim], color=MAVI, lw=2, label="Eğitim (artırmalı)")
            ax.plot(d.epoch, d[dogr], color=TURUNCU, lw=2, label="Doğrulama")
            ax.axvline(5.5 if ad == E3 else 10.5, color=GRI, ls="--", lw=1)
            ax.plot(en_iyi, d[dogr][d.epoch == en_iyi], "o", ms=8, color=TURUNCU, mec="white", mew=1.5)
            ax.grid(alpha=0.25)
            sade(ax)
            if j == 0:
                ax.set_ylabel(etiket)
        axes[0, j].set_title(f"{ad}\n{len(d)} epoch, en iyi: {en_iyi}.", fontsize=11)
        axes[1, j].set_xlabel("Epoch")
    axes[0, 0].legend(loc="lower right", frameon=False)
    axes[1, 0].text(11, axes[1, 0].get_ylim()[1] * 0.93, "ince ayar →", color=GRI, fontsize=9)
    fig.tight_layout()
    fig.savefig(FIGURES / "14_ogrenme_egrileri_karsilastirma.png", dpi=160)
    plt.close(fig)


def yuzde(v):
    return "–" if pd.isna(v) else f"%{v * 100:.1f}".replace(".", ",")


def sayi(v):
    return "–" if pd.isna(v) else f"{v:.3f}".replace(".", ",")


def md_tablo(t, satirlar):
    s = ["| Ölçüt | " + " | ".join(MODELLER) + " |", "|---" * (len(MODELLER) + 1) + "|"]
    for etiket, sutun, bicim in satirlar:
        s.append(f"| {etiket} | " + " | ".join(bicim(t.loc[m, sutun]) for m in MODELLER) + " |")
    return "\n".join(s)


def asiri_ogrenme(t, g):
    s = ["| Model | Eğitim | Doğrulama | Test | Eğitim − doğrulama (puan) | Doğrulama − test (puan) | "
         "Son kayıp / en düşük kayıp |", "|---" * 7 + "|"]
    puan = lambda v: "–" if pd.isna(v) else f"{v * 100:.1f}".replace(".", ",").replace("-", "−")
    for ad, d in g.items():
        b = d.loc[d.val_loss.idxmin()]
        te = t.loc[ad, "test_dogruluk"]
        s.append(f"| {ad} | {yuzde(b.accuracy)} | {yuzde(b.val_accuracy)} | {yuzde(te)} | {puan(b.accuracy - b.val_accuracy)} | "
                 f"{puan(b.val_accuracy - te)} | {d.val_loss.iloc[-1] / b.val_loss:.2f} |".replace("0.", "0,").replace("1.", "1,"))
    return "\n".join(s)


def rapor_yaz(t, g):
    kurulum = ["| Model | Veri artırma | Açılan katman (ince ayar) | İnce ayar lr | Epoch | En iyi epoch | "
               "Eğitim − doğrulama farkı (puan) |", "|---" * 7 + "|"]
    ayar = {E0: ("hafif", "son 30", "1e-5"), E1: ("güçlü", "son 60", "2e-5'ten azalan"),
            E2: ("güçlü", "son 60", "2e-5"), E3: ("güçlü", "neredeyse tamamı", "3e-5'ten azalan")}
    for ad, d in g.items():
        b = d.loc[d.val_loss.idxmin()]
        fark = f"{(b.accuracy - b.val_accuracy) * 100:.1f}".replace(".", ",").replace("-", "−")
        kurulum.append(f"| {ad} | " + " | ".join(ayar[ad]) + f" | {len(d)} | {int(b.epoch)} | {fark} |")
    kurulum = "\n".join(kurulum)

    metin = f"""# Model Karşılaştırması

Bu dosyayı `src/compare_models.py` kayıtlı sonuçlardan üretir; elle düzenlemeyin. Yeni ölçüm yapılmamıştır.

![Doğruluk karşılaştırması](../figures/13_model_karsilastirma.png)

## 1. Denenen modeller ve eğitim ayarları
Temel yöntem: HSV renk histogramı + HOG + SVM (C, doğrulamada seçildi). Dört derin model de ImageNet ağırlıklarıyla başladı; ilk 10 epoch'ta (E3'te ilk 5) gövde donuktu.

{kurulum}

Eğitim doğruluğu artırılmış görüntülerde ve dropout açıkken ölçülür; bu yüzden gerçek fark tablodakinden büyük olabilir.

## 2. Model seçimi (yalnızca doğrulama kümesi)
{md_tablo(t, [("Parametre sayısı", "parametre", lambda v: "–" if pd.isna(v) else f"{v / 1e6:.2f} milyon".replace(".", ",")),
              ("Doğruluk", "val_dogruluk", yuzde), ("Makro F1", "val_makro_f1", sayi), ("Top-3", "val_top3", yuzde),
              ("Zorlaştırılmış doğruluk", "zor_dogruluk", yuzde), ("Zorlaştırılmış makro F1", "zor_makro_f1", sayi),
              ("**Seçim puanı** (iki makro F1 ortalaması)", "secim_puani", sayi)])}

**Karar: E3 (ConvNeXt-Tiny).** En yüksek seçim puanını aldı; E1 ile farkı 0,078, baştan konan sınır 0,01'di. Aday mimari, beş hazır modelin kısa bir ön denemesiyle seçildi. Her model tek seed ile eğitildi. İlk iyileştirme turunda E1 ile E2 arasında E1 seçilmişti (fark 0,005, yani çok küçük).

## 3. Test kümesi
{md_tablo(t, [("Doğruluk", "test_dogruluk", yuzde), ("Makro F1", "test_makro_f1", sayi), ("Top-3", "test_top3", yuzde),
              ("Kritik hata, kedi (güvenlik kuralıyla)", "test_kritik_kedi", yuzde),
              ("Kritik hata, köpek (güvenlik kuralıyla)", "test_kritik_kopek", yuzde)])}

- SVM ve E0 sonucu **ilk ve resmî** test değerlendirmesidir. E1 ve E3, test kümesi daha önce kullanıldıktan sonra birer kez ölçüldü: "iyileştirme sonrası ölçüm" olarak verilmelidir. İkisi de test sonucuna göre değil, doğrulama kümesine göre seçildi.
- E1 telefona konan float16 TFLite dosyasıyla, E0 ve E3 Keras modeliyle ölçüldü (E3'ün telefon dosyası, denenen 100 doğrulama görüntüsünde aynı ilk tahmini verdi).
- E2 seçilmediği için test kümesinde ölçülmedi.

## 4. Telefon fotoğrafları (502 fotoğraf, 9 tür)
{md_tablo(t, [("Doğruluk", "telefon_dogruluk", yuzde), ("Top-3", "telefon_top3", yuzde), ("Makro F1", "telefon_makro_f1", sayi),
              ("Kritik hata, kedi (güvenlik kuralıyla)", "telefon_kritik_kedi", yuzde),
              ("Kritik hata, köpek (güvenlik kuralıyla)", "telefon_kritik_kopek", yuzde)])}

E1, E0'dan daha doğruydu ama kritik hata oranı artmıştı. E3 hem en doğru model hem de kritik hatası en düşük olan. Zayıf yanı: 47 tür dışındaki {int(t.attrs["diger_foto"])} bitki fotoğrafında {yuzde(t.attrs["diger"][E3])} oranında "emin" yanıldı (E1: {yuzde(t.attrs["diger"][E1])}).

## 5. Öğrenme eğrileri
![Öğrenme eğrileri](../figures/14_ogrenme_egrileri_karsilastirma.png)

Turuncu nokta kaydedilen (doğrulama kaybı en düşük) epoch'u, kesikli çizgi ince ayarın başlangıcını gösterir. E0'da eğitim ve doğrulama eğrileri ince ayarda ayrılıyor (hafif aşırı öğrenme); güçlü artırma kullanan E1 ve E2'de birbirine yakın kalıyor. E3'te eğitim doğruluğu doğrulamanın üstüne çıkıyor, ama doğrulama kaybı yükselmiyor.

## 6. Aşırı öğrenme denetimi
{asiri_ogrenme(t, g)}

- **Eğitim − doğrulama:** model eğitim görüntülerini ne kadar "ezberlemiş"? **Doğrulama − test:** doğrulamadaki başarı hiç görülmemiş görüntülerde sürüyor mu?
- **Son kayıp / en düşük kayıp:** 1'e yakınsa doğrulama kaybı eğitim sonunda yükselmemiştir; belirgin biçimde 1'in üstündeyse aşırı öğrenme ilerlemiştir.
- E3'te **hafif aşırı öğrenme** var: eğitim-doğrulama farkı E1'dekinden belirgin biçimde büyük (E0'dakinden küçük). Buna karşın doğrulama kaybı yükselmedi, test sonucu doğrulamaya yakın ve telefon fotoğraflarında da en iyi model.
- Alınan önlemler: güçlü veri artırma, dropout (0,3), erken durdurma, öğrenme oranını azaltma ve en iyi epoch'un ağırlıklarını kaydetme.
"""
    (REPORTS / "model_karsilastirma.md").write_text(metin, encoding="utf-8")


if __name__ == "__main__":
    tablo, gecmis = tabloyu_kur(), gecmisler()
    tablo.to_csv(REPORTS / "model_karsilastirma.csv", index_label="model")
    cubuk_grafik(tablo)
    egri_grafik(gecmis)
    rapor_yaz(tablo, gecmis)
    print(tablo.T.round(4).to_string())
