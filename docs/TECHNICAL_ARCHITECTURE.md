# Technical Architecture & Provider Feasibility Analysis

**Plugin:** OSRS Voice Translator  
**Developer:** CK8  
**Slogan:** *Your adventure. Your language. Your voice.*

---

## 1. Feasibility Analysis & RuneLite Plugin Hub Compliance (December 2026)

Before writing code, we audited the official RuneLite Plugin Hub rules (`runelite/plugin-hub`), approved voice/translation plugins (`quest-voiceover`, `runelingual`, `tts`), and rejected patterns:

### Prohibited Technologies on the RuneLite Plugin Hub
1. **`ProcessBuilder` / `Runtime.getRuntime().exec(...)`**: Explicitly prohibited (reason plugins like local-binary `natural-speech` cannot be listed on the official Plugin Hub).
2. **JNI / JNA Native Libraries**: Explicitly prohibited for security and cross-platform reviewability.
3. **Runtime Binary/Code Downloads**: Prohibited to download executables or unreviewed runtime code.
4. **Java Reflection & Standalone `OkHttpClient`/`Gson` instances**: Prohibited; plugins must inject RuneLite's `OkHttpClient` and `Gson`.
5. **Unofficial / Reverse-Engineered Endpoints**: Rejected both by Plugin Hub ethics and this project's security policy (e.g., undocumented Google `translate_tts` endpoints are NOT used).

### Chosen Plugin-Hub-Compliant Architecture (`build=standard`)
To achieve **free, multilingual, multi-voice real-time translation & dubbing** while passing RuneLite Plugin Hub review with **zero third-party JAR dependencies**:

1. **Audio Playback (`javax.sound.sampled.SourceDataLine`)**:
   - Standard JDK 11 API — zero extra dependencies, cross-platform (Windows, Linux, macOS).
   - Supports real-time volume (`MASTER_GAIN`), Pause/Resume, instant interruption, and lightweight pitch-factor differentiation per character archetype.
   - All TTS providers return standard RIFF/WAV (or raw PCM wrapped into WAV natively in Java).

2. **Translation Providers (Interface: `TranslationProvider`)**:
   - **MyMemory Free Public REST API** (Default): Official documented public API (`https://api.mymemory.translated.net/get`), zero API key required (5,000 chars/day anonymous; 50,000 chars/day with optional email parameter), supports all 7 languages.
   - **LibreTranslate / Argos Translate**: 100% offline/local open-source REST API (`http://127.0.0.1:5000/translate`), unlimited free usage.
   - **DeepL API (Optional)**: Official documented REST API using user's own Free (500k chars/mo) or Pro key.
   - **Offline OSRS Glossary + Persistent Local Cache (`TranslationCache`)**: Instant zero-latency offline lookup for cached dialogues and common OSRS phrases.

3. **Text-to-Speech Providers (Interface: `VoiceProvider`)**:
   - **Local OS Voice Bridge (`http://127.0.0.1:5055/tts`)** (Default): Talks over local loopback HTTP to our optional, open-source companion bridge (`companion/windows/voice-bridge.ps1` using Windows built-in SAPI5 voices, or `companion/unix/voice-bridge.py` using macOS `say` / Linux `espeak-ng`). **Zero `ProcessBuilder` or JNI inside RuneLite!**
   - **Piper HTTP Server (`http://127.0.0.1:5002/`)**: Connects directly to official Piper neural TTS (`python -m piper.http_server`) for studio-grade offline voices in all 7 languages.
   - **OpenAI-Compatible TTS (`/v1/audio/speech` WAV)**: Compatible with local Kokoro-FastAPI, OpenedAI-Speech, Éist, or OpenAI.
   - **ElevenLabs (Optional)**: Requests `pcm_24000` and wraps it to WAV in-memory with zero MP3 decoder dependency.
   - **Subtitles Only**: Pure offline/silent mode.

---

## 2. Module Breakdown

