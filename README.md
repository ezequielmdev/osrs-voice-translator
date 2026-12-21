<p align="center">
  <img src="docs/images/logo.png" alt="Voice Helper Logo" width="220" />
</p>

<h1 align="center">Voice Helper</h1>

<p align="center">
  <strong>Your adventure. Your language. Your voice.</strong><br/>
  Developer: <strong>CK8</strong> • RuneLite Plugin for Old School RuneScape — Windows, Linux &amp; macOS
</p>

<p align="center">
  <a href="https://github.com/ezequielmdev/osrs-voice-translator/actions/workflows/ci.yml">
    <img src="https://github.com/ezequielmdev/osrs-voice-translator/actions/workflows/ci.yml/badge.svg" alt="Build &amp; Test" />
  </a>
  <a href="https://discord.gg/j4MP3QSa8v">
    <img src="https://img.shields.io/badge/Discord-Support%20Server-5865F2?logo=discord&logoColor=white" alt="Support Discord" />
  </a>
  <img src="https://img.shields.io/badge/Languages-7%20Supported-00C8D7" alt="7 Languages" />
  <img src="https://img.shields.io/badge/Java-11%20(Plugin%20Hub)-ED8B00" alt="Java 11" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-BSD--2--Clause-green" alt="BSD-2-Clause License" />
  </a>
</p>

<p align="center">
  🇺🇸 <strong>English Guide</strong> (below) &nbsp;|&nbsp; 🇧🇷 <a href="docs/GUIA_DE_USO_PT_BR.md"><strong>Guia Completo em Português (BR)</strong></a>
</p>

---

**Voice Helper** transforms Old School RuneScape into a full multilingual RPG experience with **automatic real-time dialogue translation directly inside OSRS's original parchment dialogue boxes**, **optional in-game subtitles**, and **character-aware voice dubbing** across **7 languages** — with **zero monthly fees required** and **100% RuneLite Plugin Hub compliance**.

Works automatically on **all existing and future OSRS quests, miniquests, NPCs, books, scrolls, cutscenes, and boss dialogues** — no manual quest list needed!

---

## Table of Contents

