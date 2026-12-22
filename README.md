<p align="center">
  <img src="docs/images/logo.png" alt="Voice Helper Logo" width="220" />
</p>

<h1 align="center">Voice Helper</h1>

<p align="center">
  <strong>Your adventure. Your language. Your voice.</strong><br/>
  Developed by <strong>CK8</strong> • RuneLite Plugin for Old School RuneScape
</p>

<p align="center">
  <a href="https://discord.gg/j4MP3QSa8v">
    <img src="https://img.shields.io/badge/Discord-Support%20Server-5865F2?logo=discord&logoColor=white" alt="Support Discord" />
  </a>
  <img src="https://img.shields.io/badge/Languages-7%20Supported-00C8D7" alt="7 Languages" />
  <img src="https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-2c3e50" alt="Cross-Platform" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-BSD--2--Clause-green" alt="BSD-2-Clause License" />
  </a>
</p>

---

**Voice Helper** turns Old School RuneScape into a multilingual RPG experience with **automatic real-time dialogue translation directly inside the game's original dialogue boxes**, **optional on-screen subtitles**, and **character-aware voice acting** in **7 languages**.

It works automatically across **all quests, miniquests, NPCs, books, scrolls, cutscenes, and boss dialogues** — including brand-new OSRS updates on day one!

---

## Supported Languages

Switch languages anytime with **one click** on the flag bar at the top of the plugin panel — **no client restart needed**:

| Flag | Language | Plugin UI | In-Game Dialogue Box | Subtitles | OSRS Lore Pronunciation |
|---|---|---:|---:|---:|---:|
| 🇺🇸 | **English** | ✅ | Original | Optional | ✅ |
| 🇪🇸 | **Español** | ✅ | ✅ | Optional | ✅ |
| 🇧🇷 | **Português (BR)** | ✅ | ✅ | Optional | ✅ |
| 🇩🇪 | **Deutsch** | ✅ | ✅ | Optional | ✅ |
| 🇫🇷 | **Français** | ✅ | ✅ | Optional | ✅ |
| 🇳🇱 | **Nederlands** | ✅ | ✅ | Optional | ✅ |
| 🇯🇵 | **日本語 (Japanese)** | ✅ | Subtitle Overlay* | ✅ | ✅ |

*\*Because Old School RuneScape's classic dialogue font does not support Japanese characters, Japanese translations are automatically shown in the clean in-game subtitle box.*

---

## How to Use in Game

### 1. Install & Turn On
1. Open **RuneLite** → go to the **Plugin Hub** → search for **Voice Helper** and click **Install**.
2. Make sure **Voice Helper** is switched **ON** in your RuneLite plugin list.
3. Click the **Voice Helper** icon on the right sidebar to open the control panel.

### 2. Choose Your Language
- Click your flag at the top of the **Voice Helper** panel.
- The entire sidebar and all future dialogues switch to your chosen language immediately.

### 3. Play Normally!
- Talk to any NPC, start any quest, open books, or read scrolls.
- **Dialogues and clickable response choices** translate automatically right inside the original OSRS parchment box — no copying, no external windows, and no manual setup required.
- Previously seen dialogues are saved locally so they load **instantly** the next time you see them.

---

## Choosing Your Voices

Voice Helper supports both **free local voices** and **AI video game voices** — choose what fits you best in the **Settings** tab:

