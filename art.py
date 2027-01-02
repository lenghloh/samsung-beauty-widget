"""Build hand layers, picker fallback and simulated wallpapers (Windows + Pillow).

The live dial uses Android's default typeface in Dial.java, never the preview font.
"""
import math
import random
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont

out = Path("res/drawable-xxxhdpi")
ink, pearl = "#291D40", "#FFFBFA"
rose, frost, sun = "#FFBDDA", "#BCF1FF", "#FFD486"
font = ImageFont.truetype("C:/Windows/Fonts/segoeuib.ttf", 94)


def layer():
    return Image.new("RGBA", (800, 800))


def face(dark):
    dial = layer()
    draw = ImageDraw.Draw(dial)
    for i in range(1, 13):
        angle = math.pi * i / 6
        x, y = 400 + 338 * math.sin(angle), 400 - 338 * math.cos(angle)
        s = str(i)
        a, b, c, e = draw.textbbox((0, 0), s, font=font)
        draw.text((x-(a+c)/2, y-(b+e)/2), s, font=font,
                  fill=ink if dark else pearl, stroke_width=7,
                  stroke_fill=pearl if dark else ink)
    return dial


def needle(length, width, color, second=False):
    # Use a high resolution master so that the tiny bevels scale cleanly.
    hand = Image.new("RGBA", (2400, 2400))
    d = ImageDraw.Draw(hand)

    def polygon(points, fill):
        d.polygon([(1200 + 3*x, 1200 + 3*y) for x, y in points], fill=fill)

    if second:
        for edge, fill in [(5, ink), (0, color)]:
            r = (width / 2 + edge) * 3
            d.rounded_rectangle((1200-r, 1200-(length+edge)*3, 1200+r, 1404),
                                radius=r, fill=fill)
            x, y = 13 + edge, 21 + edge*1.4
            polygon([(0, 69-y), (x, 69), (0, 69+y), (-x, 69)], fill)
        for r, fill in [(29, ink), (21, color), (9, ink)]:
            d.ellipse((1200-3*r, 1200-3*r, 1200+3*r, 1200+3*r), fill=fill)
    else:
        for edge, fill in [(7, ink), (0, color)]:
            w = width / 2 + edge
            y = -length
            polygon([(0, y-edge*1.3), (w, y+width*.53-edge*.4),
                     (w*.82, 9+edge), (0, 19+edge), (-w*.82, 9+edge),
                     (-w, y+width*.53-edge*.4)], fill)
        polygon([(0, -length), (0, -24), (-width*.36, -30),
                 (-width*.5, -length+width*.53)], "#FFE0EF" if color == rose else "#E9FAFF")
    return hand.resize((800, 800), Image.Resampling.LANCZOS)


def wallpaper(index):
    # Synthetic backgrounds. No wallpaper or character art is packaged.
    size = 480
    bg = Image.new("RGB", (size, size))
    d = ImageDraw.Draw(bg)
    palettes = [
        [(255, 249, 251), (252, 222, 237), (238, 229, 255)],
        [(132, 177, 219), (231, 215, 251), (250, 167, 201)],
        [(22, 19, 49), (57, 40, 86), (95, 58, 110)]
    ]
    colors = palettes[index]
    for y in range(size):
        i = int(y >= 240)
        t = y % 240 / 240
        rgb = tuple(round(a*(1-t) + b*t) for a, b in zip(colors[i], colors[i+1]))
        d.line((0, y, size, y), fill=rgb)
    glow = Image.new("RGBA", bg.size)
    g = ImageDraw.Draw(glow)
    if index == 1:
        g.ellipse((-150, 80, 200, 375), fill="#FF9ECF")
        g.ellipse((275, -30, 550, 210), fill="#92EEFF")
        g.ellipse((275, 230, 550, 520), fill="#8C6BCC")
    else:
        g.ellipse((-60, 140, 250, 440), fill="#FFF8DF" if not index else "#2B245F")
    glow = glow.convert("RGBa").filter(ImageFilter.GaussianBlur(50)).convert("RGBA")
    bg.paste(glow, mask=glow)
    d = ImageDraw.Draw(bg, "RGBA")
    rng = random.Random(index)
    if index == 1:
        for i in range(9):
            y = rng.randrange(80, 560)
            x = rng.randrange(-40, 460)
            d.polygon([(x-150, y+30), (x+20, y-60), (x+175, y-300),
                       (x+65, y-30)], fill=rng.choice(["#FFF5EE5A", "#8744814F", "#FEF8FF70"]))
    for k in range(3):
        d.arc((-140, 45+k*12, 610, 406+k*13), 12, 172, fill="#FFFAF667", width=2)
    for i in range(50):
        x, y, r = rng.randrange(size), rng.randrange(size), rng.randrange(1, 8)
        d.polygon([(x, y-r*2), (x+1, y-1), (x+r, y), (x+1, y+1),
                   (x, y+r*2), (x-1, y+1), (x-r, y), (x-1, y-1)], fill="#FFFFFFB0")
    return bg


if __name__ == "__main__":
    face(False).save(out / "dial.png")
    hands = layer()
    for name, hand, degrees in [
        ("hour", needle(182, 34, rose), 305.17),
        ("minute", needle(249, 22, frost), 62),
        ("second", needle(262, 10, sun, True), 120)
    ]:
        hand.save(out / (name + ".png"))
        hands.alpha_composite(hand.rotate(-degrees, Image.Resampling.BICUBIC))
    preview = Image.alpha_composite(face(False), hands)
    preview.save(out / "preview.png")
    icon = layer()
    ImageDraw.Draw(icon).ellipse((1, 1, 798, 798), fill=ink)
    icon.alpha_composite(preview.resize((688, 688), Image.Resampling.LANCZOS), (56, 56))
    icon.resize((384, 384), Image.Resampling.LANCZOS).save(out / "icon.png")

    sheet = Image.new("RGB", (1440, 480))
    for i in range(3):
        panel = wallpaper(i)
        sample = Image.alpha_composite(face(i == 0), hands)
        sample = sample.resize((380, 380), Image.Resampling.LANCZOS)
        panel.paste(sample, (50, 50), sample)
        sheet.paste(panel, (480*i, 0))
    sheet.save("docs/preview.png")
