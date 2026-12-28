"""ConvNeXt-Tiny (E3) için rapor grafikleri. Yeni ölçüm YAPMAZ: kayıtlı test olasılıklarını okur.

Çalıştırma: python -X utf8 src/e3_grafikler.py
Çıktılar:   figures/17_karisiklik_matrisi_e3.png, 18_tur_bazinda_f1_e3.png, 19_pr_egrisi.png
            reports/test_per_class_e3.csv, confused_pairs_test_e3.csv, e3_ek_olcutler.csv
"""
import re

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
import pandas as pd

from config import DATA_SPLITS, FIGURES, NUM_CLASSES, REPORTS, SEED

MAVI, TURUNCU, ACIK, GRI = "#2a78d6", "#eb6834", "#a9c9ef", "#666666"
kisa = lambda s: re.sub(r"\s*\(.*", "", s)

test = pd.read_csv(DATA_SPLITS / "test.csv")
y = test["label_idx"].to_numpy()
adlar = [kisa(s) for s in (DATA_SPLITS / "labels.txt").read_text(encoding="utf-8").splitlines()]
p = np.load(REPORTS / "test_probs_e3.npy")
t = p.argmax(1)
assert len(y) == len(p) == 2204

# 1) Karışıklık matrisi: satır = gerçek tür, her satırın toplamı 1
cm = np.zeros((NUM_CLASSES, NUM_CLASSES), int)
np.add.at(cm, (y, t), 1)
cmn = cm / cm.sum(1, keepdims=True)
fig, ax = plt.subplots(figsize=(13, 11.5))
im = ax.imshow(cmn, cmap="Blues", vmin=0, vmax=1)
ax.set_xticks(range(47), adlar, rotation=90, fontsize=7); ax.set_yticks(range(47), adlar, fontsize=7)
ax.set_xlabel("Tahmin edilen tür"); ax.set_ylabel("Gerçek tür")
ax.set_title(f"ConvNeXt-Tiny: normalize karışıklık matrisi (test, {len(y)} görüntü)")
fig.colorbar(im, ax=ax, fraction=0.035, pad=0.02, label="Gerçek türün bu tahmine giden oranı")
fig.tight_layout(); fig.savefig(FIGURES / "17_karisiklik_matrisi_e3.png", dpi=140); plt.close(fig)

cift = [(adlar[i], adlar[j], cm[i, j], cmn[i, j]) for i in range(47) for j in range(47) if i != j and cm[i, j]]
cift = pd.DataFrame(cift, columns=["gercek", "tahmin", "adet", "gercegin_orani"]).sort_values(["adet", "gercegin_orani"], ascending=False)
cift.head(15).to_csv(REPORTS / "confused_pairs_test_e3.csv", index=False)

# 2) Tür bazında precision / recall / F1
tp, tahmin_n, gercek_n = np.diag(cm), cm.sum(0), cm.sum(1)
tur = pd.DataFrame(dict(tur=adlar, precision=tp / np.maximum(tahmin_n, 1), recall=tp / gercek_n,
                        f1=2 * tp / (tahmin_n + gercek_n), test_adet=gercek_n)).sort_values("f1")
tur.to_csv(REPORTS / "test_per_class_e3.csv", index=False)
fig, ax = plt.subplots(figsize=(8, 10))
ax.barh(tur.tur, tur.f1, color=[TURUNCU if v < 0.85 else MAVI for v in tur.f1], height=0.7)
ax.axvline(tur.f1.mean(), color=GRI, ls="--", lw=1)
ax.text(tur.f1.mean() - .005, 1.0, f"ortalama {tur.f1.mean():.3f}", ha="right", va="bottom", color=GRI, fontsize=9,
        transform=ax.get_xaxis_transform())
for i, v in enumerate(tur.f1): ax.text(v + .005, i, f"{v:.2f}", va="center", fontsize=7.5, zorder=5,
                                           bbox=dict(fc="white", ec="none", pad=0.6))
ax.set_xlim(0, 1.06); ax.set_ylim(-.6, 46.6); ax.tick_params(axis="y", labelsize=8); ax.set_xlabel("F1 (test kümesi)")
ax.set_title("ConvNeXt-Tiny: tür bazında F1 (turuncu: 0,85'in altı)", pad=22)
ax.spines[["top", "right"]].set_visible(False)
fig.tight_layout(); fig.savefig(FIGURES / "18_tur_bazinda_f1_e3.png", dpi=150); plt.close(fig)


# 3) Precision-Recall eğrisi (mikro ortalama: 47 türün bütün olasılıkları birlikte) + makro AP
def pr(skor, dogru):
    s = np.argsort(-skor, kind="stable"); d = dogru[s]; k = np.cumsum(d)
    son = np.r_[np.flatnonzero(np.diff(skor[s])), len(d) - 1]               # eşit skorlar tek nokta
    kesinlik, duyarlilik = k[son] / (son + 1), k[son] / d.sum()
    return kesinlik, duyarlilik, float(np.sum(np.diff(np.r_[0, duyarlilik]) * kesinlik))


Y = np.eye(47)[y]
fig, ax = plt.subplots(figsize=(7, 5.2)); ek = []
for ad, dosya, renk, st in [("E0 MobileNetV2", "test_probs_mobilenet.npy", GRI, ":"), ("E1 MobileNetV2", "test_probs_e1_tflite.npy", TURUNCU, "--"),
                            ("E3 ConvNeXt-Tiny", "test_probs_e3.npy", MAVI, "-")]:
    q = np.load(REPORTS / dosya); assert q.shape == (2204, 47)
    k, d, ap = pr(q.ravel(), Y.ravel())
    makro = np.mean([pr(q[:, c], Y[:, c])[2] for c in range(47)])
    ax.plot(d, k, color=renk, ls=st, lw=2, label=f"{ad} (AP {ap:.3f})")
    # %95 güven aralığı: test görüntülerini 2000 kez yeniden örnekle (bootstrap)
    ok = q.argmax(1) == y
    b = np.random.default_rng(SEED).choice(ok, (2000, len(ok))).mean(1)
    ek.append(dict(model=ad, dogruluk=ok.mean(), ga_alt=np.quantile(b, .025), ga_ust=np.quantile(b, .975), mikro_ap=ap, makro_ap=makro))
ax.set_xlim(0, 1.01); ax.set_ylim(0, 1.02); ax.set_xlabel("Duyarlılık (recall)"); ax.set_ylabel("Kesinlik (precision)")
ax.set_title("Precision-Recall eğrisi (test kümesi, mikro ortalama)"); ax.legend(frameon=False, loc="lower left")
ax.grid(alpha=.25); ax.spines[["top", "right"]].set_visible(False)
fig.tight_layout(); fig.savefig(FIGURES / "19_pr_egrisi.png", dpi=150); plt.close(fig)
ek = pd.DataFrame(ek); ek.to_csv(REPORTS / "e3_ek_olcutler.csv", index=False)

print(ek.round(4).to_string(index=False)); print(tur.head(10).round(3).to_string(index=False)); print(cift.head(10).round(3).to_string(index=False))
g = p.max(1); print("Güven doğru/yanlış:", g[t == y].mean().round(3), g[t != y].mean().round(3), "| eminken yanlış:", ((g >= .85) & (t != y)).sum())
