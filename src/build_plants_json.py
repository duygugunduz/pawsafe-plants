# Aşama 8 – knowledge/plants.json üretici
# Kaynak verisi (ASPCA ve NC State sayfalarından 2026-12-08'de okunan alanlar) aşağıda ELLE değil,
# sayfadaki alanların birebir kopyası olarak tutulur. Derece, ASPCA klinik belirtilerinden ŞEFFAF bir
# kuralla hesaplanır (severity_from_signs). Kayıtlar Duygu tarafından 2026-12-08'de plants_review.md üzerinden onaylandı.
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASPCA = "https://www.aspca.org/pet-care/aspca-poison-control/toxic-and-non-toxic-plants/"
NCSU = "https://plants.ces.ncsu.edu/plants/"
LISTS = ["https://www.aspca.org/pet-care/animal-poison-control/cats-plant-list",
         "https://www.aspca.org/pet-care/animal-poison-control/dogs-plant-list"]

# --- ASPCA ham alanları: slug -> (bilimsel ad, kedi zehirli?, köpek zehirli?, toksik madde, klinik belirtiler)
A = {
 "african-violet": ("Saintpaulia spp.", False, False, "", ""),
 "aloe": ("Aloe vera", True, True, "Saponins, anthraquinones", "Vomiting (not horses), lethargy, diarrhea. The gel is considered edible."),
 "flamingo-flower": ("Anthurium scherzeranum", True, True, "Insoluble calcium oxalates", "Oral irritation, pain and swelling of mouth, tongue and lips, excessive drooling, vomiting (not horses), difficulty swallowing"),
 "areca-palm": ("Dypsis lutescens", False, False, "", ""),
 "asparagus-fern": ("Asparagus densiflorus cv sprengeri", True, True, "", "Allergic dermatitis with repeated dermal exposure. Berry ingestion could result in gastric upset (vomiting, abdominal pain, or diarrhea)."),
 "begonia": ("Begonia spp.", True, True, "Soluble calcium oxalates", "Kidney failure (in grazing animals), vomiting, salivation in dogs/cats. Most toxic part is underground."),
 "bird-paradise-flower": ("Strelitzia reginae", True, True, "GI irritants", "Mild nausea, vomiting, drowsiness; caused mainly by fruit and seeds"),
 "boston-fern": ("Nephrolepis exalta bostoniensis", False, False, "", ""),
 "calathea": ("Calathea spp.", False, False, "", ""),
 "cast-iron-plant": ("Aspidistra elatior", False, False, "", ""),
 "chinese-evergreen": ("Aglaonema modestum", True, True, "Insoluble calcium oxalates", "Oral irritation, pain and swelling of mouth, tongue and lips, excessive drooling, vomiting (not horses), difficulty swallowing"),
 "christmas-cactus": ("Schlumbergera bridgesii", False, False, "", ""),
 "chrysanthemum": ("Chrysanthemum spp.", True, True, "Sesquiterpene, lactones, pyrethrins and other potential irritants", "Vomiting, diarrhea, hypersalivation, incoordination, dermatitis"),
 "daffodil": ("Narcissus spp", True, True, "Lycorine and other alkaloids", "Vomiting, salvation, diarrhea; large ingestions cause convulsions, low blood pressure, tremors and cardiac arrhythmias. Bulbs are the most poisonous part."),
 "dracaena": ("Dracaena spp.", True, True, "Saponins", "Vomiting (occasionally with blood), depression, anorexia, hypersalivation, dilated pupils (cats)."),
 "dieffenbachia": ("Dieffenbachia", True, True, "Insoluble calcium oxalates, proteolytic enzyme", "Oral irritation, intense burning and irritation of mouth , tongue and lips, excessive drooling, vomiting, difficulty swallowing"),
 "alocasia": ("Alocasia spp.", True, True, "Insoluble calcium oxalates", "Oral irritation, pain and swelling of mouth, tongue and lips, excessive drooling, vomiting (not horses), difficulty swallowing"),
 "english-ivy": ("Hedera helix", True, True, "Triterpenoid saponins (hederagenin)", "Vomiting, abdominal pain, hypersalivation, diarrhea. Foliage is more toxic than berries"),
 "hyacinth": ("Hyacinthus orientalis", True, True, "Possibly narcissus-like alkaloids", "Intense vomiting, diarrhea, occassionally with blood, depression and tremors."),
 "iron-cross-begonia": ("Begonia masoniana", True, True, "Soluble calcium oxalates", "Kidney failure (in grazing animals), vomiting, salivation in dogs/cats. Most toxic part is underground."),
 "jade-plant": ("Crassula argentea", True, True, "Unknown", "Vomiting, depression, incoordination"),
 "kalanchoe": ("Kalanchoe spp", True, True, "Bufodienolides", "Vomiting, diarrhea, abnormal heart rhythm (rare)."),
 "lily": ("Lilium species", True, False, "Unknown", "Cats: kidney failure."),
 "day-lilies-many-varieties": ("Hemerocallis spp.", True, False, "Unknown", "Cats: Vomiting, inappetence, lethargy, kidney failure, death."),
 "lily-valley": ("Convallaria majalis", True, True, "Cardenolides (convallarin, and others)", "Vomiting, irregular heart beat, low blood pressure, disorientation, coma, seizures"),
 "money-tree": ("Pachira aquatica", False, False, "None", "Nausea, vomiting and loose stool"),
 "swiss-cheese-plant": ("Monstera deliciosa", True, True, "Insoluble calcium oxalates", "Oral irritation, intense burning and irritation of mouth, tongue and lips, excessive drooling, vomiting, difficulty swallowing."),
 "phalaenopsis-orchid": ("Phalaenopsis sp.", False, False, "", ""),
 "parlor-palm": ("Chamaedorea elegans", False, False, "", ""),
 "peace-lily": ("Spathiphyllum", True, True, "Insoluble calcium oxalates", "Oral irritation, intense burning and irritation of mouth, tongue and lips, excessive drooling, vomiting, difficulty swallowing."),
 "poinsettia": ("Euphorbia pulcherrima", True, True, "Irritant sap", "Irritating to the mouth and stomach, sometimes causing vomiting, but generally over-rated in toxicity."),
 "polka-dot-plant": ("Hypoestes phyllostachya", False, False, "Unknown", "Mild vomiting, diarrhea."),
 "pony-tail": ("Beaucarnea recurvata", False, False, "", ""),
 "golden-pothos": ("Epipremnum aureum", True, True, "Insoluble calcium oxalates", "Oral irritation, intense burning and irritation of mouth, tongue and lips, excessive drooling, vomiting, difficulty swallowing."),
 "prayer-plant": ("Calathea insignis", False, False, "Non-toxic", ""),
 "calathea-lancifolia-3": ("Calathea insignis", False, False, "", ""),
 "sago-palm": ("Cycas revoluta, zamia species", True, True, "Cycasin", "Vomiting, melena, icterus, increased thirst, hemorrhagic gastroenteritis, bruising, coagulopathy, liver damage, liver failure, death."),
 "schefflera": ("Schefflera", True, True, "Calcium oxalate crystals", "Oral irritation, intense burning and irritation of the mouth, lips, tongue, excessive drooling, vomiting, difficulty in swallowing."),
 "snake-plant": ("Sansevieria trifasciata", True, True, "Saponins", "Nausea, vomiting, diarrhea."),
 "inch-plant": ("Tradescantia flumeninsis", True, True, "", "Dermatitis"),
 "tulip": ("Tulipa spp.", True, True, "Tulipalin A and B", "Vomiting, depression, diarrhea, hypersalivation. Highest concentration of toxin in bulb."),
 "venus-fly-trap": ("Dionaea muscipula", False, False, "", ""),
 "yucca": ("Yucca spp.", True, True, "Saponins", "Dogs, cats: Vomiting; Horses: liver disease, dermatitis"),
}

