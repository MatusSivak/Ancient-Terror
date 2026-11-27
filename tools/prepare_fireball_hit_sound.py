"""Prepare the monster fireball investigator-hit cue. See assets/sounds/FIREBALL_HIT_AUDIO.md.

Requires numpy and soundfile; the original in source_assets/sounds/fireball_hit keeps this network-free.
"""
from pathlib import Path
import numpy as np
import soundfile as sf

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "source_assets/sounds/fireball_hit/105016__julien-matthey__jm-fx-fireball-01.wav"
OUTPUT = ROOT / "assets/sounds/fireball_hit_investigator.wav"
RATE = 44100


def prepare():
    samples, rate = sf.read(SOURCE, always_2d=True)
    samples = samples.mean(axis=1)
    if rate != RATE:
        count = round(len(samples) * RATE / rate)
        samples = np.interp(np.arange(count) * rate / RATE, np.arange(len(samples)), samples)
    active = np.flatnonzero(np.abs(samples) > 0.004)
    start = max(0, active[0] - round(RATE * 0.005))
    end = min(len(samples), active[-1] + 1 + round(RATE * 0.01))
    samples = samples[start:end]
    samples -= samples.mean()
    attack = min(round(0.004 * RATE), len(samples) // 10)
    tail = min(round(0.15 * RATE), len(samples) // 3)
    samples[:attack] *= np.linspace(0, 1, attack)
    samples[-tail:] *= np.linspace(1, 0, tail) ** 2
    rms = np.sqrt(np.mean(samples ** 2))
    samples *= min(10 ** (-14 / 20) / max(rms, 1e-9), 0.90 / max(np.abs(samples)))
    assert len(samples) * 2 < 1_000_000
    sf.write(OUTPUT, samples, RATE, subtype="PCM_16")
    print(f"fireball_hit_investigator: {len(samples) / RATE:.2f}s, peak {max(np.abs(samples)):.3f}")


if __name__ == "__main__":
    prepare()
