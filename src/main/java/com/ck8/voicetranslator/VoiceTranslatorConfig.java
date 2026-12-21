package com.ck8.voicetranslator;

import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.PlaybackMode;
import com.ck8.voicetranslator.model.SubtitleMode;
import com.ck8.voicetranslator.model.SubtitlePosition;
import com.ck8.voicetranslator.model.TranslationProviderType;
import com.ck8.voicetranslator.model.VoiceProviderType;
import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

/**
 * Full RuneLite configuration interface for OSRS Voice Translator (Developer: CK8).
 */
@ConfigGroup(VoiceTranslatorConfig.GROUP)
public interface VoiceTranslatorConfig extends Config
{
	String GROUP = "osrsvoicetranslator";

	@ConfigSection(
		name = "General & Language",
		description = "Core dubbing toggle, language selection, and Quest Immersion Mode",
		position = 0
	)
	String generalSection = "generalSection";

	@ConfigSection(
		name = "Audio & Playback",
		description = "Volume, speech rate, pitch, and playback queue behavior",
		position = 1
	)
	String audioSection = "audioSection";

	@ConfigSection(
		name = "Voice Profiles",
		description = "Character archetype voice presets (Male, Female, Player, Narrator, Boss, Creature, Magical)",
		position = 2
	)
	String voiceSection = "voiceSection";

	@ConfigSection(
		name = "Translation Provider",
		description = "Choose free public, local offline (LibreTranslate/Argos), or optional DeepL translation",
		position = 3
	)
	String translationSection = "translationSection";

	@ConfigSection(
		name = "Text-to-Speech Provider",
		description = "Choose free local OS Voice Bridge, Piper HTTP, OpenAI-compatible, or optional ElevenLabs",
		position = 4
	)
	String ttsSection = "ttsSection";

	@ConfigSection(
		name = "Translated Subtitles",
		description = "Optional in-game subtitle overlay appearance, position, and duration",
		position = 5
	)
	String subtitleSection = "subtitleSection";

	@ConfigSection(
		name = "Content Filters",
		description = "Choose which OSRS game text sources are translated and voiced",
		position = 6
	)
	String filterSection = "filterSection";

	@ConfigSection(
		name = "Cache & Performance",
		description = "Local translation and audio cache limits and network timeouts",
		position = 7,
		closedByDefault = true
	)
	String cacheSection = "cacheSection";

	// --- General & Language ---

	@ConfigItem(
		keyName = "dubbingEnabled",
		name = "Enable automatic dubbing",
		description = "Automatically translate and voice OSRS dialogues in real time",
		section = generalSection,
		position = 0
	)
	default boolean dubbingEnabled()
	{
		return true;
	}

	@ConfigItem(
		keyName = "language",
		name = "Target language",
		description = "Target language for UI, subtitles, and voice dubbing (7 languages matching Ironman Helper)",
		section = generalSection,
		position = 1
	)
	default SupportedLanguage language()
	{
		return SupportedLanguage.PT_BR;
	}

	@ConfigItem(
		keyName = "questImmersionMode",
		name = "Quest Immersion Mode",
		description = "Prioritize quest/NPC/narrative dialogues with distinct character voices and translated subtitles, ignoring repetitive system messages",
		section = generalSection,
		position = 2
	)
	default boolean questImmersionMode()
	{
		return false;
	}

	@ConfigItem(
		keyName = "speakEnglishOriginal",
		name = "Speak English when language is EN",
		description = "When English is selected, still synthesize voice dubbing for OSRS dialogues without translating",
		section = generalSection,
		position = 3
	)
	default boolean speakEnglishOriginal()
	{
		return true;
	}

	// --- Audio & Playback ---

	@ConfigItem(
		keyName = "playbackMode",
		name = "Playback mode",
		description = "Natural: play sequentially | Instant: interrupt previous line when dialogue advances | Manual: play only on click",
		section = audioSection,
		position = 0
	)
	default PlaybackMode playbackMode()
	{
		return PlaybackMode.INSTANT;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "volume",
		name = "Volume (%)",
		description = "Master dubbing playback volume (0 to 100%)",
		section = audioSection,
		position = 1
	)
	default int volume()
	{
		return 85;
	}

