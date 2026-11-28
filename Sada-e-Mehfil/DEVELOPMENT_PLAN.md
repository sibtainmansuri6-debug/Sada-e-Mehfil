# Sada-e-Mehfil — Development Plan

## Product promise
A free, offline-first Android audio companion for Naatkhwaans. No ads, subscriptions, account requirement, or feature paywalls.

## Feature map
| Area | Planned features | Status |
|---|---|---|
| Live engine | Microphone input, low-latency output, delay | Scaffold only; requires callback/lifecycle correction |
| Delay | 50/200/800/3200 ms, feedback, wet/dry | UI controls scaffolded |
| Stereo | Ping-pong delay | Parameter/UI scaffolded |
| Effects | 5-band EQ, compressor, reverb, modulation, analog-style | Planned |
| Presets | Save/load/share local presets | Planned |
| Studio | Record, import, process, WAV/MP3 export | Planned |
| Languages | English, Hindi, Urdu | Planned |
| Privacy | Offline core, no analytics, no account | Product requirement |

## Milestones
1. Make the Oboe full-duplex engine correct and stable.
2. Test on multiple Android devices and wired/USB audio routes.
3. Implement and measure DSP effects.
4. Add recording and file import/export.
5. Add presets, localization, accessibility and release packaging.

## Acceptance tests
- No crash on permission denial, interruption, route change, rotation or stop/restart.
- No audio callback allocations, locks, file/network I/O or UI calls.
- Stable audio without dropouts in a 30-minute test on target devices.
- Delay time and feedback behave predictably without runaway gain.
- Recording files open correctly in standard players.
- No network permission in the core app.
