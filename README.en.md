# Dante

**A butler-style AI assistant for Android: concise, objective and proactive.**

Dante is a modified fork of [Mika](https://github.com/wangzan101/Mika) (Apache-2.0). It keeps everything Mika can do and adds its own identity:

- Dante branding (name, original icon, applicationId `com.dante1k.dante`, installs alongside Mika).
- Editable assistant name (Settings › Dante), default "Dante", used in the system prompt, alerts and greetings.
- Default Spanish persona: objective, reasoned recommendations; proactive; concise; butler tone.
- HUD theme (default): deep navy background, cyan accents, animated circular "reactor" on the voice screen.
- Phone health alerts (WorkManager): low battery (≤15%, not charging) and storage almost full (<10% free).
- Whisper mode and silent mode (reply as a notification when the phone is on silent/vibrate).
- Dante wake-up: daily alarm with music, then a spoken greeting with the time and a motivational line.

Roadmap: [docs/dante/ROADMAP.md](docs/dante/ROADMAP.md) · Original Mika README: [docs/upstream/README.mika.en.md](docs/upstream/README.mika.en.md)

Build: `./gradlew :app:assembleDebug` (JDK 17, Android SDK 36). License: Apache-2.0 — see [LICENSE](LICENSE) and [NOTICE](NOTICE).