	@Range(min = 50, max = 200)
	@ConfigItem(
		keyName = "speechSpeedPercent",
		name = "Speech speed (%)",
		description = "Speech rate percentage (50% = slower, 100% = normal, 200% = faster)",
		section = audioSection,
		position = 2
	)
	default int speechSpeedPercent()
	{
		return 100;
	}

	@Range(min = 70, max = 135)
	@ConfigItem(
		keyName = "voicePitchPercent",
		name = "Voice pitch (%)",
		description = "Base pitch multiplier (70% = deeper, 100% = neutral, 135% = higher)",
		section = audioSection,
		position = 3
	)
	default int voicePitchPercent()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "stopOnDialogClose",
		name = "Stop audio when dialogue closes",
		description = "Stop active voice playback immediately if the player walks away or closes the dialogue box",
		section = audioSection,
		position = 4
	)
	default boolean stopOnDialogClose()
	{
		return false;
	}

	@ConfigItem(
		keyName = "applyArchetypePitchDsp",
		name = "Character pitch differentiation",
		description = "Subtly vary pitch and pacing per character archetype (Male, Female, Boss, Creature, Magical, Narrator)",
		section = audioSection,
		position = 5
	)
	default boolean applyArchetypePitchDsp()
	{
		return true;
	}

	// --- Voice Profiles ---

	@ConfigItem(
		keyName = "defaultMaleVoice",
		name = "Default male NPC voice",
		description = "Voice ID or hint used for male NPCs (e.g., auto-male, onyx, or an OS/Piper voice name)",
		section = voiceSection,
		position = 0
	)
	default String defaultMaleVoice()
	{
		return "auto-male";
	}

	@ConfigItem(
		keyName = "defaultFemaleVoice",
		name = "Default female NPC voice",
		description = "Voice ID or hint used for female NPCs (e.g., auto-female, nova, or an OS/Piper voice name)",
		section = voiceSection,
		position = 1
	)
	default String defaultFemaleVoice()
	{
		return "auto-female";
	}

	@ConfigItem(
		keyName = "playerVoice",
		name = "Player character voice",
		description = "Voice ID or hint for your own character's dialogue lines",
		section = voiceSection,
		position = 2
	)
	default String playerVoice()
	{
		return "auto-player";
	}

	@ConfigItem(
		keyName = "narratorVoice",
		name = "Narrator voice",
		description = "Voice ID or hint for quest narration, message boxes, books, and cutscenes",
		section = voiceSection,
		position = 3
	)
	default String narratorVoice()
	{
		return "auto-narrator";
	}

	@ConfigItem(
		keyName = "bossVoice",
		name = "Boss voice",
		description = "Voice ID or hint for boss encounters and raid villains",
		section = voiceSection,
		position = 4
	)
	default String bossVoice()
	{
		return "auto-boss";
	}

	@ConfigItem(
		keyName = "creatureVoice",
		name = "Creature voice",
		description = "Voice ID or hint for non-human creatures (goblins, dwarves, demons, dragons)",
		section = voiceSection,
		position = 5
	)
	default String creatureVoice()
	{
		return "auto-creature";
	}

	@ConfigItem(
		keyName = "magicalVoice",
		name = "Magical character voice",
		description = "Voice ID or hint for wizards, ghosts, gods, and spirits",
		section = voiceSection,
		position = 6
	)
	default String magicalVoice()
	{
		return "auto-magical";
	}

	// --- Translation Provider ---

	@ConfigItem(
		keyName = "translationProvider",
		name = "Translation provider",
		description = "MyMemory (free public API), LibreTranslate/Argos (local offline), DeepL (optional key), or Offline Glossary",
		section = translationSection,
		position = 0
	)
	default TranslationProviderType translationProvider()
	{
		return TranslationProviderType.MYMEMORY_FREE;
	}

	@ConfigItem(
		keyName = "myMemoryEmail",
		name = "MyMemory contact email (optional)",
		description = "Optional email passed to MyMemory API to raise the free daily quota from 5,000 to 50,000 chars/day",
		section = translationSection,
		position = 1
	)
	default String myMemoryEmail()
	{
		return "";
	}

	@ConfigItem(
		keyName = "libreTranslateUrl",
		name = "LibreTranslate / Argos URL",
		description = "Endpoint for local or self-hosted LibreTranslate / Argos Translate server",
		section = translationSection,
		position = 2
	)
	default String libreTranslateUrl()
	{
		return "http://127.0.0.1:5000/translate";
	}

	@ConfigItem(
		keyName = "libreTranslateApiKey",
		name = "LibreTranslate API key (optional)",
		description = "Optional API key if your LibreTranslate server requires one",
		secret = true,
		section = translationSection,
		position = 3
	)
	default String libreTranslateApiKey()
	{
		return "";
	}

	@ConfigItem(
		keyName = "deeplApiKey",
		name = "DeepL API key (optional)",
		description = "Optional DeepL API Free or Pro key (stored locally by RuneLite, never embedded in code)",
		secret = true,
		section = translationSection,
		position = 4
	)
	default String deeplApiKey()
	{
		return "";
	}

	// --- TTS Provider ---

	@ConfigItem(
		keyName = "voiceProvider",
		name = "Text-to-Speech engine",
		description = "Choose Local Voice Bridge (Kokoro-82M/OS), Piper, OmniVoice, CosyVoice 3, IndexTTS 2.5, GPT-SoVITS, Supertonic 3, MOSS-TTS, KittenTTS, OpenAI-Compatible, or ElevenLabs",
		section = ttsSection,
		position = 0
	)
	default VoiceProviderType voiceProvider()
	{
		return VoiceProviderType.LOCAL_VOICE_BRIDGE;
	}

	@ConfigItem(
		keyName = "localVoiceBridgeUrl",
		name = "Local Voice Bridge URL",
		description = "Loopback HTTP URL for the optional cross-platform Local OS Voice Bridge (Windows SAPI / macOS say / Linux espeak-ng)",
		section = ttsSection,
		position = 1
	)
	default String localVoiceBridgeUrl()
	{
		return "http://127.0.0.1:5055/tts";
	}

	@ConfigItem(
		keyName = "piperHttpUrl",
		name = "Piper HTTP server URL",
		description = "Loopback HTTP URL for a local Piper neural TTS server (python -m piper.http_server)",
		section = ttsSection,
		position = 2
	)
	default String piperHttpUrl()
	{
		return "http://127.0.0.1:5002/";
	}

	@ConfigItem(
		keyName = "openAiCompatibleTtsUrl",
		name = "OpenAI-compatible / Neural TTS URL",
		description = "Endpoint for OmniVoice, CosyVoice 3, IndexTTS 2.5, Supertonic 3, MOSS-TTS, KittenTTS, Kokoro-FastAPI, or OpenAI /v1/audio/speech (WAV)",
		section = ttsSection,
		position = 3
	)
	default String openAiCompatibleTtsUrl()
	{
		return "http://127.0.0.1:8000/v1/audio/speech";
	}

	@ConfigItem(
		keyName = "openAiCompatibleModel",
		name = "Neural / OpenAI-compatible model",
		description = "Model ID sent to /v1/audio/speech (leave 'tts-1' to auto-use the selected engine's default model)",
		section = ttsSection,
		position = 4
	)
	default String openAiCompatibleModel()
	{
		return "tts-1";
	}

	@ConfigItem(
		keyName = "openAiCompatibleApiKey",
		name = "OpenAI-compatible API key (optional)",
		description = "Optional bearer token if using a hosted OpenAI-compatible TTS service",
		secret = true,
		section = ttsSection,
		position = 5
	)
	default String openAiCompatibleApiKey()
	{
		return "";
	}

	@ConfigItem(
		keyName = "gptSovitsUrl",
		name = "GPT-SoVITS api_v2 URL",
		description = "Local HTTP URL for GPT-SoVITS api_v2.py server (default http://127.0.0.1:9880/tts)",
		section = ttsSection,
		position = 6
	)
	default String gptSovitsUrl()
	{
		return "http://127.0.0.1:9880/tts";
	}

	@ConfigItem(
		keyName = "gptSovitsRefAudioPath",
		name = "GPT-SoVITS reference audio path (optional)",
		description = "Optional local path to an authorized reference WAV clip configured on your local GPT-SoVITS server",
		section = ttsSection,
		position = 7
	)
	default String gptSovitsRefAudioPath()
	{
		return "";
	}

	@ConfigItem(
		keyName = "gptSovitsPromptText",
		name = "GPT-SoVITS prompt text (optional)",
		description = "Optional transcript matching your GPT-SoVITS reference clip",
		section = ttsSection,
		position = 8
	)
	default String gptSovitsPromptText()
	{
		return "";
	}

	@ConfigItem(
		keyName = "elevenLabsApiKey",
		name = "ElevenLabs API key (optional)",
		description = "Optional ElevenLabs API key (requests PCM 24kHz audio natively)",
		secret = true,
		section = ttsSection,
		position = 9
	)
	default String elevenLabsApiKey()
	{
		return "";
	}

	@ConfigItem(
		keyName = "elevenLabsDefaultVoiceId",
		name = "ElevenLabs voice ID",
		description = "Voice ID used when ElevenLabs provider is selected",
		section = ttsSection,
		position = 10
	)
	default String elevenLabsDefaultVoiceId()
	{
		return "21m00Tcm4TlvDq8ikWAM";
	}

	// --- Translated Subtitles & In-Game Dialogue ---

	@ConfigItem(
		keyName = "replaceInGameDialogText",
		name = "Translate directly inside game dialogue box",
		description = "Replace text directly inside the original OSRS dialogue parchment (NPC, Player, Options, Messagebox, Scrolls) for Latin languages",
		section = subtitleSection,
		position = 0
	)
	default boolean replaceInGameDialogText()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideHudWhenDialogReplaced",
		name = "Hide floating HUD when translated in-game",
		description = "Keep the screen clean by hiding the floating subtitle box whenever the original OSRS dialogue box is already translated (still shows for Japanese or boss overhead)",
		section = subtitleSection,
		position = 1
	)
	default boolean hideHudWhenDialogReplaced()
	{
		return true;
	}

	@ConfigItem(
		keyName = "subtitleMode",
		name = "Subtitle & audio mode",
		description = "Choose between Audio Only, Subtitle Only, Audio + Subtitle, Original + Translated, or Disabled",
		section = subtitleSection,
		position = 2
	)
	default SubtitleMode subtitleMode()
	{
		return SubtitleMode.AUDIO_AND_SUBTITLE;
	}

	@ConfigItem(
		keyName = "subtitlePosition",
		name = "Subtitle position",
		description = "Default overlay position (can also be dragged using Alt + drag in RuneLite)",
		section = subtitleSection,
		position = 1
	)
	default SubtitlePosition subtitlePosition()
	{
		return SubtitlePosition.ABOVE_CHATBOX;
	}

	@Range(min = 10, max = 26)
	@ConfigItem(
		keyName = "subtitleFontSize",
		name = "Subtitle font size",
		description = "Font size for translated subtitle overlay text (10 to 26 pt)",
		section = subtitleSection,
		position = 2
	)
	default int subtitleFontSize()
	{
		return 14;
	}

	@ConfigItem(
		keyName = "subtitleTextColor",
		name = "Subtitle text color",
		description = "Primary color of translated subtitle text",
		section = subtitleSection,
		position = 3
	)
	default Color subtitleTextColor()
	{
		return new Color(255, 250, 230);
	}

	@ConfigItem(
		keyName = "subtitleSpeakerColor",
		name = "Speaker name color",
		description = "Accent color for the speaking NPC/character name",
		section = subtitleSection,
		position = 4
	)
	default Color subtitleSpeakerColor()
	{
		return new Color(0, 215, 230);
	}

	@Alpha
	@ConfigItem(
		keyName = "subtitleBackgroundColor",
		name = "Subtitle background color",
		description = "Background color and transparency for the subtitle overlay box",
		section = subtitleSection,
		position = 5
	)
	default Color subtitleBackgroundColor()
	{
		return new Color(16, 20, 26, 205);
	}

	@Range(min = 3, max = 30)
	@ConfigItem(
		keyName = "subtitleDurationSeconds",
		name = "Subtitle duration (seconds)",
		description = "How long subtitles remain visible after a dialogue finishes (3 to 30 seconds)",
		section = subtitleSection,
		position = 6
	)
	default int subtitleDurationSeconds()
	{
		return 10;
	}

	// --- Content Filters ---

	@ConfigItem(
		keyName = "translateDialogueOptions",
		name = "Translate dialogue options",
		description = "Translate and optionally read clickable player dialogue choices",
		section = filterSection,
		position = 0
	)
	default boolean translateDialogueOptions()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateBooksAndScrolls",
		name = "Read books, letters & scrolls",
		description = "Detect and translate open books, quest letters, clue scrolls, and long lore scrolls",
		section = filterSection,
		position = 1
	)
	default boolean translateBooksAndScrolls()
	{
		return true;
	}

	@ConfigItem(
		keyName = "ignoreAmbientNpcChatter",
		name = "Ignore ambient NPC chatter (overhead)",
		description = "Ignore floating overhead chatter from street/ambient NPCs (e.g. Benny, Town Crier, guards) to prevent spam and dialogue accumulation",
		section = filterSection,
		position = 2
	)
	default boolean ignoreAmbientNpcChatter()
	{
		return true;
	}

	@ConfigItem(
		keyName = "ignoreOverheadDuringDialog",
		name = "Block overhead speech during active dialogue",
		description = "Prevent nearby NPC/boss overhead speech from interrupting or mixing with an open dialogue box",
		section = filterSection,
		position = 3
	)
	default boolean ignoreOverheadDuringDialog()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateNpcOverhead",
		name = "Translate boss & NPC overhead speech",
		description = "Detect overhead shouts from bosses, raids, and cutscenes (never other players). Street NPCs stay ignored when 'Ignore ambient NPC chatter' is enabled",
		section = filterSection,
		position = 4
	)
	default boolean translateNpcOverhead()
	{
		return true;
	}

	@ConfigItem(
		keyName = "translateGameMessages",
		name = "Translate selected game notifications",
		description = "Translate narrative game/system messages (ignored automatically in Quest Immersion Mode)",
		section = filterSection,
		position = 5
	)
	default boolean translateGameMessages()
	{
		return false;
	}

	@ConfigItem(
		keyName = "translateExamineText",
		name = "Translate examine descriptions",
		description = "Translate NPC, object, and item examine descriptions",
		section = filterSection,
		position = 6
	)
	default boolean translateExamineText()
	{
		return false;
	}

	// --- Cache & Performance ---

	@ConfigItem(
		keyName = "enableTranslationCache",
		name = "Enable local translation cache",
		description = "Store translated dialogues locally so repeated lines load instantaneously offline",
		section = cacheSection,
		position = 0
	)
	default boolean enableTranslationCache()
	{
		return true;
	}

	@ConfigItem(
		keyName = "enableAudioCache",
		name = "Enable local audio cache",
		description = "Cache synthesized WAV audio locally to eliminate redundant TTS requests",
		section = cacheSection,
		position = 1
	)
	default boolean enableAudioCache()
	{
		return true;
	}

	@Range(min = 5, max = 500)
	@ConfigItem(
		keyName = "maxAudioCacheMb",
		name = "Max audio cache size (MB)",
		description = "Maximum local disk space for cached audio clips before automatic LRU cleanup (5 to 500 MB)",
		section = cacheSection,
		position = 2
	)
	default int maxAudioCacheMb()
	{
		return 100;
	}

	@Range(min = 500, max = 20000)
	@ConfigItem(
		keyName = "maxTranslationCacheEntries",
		name = "Max cached translations",
		description = "Maximum number of cached dialogue translations stored locally",
		section = cacheSection,
		position = 3
	)
	default int maxTranslationCacheEntries()
	{
		return 5000;
	}

	@Range(min = 2, max = 30)
	@ConfigItem(
		keyName = "networkTimeoutSeconds",
		name = "Provider timeout (seconds)",
		description = "Timeout for translation and TTS HTTP calls before falling back gracefully",
		section = cacheSection,
		position = 4
	)
	default int networkTimeoutSeconds()
	{
		return 8;
	}
}
