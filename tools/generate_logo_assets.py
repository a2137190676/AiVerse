#!/usr/bin/env python3
"""由选定稿生成 AiVerse 全套 Logo 资源（亮/暗两套 + Android 自适应图标）。"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "art" / "logo_source_white.png"
OUT = ROOT

img = Image.open(SRC).convert("RGB")
a = np.array(img).astype(np.float32)

# 白底转透明：按与纯白的最大通道差估算 alpha，再反预乘恢复原色
d = (255.0 - a).max(axis=2)
alpha = np.clip(d * (255.0 / 200.0), 0, 255)
af = (alpha / 255.0)[..., None]
rgb = np.where(af > 0, (a - 255.0 * (1.0 - af)) / np.maximum(af, 1e-6), 0)
rgb = np.clip(rgb, 0, 255)
rgba = np.dstack([rgb, alpha]).astype(np.uint8)
mark = Image.fromarray(rgba, "RGBA")

# 裁到主体，居中放进正方形画布
bbox = mark.getbbox()
mark = mark.crop(bbox)
w, h = mark.size
side = max(w, h)
def on_square(size: int, fill_ratio: float, bg=(0, 0, 0, 0)) -> Image.Image:
    canvas = Image.new("RGBA", (size, size), bg)
    target = max(1, int(size * fill_ratio))
    scaled = mark.copy()
    scaled.thumbnail((target, target), Image.LANCZOS)
    canvas.paste(scaled, ((size - scaled.width) // 2, (size - scaled.height) // 2), scaled)
    return canvas

def recolor(base: Image.Image, navy, ink) -> Image.Image:
    arr = np.array(base).astype(np.int16)
    r, g, b, al = arr[..., 0], arr[..., 1], arr[..., 2], arr[..., 3]
    is_navy = (b - r) > 28
    out = arr.copy()
    out[..., 0] = np.where(is_navy, navy[0], ink[0])
    out[..., 1] = np.where(is_navy, navy[1], ink[1])
    out[..., 2] = np.where(is_navy, navy[2], ink[2])
    out[..., 3] = al
    return Image.fromarray(out.astype(np.uint8), "RGBA")

def white_version(base: Image.Image) -> Image.Image:
    arr = np.array(base)
    arr[..., 0:3] = 255
    return Image.fromarray(arr, "RGBA")

def save(img: Image.Image, path: Path, quality=92):
    path.parent.mkdir(parents=True, exist_ok=True)
    if path.suffix.lower() == ".webp":
        img.save(path, "WEBP", quality=quality, method=6)
    elif path.suffix.lower() == ".png":
        img.save(path, "PNG", optimize=True)
    elif path.suffix.lower() == ".ico":
        img.save(path, "ICO", sizes=[(16, 16), (32, 32), (48, 48), (64, 64)])
    else:
        img.save(path)

INK = (14, 22, 38)          # 近黑
NAVY = (33, 69, 107)        # 深海军蓝
DARK_INK = (241, 245, 249)  # 暗色模式近白
DARK_NAVY = (103, 232, 249) # 暗色模式浅青

# 主稿：透明底
master = on_square(1024, 0.84)
save(master, ROOT / "art" / "ic_launcher_source.webp")

# 站点：亮/暗两套（透明底，跟随页面背景）
logo_light = on_square(512, 0.86)
logo_dark = recolor(logo_light, DARK_NAVY, DARK_INK)
save(logo_light, ROOT / "docs-site/docs/public/logo.png")
save(logo_light, ROOT / "docs-site/docs/public/logo.webp")
save(logo_light, ROOT / "docs-site/docs/public/logo-light.png")
save(logo_light, ROOT / "docs-site/docs/public/logo-light.webp")
save(logo_dark, ROOT / "docs-site/docs/public/logo-dark.png")
save(logo_dark, ROOT / "docs-site/docs/public/logo-dark.webp")

# README 图标：白色圆角底板，GitHub 亮/暗主题下都清晰
def rounded_tile(size: int, fill_ratio: float, radius_ratio=0.22) -> Image.Image:
    scale = 4
    mask = Image.new("L", (size * scale, size * scale), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, size * scale - 1, size * scale - 1),
        radius=int(size * scale * radius_ratio), fill=255)
    mask = mask.resize((size, size), Image.LANCZOS)
    tile = Image.new("RGBA", (size, size), (255, 255, 255, 255))
    tile.putalpha(mask)
    scaled = mark.copy()
    target = int(size * fill_ratio)
    scaled.thumbnail((target, target), Image.LANCZOS)
    tile.paste(scaled, ((size - scaled.width) // 2, (size - scaled.height) // 2), scaled)
    return tile
save(rounded_tile(512, 0.68), ROOT / "docs/icon.webp")

# 应用内 glyph：浅色彩色、暗色纯白
save(on_square(192, 0.88), ROOT / "app/src/main/res/drawable-nodpi/app_launcher_glyph.webp")
save(white_version(on_square(192, 0.88)), ROOT / "app/src/main/res/drawable-nodpi/app_launcher_glyph_white.webp")

# Android 各密度
densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
def legacy(size: int, round_icon: bool) -> Image.Image:
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    if round_icon:
        mask = Image.new("L", (size * 4, size * 4), 0)
        ImageDraw.Draw(mask).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
        mask = mask.resize((size, size), Image.LANCZOS)
        bg = Image.new("RGBA", (size, size), (255, 255, 255, 255))
        canvas.paste(bg, (0, 0), mask)
    else:
        canvas.paste(Image.new("RGBA", (size, size), (255, 255, 255, 255)), (0, 0))
    inner = on_square(size, 0.78 if not round_icon else 0.72)
    canvas.paste(inner, (0, 0), inner)
    return canvas

for name, scale in densities.items():
    legacy_size = int(48 * scale)
    fg_size = int(108 * scale)
    save(legacy(legacy_size, False), ROOT / f"app/src/main/res/mipmap-{name}/ic_launcher.webp")
    save(legacy(legacy_size, True), ROOT / f"app/src/main/res/mipmap-{name}/ic_launcher_round.webp")
    save(on_square(fg_size, 0.62), ROOT / f"app/src/main/res/mipmap-{name}/ic_launcher_foreground.webp")

# favicon：白色圆角方块 + 深色标记，暗色标签页也可见
fav = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
mask = Image.new("L", (256 * 4, 256 * 4), 0)
ImageDraw.Draw(mask).rounded_rectangle(
    (0, 0, 256 * 4 - 1, 256 * 4 - 1), radius=56 * 4, fill=255
)
mask = mask.resize((256, 256), Image.LANCZOS)
fav.paste(Image.new("RGBA", (256, 256), (255, 255, 255, 255)), (0, 0), mask)
inner = on_square(256, 0.66)
fav.paste(inner, (0, 0), inner)
save(fav, ROOT / "docs-site/docs/public/favicon.ico")

print("logo assets generated")

# Android 13 单色层：从同一 alpha 轮廓描摹成 108dp 矢量路径，保持在 66dp 安全区内
try:
    import potrace
except ImportError:
    potrace = None
if potrace is not None:
    mono_canvas = on_square(432, 0.62)
    alpha_mask = np.array(mono_canvas)[..., 3] > 128
    path = potrace.Bitmap(~alpha_mask).trace(turdsize=20, alphamax=1.0, opticurve=True)
    def fmt(p):
        return f"{p.x * 108.0 / 432.0:.2f} {p.y * 108.0 / 432.0:.2f}"
    ds = []
    for curve in path:
        d = f"M {fmt(curve.start_point)}"
        for seg in curve.segments:
            if seg.is_corner:
                d += f" L {fmt(seg.c)}"
            else:
                d += f" C {fmt(seg.c1)} {fmt(seg.c2)} {fmt(seg.end_point)}"
        d += " Z"
        ds.append(d)
    xml = f'''<?xml version="1.0" encoding="utf-8"?>
<!-- AiVerse 单色启动图标（Android 13+ 主题图标）：由新版轨道 A 的 alpha 轮廓描摹，
     整体位于 108dp 画布中央、约 62dp 宽，落在自适应图标安全区内。 -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#000000"
        android:fillType="evenOdd"
        android:pathData="{''.join(ds)}" />
</vector>
'''
    (ROOT / "app/src/main/res/drawable/ic_launcher_monochrome.xml").write_text(xml, encoding="utf-8")
    print("monochrome vector generated")