# --- NC State "Poison Part" alanı (zehirli kısım). Eşlenen bitki sayfası yoksa/alan yoksa anahtar yok.
NC_PART = {
 "aloe-vera": "Leaves", "anthurium-andraeanum": "Flowers, Fruits, Leaves, Roots, Sap/Juice, Seeds, Stems",
 "asparagus-setaceus": "Fruits, Sap/Juice", "begonia": "Roots, Sap/Juice",
 "aglaonema": "Bark, Flowers, Fruits, Leaves, Roots, Seeds, Stems", "chrysanthemum": "Leaves, Roots, Sap/Juice",
 "narcissus": "Flowers, Leaves, Roots, Stems", "dracaena": "Fruits, Leaves, Sap/Juice",
 "alocasia": "Bark, Flowers, Fruits, Leaves, Roots, Seeds, Stems",
 "hedera-helix": "Bark, Flowers, Fruits, Leaves, Roots, Sap/Juice, Seeds, Stems",
 "hyacinthus-orientalis": "Bark, Flowers, Fruits, Leaves, Roots, Sap/Juice, Seeds, Stems",
 "begonia-masoniana": "Roots, Sap/Juice", "kalanchoe": "Flowers, Fruits, Leaves, Roots, Sap/Juice, Seeds, Stems",
 "convallaria-majalis": "Bark, Flowers, Fruits, Leaves, Roots, Sap/Juice, Seeds, Stems",
 "monstera-deliciosa": "Bark, Flowers, Fruits, Leaves, Roots, Seeds, Stems", "spathiphyllum": "Leaves",
 "euphorbia-pulcherrima": "Sap/Juice", "epipremnum-aureum": "Flowers, Fruits, Leaves, Roots, Seeds, Stems",
 "cycas-revoluta": "Bark, Flowers, Fruits, Leaves, Roots, Sap/Juice, Seeds",
 "dracaena-trifasciata": "Flowers, Fruits, Leaves, Roots, Sap/Juice, Stems",
 "tradescantia": "Flowers, Fruits, Leaves, Roots, Sap/Juice, Seeds, Stems", "tulipa": "Flowers, Leaves, Roots",
 "zamioculcas-zamiifolia": "Leaves",
}
PART_TR = {"Leaves": "yaprak", "Flowers": "çiçek", "Fruits": "meyve", "Roots": "kök/soğan", "Sap/Juice": "özsu",
           "Seeds": "tohum", "Stems": "gövde", "Bark": "kabuk"}

