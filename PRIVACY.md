# Privacy Policy — Voice Helper

**Developer:** CK8  
**Last Updated:** December 21, 2026

## 1. Core Privacy Principle

**Voice Helper** is strictly an accessibility, translation, and audio dubbing tool for in-game OSRS story, quest, and NPC text. By design, personal conversations and account secrets are **never** collected, logged, or transmitted.

## 2. Data Strictly Excluded

The plugin enforces a hard allowlist in `PrivacyManager` that **permanently blocks**:
- Private messages (`PRIVATECHAT`, `PRIVATECHATOUT`, `MODPRIVATECHAT`)
- Clan chat and Group Ironman clan chat (`CLAN_CHAT`, `CLAN_GUEST_CHAT`, `CLAN_GIM_CHAT`)
- Friends chat (`FRIENDSCHAT`)
- Public player chat & autotyper (`PUBLICCHAT`, `AUTOTYPER`)
- Other players' overhead text (`OverheadTextChanged` only inspects `NPC` instances)
- Trade and duel requests
- Passwords, Jagex Launcher tokens, OAuth tokens, and RuneLite credentials

## 3. Data Processed & External Transmission Transparency

Only detected **in-game NPC dialogues, player quest lines, dialogue choices, books/scrolls, boss shouts, and explicitly opted-in game notifications** are processed.

Depending on the provider you choose in **Settings**:

| Provider Configuration | Where Dialogue Text Goes | Local / External |
|---|---|---|
| **Offline OSRS Glossary** | Never leaves your PC | 100% Local |
| **LibreTranslate (localhost)** | `http://127.0.0.1:5000/translate` | 100% Local |
| **MyMemory (Default Free API)** | `https://api.mymemory.translated.net/get` (only dialogue text + language pair) | External HTTPS |
| **DeepL API (Optional User Key)** | `https://api-free.deepl.com/v2/translate` (user's own key) | External HTTPS |
| **Piper HTTP / Self-Hosted TTS** | User-configured URL (e.g. `http://127.0.0.1:5002/`) | User-Controlled |
| **Piper HTTP / Local OpenAI-Compatible** | `http://127.0.0.1:...` | 100% Local |
| **ElevenLabs / Hosted OpenAI TTS (Optional)** | Configured provider endpoint (user's own key) | External HTTPS |

- **Zero Telemetry:** No analytics, crash trackers, advertising SDKs, or hidden endpoints.
- **Zero Hardcoded Secrets:** Optional API keys are stored solely inside RuneLite's local `ConfigManager` with `secret = true`.
- **Zero Silent Downloads:** The plugin never downloads executables, models, or binaries silently in the background.

## 4. Local Storage

When local caching is enabled, the plugin stores data strictly inside `~/.runelite/osrs-voice-translator/`:
- `translations-cache.json` — cached translated game dialogue strings (bounded, clearable in one click)
- `audio/*.wav` — cached synthesized WAV audio clips (bounded MB limit with LRU cleanup, clearable in one click)
- `npc-voice-overrides.json` — your custom NPC voice assignments
