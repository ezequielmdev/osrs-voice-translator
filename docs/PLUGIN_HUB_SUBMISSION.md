# RuneLite Plugin Hub Submission Guide

**Plugin:** OSRS Voice Translator (`osrs-voice-translator`)  
**Developer:** CK8  
**Build Mode:** `build=standard` (zero external third-party JAR dependencies!)

## 1. Pre-Submission Compliance Checklist

- [x] `runelite-plugin.properties` configured with `displayName`, `author=CK8`, `description`, `tags`, `plugins`, `build=standard`.
- [x] Original `icon.png` (48×72) present in repository root.
- [x] Compiles cleanly with Java 11 target (`options.release.set(11)`).
- [x] Zero `ProcessBuilder`, `Runtime.exec`, JNI, JNA, or reflection in `src/main/java`.
- [x] Injects RuneLite's `OkHttpClient` and `Gson` (never constructs standalone instances).
- [x] Zero gameplay automation, zero auto-advancing dialogues, zero client widget mutation.
- [x] Strict privacy allowlist excluding private, clan, friends, and public player chats.
- [x] Transparent external API documentation in `PRIVACY.md` and `README.md`.
- [x] BSD-2-Clause `LICENSE` included.

## 2. Steps to Submit to `runelite/plugin-hub`

1. Push this repository to a **public** GitHub repository (e.g., `https://github.com/ezequielmdev/osrs-voice-translator`).
2. Note the full 40-character commit SHA of your release commit:
   ```bash
   git rev-parse HEAD
   ```
3. Fork https://github.com/runelite/plugin-hub and create a branch `osrs-voice-translator`.
4. Create `plugins/osrs-voice-translator` with:
   ```properties
   repository=https://github.com/ezequielmdev/osrs-voice-translator.git
   commit=<FULL_40_CHAR_COMMIT_SHA>
   authors=CK8
   warning=When using external translation or TTS providers (such as the default free MyMemory API or optional DeepL/ElevenLabs), in-game NPC and quest dialogue text is sent to that selected service. Private, clan, friends, and player chats are excluded. You can also run 100% locally with LibreTranslate and the Local Voice Bridge.
   ```
5. Open a Pull Request to `runelite/plugin-hub` and verify that both the **Build** workflow and **RuneLite Plugin Hub Checks** pass with green checkmarks.
