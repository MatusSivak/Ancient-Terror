# Fireball investigator-hit audio

Retrieved 27 November 2026. Offered under [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/); credit is retained although not required.

| Output (under `sounds/`) | Event | Original | Author / source |
| --- | --- | --- | --- |
| `fireball_hit_investigator.wav` | Monster fireball hits the investigator (non-intercepted combat impact) | `105016__julien-matthey__jm-fx-fireball-01.wav` | Julien Matthey, [Fireball on OpenGameArt](https://opengameart.org/content/fireball-1) ([Freesound source](https://freesound.org/people/Julien%20Matthey/sounds/105016/)), [download](https://opengameart.org/sites/default/files/105016__julien-matthey__jm-fx-fireball-01.wav) |

The unmodified original is stored in `source_assets/sounds/fireball_hit/`. Rebuild with
`python tools/prepare_fireball_hit_sound.py` (requires `numpy` and `soundfile`):
stereo-to-mono mix-down, silence trim, 4 ms attack / 150 ms squared tail fade, normalized toward -14 dBFS RMS with a 0.90 peak ceiling, 44.1 kHz mono PCM16.
