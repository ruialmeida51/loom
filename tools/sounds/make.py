"""Makes the sounds and the music of the games from recordings that are free for any use (CC0).

    python3 make.py <folder for the downloads>

Needs ffmpeg and numpy. Every page named below states the CC0 licence.
"""

import subprocess
import sys
import urllib.request
import wave
import zipfile
from pathlib import Path

import numpy as np

FILES = Path(__file__).parents[2] / "shared/games/common/src/commonMain/composeResources/files"
SITE = "https://opengameart.org/sites/default/files/"
PER_SECOND = 22_050
# How loud the loudest twentieth of a second is, so that a volume means the same for every sound.
LOUDNESS = 0.17
HIGHEST = 0.92

# Name: the file on the site, and the page that it is on (opengameart.org/content/…).
SOURCES = {
    "interface": ("kenney_interfaceSounds.zip", "interface-sounds, by Kenney"),
    "rpg": ("RPGsounds_Kenney.zip", "50-rpg-sound-effects, by Kenney"),
    "things": ("100-CC0-SFX_0.zip", "100-cc0-sfx, by rubberduck"),
    "more": ("sfx_100_v2.zip", "100-cc0-sfx-2, by rubberduck"),
    "steel": ("jingleSounds_Kenney.zip", "85-short-music-jingles, by Kenney"),
    "cat": ("cat_mewfood.wav", "cat-purr-meow"),
    "ends": ("ogg_cozy_puzzle_jingle_result.zip", "cozy-puzzle-jingle-result"),
    "title": ("cozy_puzzle_title_bpm95_0.ogg", "cozy-puzzle-title"),
    "select": ("cozy_puzzle_stage_select_bpm100_0.ogg", "cozy-puzzle-stage-select"),
    "first": ("cozy_puzzle_in-game_1_bpm118_0.ogg", "cozy-puzzle-in-game-1"),
    "second": ("cozy_puzzle_in-game_2_bpm90_0.ogg", "cozy-puzzle-in-game-2"),
    "third": ("cozy_puzzle_in-game_3_bpm108_0.ogg", "cozy-puzzle-in-game-3"),
    "quest": ("16_bit.zip", "spooky-action-loop-hallow-quest"),
    "lanterns": (
        "lanterns_in_the_hollowed_forest_loop.flac",
        "lanterns-in-the-hollowed-forest",
    ),
    "march": ("childrens_march_theme.zip", "childrens-march-theme"),
    "feast": ("Loop_Kings_Feast_0.wav", "medieval-kings-feast"),
}

# Sound: layers of (source, part of the file name, speed, how loud, filters of ffmpeg).
SOUNDS = {
    "tap": [("interface", "select_002", 1.0, 1.0, "")],
    "pick_up": [("interface", "drop_004", 1.0, 1.0, "")],
    "put_down": [("rpg", "bookPlace3", 1.0, 1.0, "")],
    "pop": [("things", "plop_01", 1.0, 1.0, "")],
    "chime": [("interface", "confirmation_002", 1.0, 1.0, "")],
    "coin": [
        ("interface", "glass_006", 1.0, 1.0, ""),
        ("rpg", "handleCoins2", 1.0, 0.5, ""),
    ],
    "swish": [("more", "air_03", 0.8, 1.0, "lowpass=f=5000")],
    "thump": [("more", "wood_hit_02", 1.0, 1.0, "")],
    "crash": [("things", "dishes_02", 1.0, 1.0, "")],
    "refuse": [("interface", "error_004", 0.8, 1.0, "")],
    "ouch": [
        ("things", "hit_03", 1.0, 1.0, ""),
        ("interface", "error_006", 1.0, 0.3, ""),
    ],
    "jump": [("interface", "maximize_008", 1.0, 1.0, "")],
    "land": [("rpg", "footstep01", 1.0, 1.0, "")],
    "sparkle": [
        ("interface", "confirmation_003", 1.0, 1.0, ""),
        ("things", "bell_02", 1.0, 0.4, ""),
    ],
    "level_up": [("steel", "STEEL03", 1.0, 1.0, "")],
    "roar": [
        ("rpg", "creak3", 0.4, 1.0, ""),
        ("more", "thunder_01", 1.6, 0.6, "atrim=0.8:2.2,asetpts=PTS-STARTPTS"),
    ],
    "meow": [("cat", "cat_mewfood", 1.0, 1.0, "highpass=f=350,afftdn=nf=-30")],
    "win": [("ends", "Clear (Jingle)", 1.0, 1.0, "")],
    "lose": [("ends", "Failure (Jingle)", 1.0, 1.0, "")],
}