# --- Sınıf -> (Türkçe ad, bilimsel ad, ASPCA slug(lar)ı, NC State slug, not)
C = {
 "African Violet (Saintpaulia ionantha)": ("Afrika menekşesi", "Saintpaulia ionantha", ["african-violet"], None, ""),
 "Aloe Vera": ("Aloe vera (sarısabır)", "Aloe vera", ["aloe"], "aloe-vera", ""),
 "Anthurium (Anthurium andraeanum)": ("Antoryum", "Anthurium andraeanum", ["flamingo-flower"], "anthurium-andraeanum", "ASPCA kaydı aynı cinsten Anthurium scherzeranum içindir."),
 "Areca Palm (Dypsis lutescens)": ("Areka palmiyesi", "Dypsis lutescens", ["areca-palm"], None, ""),
 "Asparagus Fern (Asparagus setaceus)": ("Süs kuşkonmazı", "Asparagus setaceus", ["asparagus-fern"], "asparagus-setaceus", "ASPCA kaydı A. densiflorus içindir; 'Plumosa Fern' (A. setaceus) aynı kayıtta takma ad olarak geçer."),
 "Begonia (Begonia spp.)": ("Begonya", "Begonia spp.", ["begonia"], "begonia", ""),
 "Bird of Paradise (Strelitzia reginae)": ("Cennet kuşu çiçeği", "Strelitzia reginae", ["bird-paradise-flower"], None, ""),
 "Birds Nest Fern (Asplenium nidus)": ("Kuş yuvası eğreltiotu", "Asplenium nidus", [], None, "ASPCA'da Asplenium nidus kaydı yok (yalnızca A. bulbiferum, zehirsiz). Evcil hayvana özgü kaynak bulunamadı."),
 "Boston Fern (Nephrolepis exaltata)": ("Boston eğreltiotu", "Nephrolepis exaltata", ["boston-fern"], None, ""),
 "Calathea": ("Kalatya", "Calathea spp.", ["calathea"], None, ""),
 "Cast Iron Plant (Aspidistra elatior)": ("Aspidistra (kuşdili)", "Aspidistra elatior", ["cast-iron-plant"], None, ""),
 "Chinese Money Plant (Pilea peperomioides)": ("Çin para bitkisi (Pilea)", "Pilea peperomioides", [], None, "ASPCA'da P. peperomioides kaydı yok; diğer Pilea türleri zehirsiz listelenmiş ama tür farklı. Evcil hayvana özgü kaynak bulunamadı."),
 "Chinese evergreen (Aglaonema)": ("Aglaonema", "Aglaonema spp.", ["chinese-evergreen"], "aglaonema", ""),
 "Christmas Cactus (Schlumbergera bridgesii)": ("Yılbaşı kaktüsü", "Schlumbergera bridgesii", ["christmas-cactus"], None, ""),
 "Chrysanthemum": ("Kasımpatı", "Chrysanthemum spp.", ["chrysanthemum"], "chrysanthemum", ""),
 "Ctenanthe": ("Ctenanthe", "Ctenanthe spp.", [], None, "ASPCA ve NC State'te kayıt yok. Evcil hayvana özgü kaynak bulunamadı."),
 "Daffodils (Narcissus spp.)": ("Nergis", "Narcissus spp.", ["daffodil"], "narcissus", ""),
 "Dracaena": ("Dracaena (ejder ağacı)", "Dracaena spp.", ["dracaena"], "dracaena", ""),
 "Dumb Cane (Dieffenbachia spp.)": ("Difenbahya", "Dieffenbachia spp.", ["dieffenbachia"], None, ""),
 "Elephant Ear (Alocasia spp.)": ("Fil kulağı (alokasya)", "Alocasia spp.", ["alocasia"], "alocasia", ""),
 "English Ivy (Hedera helix)": ("Duvar sarmaşığı", "Hedera helix", ["english-ivy"], "hedera-helix", ""),
 "Hyacinth (Hyacinthus orientalis)": ("Sümbül", "Hyacinthus orientalis", ["hyacinth"], "hyacinthus-orientalis", ""),
 "Iron Cross begonia (Begonia masoniana)": ("Demir haç begonyası", "Begonia masoniana", ["iron-cross-begonia"], "begonia-masoniana", ""),
 "Jade plant (Crassula ovata)": ("Yeşim bitkisi (Crassula)", "Crassula ovata", ["jade-plant"], None, "ASPCA kaydı Crassula argentea adını kullanır (C. ovata'nın eş anlamlısı)."),
 "Kalanchoe": ("Kalanşo", "Kalanchoe spp.", ["kalanchoe"], "kalanchoe", ""),
 "Lilium (Hemerocallis)": ("Zambak / gün zambağı", "Lilium spp. + Hemerocallis spp.", ["lily", "day-lilies-many-varieties"], None, "Sınıf iki cinsi birleştirir; ikisi de kedide böbrek yetmezliği yapar, köpek için ASPCA ikisini de zehirsiz sayar."),
 "Lily of the valley (Convallaria majalis)": ("İnci çiçeği", "Convallaria majalis", ["lily-valley"], "convallaria-majalis", ""),
 "Money Tree (Pachira aquatica)": ("Para ağacı (Pachira)", "Pachira aquatica", ["money-tree"], None, "ASPCA zehirsiz sayar ama yenirse bulantı, kusma, yumuşak dışkı olabileceğini yazar."),
 "Monstera Deliciosa (Monstera deliciosa)": ("Deve tabanı", "Monstera deliciosa", ["swiss-cheese-plant"], "monstera-deliciosa", ""),
 "Orchid": ("Orkide", "Phalaenopsis spp. (veri setindeki baskın tür)", ["phalaenopsis-orchid"], None, "Sınıf birçok orkide cinsini içerebilir; ASPCA kaydı Phalaenopsis içindir (listedeki diğer orkideler de zehirsiz)."),
 "Parlor Palm (Chamaedorea elegans)": ("Salon palmiyesi", "Chamaedorea elegans", ["parlor-palm"], None, ""),
 "Peace lily": ("Barış çiçeği (spatifilum)", "Spathiphyllum spp.", ["peace-lily"], "spathiphyllum", "Gerçek zambak (Lilium) değildir; kedide böbrek yetmezliği yapmaz."),
 "Poinsettia (Euphorbia pulcherrima)": ("Atatürk çiçeği", "Euphorbia pulcherrima", ["poinsettia"], "euphorbia-pulcherrima", "ASPCA: zehirliliği genellikle abartılır."),
 "Polka Dot Plant (Hypoestes phyllostachya)": ("Benekli yaprak (hipoestes)", "Hypoestes phyllostachya", ["polka-dot-plant"], None, "ASPCA zehirsiz sayar ama hafif kusma/ishal olabileceğini yazar."),
 "Ponytail Palm (Beaucarnea recurvata)": ("Fil ayağı", "Beaucarnea recurvata", ["pony-tail"], None, ""),
 "Pothos (Ivy arum)": ("Salon sarmaşığı (potos)", "Epipremnum aureum", ["golden-pothos"], "epipremnum-aureum", ""),
 "Prayer Plant (Maranta leuconeura)": ("Dua çiçeği (maranta)", "Maranta leuconeura", ["prayer-plant"], None, "ASPCA 'Prayer Plant' kaydında bilimsel ad Calathea insignis yazılı; Maranta leuconeura ile birebir eşleşmez. Kontrol edilmeli."),
 "Rattlesnake Plant (Calathea lancifolia)": ("Çıngıraklı yılan bitkisi", "Goeppertia (Calathea) lancifolia", ["calathea-lancifolia-3"], None, "ASPCA 'Calathea Lancifolia' kaydı Calathea insignis adını kullanır (eş anlamlı)."),
 "Rubber Plant (Ficus elastica)": ("Kauçuk bitkisi", "Ficus elastica", [], None, "ASPCA'da yalnızca Ficus benjamina ('Indian Rubber Plant', zehirli) var; F. elastica için ASPCA kaydı yok. NC State yalnızca 'Problem for Cats / Dogs' etiketi veriyor; nedeni, derecesi ve belirtisi yazmıyor."),
 "Sago Palm (Cycas revoluta)": ("Sikas (sago palmiyesi)", "Cycas revoluta", ["sago-palm"], "cycas-revoluta", ""),
 "Schefflera": ("Şeflera", "Schefflera spp.", ["schefflera"], None, ""),
 "Snake plant (Sanseviera)": ("Paşa kılıcı", "Dracaena (Sansevieria) trifasciata", ["snake-plant"], "dracaena-trifasciata", ""),
 "Tradescantia": ("Telgraf çiçeği", "Tradescantia spp.", ["inch-plant"], "tradescantia", "ASPCA kaydı Tradescantia fluminensis içindir; belirti esas olarak deri tahrişidir."),
 "Tulip": ("Lale", "Tulipa spp.", ["tulip"], "tulipa", ""),
 "Venus Flytrap": ("Venüs sinekkapanı", "Dionaea muscipula", ["venus-fly-trap"], None, ""),
 "Yucca": ("Yuka", "Yucca spp.", ["yucca"], None, ""),
 "ZZ Plant (Zamioculcas zamiifolia)": ("ZZ bitkisi (zamia)", "Zamioculcas zamiifolia", [], "zamioculcas-zamiifolia", "ASPCA'da kayıt yok. Yalnızca NC State: zehirli (kalsiyum oksalat), 'Medium'; belirtiler insan/genel içindir."),
}

