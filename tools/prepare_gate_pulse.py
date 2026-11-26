"""Package the user-supplied metallic thump as mono PCM16, preserving pitch and duration."""
from pathlib import Path
import struct
import wave

ROOT = Path(__file__).resolve().parents[1]
source = ROOT / "source_assets/sounds/gate_pulse/400584__zurfr__metallic-thump.wav"
output = ROOT / "assets/sounds/gate_pulse.wav"

with wave.open(str(source), "rb") as recording:
    if recording.getsampwidth() != 2 or recording.getframerate() != 44100:
        raise ValueError("Expected the supplied 44.1 kHz PCM16 recording")
    channels = recording.getnchannels()
    frames = recording.getnframes()
    raw = recording.readframes(frames)

samples = struct.unpack("<" + "h" * (len(raw) // 2), raw)
mono = [round(sum(samples[i:i + channels]) / channels)
        for i in range(0, len(samples), channels)]
with wave.open(str(output), "wb") as packaged:
    packaged.setnchannels(1)
    packaged.setsampwidth(2)
    packaged.setframerate(44100)
    packaged.writeframes(struct.pack("<" + "h" * len(mono), *mono))
print(f"{output.name}: {frames / 44100:.3f}s, mono PCM16, original pitch and gain")
