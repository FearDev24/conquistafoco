"""Extract normalized transparent Capi animation frames from the source videos."""

from pathlib import Path
from io import BytesIO
import json
import os
import time

import cv2
import numpy as np
from PIL import Image


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "art" / "animation" / "capiwalksleep"
SEGMENTS = {
    "idle": ("capidle.mp4", np.linspace(0.0, 9.75, 40, endpoint=True), "light", 4),
    "walk": ("cap dormindo.mp4", np.linspace(0.0, 2.0, 12, endpoint=False), "green", 6),
    "lie_down": ("cap dormindo.mp4", np.linspace(4.35, 6.35, 12, endpoint=True), "green", 6),
    "sleep_loop": ("cap dormindo.mp4", np.linspace(6.55, 9.80, 12, endpoint=True), "green", 6),
    "pond_walk": ("capi mergulhando.mp4", np.linspace(0.0, 2.0, 12, endpoint=False), "green", 6),
    # Skip the fully submerged interval, then finish after resurfacing with her eyes closed.
    "enter_pond": (
        "capi mergulhando.mp4",
        np.concatenate((np.linspace(4.35, 5.25, 10), np.linspace(6.05, 7.80, 8))),
        "green",
        6,
    ),
    # Stable floating only. Play the blink forward and backward for a seamless loop.
    "float_loop": (
        "capi mergulhando.mp4",
        np.concatenate((np.linspace(7.80, 9.80, 9), np.linspace(9.55, 8.05, 7))),
        "green",
        4,
    ),
}


def transparent_frame(frame_bgr: np.ndarray, background: str) -> Image.Image:
    rgb = cv2.cvtColor(frame_bgr, cv2.COLOR_BGR2RGB)
    if background == "green":
        red, green, blue = [rgb[:, :, channel].astype(np.int16) for channel in range(3)]
        green_score = green - np.maximum(red, blue)
        alpha = np.clip((58 - green_score) * 8.5, 0, 255).astype(np.uint8)
        alpha[(green > 75) & (green_score > 58)] = 0
    else:
        border = np.concatenate((rgb[:30].reshape(-1, 3), rgb[-30:].reshape(-1, 3)), axis=0)
        background_color = np.median(border, axis=0)
        distance = np.linalg.norm(rgb.astype(np.float32) - background_color, axis=2)
        alpha = np.clip((distance - 12) * 12, 0, 255).astype(np.uint8)
        color_spread = rgb.max(axis=2).astype(np.int16) - rgb.min(axis=2).astype(np.int16)
        pale_ground_shadow = (
            (np.indices(alpha.shape)[0] > 470)
            & (color_spread < 22)
            & (rgb.mean(axis=2) > 150)
        )
        alpha[pale_ground_shadow] = 0
    binary = (alpha > 48).astype(np.uint8)
    count, labels, stats, _ = cv2.connectedComponentsWithStats(binary, connectivity=8)
    if count <= 1:
        raise RuntimeError("No foreground component found after chroma key removal")
    character_label = 1 + int(np.argmax(stats[1:, cv2.CC_STAT_AREA]))
    alpha[labels != character_label] = 0
    rgba = np.dstack((rgb, alpha))
    return Image.fromarray(rgba, "RGBA")


def read_at(capture: cv2.VideoCapture, seconds: float, background: str) -> Image.Image:
    capture.set(cv2.CAP_PROP_POS_MSEC, float(seconds) * 1000)
    ok, frame = capture.read()
    if not ok:
        raise RuntimeError(f"Could not read frame at {seconds:.3f}s")
    return transparent_frame(frame, background)


def alpha_bbox(image: Image.Image) -> tuple[int, int, int, int]:
    bbox = image.getchannel("A").getbbox()
    if bbox is None:
        raise RuntimeError("Frame became empty after chroma key removal")
    return bbox


def normalize_frames(images: list[Image.Image], padding: int = 14) -> tuple[list[Image.Image], tuple[int, int]]:
    cropped = [image.crop(alpha_bbox(image)) for image in images]
    width = max(image.width for image in cropped) + padding * 2
    height = max(image.height for image in cropped) + padding * 2
    normalized = []
    for image in cropped:
        canvas = Image.new("RGBA", (width, height))
        canvas.alpha_composite(image, ((width - image.width) // 2, height - padding - image.height))
        normalized.append(canvas)
    return normalized, (width, height)


def sprite_sheet(frames: list[Image.Image], columns: int = 4) -> Image.Image:
    rows = (len(frames) + columns - 1) // columns
    sheet = Image.new("RGBA", (frames[0].width * columns, frames[0].height * rows))
    for index, frame in enumerate(frames):
        sheet.alpha_composite(frame, ((index % columns) * frame.width, (index // columns) * frame.height))
    return sheet


def save_png(image: Image.Image, target: Path) -> None:
    """Write via an atomic replace to avoid Windows sync/indexer file locks."""
    encoded = BytesIO()
    image.save(encoded, format="PNG", optimize=True)
    temporary = target.with_name(f".{target.name}.{os.getpid()}.tmp")
    temporary.write_bytes(encoded.getvalue())
    for attempt in range(5):
        try:
            temporary.replace(target)
            return
        except OSError:
            if attempt == 4:
                raise
            time.sleep(0.1 * (attempt + 1))


def main() -> None:
    captures: dict[str, cv2.VideoCapture] = {}
    raw = {}
    for name, (source, times, background, frame_rate) in SEGMENTS.items():
        capture = captures.setdefault(source, cv2.VideoCapture(str(ROOT / source)))
        if not capture.isOpened():
            raise RuntimeError(f"Could not open {source}")
        raw[name] = [read_at(capture, time, background) for time in times]
    for capture in captures.values():
        capture.release()

    flattened = [frame for frames in raw.values() for frame in frames]
    normalized, frame_size = normalize_frames(flattened)
    cursor = 0
    prepared = {}
    for name, frames in raw.items():
        prepared[name] = normalized[cursor:cursor + len(frames)]
        cursor += len(frames)
    OUTPUT.mkdir(parents=True, exist_ok=True)
    metadata = {
        "sources": sorted(captures),
        "sourceFps": 24,
        "anchor": "bottomCenter",
        "frameSize": frame_size,
        "animations": {},
    }

    for name, (source, times, background, frame_rate) in SEGMENTS.items():
        directory = OUTPUT / name
        directory.mkdir(parents=True, exist_ok=True)
        frames = prepared[name]
        files = []
        for index, frame in enumerate(frames):
            filename = f"{name}_{index:02d}.png"
            save_png(frame, directory / filename)
            files.append(f"{name}/{filename}")
        save_png(sprite_sheet(frames), OUTPUT / f"{name}_sheet.png")
        metadata["animations"][name] = {
            "source": source,
            "frameRate": frame_rate,
            "frames": files,
            "frameCount": len(files),
            "frameWidth": frames[0].width,
            "frameHeight": frames[0].height,
            "timesSeconds": [round(float(time), 3) for time in times],
        }

    (OUTPUT / "animation.json").write_text(json.dumps(metadata, indent=2), encoding="utf-8")
    print(json.dumps(metadata, indent=2))


if __name__ == "__main__":
    main()