# --- Belirti çevirisi (İngilizce ASPCA ifadesi -> Türkçe, uygulamada gösterilecek)
SIGN_TR = [
 ("oral irritation", "Ağızda tahriş"), ("burning", "Ağız, dil ve dudaklarda yanma"),
 ("swelling of mouth", "Ağız, dil ve dudaklarda şişlik"), ("drooling", "Aşırı salya"),
 ("hypersalivation", "Aşırı salya"), ("salivation", "Aşırı salya"), ("salvation", "Aşırı salya"),
 ("difficulty swallowing", "Yutma güçlüğü"), ("difficulty in swallowing", "Yutma güçlüğü"),
 ("vomiting (occasionally with blood)", "Kusma (bazen kanlı)"), ("vomit", "Kusma"), ("nausea", "Bulantı"),
 ("diarrhea", "İshal"), ("loose stool", "Yumuşak dışkı"), ("abdominal pain", "Karın ağrısı"),
 ("lethargy", "Halsizlik"), ("depression", "Durgunluk / halsizlik"), ("drowsiness", "Uyuşukluk"),
 ("anorexia", "İştahsızlık"), ("inappetence", "İştahsızlık"), ("dilated pupils", "Göz bebeklerinde büyüme (kedi)"),
 ("incoordination", "Koordinasyon bozukluğu"), ("tremors", "Titreme"), ("dermatitis", "Deride tahriş (dermatit)"),
 ("convulsions", "Havale / nöbet"), ("seizures", "Nöbet"), ("low blood pressure", "Düşük tansiyon"),
 ("heart", "Kalp ritim bozukluğu"), ("arrhythmias", "Kalp ritim bozukluğu"), ("disorientation", "Yön kaybı / sersemlik"),
 ("coma", "Koma"), ("kidney failure", "Böbrek yetmezliği"), ("melena", "Kanlı/siyah dışkı"),
 ("icterus", "Sarılık"), ("increased thirst", "Aşırı susama"), ("hemorrhagic", "Kanlı mide-bağırsak iltihabı"),
 ("bruising", "Morarma"), ("coagulopathy", "Pıhtılaşma bozukluğu"), ("liver", "Karaciğer hasarı / yetmezliği"),
 ("death", "Ölüm"), ("gastric upset", "Mide rahatsızlığı"), ("irritating to the mouth and stomach", "Ağız ve midede tahriş"),
]

