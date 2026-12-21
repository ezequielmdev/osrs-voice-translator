# Testing Guide — Account `CK8` & Jagex Launcher

**Plugin:** OSRS Voice Translator  
**Developer:** CK8

## 1. Official Jagex Launcher & Development Testing Model

Per RuneLite's official [**Using Jagex Accounts**](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts) documentation:
- The production Jagex Launcher starts the signed release RuneLite client without `--developer-mode` and does not sideload arbitrary unsigned local Gradle builds.
- Local development builds are tested using the official RuneLite Gradle launcher (`gradlew.bat runCk8` or `scripts\launch-ck8.bat`), and **the account owner (`CK8`) logs in manually** using RuneLite's built-in **Jagex Auth** sidebar panel.
- Zero credentials, OAuth tokens, or Jagex Launcher files are ever stored, requested, or modified by this plugin.

## 2. Quick Start for `CK8` on Windows

1. Double-click `scripts\launch-ck8.bat` (or run from PowerShell):
   ```powershell
   .\scripts\launch-ck8.bat
   ```
   This automatically starts:
   - The optional **Local Windows Voice Bridge** on `http://127.0.0.1:5055` (free, offline, zero extra installs, using Windows built-in voices).
   - **RuneLite in developer mode** with **OSRS Voice Translator** pre-loaded for character **CK8**.
2. In RuneLite's right sidebar, click the official **Jagex Auth** icon and sign into your Jagex Account manually, then select **CK8** and click **Play Now**.
3. Open the **OSRS Voice Translator** sidebar panel (cyan speech-wave icon).
4. Click **Test Voice** in the **Voice** tab to verify audio synthesis immediately before even talking to an NPC!

## 3. Live Manual Test Matrix for `CK8`

| # | Scenario | Expected Result | Status |
|---|---|---|---|
| 1 | **Voice Preview** across all 7 flags (`EN`, `ES`, `PT-BR`, `DE`, `FR`, `NL`, `JA`) | UI switches immediately without restarting RuneLite; localized preview phrase displays in subtitles and speaks aloud | Pending manual live run |
| 2 | **Common NPC Dialogue** (e.g., Hans or Lumbridge Guide) | Automatically translates into selected language, shows subtitle, speaks with appropriate archetype voice, logs to Dialogues tab | Pending manual live run |
| 3 | **Early Quest** (e.g., Cook's Assistant / Sheep Shearer / Restless Ghost) | Differentiates NPC, Player (`CK8`), and Narrator/Messagebox voices; translates dialogue options | Pending manual live run |
| 4 | **Advanced Quest & Cutscenes** | Captures `Messagebox`, `ChatLeft`, `ChatRight`, `ChatBoth`, and `NPC_OVERHEAD` cutscene lines without skipping or auto-advancing | Pending manual live run |
| 5 | **Bosses / Raids Overhead Speech** | Translates and voices boss shouts with deep `BOSS` archetype profile; ignores nearby players' public chat/overhead | Pending manual live run |
| 6 | **Playback Modes** (`Instant`, `Natural`, `Manual`) | Instant cuts previous audio on advance; Natural queues cleanly without overlap; Manual waits for Play/Replay click | Pending manual live run |
| 7 | **Quest Immersion Mode** | Prioritizes quest/NPC/narrative lines and subtitles while ignoring system spam | Pending manual live run |
| 8 | **Custom Per-NPC Voice** | Assign custom archetype/voice to `Hans` in Characters tab, verify persistence across client restart | Pending manual live run |
| 9 | **Logout / World Hop / Reconnect** | Active audio stops immediately on logout/hop; subtitles clear; resumes cleanly after logging back into `CK8` | Pending manual live run |
| 10 | **Provider Offline Failure** | Close Voice Bridge window; verify plugin gracefully displays offline status and continues showing translated subtitles with zero crashes or FPS drops | Pending manual live run |
| 11 | **Privacy Isolation** | Send/receive Private, Clan, Friends, and Public player chat; verify ZERO player messages appear in Dialogues history or leave the client | Pending manual live run |

> **Honest Test Disclosure:** Automated unit and loopback HTTP integration tests are executed by `./gradlew test`. Live in-game tests on account **CK8** require manual Jagex Account authentication by the account owner and are explicitly marked *Pending manual live run* until executed by the owner.
