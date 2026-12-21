<p align="center">
  <img src="docs/images/logo.png" alt="OSRS Voice Translator Logo" width="220" />
</p>

<h1 align="center">OSRS Voice Translator</h1>

<p align="center">
  <strong>Your adventure. Your language. Your voice.</strong><br/>
  Developer: <strong>CK8</strong> • RuneLite Plugin (Old School RuneScape) — Windows, Linux &amp; macOS
</p>

OSRS Voice Translator transforms Old School RuneScape into a multilingual RPG experience with **automatic real-time dialogue translation**, **in-game original parchment translation & optional subtitles**, and **character-aware voice dubbing** across **7 languages** — with zero monthly fees required and full RuneLite Plugin Hub compliance.

---

## Features

- **7 Languages (Matching Ironman Helper):** English (`EN`), Español (`ES`), Português BR (`PT-BR`), Deutsch (`DE`), Français (`FR`), Nederlands (`NL`), and 日本語 (`JA`) — switch instantaneously from the sidebar flag bar without restarting RuneLite.
- **Generic Future-Proof Dialogue Detection:** Automatically captures NPC dialogues, player dialogues, dual-speaker dialogues, clickable dialogue options, cutscene/tutorial message boxes, item/object dialogues, books, quest letters, lore scrolls, clue scrolls, quest completion banners, level-up messages, and NPC/boss overhead speech — with no manual quest list limitation.
- **Smart Character Voice System:** 7 character archetypes (`Male NPC`, `Female NPC`, `Player`, `Narrator`, `Boss`, `Creature`, `Magical`) plus persistent custom per-NPC overrides and configurable volume, speed, and pitch.
- **Free Translation & Audio Options:**
  - **Translation:** Free public **MyMemory REST API** (default, no API key required), 100% offline local **LibreTranslate / Argos Translate**, optional user-key **DeepL API**, and built-in **Offline OSRS Glossary** backed by a persistent local LRU `TranslationCache`.
  - **Voice / TTS:** Free offline **Local OS Voice Bridge** (Windows SAPI5 / macOS `say` / Linux `espeak-ng`), **Piper HTTP Server** (offline neural voices), **OpenAI-Compatible TTS** (Kokoro-FastAPI, OpenedAI-Speech, etc.), optional user-key **ElevenLabs**, or **Subtitles Only**.
- **Optional In-Game Subtitles (`SubtitleOverlay`):** 5 display modes (`Audio Only`, `Translated Subtitle Only`, `Audio + Translated Subtitle`, `Original + Translated Subtitle`, `Disabled`) with customizable font size, colors, opacity, position, and Japanese font rendering.
- **Smart Audio Playback:** `Natural Mode` (sequential), `Instant Mode` (interrupt on advance), and `Manual Mode` (on-demand), with deduplication and automatic stop on logout/world hop.
- **Quest Immersion Mode & Voice Preview:** Prioritize story/quest dialogue with one click, and test voices/languages directly in the sidebar panel.
- **Strict Privacy & Plugin Hub Compliance:** Private, clan, friends, and player chats are hard-blocked. Zero gameplay automation, zero auto-advancing dialogues, zero `ProcessBuilder`/JNI in the plugin JAR, zero telemetry, and zero credential handling.

---

## Building & Testing

### Prerequisites
- Java 11+ JDK (compiles to `--release 11` for RuneLite Plugin Hub compatibility)
- Gradle Wrapper (`./gradlew` / `.\gradlew.bat`, included)

### Compile & Run Automated Tests
```bash
# Windows
.\gradlew.bat test build

# Linux / macOS
./gradlew test build
```

### Launch in RuneLite Developer Mode (Account `CK8`)
```bat
scripts\launch-ck8.bat
```
Then authenticate **manually** via RuneLite's official **Jagex Auth** sidebar panel and select character **CK8**.

### Running the Optional Free Local OS Voice Bridge Standalone
- **Windows:** `scripts\launch-voice-bridge.bat` (uses Windows built-in `System.Speech`, zero extra installs)
- **macOS / Linux:** `./scripts/launch-voice-bridge.sh` (uses macOS `say` or Linux `espeak-ng`)

---

## Documentation

- [Technical Architecture & Feasibility Analysis](docs/TECHNICAL_ARCHITECTURE.md)
- [CK8 & Jagex Launcher Testing Guide](docs/TESTING_GUIDE_CK8.md)
- [RuneLite Plugin Hub Submission Guide](docs/PLUGIN_HUB_SUBMISSION.md)
- [Privacy Policy](PRIVACY.md)
- [Changelog](CHANGELOG.md)
- [License (BSD-2-Clause)](LICENSE)

---

## Support & Community

- **Developer:** CK8
- **GitHub Repository:** https://github.com/ezequielmdev/osrs-voice-translator
- **Support Discord:** https://discord.gg/j4MP3QSa8v
- **License:** BSD-2-Clause