1. [Supported Languages (7)](#supported-languages-7)
2. [Quick Start — How to Use](#quick-start--how-to-use)
3. [How Voice Engines Work (Choose Your Setup)](#how-voice-engines-work-choose-your-setup)
4. [Choosing Your Translation Provider](#choosing-your-translation-provider)
5. [Tour of the 5 Sidebar Tabs](#tour-of-the-5-sidebar-tabs)
6. [In-Game Dialogue Box vs. Subtitle HUD](#in-game-dialogue-box-vs-subtitle-hud)
7. [Character Voices & Custom Per-NPC Overrides](#character-voices--custom-per-npc-overrides)
8. [Troubleshooting & FAQ](#troubleshooting--faq)
9. [Privacy & RuneLite Plugin Hub Compliance](#privacy--runelite-plugin-hub-compliance)
10. [Developer Build & Testing](#developer-build--testing)

---

## Supported Languages (7)

Switch languages **instantly** from the 7-flag bar in the sidebar — **no RuneLite restart required**:

| Flag | Language | UI | In-Game Dialogue | Subtitles | OSRS Lore Phonetics |
|---|---|---:|---:|---:|---:|
| 🇺🇸 | **English (US / UK / AU)** | ✅ | Original | Optional | ✅ (`Ardougne` → *Ar-doyn*) |
| 🇪🇸 | **Español** | ✅ | ✅ Native Parchment | Optional | ✅ (`Gielinor` → *Guilenor*) |
| 🇧🇷 | **Português (BR)** | ✅ | ✅ Native Parchment | Optional | ✅ (`Gielinor` → *Guilenor*, `Varrock` → *Várroque*) |
| 🇩🇪 | **Deutsch** | ✅ | ✅ Native Parchment | Optional | ✅ |
| 🇫🇷 | **Français** | ✅ | ✅ Native Parchment | Optional | ✅ |
| 🇳🇱 | **Nederlands** | ✅ | ✅ Native Parchment | Optional | ✅ |
| 🇯🇵 | **日本語 (Japanese)** | ✅ | Subtitle Overlay* | ✅ SansSerif | ✅ Katakana (`ギエリノール`, `ヴァロック`) |

*\*OSRS's legacy bitmap font does not contain Japanese glyphs, so Japanese automatically displays in the clean `SubtitleOverlay` using Java's native `SansSerif` font.*

---

## Quick Start — How to Use

### Step 1: Enable Voice Helper in RuneLite
1. Install **Voice Helper** from the **RuneLite Plugin Hub** *(or run from source using `scripts\launch-ck8.bat`)*.
2. Open RuneLite Settings (wrench icon) → search **`Voice Helper`** → toggle **ON**.
3. Click the **Voice Helper** shield/microphone icon on the right sidebar.

### Step 2: Pick Your Language
- Click your country flag at the top of the **Voice Helper** sidebar panel (e.g., 🇧🇷 **Português (BR)**, 🇪🇸 **Español**, 🇯🇵 **日本語**).
- The entire plugin interface, voice preview phrase, and dialogue translation switch immediately.

### Step 3: Talk to Any NPC!
- **Translation works out of the box** (free **MyMemory API** + local persistent cache — zero API keys needed!).
- Open any conversation (e.g., *Hans*, *Cook*, *Benny*, or any quest NPC):
  - The NPC's text and your clickable response options (`Select an option`) translate **directly inside OSRS's original dialogue parchment**.
  - To hear **spoken voice dubbing** as well, start one of the free local voice bridges below (or enter an optional ElevenLabs API key).

---

## How Voice Engines Work (Choose Your Setup)

Because RuneLite Plugin Hub rules strictly forbid spawning external processes (`ProcessBuilder` / `Runtime.exec`) or loading native libraries (`JNI` / `JNA`) inside plugins, **Voice Helper** communicates cleanly over standard HTTP (`OkHttpClient`) and plays WAV audio natively in Java (`javax.sound.sampled`).

Pick whichever voice option fits you best:

### Option A — Best Free & Natural Offline Voices: **Kokoro-82M Neural Bridge** *(Recommended!)*
100% free, unlimited, offline AI neural voices (Apache 2.0) with RPG character blending for **PT-BR**, **EN (medieval British & US)**, **ES**, **FR**, and **JA** (with native `misaki[ja]` Japanese pronunciation):

1. Run the one-time setup script (installs into an isolated `.venv` and downloads the open-source ~337 MB weights):
   ```powershell
   .\scripts\setup-neural-voices.bat
   ```
2. Start the Neural Voice Bridge whenever you play:
   ```powershell
   .\scripts\launch-neural-voice-bridge.bat
   ```
3. In RuneLite → **Voice Helper** → **Config** tab, keep **Voice Engine** set to **`Local Voice Bridge (Kokoro-82M / OS Voices)`** (`http://127.0.0.1:5055/tts`).
4. Click **Test Voice** in the **Voice** tab!

---

### Option B — Zero-Install Free Offline Voices: **OS Voice Bridge** (Windows / macOS / Linux)
Uses the voices already built into your operating system (Windows 10/11 **OneCore** with SSML pitch/rate, macOS `say`, Linux `espeak-ng`):

- **Windows:** double-click `scripts\launch-voice-bridge.bat`
- **macOS / Linux:** run `./scripts/launch-voice-bridge.sh`
- Keep **Voice Engine** set to **`Local Voice Bridge (Kokoro-82M / OS Voices)`**.

---

### Option C — Studio AAA Video Game Voices: **ElevenLabs** *(Optional User Key)*
Includes a built-in **7-character RPG cast** (`George`, `Charlotte`, `Chris`, `Daniel`, `Callum`, `Brian`, `Rachel`) running on **`eleven_multilingual_v2`** (speaks all 7 languages naturally) — and you can paste any Voice ID from [ElevenLabs Video Game Voice Library](https://elevenlabs.io/voice-library/voices-for-video-games) into any archetype or individual NPC!

1. Create a free ElevenLabs account (10,000 characters/month free, no credit card required) and generate an API key.
2. In RuneLite Settings → **Voice Helper** → **Text-to-Speech Provider** → paste your key into **ElevenLabs API key** (stored locally by RuneLite with `secret = true`).
3. Switch **Voice Engine** to **`ElevenLabs API (Video Game AI Voices)`**.
4. **Local `AudioCache`** saves every generated clip to disk so repeated dialogues cost **zero** extra credits.

---

### Option D — Advanced Self-Hosted Local Neural TTS Engines
Voice Helper includes lightweight built-in HTTP presets (adding <4 KB to the JAR, zero extra dependencies) for modern self-hosted neural servers:

| Engine | Default Endpoint | Protocol |
|---|---|---|
| **Piper TTS HTTP** | `http://127.0.0.1:5002/` | Official `piper.http_server` JSON → WAV |
| **GPT-SoVITS (`api_v2.py`)** | `http://127.0.0.1:9880/tts` | Native `api_v2` JSON → WAV |
| **OmniVoice** | `http://127.0.0.1:8000/v1/audio/speech` | OpenAI-compatible WAV (`omnivoice`) |
| **CosyVoice 3** | `http://127.0.0.1:50000/v1/audio/speech` | OpenAI-compatible WAV (`cosyvoice-3`) |
| **IndexTTS 2.5** | `http://127.0.0.1:8001/v1/audio/speech` | OpenAI-compatible WAV (`indextts-2.5`) |
| **Supertonic 3** | `http://127.0.0.1:8002/v1/audio/speech` | OpenAI-compatible WAV (`supertonic-3`) |
| **MOSS-TTS** | `http://127.0.0.1:8003/v1/audio/speech` | OpenAI-compatible WAV (`moss-tts`) |
| **KittenTTS** | `http://127.0.0.1:8005/v1/audio/speech` | OpenAI-compatible WAV (`kitten-tts`) |
| **Subtitles Only** | *(None — 100% silent)* | Translation + subtitles only |

---

## Choosing Your Translation Provider

| Provider | Cost | Setup | Best For |
|---|---|---|---|
| **MyMemory (Default)** | Free (5k chars/day anon; 50k/day with optional email) | Zero setup | Instant plug-and-play in all 7 languages |
| **LibreTranslate / Argos** | 100% Free & Unlimited | Local server (`127.0.0.1:5000`) | 100% offline unlimited questing |
| **DeepL API (Optional)** | Free tier (500k chars/mo) or Pro | User's own API key | Highest literary translation quality |
| **Offline OSRS Glossary** | 100% Free & Offline | Zero setup | Strict offline mode & common OSRS phrases |

> **Automatic Resilience:** All translations are saved to your local persistent LRU cache (`~/.runelite/osrs-voice-translator/translations-cache.json`). If a custom server (like LibreTranslate) is temporarily offline, Voice Helper gracefully falls back so your quest never stalls.

---

## Tour of the 5 Sidebar Tabs

The sidebar matches **Ironman Helper**'s clean dark RuneLite layout with a fixed 7-flag language bar and **Quest Mode** toggle at the top:

1. **Voice (`Voz`)**
   - Toggle automatic dubbing ON/OFF.
   - Change language, active preview voice archetype, playback mode (`Instant` / `Natural` / `Manual`), **Volume**, **Speech Speed**, and **Voice Pitch**.
   - **Test Voice** (plays an original localized RPG phrase without needing an NPC), **Replay Last**, **Pause / Resume**, and **Stop**.
2. **Dialogues (`Diálog.`)**
   - Displays the latest detected speaker, archetype, original English text, and translated text.
   - Scrollable **Session History** with a **Play** button on every line to re-listen anytime.
3. **Characters (`Pers.`)**
   - Configure default voices for **Male NPC**, **Female NPC**, **Player Character**, and **Narrator**.
   - Assign **Custom Per-NPC Overrides** (e.g., give `Hans`, `Wise Old Man`, or `Vorkath` their own archetype or specific voice ID — saved locally across restarts).
4. **Settings (`Config`)**
   - Switch **Translator**, **Voice Engine**, and **Subtitle Mode**.
   - Toggle content filters:
     - **Translate inside game dialogue** *(ON by default)*
     - **Hide HUD when in-game active** *(ON by default)*
     - **Ignore ambient NPC chatter** *(ON by default — ignores street spam like Benny or Town Crier!)*
     - **No overhead during dialogue** *(ON by default — prevents street/boss shouts from mixing into open conversations!)*
     - **Translate dialogue options**, **Books & scrolls**, **Boss overhead**, **Game messages**.
   - View local cache stats and **Clear Local Cache** in one click.
5. **About (`Sobre`)**
   - Version info, developer credits (**CK8**), BSD-2-Clause license, GitHub repository, and **Support Discord** button.

---

## In-Game Dialogue Box vs. Subtitle HUD

- **Default Experience (Clean Parchment):** Voice Helper replaces text **directly inside OSRS's original dialogue boxes** (NPC dialogues, Player lines, clickable `Select an option` menus, Messageboxes, Item/Object boxes, Scrolls) with automatic font scaling on long lines so text never overflows. The floating HUD stays hidden unless needed.
- **Subtitle HUD Modes (Optional):** Switch between `Audio Only`, `Translated Subtitle Only`, `Audio + Translated Subtitle`, `Original + Translated Subtitle`, or `Disabled` — with customizable font size, position, colors, opacity, and duration.
- **Playback Modes:**
  - **Instant Mode (Default):** Immediately cuts the previous line when you advance the dialogue.
  - **Natural Mode:** Queues lines sequentially without overlapping.
  - **Manual Mode:** Never auto-plays; listen on demand via **Play** / **Replay Last**.
- **Quest Immersion Mode:** One-click toggle in the header that focuses on quest/NPC/narrative dialogues and automatically suppresses system spam.

---

## Character Voices & Custom Per-NPC Overrides

Voice Helper automatically classifies speakers into **7 distinct voice archetypes**:
- **Male NPC** • **Female NPC** • **Player Character** • **Narrator** • **Boss** • **Creature** • **Magical Character**

Want a specific NPC to sound different? Open the **Characters** tab → type the NPC's name (e.g., `Wise Old Man`) → choose an archetype (and optional voice ID) → click **Save Override**.

---

## Troubleshooting & FAQ

- **"Text translates in-game, but I don't hear any voice!"**
  - Make sure a voice bridge is running (`scripts\launch-neural-voice-bridge.bat` or `scripts\launch-voice-bridge.bat`) on `http://127.0.0.1:5055`, **or** select **ElevenLabs API** with your key in Settings.
  - Check that **Enable Auto Dubbing** is checked and **Volume** is above `0%`.
- **"Will newly released OSRS quests work automatically?"**
  - **Yes!** Voice Helper reads OSRS's official dialogue widgets and events generically rather than relying on a hardcoded quest list, so brand-new quests, miniquests, and bosses work on day one.
- **"Street NPCs like Benny keep talking when I walk past Varrock Square!"**
  - Ensure **Ignore ambient NPC chatter** and **No overhead during dialogue** are enabled in the **Config** tab (both are **ON** by default).
- **"How do I clear cached translations or old voice clips?"**
  - Go to the **Config** tab → click **Clear Local Cache**.

---

## Privacy & RuneLite Plugin Hub Compliance

- **Strictly Excluded:** Private chat, Clan chat, GIM chat, Friends chat, Public player chat, Trade chat, and other players' overhead text are **hard-blocked** by `PrivacyManager`.
- **Zero Credentials & Zero Telemetry:** Never accesses Jagex Launcher data, OAuth tokens, or passwords; zero analytics or silent downloads.
- **100% Rule-Compliant:** Zero gameplay automation, zero auto-advancing dialogues, zero `ProcessBuilder` / `Runtime.exec` / JNI / JNA / reflection, `build=standard` with zero third-party JAR dependencies.

See [PRIVACY.md](PRIVACY.md) and [docs/TECHNICAL_ARCHITECTURE.md](docs/TECHNICAL_ARCHITECTURE.md) for full details.

---

## Developer Build & Testing

### Prerequisites
- Java 11+ JDK (compiles to `--release 11`)
- Gradle Wrapper (`.\gradlew.bat` / `./gradlew`, included)

### Compile & Run Automated Tests (24 Unit + Integration + Compliance Tests)
```powershell
# Windows
.\gradlew.bat test build

# Linux / macOS
./gradlew test build
```

### Launch in RuneLite Developer Mode (Account `CK8`)
```powershell
.\scripts\launch-ck8.bat
```
Then authenticate **manually** using RuneLite's official **Jagex Auth** sidebar panel and select character **CK8**.

---

## Documentation & Community

- 🇧🇷 [Guia Completo de Uso em Português (BR)](docs/GUIA_DE_USO_PT_BR.md)
- 🏗️ [Technical Architecture & Feasibility Analysis](docs/TECHNICAL_ARCHITECTURE.md)
- 🧪 [CK8 & Jagex Launcher Testing Guide](docs/TESTING_GUIDE_CK8.md)
- 🚀 [RuneLite Plugin Hub Submission Guide](docs/PLUGIN_HUB_SUBMISSION.md)
- 🔒 [Privacy Policy](PRIVACY.md) • 📝 [Changelog](CHANGELOG.md) • ⚖️ [BSD-2-Clause License](LICENSE)

**Developer:** CK8  
**GitHub:** https://github.com/ezequielmdev/osrs-voice-translator  
**Support Discord:** https://discord.gg/j4MP3QSa8v