```text
com.ck8.voicetranslator
├── VoiceTranslatorPlugin.java        # Lifecycle, RuneLite EventBus subscribers, pipeline wiring
├── VoiceTranslatorConfig.java        # @ConfigGroup settings across 8 organized sections
├── i18n/
│   ├── SupportedLanguage.java        # Exact 7 languages from Ironman Helper (EN, ES, PT_BR, DE, FR, NL, JA)
│   └── LanguageManager.java          # Full 7-language UI dictionary + Voice Preview phrases
├── dialogue/
│   ├── DialogueDetector.java         # Generic widget & event detector (zero manual quest list)
│   ├── DialogueParser.java           # Tag stripping, normalization, noise filtering, SHA-256 fingerprints
│   └── SpeakerResolver.java          # Boss/Creature/Magical/Female/Male/Player/Narrator classification
├── voice/
│   └── VoiceProfileManager.java      # Archetype presets, per-language defaults, persisted NPC overrides
├── translation/
│   ├── TranslationProvider.java      # Pluggable translation contract
│   ├── TranslationService.java       # Async executor, cache-first, in-flight coalescing, graceful fallback
│   ├── MyMemoryTranslationProvider.java
│   ├── LibreTranslateProvider.java
│   ├── DeepLTranslationProvider.java
│   └── OfflineGlossaryTranslationProvider.java
├── tts/
│   ├── VoiceProvider.java            # Pluggable WAV TTS contract
│   ├── TextToSpeechService.java      # Async executor, AudioCache lookup, in-flight coalescing
│   ├── LocalVoiceBridgeProvider.java
│   ├── PiperHttpVoiceProvider.java
│   ├── OpenAiCompatibleVoiceProvider.java
│   └── ElevenLabsVoiceProvider.java
├── audio/
│   ├── AudioPlaybackManager.java     # Pure-Java SourceDataLine streaming, volume, pause/resume, pitch DSP
│   └── AudioQueueManager.java        # Natural / Instant / Manual playback modes, logout clearing
├── cache/
│   ├── TranslationCache.java         # Bounded LRU memory + JSON disk persistence
│   └── AudioCache.java               # Bounded MB WAV disk cache with automatic LRU eviction
├── overlay/
│   └── SubtitleOverlay.java          # RuneLite Overlay (5 modes, customizable styling, Japanese font support)
├── privacy/
│   └── PrivacyManager.java           # Hard chat blocklist, secret redaction, transmission transparency
└── ui/
    ├── FixedWidthPanel.java          # 225px sidebar width-safe Scrollable container
    └── VoiceTranslatorPanel.java     # Ironman-Helper-styled 5-tab sidebar UI with 7-flag language bar
```

---

## 3. Documented Content Coverage & API Limitations

### Supported Automatically (Generic Widget & Event Architecture)
- All Quests & Miniquests (existing and future OSRS updates)
- NPC Dialogues (`InterfaceID.ChatLeft`), Player Dialogues (`InterfaceID.ChatRight`), Dual Dialogues (`InterfaceID.ChatBoth`)
- Dialogue Response Options (`InterfaceID.Chatmenu`)
- Cutscene / Tutorial / Narrative Message Boxes (`InterfaceID.Messagebox`)
- Sprite / Item / Object Dialogues (`InterfaceID.Objectbox`, `InterfaceID.ObjectboxDouble`)
- Books (`InterfaceID.Book`), Letters (`InterfaceID.Letterscroll`), Long Scrolls (`InterfaceID.Longscroll`), Clue Scrolls (`InterfaceID.TrailCluetext`)
- Quest Complete Banners (`InterfaceID.Questscroll`) & Level-Up Displays (`InterfaceID.LevelupDisplay`)
- Boss & Raid NPC Overhead Speech (`OverheadTextChanged` filtered to `NPC` actors only)
- Optional Selected Game Notifications & Examine Text (`ChatMessage` allowlist)

### Known OSRS / RuneLite API Limitations
1. **Pre-rendered Image Graphics / Sprite-Only Text**: Quest puzzles or interface banners drawn purely as baked sprite textures without widget `text` strings cannot be read via RuneLite's official Widget API (OCR is intentionally not used).
2. **Audio Synthesis Without a Running Local Voice Bridge or Cloud Key**: Because RuneLite Plugin Hub forbids `ProcessBuilder` and JNI, native OS voices cannot be invoked directly inside the RuneLite JVM. Users run the zero-install `scripts/launch-voice-bridge.bat` (Windows) or `scripts/launch-voice-bridge.sh` (Linux/macOS), or point the plugin to a local Piper/Kokoro HTTP server; if offline, the plugin automatically degrades to translated subtitles without crashing.
3. **Windows SAPI5 Language Packs**: On Windows, `System.Speech` speaks each language using installed Windows Speech language packs (e.g., `Microsoft Maria Desktop` for `pt-BR`, `David/Zira` for `en-US`). Installing extra Windows speech packs or using **Piper HTTP** unlocks native neural voices for all 7 languages.
4. **MyMemory Anonymous Quota**: Without an optional email configured, MyMemory's public free tier allows 5,000 characters/day (50,000 characters/day with an email). Local `TranslationCache` makes repeated lines zero-cost forever, and local `LibreTranslate` removes all quotas entirely.
