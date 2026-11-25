"""Prepare the downloaded Kenney CC0 impact as a short bass thump (numpy, soundfile)."""
from pathlib import Path
import numpy as np
import soundfile as sf

ROOT = Path(__file__).resolve().parents[1]
RATE = 44100
source = ROOT / "source_assets/sounds/gate_pulse/impactSoft_heavy_000.ogg"
samples, rate = sf.read(source, always_2d=True)
samples = samples.mean(axis=1)
active = np.flatnonzero(np.abs(samples) > .002)
samples = samples[max(0, active[0] - int(rate * .002)):active[-1] + 1]
# Pitch down the recorded impact; soften the click with a two-pole low-pass.
speed = .55
count = min(round(len(samples) * RATE / (rate * speed)), int(RATE * .7))
samples = np.interp(np.arange(count) * rate * speed / RATE, np.arange(len(samples)), samples)
alpha = 1 - np.exp(-2 * np.pi * 420 / RATE)
for _ in range(2):
    previous = 0.
    for i in range(len(samples)):
        previous += alpha * (samples[i] - previous)
        samples[i] = previous
samples -= samples.mean()
samples[:int(.003 * RATE)] *= np.linspace(0, 1, int(.003 * RATE))
tail = min(int(.08 * RATE), len(samples))
samples[-tail:] *= np.linspace(1, 0, tail)
samples *= .85 / max(np.max(np.abs(samples)), 1e-9)
output = ROOT / "assets/sounds/gate_pulse.wav"
sf.write(output, samples, RATE, subtype="PCM_16")
print(f"{output.name}: {len(samples) / RATE:.3f}s, peak {np.max(np.abs(samples)):.3f}")
