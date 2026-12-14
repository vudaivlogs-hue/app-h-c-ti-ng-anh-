#!/usr/bin/env python3
"""Optimize Enzii Dict bamboo rat mascot & logo assets into lightweight WebP drawables."""

from __future__ import annotations

from collections import deque
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT_DIR = Path(__file__).resolve().parents[1]
ARTIFACT_DIR = Path(
    r"C:\Users\ADMIN\.gemini\antigravity\brain\2253dde5-b321-4d21-be79-eb1d0d16afd2"
)
SCRATCH_DIR = ARTIFACT_DIR / "scratch"
RES_DRAWABLE_NODPI = ROOT_DIR / "app" / "src" / "main" / "res" / "drawable-nodpi"

SOURCES = {
    "mascot_dui_inquisitive.webp": ARTIFACT_DIR / "enzii_mascot_inquisitive_1795803794463.jpg",
    "mascot_dui_focused.webp": ARTIFACT_DIR / "enzii_mascot_focused_1795804176331.jpg",
    "mascot_dui_happy.webp": ARTIFACT_DIR / "enzii_mascot_celebratory_1795804288839.jpg",
    "mascot_dui_sleepy.webp": ARTIFACT_DIR / "enzii_mascot_sleepy_1795804386539.jpg",
    "mascot_dui_smart.webp": ARTIFACT_DIR / "enzii_mascot_scholarly_1795804502185.jpg",
}
BANNER_SRC = ARTIFACT_DIR / ".user_uploaded" / "media_1795803565718_73dcfd39.jpg"