# --- Derece kuralı (ASPCA belirtilerinden; raporda aynen yazılacak)
SEVERE = ["kidney failure", "liver", "heart", "arrhythmia", "seizure", "convulsion", "coma", "death", "coagulopathy"]
MODERATE = ["depression", "lethargy", "drowsiness", "incoordination", "tremor", "dilated pupils", "with blood",
            "disorientation", "low blood pressure"]


def signs_for(cs, animal):
    """ASPCA metnini hayvana göre süzer (ör. 'dilated pupils (cats)' köpekte sayılmaz; 'Cats:' yalnız kedi)."""
    t = cs.lower()
    if t.startswith("cats:") and animal == "dog":
        return ""
    if animal == "dog":
        t = t.replace("dilated pupils (cats)", "")
    for drop in ["(in grazing animals)", "horses: liver disease, dermatitis"]:
        t = t.replace("kidney failure " + drop, "").replace(drop, "")
    return t


def severity_from_signs(t):
    if any(k in t for k in SEVERE):
        return "severe"
    if any(k in t for k in MODERATE):
        return "moderate"
    return "mild"


def tr_signs(t):
    out = []
    for en, tr in SIGN_TR:
        if en in t and tr not in out:
            if en == "vomit" and "Kusma (bazen kanlı)" in out:
                continue
            out.append(tr)
    return out


