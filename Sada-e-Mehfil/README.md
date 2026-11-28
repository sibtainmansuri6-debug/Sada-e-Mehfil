# Sada-e-Mehfil

An independent Android audio-effects project for Naatkhwaans and live Mehfil use.

## What is included in this starter

- Android/Kotlin project structure with an original dark-and-gold Compose interface.
- Microphone permission flow.
- Oboe dependency and CMake configuration.
- Native C++ full-duplex audio-engine scaffold with adjustable delay time, feedback, wet level and ping-pong routing.
- Development plan and acceptance-test checklist.

**This is not a finished, verified app or installable APK.** The native audio implementation is an initial engineering scaffold and has not been compiled or device-tested in this environment. Treat it as a starting point for development, not as equipment for a live Mehfil yet.

## Build prerequisites

- Android Studio stable
- Android SDK Platform 35
- Android NDK and CMake installed through SDK Manager
- JDK 17
- Internet for the first Gradle dependency download

Open this folder in Android Studio and allow Gradle sync. The project uses Oboe 1.11.0 via Google's Maven repository. The official Oboe project documents the Prefab dependency and CMake integration:
https://github.com/google/oboe
https://github.com/google/oboe/releases

## Development milestones

1. Compile and validate the native full-duplex Oboe stream lifecycle.
2. Test sample-rate negotiation, input/output routing, interruptions and stop/restart.
3. Add 5-band EQ, compressor, reverb, modulation and analog-style delay.
4. Add presets, WAV recording/playback and MP3 import/export with properly licensed codec components.
5. Add Urdu/Hindi/English localization, accessibility, device testing and release packaging.

## Product principles

- Free core features; no subscription or advertising.
- Offline-first; no account or analytics required.
- Clear microphone permission and privacy disclosure.
- Original name, visual design and independently written implementation.

## Safety

Use headphones for live monitoring, begin at a low output volume, and test carefully. A microphone near a loudspeaker can create a loud feedback loop. Do not use this starter for a public performance until it has been properly built, tested and reviewed.


## Phone-only workflow

You can manage the project from an Android phone using a browser and GitHub:
1. Create a GitHub repository and upload the extracted project files.
2. Use GitHub Actions to run the Android build on a hosted Linux runner.
3. Download the generated APK artifact to the phone.

The included workflow is a starting point. The workflow installs Gradle 8.11.1 on the hosted runner, so a local Gradle installation or wrapper is not needed for this workflow. The project has not been compiled or tested yet. Do not install or use a debug build for a public event until the audio engine has been reviewed and tested.
