# Changelog

All notable changes to **OSRS Voice Translator** (Developer: **CK8**) are documented in this file.

## [1.0.0] - 2026-12-21

### Added
- **7-Language System** matching Ironman Helper (`EN`, `ES`, `PT-BR`, `DE`, `FR`, `NL`, `JA`) with instant runtime switching and non-Latin font rendering for Japanese.
- **Generic Real-Time Dialogue Detection (`DialogueDetector`)** covering NPC dialogues, player dialogues, dual dialogues, dialogue choices, message boxes/cutscenes, sprite/object dialogues, books, quest letters, long scrolls, clue scrolls, quest completion banners, level-up displays, NPC/boss overhead speech, and optional game/examine messages.
- **Smart Character Voice System (`SpeakerResolver` + `VoiceProfileManager`)** supporting 7 character archetypes (Male NPC, Female NPC, Player, Narrator, Boss, Creature, Magical) plus custom persisted per-NPC overrides.
- **Free & Modular Translation Pipeline** with local LRU persistent `TranslationCache`, Offline OSRS Glossary, free public **MyMemory REST API**, local offline **LibreTranslate / Argos Translate**, and optional user-key **DeepL API**.
- **Plugin-Hub-Compliant Audio & TTS Pipeline** using pure-Java `javax.sound.sampled` (`AudioPlaybackManager`, `AudioQueueManager`) with Natural, Instant, and Manual playback modes, live volume/pause/resume/stop, and HTTP voice providers (`Local OS Voice Bridge`, `Piper HTTP`, `OpenAI-Compatible`, optional `ElevenLabs`, `Subtitles Only`).
- **Cross-Platform Companion Voice Bridge (`companion/`)** for free offline synthesis using Windows SAPI5, macOS `say`, and Linux `espeak-ng`, keeping the RuneLite plugin JAR 100% free of `ProcessBuilder` and JNI.
- **Optional In-Game Subtitle Overlay (`SubtitleOverlay`)** supporting all 5 modes (`Audio Only`, `Translated Subtitle Only`, `Audio + Translated Subtitle`, `Original + Translated Subtitle`, `Disabled`).
- **Quest Immersion Mode** and **Voice Preview** directly inside the Ironman-Helper-styled 5-tab sidebar panel (`Voice`, `Dialogues`, `Characters`, `Settings`, `About`).
- **Strict Privacy Protection (`PrivacyManager`)** excluding all private, clan, friends, public player, and trade chats, with zero telemetry and zero credential access.
- **Official CK8 Developer Launcher (`scripts/launch-ck8.bat`)** using RuneLite's official Jagex Auth sidebar flow.
