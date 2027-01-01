"""Regenerate the transparent clock layers and the README illustration."""
import math
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

out = Path("res/drawable-xxxhdpi")
ink, ivory, amber = "#111B2B", "#FFFDF5", "#FFAA45"
font = ImageFont.truetype("C:/Windows/Fonts/segoeuib.ttf", 88)
def layer():
    return Image.new("RGBA", (800, 800))

dial = layer()
d = ImageDraw.Draw(dial)
for i in range(1, 13):
    angle = math.pi * i / 6
    x, y = 400 + 335 * math.sin(angle), 400 - 335 * math.cos(angle)
    s = str(i)
    a, b, c, e = d.textbbox((0, 0), s, font=font)
    d.text((x-(a+c)/2, y-(b+e)/2), s, font=font, fill=ivory,
           stroke_width=6, stroke_fill=ink)
dial.save(out / "dial.png")

plate = layer()
ImageDraw.Draw(plate).ellipse((2, 2, 797, 797), fill=ink)
plate.save(out / "plate.png")
preview = dial.copy()
for name, length, width, tail, degrees in [
    ("hour", 185, 32, 20, 305.25), ("minute", 268, 20, 24, 63),
    ("second", 272, 9, 68, 180)]:
    hand = layer()
    draw = ImageDraw.Draw(hand)
    sec = name == "second"
    for edge, color in [(4 if sec else 6, ink), (0, amber if sec else ivory)]:
        r = width / 2 + edge
        draw.rounded_rectangle((400-r, 400-length-edge, 400+r, 400+tail+edge),
                               radius=r, fill=color)
    if sec:
        for r, color in [(28, ink), (21, amber), (8, ink)]:
            draw.ellipse((400-r, 400-r, 400+r, 400+r), fill=color)
    hand.save(out / (name + ".png"))
    preview.alpha_composite(hand.rotate(-degrees, Image.Resampling.BICUBIC))
preview.save(out / "preview.png")
plate.alpha_composite(preview.resize((680, 680), Image.Resampling.LANCZOS), (60, 60))
plate.resize((384, 384), Image.Resampling.LANCZOS).save(out / "icon.png")

sheet = Image.new("RGB", (1200, 400))
brush = ImageDraw.Draw(sheet)
brush.rectangle((0, 0, 399, 399), fill="#F6F1E7")
brush.rectangle((800, 0, 1199, 399), fill="#142339")
for j, color in enumerate(["#93C8D4", "#EBB79F", "#AD6774", "#563B60", "#272844"]):
    for x in range(400):
        y = 0 if j == 0 else 65*j + 38*math.sin(x/92+j) + x*0.12
        brush.line((400+x, y, 400+x, 400), fill=color)
sample = preview.resize((320, 320), Image.Resampling.LANCZOS)
for x in (40, 440, 840):
    sheet.paste(sample, (x, 40), sample)
sheet.save("docs/preview.png")

