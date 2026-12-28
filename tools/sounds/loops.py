"""Makes the music of the games, cut so that it goes round without a seam.

    python3 loops.py <folder for the downloads>

Needs ffmpeg, numpy and scipy. Every page named below states the licence given with it: CC0, or
CC BY 3.0 for the two whose makers are named in the app (as all of them are).

A tune is searched for two moments that sound the same, as far apart as it allows, and what lies
between them is the loop. The file holds a little more than one round. Whoever plays it takes any
stretch as long as the loop, from anywhere behind the silence that an encoder puts in front, and
that stretch joins up with itself. The lengths it prints belong in `MusicLoop.kt`.
"""

import re
import subprocess
import sys
import urllib.request
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from scipy.signal import stft

FILES = Path(__file__).parents[2] / "shared/games/common/src/commonMain/composeResources/files"
SITE = "https://opengameart.org/sites/default/files/"
PER_SECOND = 32_000
HOP = 640
WINDOW = 2048
LOUDNESS = -17
# How long the join is mixed, and how much of the beginning comes again at the end.
JOIN = int(0.03 * PER_SECOND)
MORE = PER_SECOND // 2
# How many seconds have to sound alike, and what a longer loop is worth against that: a little,
# because it is heard less often.
ALIKE_FOR = 4
WORTH_OF_A_SECOND = 0.0008
# How many samples the rough search can be wrong by.
REACH = 1200

# Name: the file on the site, the shortest and longest loop in seconds, and the page it is on
# (opengameart.org/content/…) with its maker and licence.
TUNES = {
    "battle": ("jazzy_battle_theme_bpm130.ogg", 25, 79, "jazzy-battle-theme, MintoDog, CC0"),
    "midnight": ("midnight_cruiser_0.mp3", 30, 110, "midnight-cruiser, Zane Little Music, CC0"),
    "freeway": ("freeway_fumes_0.mp3", 30, 120, "freeway-fumes, Zane Little Music, CC0"),
    "wednesday": ("wednesday_night.ogg", 30, 120, "wednesday-night-funk-fusion, Zane Little Music, CC0"),
    "funked": ("Funked%20Up.mp3", 14, 64, "funked-up, Joth, CC0"),
    "oiled": ("Viktor%20Kraus%20-%20Well%20oiled%2C%20shiny%20Oscillators.mp3", 30, 120, "well-oiled-shiny-oscillators, Viktor Kraus, CC BY 3.0"),
    "urbania": ("268.%20Urbania.mp3", 25, 110, "urbania, Macro, CC BY 3.0"),
    "calm": ("cozy_puzzle_title_bpm95_0.ogg", 30, 110, "cozy-puzzle-title, MintoDog, CC0"),
}


def run(command, data=None):
    done = subprocess.run(command, input=data, capture_output=True, check=True)
    return done.stdout, done.stderr.decode()


def fetch(downloads: Path, name: str) -> Path:
    file = downloads / name
    if not file.exists():
        downloads.mkdir(parents=True, exist_ok=True)
        with urllib.request.urlopen(SITE + name, timeout=120) as answer:
            file.write_bytes(answer.read())
    return file


def bands(samples: np.ndarray) -> np.ndarray:
    """How loud 48 bands are over time, each against its own average."""
    _, _, parts = stft(samples, PER_SECOND, nperseg=WINDOW, noverlap=WINDOW - HOP)
    pitches = np.fft.rfftfreq(WINDOW, 1 / PER_SECOND)
    edges = np.geomspace(60, 8000, 49)
    rows = []
    for low, high in zip(edges, edges[1:]):
        inside = (pitches >= low) & (pitches < high)
        rows.append(
            np.log1p(200 * abs(parts[inside]).mean(0)) if inside.any() else np.zeros(parts.shape[1])
        )
    heard = np.array(rows)
    return heard - heard.mean(1, keepdims=True)


def find_roughly(samples: np.ndarray, shortest: int, longest: int) -> tuple:
    """Two moments that sound the most alike, and go on doing so for a while."""
    heard = bands(samples)
    count = heard.shape[1]
    rate = PER_SECOND / HOP
    window = int(ALIKE_FOR * rate)
    energy = np.convolve((heard**2).sum(0), np.ones(window))[window - 1 :]
    best = (-1, 0, 0)
    for lag in range(int(shortest * rate), min(int(longest * rate), count - window)):
        together = np.convolve((heard[:, : count - lag] * heard[:, lag:]).sum(0), np.ones(window))
        together = together[window - 1 : count - lag]
        starts = len(together)
        alike = together / np.sqrt(energy[:starts] * energy[lag : lag + starts] + 1e-9)
        # Not in the last second, where there would be nothing left to mix the join with.
        start = int(np.argmax(alike[: max(1, starts - int(rate))]))
        value = alike[start] + WORTH_OF_A_SECOND * lag / rate
        if value > best[0]:
            best = (value, start, lag)
    _, start, lag = best
    start = (start + window // 2) * HOP
    return start, start + lag * HOP


def find_loop(samples: np.ndarray, shortest: int, longest: int) -> tuple:
    """Where the loop starts and ends, to the very sample."""
    start, end = find_roughly(samples, shortest, longest)
    after_start = samples[start : start + PER_SECOND]
    around_end = samples[end - REACH : end + PER_SECOND + REACH]
    match = np.correlate(around_end, after_start, "valid")
    return start, end + int(np.argmax(match)) - REACH


def make(task):
    downloads, name = task
    file, shortest, longest, _ = TUNES[name]
    source = fetch(downloads, file)
    command = ["ffmpeg", "-v", "error", "-i", source, "-map", "0:a", "-ac", "1"]
    raw, _ = run([*command, "-ar", str(PER_SECOND), "-f", "f32le", "-"])
    samples = np.frombuffer(raw, np.float32)
    start, end = find_loop(samples, shortest, longest)
    loop = samples[start:end].copy()
    after = samples[end : end + JOIN]
    fade = np.linspace(0, 1, len(after))
    loop[: len(after)] = loop[: len(after)] * fade + after * (1 - fade)
    whole = np.concatenate([loop, loop[:MORE]])
    data = (np.clip(whole, -1, 1) * 32767).astype("<i2").tobytes()
    given = ["-f", "s16le", "-ac", "1", "-ar", str(PER_SECOND), "-i", "-"]
    _, told = run(["ffmpeg", *given, "-af", "ebur128", "-f", "null", "-"], data)
    loudness = float(re.findall(r"I:\s+(-?[\d.]+) LUFS", told)[-1])
    target = FILES / "music" / f"{name}.m4a"
    louder = f"volume={LOUDNESS - loudness}dB,alimiter=limit=0.95:level=0"
    command = ["ffmpeg", "-v", "error", "-y", *given, "-af", louder, "-c:a", "aac", "-b:a", "72k"]
    run([*command, "-movflags", "+faststart", target], data)
    return f"{name:10}{len(loop):9} samples {target.stat().st_size // 1024:5} KB"


if __name__ == "__main__":
    with ProcessPoolExecutor(2) as pool:
        for line in pool.map(make, [(Path(sys.argv[1]), name) for name in TUNES]):
            print(line, flush=True)