def _sample_background_rgb(arr: np.ndarray) -> np.ndarray:
    """Estimate studio cream background RGB from the top corners and upper border strips."""
    h, w, _ = arr.shape
    patch = max(6, min(w, h) // 32)
    samples = np.concatenate(
        [
            arr[:patch, :patch].reshape(-1, 3),
            arr[:patch, w - patch :].reshape(-1, 3),
            arr[:patch, w // 4 : (3 * w) // 4].reshape(-1, 3),
            arr[h - patch :, :patch].reshape(-1, 3),
            arr[h - patch :, w - patch :].reshape(-1, 3),
        ],
        axis=0,
    )
    return np.median(samples, axis=0).astype(np.float32)


def _remove_background_to_rgba(
    rgb_img: Image.Image,
    bg_threshold: float = 30.0,
    soft_band: float = 14.0,
) -> Image.Image:
    """Remove exterior studio background via border BFS flood-fill + edge defringing."""
    arr = np.asarray(rgb_img.convert("RGB"), dtype=np.float32)
    h, w, _ = arr.shape
    bg_rgb = _sample_background_rgb(arr)

    diff = arr - bg_rgb[None, None, :]
    dist = np.sqrt(np.sum(diff * diff, axis=2))

    # Row-wise subtle gradient tolerance for soft floor shading near bottom
    row_bg = np.median(
        np.concatenate([arr[:, :8, :], arr[:, w - 8 :, :]], axis=1),
        axis=1,
    )
    local_diff = arr - row_bg[:, None, :]
    local_dist = np.sqrt(np.sum(local_diff * local_diff, axis=2))
    eff_dist = np.minimum(dist, local_dist * 1.12)

    # Low chroma check ensures desaturated cream/gray floor shadow is cleaned while colored fur/confetti stays
    cmax = arr.max(axis=2)
    cmin = arr.min(axis=2)
    chroma = cmax - cmin
    luma = 0.299 * arr[..., 0] + 0.587 * arr[..., 1] + 0.114 * arr[..., 2]
    is_pink_skin = (arr[..., 0] - arr[..., 1]) >= 34.0

    yy = np.arange(h)[:, None]
    floor_zone = yy >= int(h * 0.78)
    happy_floor_disconnected = yy >= int(h * 0.87)

    is_standard_bg = (eff_dist < bg_threshold) & (chroma < 42.0)
    # Cast shadow on the studio floor (neutral gray-beige, darker than cream wall, never pink toes or dark fur)
    is_floor_shadow = (
        floor_zone
        & (eff_dist < 175.0)
        & (chroma < 42.0)
        & (luma >= 140.0)
        & (~is_pink_skin)
    )
    is_bg_candidate = is_standard_bg | is_floor_shadow

    # 4-connected BFS strictly from image borders (never enters closed interior cream fur/pillow/scroll)
    exterior_bg = np.zeros((h, w), dtype=bool)
    queue: deque[tuple[int, int]] = deque()

    for x in range(w):
        if is_bg_candidate[0, x] and not exterior_bg[0, x]:
            exterior_bg[0, x] = True
            queue.append((0, x))
        if is_bg_candidate[h - 1, x] and not exterior_bg[h - 1, x]:
            exterior_bg[h - 1, x] = True
            queue.append((h - 1, x))
    for y in range(1, h - 1):
        if is_bg_candidate[y, 0] and not exterior_bg[y, 0]:
            exterior_bg[y, 0] = True
            queue.append((y, 0))
        if is_bg_candidate[y, w - 1] and not exterior_bg[y, w - 1]:
            exterior_bg[y, w - 1] = True
            queue.append((y, w - 1))

    while queue:
        cy, cx = queue.popleft()
        if cy > 0 and not exterior_bg[cy - 1, cx] and is_bg_candidate[cy - 1, cx]:
            exterior_bg[cy - 1, cx] = True
            queue.append((cy - 1, cx))
        if cy + 1 < h and not exterior_bg[cy + 1, cx] and is_bg_candidate[cy + 1, cx]:
            exterior_bg[cy + 1, cx] = True
            queue.append((cy + 1, cx))
        if cx > 0 and not exterior_bg[cy, cx - 1] and is_bg_candidate[cy, cx - 1]:
            exterior_bg[cy, cx - 1] = True
            queue.append((cy, cx - 1))
        if cx + 1 < w and not exterior_bg[cy, cx + 1] and is_bg_candidate[cy, cx + 1]:
            exterior_bg[cy, cx + 1] = True
            queue.append((cy, cx + 1))

    # Clear enclosed pale cast shadow sitting detached under jumping mascot feet
    detached_floor_shadow = (
        happy_floor_disconnected
        & (eff_dist < 142.0)
        & (chroma < 42.0)
        & (luma >= 136.0)
        & (~is_pink_skin)
    )
    exterior_bg |= detached_floor_shadow

    # Clear ONLY enclosed bright background sliver strictly between top headband & forehead (top 18%)
    arch_y_end = int(h * 0.18)
    arch_x_start, arch_x_end = int(w * 0.30), int(w * 0.70)
    arch_pocket = (
        (eff_dist[:arch_y_end, arch_x_start:arch_x_end] < 16.0)
        & (chroma[:arch_y_end, arch_x_start:arch_x_end] < 30.0)
        & (~exterior_bg[:arch_y_end, arch_x_start:arch_x_end])
    )
    exterior_bg[:arch_y_end, arch_x_start:arch_x_end] |= arch_pocket

    # Drop tiny isolated foreground specks (< 12 px) so edges/floor remain spotless
    fg_raw = ~exterior_bg
    visited = np.zeros((h, w), dtype=bool)
    for y in range(h):
        for x in range(w):
            if fg_raw[y, x] and not visited[y, x]:
                comp = [(y, x)]
                visited[y, x] = True
                idx = 0
                while idx < len(comp):
                    py, px = comp[idx]
                    idx += 1
                    for ny, nx in ((py - 1, px), (py + 1, px), (py, px - 1), (py, px + 1)):
                        if 0 <= ny < h and 0 <= nx < w and fg_raw[ny, nx] and not visited[ny, nx]:
                            visited[ny, nx] = True
                            comp.append((ny, nx))
                if len(comp) < 12:
                    for py, px in comp:
                        exterior_bg[py, px] = True

    # Build smooth 2px feather transition at foreground-background boundary
    alpha = np.where(exterior_bg, 0.0, 1.0).astype(np.float32)

    dilate1 = np.zeros_like(exterior_bg)
    dilate1[1:, :] |= exterior_bg[:-1, :]
    dilate1[:-1, :] |= exterior_bg[1:, :]
    dilate1[:, 1:] |= exterior_bg[:, :-1]
    dilate1[:, :-1] |= exterior_bg[:, 1:]
    ring1 = (~exterior_bg) & dilate1

    dilate2 = dilate1.copy()
    dilate2[1:, :] |= dilate1[:-1, :]
    dilate2[:-1, :] |= dilate1[1:, :]
    dilate2[:, 1:] |= dilate1[:, :-1]
    dilate2[:, :-1] |= dilate1[:, 1:]
    ring2 = (~exterior_bg) & (~ring1) & dilate2

    t1 = np.clip((eff_dist - (bg_threshold * 0.65)) / soft_band, 0.22, 0.92)
    t2 = np.clip((eff_dist - (bg_threshold * 0.55)) / soft_band, 0.60, 1.0)
    alpha = np.where(ring1, t1, alpha)
    alpha = np.where(ring2, t2, alpha)

    # Gentle edge defringing: softly remove cream cast without crushing dark pixels to black
    defringe_mask = ring1 | ring2
    out_rgb = arr.copy()
    safe_alpha = np.maximum(alpha, 0.35)[..., None]
    decontaminated = np.clip(
        (arr - (1.0 - alpha[..., None]) * bg_rgb[None, None, :] * 0.65) / np.maximum(1.0 - 0.65 * (1.0 - safe_alpha), 0.35),
        0.0,
        255.0,
    )
    out_rgb = np.where(defringe_mask[..., None], decontaminated, out_rgb)

    rgba = np.dstack([out_rgb, np.clip(alpha * 255.0, 0.0, 255.0)]).astype(np.uint8)
    return Image.fromarray(rgba, mode="RGBA")


def _fit_cutout_to_square(rgba_img: Image.Image, size: int = 384) -> Image.Image:
    """Tightly crop transparent cutout and place mascot grounded near 94% height."""
    alpha_arr = np.asarray(rgba_img.getchannel("A"))
    ys, xs = np.where(alpha_arr > 24)
    if len(xs) == 0 or len(ys) == 0:
        return rgba_img.resize((size, size), Image.Resampling.LANCZOS)

    x0, x1 = int(xs.min()), int(xs.max()) + 1
    y0, y1 = int(ys.min()), int(ys.max()) + 1
    cropped = rgba_img.crop((x0, y0, x1, y1))

    cw, ch = cropped.size
    avail_w = int(size * 0.90)  # ~5% side margin
    avail_h = int(size * 0.89)  # ~5% top + ~6% bottom grounding space
    scale = min(avail_w / cw, avail_h / ch)
    new_w = max(1, int(round(cw * scale)))
    new_h = max(1, int(round(ch * scale)))

    resized = cropped.resize((new_w, new_h), Image.Resampling.LANCZOS)
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    paste_x = (size - new_w) // 2
    paste_y = max(int(size * 0.04), int(round(size * 0.94)) - new_h)
    canvas.paste(resized, (paste_x, paste_y), resized)
    return canvas


def convert_square_webp(
    src: Path,
    dest: Path,
    size: int = 384,
    quality: int = 88,
    bg_threshold: float = 30.0,
) -> tuple[int, float]:
    with Image.open(src) as img:
        cutout = _remove_background_to_rgba(img, bg_threshold=bg_threshold)
        fitted = _fit_cutout_to_square(cutout, size=size)
        fitted.save(dest, format="WEBP", quality=quality, method=6)

    # Sanity check corners == 0 alpha and center > 200 alpha
    with Image.open(dest) as out:
        rgba = out.convert("RGBA")
        a = np.asarray(rgba.getchannel("A"))
        h, w = a.shape
        corners = [int(a[0, 0]), int(a[0, w - 1]), int(a[h - 1, 0]), int(a[h - 1, w - 1])]
        assert all(c == 0 for c in corners), f"{dest.name}: corner alpha not 0: {corners}"
        center_max = int(a[h // 3 : (2 * h) // 3, w // 3 : (2 * w) // 3].max())
        assert center_max > 200, f"{dest.name}: center alpha too low: {center_max}"
        coverage = float(np.mean(a > 128) * 100.0)
    return dest.stat().st_size, coverage


def build_cutout_verification_sheet() -> Path:
    """Create a Light + Dark verification composite to visually inspect transparent cutouts."""
    SCRATCH_DIR.mkdir(parents=True, exist_ok=True)
    names = list(SOURCES.keys())
    tile = 220
    pad = 16
    sheet_w = len(names) * tile + (len(names) + 1) * pad
    sheet_h = tile * 2 + pad * 3

    sheet = Image.new("RGB", (sheet_w, sheet_h), (248, 250, 252))
    draw = ImageDraw.Draw(sheet)
    # Bottom row on Duolingo-like dark background #131F24
    draw.rectangle([0, tile + pad + pad // 2, sheet_w, sheet_h], fill=(19, 31, 36))

    for idx, name in enumerate(names):
        path = RES_DRAWABLE_NODPI / name
        with Image.open(path) as img:
            thumb = img.convert("RGBA").resize((tile, tile), Image.Resampling.LANCZOS)
            x = pad + idx * (tile + pad)
            sheet.paste(thumb, (x, pad), thumb)
            sheet.paste(thumb, (x, tile + pad * 2), thumb)

    out_path = SCRATCH_DIR / "mascot_cutout_verify.png"
    sheet.save(out_path, format="PNG")
    return out_path


def convert_banner_webp(src: Path, dest: Path, width: int = 768, height: int = 432, quality: int = 84) -> int:
    with Image.open(src) as img:
        rgb = img.convert("RGB")
        src_w, src_h = rgb.size
        target_ratio = width / height
        src_ratio = src_w / src_h
        if src_ratio > target_ratio:
            new_w = int(src_h * target_ratio)
            left = (src_w - new_w) // 2
            rgb = rgb.crop((left, 0, left + new_w, src_h))
        elif src_ratio < target_ratio:
            new_h = int(src_w / target_ratio)
            top = (src_h - new_h) // 2
            rgb = rgb.crop((0, top, src_w, top + new_h))
        resized = rgb.resize((width, height), Image.Resampling.LANCZOS)
        resized.save(dest, format="WEBP", quality=quality, method=6)
    return dest.stat().st_size


def build_adaptive_foreground_webp(src: Path, dest: Path, canvas_size: int = 432) -> int:
    """
    Create a 432x432 transparent RGBA adaptive-icon foreground where the Dui mascot
    sits cleanly inside a cream-and-gold circular medallion occupying ~64% of the canvas,
    guaranteeing zero clipping across circle/squircle/rounded-square Android launcher masks.
    """
    with Image.open(src) as img:
        rgb = img.convert("RGB")
        w, h = rgb.size
        # Tight crop around the chubby mascot silhouette (keep headphones + paws cleanly inside)
        crop_box = (int(w * 0.14), int(h * 0.05), int(w * 0.86), int(h * 0.80))
        cropped = rgb.crop(crop_box)

    badge_diameter = int(canvas_size * 0.64)  # ~276 px inside 432x432 (Android safe zone is 66% = 288 px)
    badge_offset = (canvas_size - badge_diameter) // 2

    canvas = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))

    # Soft shadow under medallion
    shadow = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    shadow_draw = ImageDraw.Draw(shadow)
    shadow_draw.ellipse(
        [
            badge_offset,
            badge_offset + 6,
            badge_offset + badge_diameter,
            badge_offset + badge_diameter + 6,
        ],
        fill=(8, 47, 45, 95),
    )
    shadow = shadow.filter(ImageFilter.GaussianBlur(radius=8))
    canvas = Image.alpha_composite(canvas, shadow)

    # Cream circular mask + warm gold outer ring
    medallion_img = cropped.resize((badge_diameter, badge_diameter), Image.Resampling.LANCZOS).convert("RGBA")
    mask = Image.new("L", (badge_diameter, badge_diameter), 0)
    mask_draw = ImageDraw.Draw(mask)
    mask_draw.ellipse([3, 3, badge_diameter - 4, badge_diameter - 4], fill=255)
    medallion_img.putalpha(mask)

    canvas.paste(medallion_img, (badge_offset, badge_offset), medallion_img)

    ring_draw = ImageDraw.Draw(canvas)
    ring_draw.ellipse(
        [
            badge_offset + 2,
            badge_offset + 2,
            badge_offset + badge_diameter - 3,
            badge_offset + badge_diameter - 3,
        ],
        outline=(245, 158, 11, 255),  # Warm Amber #F59E0B
        width=6,
    )

    canvas.save(dest, format="WEBP", quality=86, method=6)
    return dest.stat().st_size


def main() -> None:
    RES_DRAWABLE_NODPI.mkdir(parents=True, exist_ok=True)
    total_bytes = 0

    for out_name, src_path in SOURCES.items():
        if not src_path.exists():
            raise FileNotFoundError(f"Missing mascot source: {src_path}")
        threshold = 17.0 if "sleepy" in out_name else 30.0
        size, coverage = convert_square_webp(
            src_path,
            RES_DRAWABLE_NODPI / out_name,
            bg_threshold=threshold,
        )
        total_bytes += size
        print(f"Generated {out_name}: {size:,} bytes (opaque={coverage:.1f}%)")

    verify_path = build_cutout_verification_sheet()
    print(f"Saved cutout verification composite: {verify_path}")

    if not BANNER_SRC.exists():
        raise FileNotFoundError(f"Missing banner source: {BANNER_SRC}")
    banner_size = convert_banner_webp(BANNER_SRC, RES_DRAWABLE_NODPI / "logo_enzii_banner.webp")
    total_bytes += banner_size
    print(f"Generated logo_enzii_banner.webp: {banner_size:,} bytes")

    fg_size = build_adaptive_foreground_webp(
        SOURCES["mascot_dui_inquisitive.webp"],
        RES_DRAWABLE_NODPI / "ic_launcher_dui_foreground.webp",
    )
    total_bytes += fg_size
    print(f"Generated ic_launcher_dui_foreground.webp: {fg_size:,} bytes")
    print(f"TOTAL MASCOT ASSETS: {total_bytes / 1024:.1f} KB")


if __name__ == "__main__":
    main()