# Tune: the source, part of the file name, and how many seconds of it. A long one ends after a
# whole number of bars, where its first half does.
MUSIC = {
    "calm": ("title", "title", 60.63),
    "tidy": ("select", "stage_select", 76.8),
    "running": ("first", "in-game_1", 65.08),
    "easy": ("second", "in-game_2", 64.0),
    "merry": ("third", "in-game_3", 62.22),
    "quest": ("quest", "Hallow Quest_2.ogg", 59.08),
    "lanterns": ("lanterns", "lanterns", 38.4),
    "march": ("march", "Theme.ogg", 64.0),
    "feast": ("feast", "Kings_Feast", 80.75),
}


def fetch(downloads: Path, source: str) -> Path:
    name, _ = SOURCES[source]
    folder = downloads / source
    if not folder.exists():
        folder.mkdir(parents=True)
        file = folder / name
        with urllib.request.urlopen(SITE + name, timeout=120) as answer:
            file.write_bytes(answer.read())
        if file.suffix == ".zip":
            with zipfile.ZipFile(file) as archive:
                archive.extractall(folder)
    return folder


def find(downloads: Path, source: str, part: str) -> Path:
    kinds = {".ogg", ".wav", ".flac"}
    found = [
        file
        for file in sorted(fetch(downloads, source).rglob("*"))
        if part in file.name and file.suffix in kinds and not file.name.startswith("._")
    ]
    return found[0]


def read(file: Path, speed: float, filters: str) -> np.ndarray:
    chain = ",".join(
        step
        for step in (filters, "aresample=44100", f"asetrate={44100 * speed}", "aresample=22050")
        if step
    )
    command = ["ffmpeg", "-v", "error", "-i", file, "-af", chain, "-ac", "1", "-f", "s16le", "-"]
    raw = subprocess.run(command, capture_output=True, check=True).stdout
    return np.frombuffer(raw, "<i2") / 32768


def trimmed(samples: np.ndarray) -> np.ndarray:
    heard = np.flatnonzero(np.abs(samples) > 0.008 * np.abs(samples).max())
    samples = samples[max(heard[0] - 40, 0) : heard[-1] + 1].copy()
    end = min(len(samples) // 4, PER_SECOND // 20)
    samples[-end:] *= np.linspace(1, 0, end)
    return samples


def sound(downloads: Path, layers: list) -> np.ndarray:
    parts = []
    for source, part, speed, loud, filters in layers:
        samples = trimmed(read(find(downloads, source, part), speed, filters))
        parts.append(samples * loud / np.abs(samples).max())
    mix = np.zeros(max(map(len, parts)))
    for part in parts:
        mix[: len(part)] += part
    moment = PER_SECOND // 20
    heard = max(
        np.sqrt(np.mean(mix[start : start + moment] ** 2)) for start in range(0, len(mix), moment)
    )
    return mix * min(LOUDNESS / heard, HIGHEST / np.abs(mix).max())


def main():
    downloads = Path(sys.argv[1])
    for folder in ("sounds", "music"):
        (FILES / folder).mkdir(parents=True, exist_ok=True)
    for name, layers in SOUNDS.items():
        samples = (sound(downloads, layers) * 32767).astype("<i2")
        with wave.open(str(FILES / "sounds" / f"{name}.wav"), "wb") as file:
            file.setparams((1, 2, PER_SECOND, 0, "NONE", ""))
            file.writeframes(samples.tobytes())
        print(f"{name:10}{len(samples) / PER_SECOND:6.2f} s")
    for name, (source, part, seconds) in MUSIC.items():
        # The ends are soft, because a phone may leave a moment between them.
        filters = (
            f"atrim=0:{seconds},loudnorm=I=-20:TP=-2,aresample=44100,"
            f"afade=t=in:d=0.05,afade=t=out:st={seconds - 0.5}:d=0.5"
        )
        target = FILES / "music" / f"{name}.m4a"
        command = ["ffmpeg", "-y", "-v", "error", "-i", find(downloads, source, part)]
        command += ["-map", "0:a", "-map_metadata", "-1", "-af", filters, "-ac", "1"]
        command += ["-c:a", "aac", "-b:a", "56k", "-movflags", "+faststart", target]
        subprocess.run(command, check=True)
        print(f"{name:10}{target.stat().st_size // 1024:5} KB")


if __name__ == "__main__":
    main()