def animal_block(cls_slugs, animal):
    recs = [A[s] for s in cls_slugs]
    toxic = any(r[1] if animal == "cat" else r[2] for r in recs)
    if not toxic:
        return {"toxic": False, "severity": "safe", "symptoms": []}
    t = " ".join(signs_for(r[4], animal) for r in recs if (r[1] if animal == "cat" else r[2]))
    return {"toxic": True, "severity": severity_from_signs(t), "symptoms": tr_signs(t)}


plants = {}
for cls, (tr, sci, slugs, nc, note) in C.items():
    srcs = [ASPCA + s for s in slugs] + ([NCSU + nc + "/"] if nc else [])
    if slugs:
        cat, dog = animal_block(slugs, "cat"), animal_block(slugs, "dog")
        principle = "; ".join(sorted({A[s][3] for s in slugs if A[s][3] and A[s][3] not in ("None", "Non-toxic")}))
        basis = "ASPCA"
    elif nc == "zamioculcas-zamiifolia":  # yalnız NC State; hayvana özgü değil
        b = {"toxic": True, "severity": "mild", "symptoms": ["Kusma", "İshal"]}
        cat, dog, principle, basis = dict(b), dict(b), "calcium oxalate", "NC State (hayvana özgü değil)"
    else:  # kaynak yok -> bilinmiyor (uygulama 'bilgi yok, dikkat' der)
        cat = {"toxic": None, "severity": None, "symptoms": []}
        dog = dict(cat)
        principle, basis = "", "yok"
    part = NC_PART.get(nc, "")
    plants[cls] = {
        "tr_name": tr,
        "scientific_name": sci,
        "cat": cat,
        "dog": dog,
        "toxic_parts": ", ".join(PART_TR[p.strip()] for p in part.split(",")) if part else "",
        "toxic_principle": principle,
        "sources": srcs if srcs else LISTS,
        "basis": basis,
        "note": note,
        "verified": True,                      # Duygu 2026-12-08'de kontrol listesinden onayladı
        "verified_by": "Duygu Gündüz", "verified_date": "2026-12-08",
    }