- **Free Offline Neural Voices (Kokoro-82M):** Natural, expressive AI character voices with zero monthly cost and no character limits. Download the companion voice bridge from this repository and keep it running while you play.
- **Free Built-In System Voices:** Uses the voices already included in Windows, macOS, or Linux with zero extra downloads via the companion voice bridge.
- **ElevenLabs Video Game Voices (Optional):** Bring your own free or paid ElevenLabs API key to unlock studio-quality RPG voices (with 7 distinct character voices built in, plus support for any custom voice ID from the [ElevenLabs Video Game Voice Library](https://elevenlabs.io/voice-library/voices-for-video-games)). Every line is cached locally so repeated lines never use extra credits.
- **Additional Local Voice Servers:** Built-in support for **Piper**, **GPT-SoVITS**, **OmniVoice**, **CosyVoice 3**, **IndexTTS 2.5**, **Supertonic 3**, **MOSS-TTS**, and **KittenTTS**.
- **Subtitles Only:** Prefer reading without audio? Turn off dubbing or select **Subtitles Only** anytime.

---

## Sidebar Panel Guide (5 Tabs)

### 1. Voice
- Turn automatic dubbing **ON** or **OFF**.
- Adjust **Volume**, **Speech Speed**, and **Voice Pitch**.
- Choose your **Playback Mode**:
  - **Instant Mode (Default):** Stops the previous line immediately when you advance the dialogue.
  - **Natural Mode:** Plays lines one after another without overlapping.
  - **Manual Mode:** Only plays when you click **Play** or **Replay Last**.
- Click **Test Voice** to preview any character voice and language right away, or use **Pause**, **Stop**, and **Replay Last**.

### 2. Dialogues
- Shows the latest speaker, original English text, and translated text.
- Keeps a **Session History** where you can click **Play** on any past line to hear it again.

### 3. Characters
- Automatic voice differentiation for **7 character types**: **Male NPC**, **Female NPC**, **Player Character**, **Narrator**, **Boss**, **Creature**, and **Magical Character**.
- Assign **custom voices to specific NPCs** (such as *Hans*, *Wise Old Man*, or *Vorkath*) — saved automatically for future sessions.

### 4. Settings
- Switch your **Translator** (**MyMemory Free** by default with zero setup, **LibreTranslate** for unlimited local offline translation, optional **DeepL**, or **Offline Glossary**).
- Switch your **Voice Engine** and **Subtitle Mode** (*Audio Only*, *Translated Subtitle Only*, *Audio + Translated Subtitle*, *Original + Translated Subtitle*, or *Disabled*).
- Toggle **Content Filters**:
  - **Translate inside game dialogue** *(ON by default)*
  - **Hide HUD when in-game active** *(ON by default — keeps your screen clean)*
  - **Ignore ambient NPC chatter** *(ON by default — stops street NPCs like Benny or the Town Crier from spamming)*
  - **No overhead during dialogue** *(ON by default — prevents background shouts from interrupting open conversations)*
  - **Dialogue options**, **Books & scrolls**, **Boss shouts**, and **Selected game messages**
- Check your local cache usage or click **Clear Local Cache** anytime.

### 5. About
- View plugin version, credits (**CK8**), license, GitHub link, and quick access to the **Support Discord**.

---

## Quest Immersion Mode

Check **Quest Mode** at the top of the panel whenever you want a focused RPG story experience:
- Prioritizes quest, NPC, and narrative dialogues with distinct character voices.
- Automatically hides repetitive system/skilling messages.

---

## Privacy & Safety

- **Your personal chats stay private:** Private messages, Clan chat, Friends chat, Public player chat, Trade chat, and other players' overhead text are **never** processed or sent anywhere.
- **No account data:** Voice Helper never accesses passwords, Jagex Launcher data, or account credentials, and includes zero telemetry.
- **100% RuneLite & Jagex Compliant:** Purely an accessibility, translation, and voice-over plugin — never clicks, never auto-advances dialogues, and never automates gameplay.

---

## FAQ

- **Do newly released quests work automatically?**  
  Yes! Voice Helper detects dialogues dynamically, so brand-new quests, miniquests, and bosses work right away without needing an update.
- **Text is translating, why don't I hear voice audio?**  
  Make sure your chosen voice bridge is running (or your ElevenLabs API key is set in plugin settings), **Enable Auto Dubbing** is checked, and **Volume** is above 0%.
- **How do I stop street NPCs from talking over my conversations?**  
  Keep **Ignore ambient NPC chatter** and **No overhead during dialogue** checked in the **Settings** tab (both are enabled by default).

---

## Support & Community

Need help, want to report a bug, or have a suggestion? Join our community:

- **Developer:** CK8
- **Support Discord:** https://discord.gg/j4MP3QSa8v
- **Privacy Policy:** [PRIVACY.md](PRIVACY.md) • **Changelog:** [CHANGELOG.md](CHANGELOG.md) • **License:** [BSD-2-Clause](LICENSE)
