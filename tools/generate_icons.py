"""31 gun x 7 haftanin gunu = 217 simge uretir (CI sirasinda calisir)."""
import os
from PIL import Image, ImageDraw, ImageFont

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "app", "src", "main", "res", "mipmap-nodpi")
os.makedirs(OUT, exist_ok=True)

LABELS = {1: "PZT", 2: "SAL", 3: "ÇAR", 4: "PER", 5: "CUM", 6: "CMT", 7: "PAZ"}

S = 512
SIZE_OUT = 256
LABEL_BASELINE = 123          # kirmizi bandin icinde yazi tabani
BODY_CENTER_Y = 316           # rakamin dikey merkezi
NUM_FONT_1 = 337              # tek haneli rakam
NUM_FONT_2 = 290              # iki haneli rakam
NUM_MAX_W = 400

template = Image.open(os.path.join(HERE, "template.png")).convert("RGBA")
f_label = ImageFont.truetype(os.path.join(HERE, "fonts", "Inter-ExtraBold.otf"), 108)

def num_font(size):
    return ImageFont.truetype(os.path.join(HERE, "fonts", "Inter-Black.otf"), size)

count = 0
for wd, label in LABELS.items():
    for d in range(1, 32):
        img = template.copy()
        dr = ImageDraw.Draw(img)

        # Gun adi (beyaz)
        dr.text((S / 2, LABEL_BASELINE), label, font=f_label,
                fill=(255, 255, 255, 255), anchor="ms")

        # Gun rakami (siyah)
        txt = str(d)
        size = NUM_FONT_1 if d < 10 else NUM_FONT_2
        f = num_font(size)
        while f.getlength(txt) > NUM_MAX_W and size > 100:
            size -= 4
            f = num_font(size)
        bb = dr.textbbox((0, 0), "0", font=f, anchor="ls")
        h = -bb[1]                       # rakam yuksekligi
        baseline = BODY_CENTER_Y + h / 2
        dr.text((S / 2, baseline), txt, font=f, fill=(10, 10, 12, 255), anchor="ms")

        img = img.resize((SIZE_OUT, SIZE_OUT), Image.LANCZOS)
        img.save(os.path.join(OUT, f"ic_w{wd}_d{d}.webp"), "WEBP", quality=95, method=6)
        count += 1

print(f"{count} simge uretildi -> {os.path.normpath(OUT)}")
