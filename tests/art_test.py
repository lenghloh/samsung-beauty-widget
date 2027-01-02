"""Check the fallback preview used by the launcher before the first widget update."""
from PIL import Image, ImageChops
from pathlib import Path

resources = Path("res/drawable-xxxhdpi")
dial = Image.open(resources / "dial.png").getchannel("A")
assert dial.size == (800, 800)
assert dial.getpixel((400, 400)) == 0
for name in ("hour", "minute", "second"):
    hand = Image.open(resources / (name + ".png")).getchannel("A")
    assert hand.size == dial.size
    assert hand.getpixel((400, 400)) == 255
    for angle in range(360):
        rotated = hand.rotate(angle)
        assert not ImageChops.multiply(dial, rotated).point(lambda p: 255 if p > 16 else 0).getbbox(), (name, angle)
    print(name, "360 angles clear of dial")


def luminance(hex_code):
    def linear(x):
        return x / 12.92 if x <= .04045 else ((x+.055) / 1.055)**2.4
    return sum(k*linear(x/255) for k, x in zip((.2126, .7152, .0722), bytes.fromhex(hex_code)))


for color in ("FFFBFA", "FFBDDA", "BCF1FF", "FFD486"):
    ratio = (luminance(color)+.05) / (luminance("291D40")+.05)
    print(color, "against outline:", round(ratio, 2))
    assert ratio > 7