# Kaynak yalnızca "sorunlu" diyor, derece/belirti vermiyor: derece uydurulmaz, sadece uyarı gösterilir.
# Duygu 2026-12-25'te onayladı.
f = plants["Rubber Plant (Ficus elastica)"]
f["sources"] = [NCSU + "ficus-elastica/"] + LISTS
f["basis"] = "NC State (yalnızca uyarı etiketi)"
f["verified_date"] = "2026-12-25"
for hayvan in ("cat", "dog"):
    f[hayvan] = {**f[hayvan], "caution": "NC State bu bitkiyi kedi ve köpekler için sorunlu olarak işaretliyor, "
                 "ama derecesini ve belirtilerini yazmıyor. Evcil hayvanından uzak tut."}

labels = (ROOT / "data/splits/labels.txt").read_text(encoding="utf-8").splitlines()
assert sorted(plants) == sorted(labels) and len(plants) == 47, set(labels) ^ set(plants)
plants = {k: plants[k] for k in labels}  # modelin çıktı sırası
out = ROOT / "knowledge/plants.json"
out.parent.mkdir(exist_ok=True)
out.write_text(json.dumps(plants, ensure_ascii=False, indent=2), encoding="utf-8")
print("Yazıldı:", out, "| kayıt:", len(plants))
