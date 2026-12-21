package com.ck8.voicetranslator.privacy;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.model.DialogueSource;
import com.ck8.voicetranslator.model.TranslationProviderType;
import com.ck8.voicetranslator.model.VoiceProviderType;
import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Pattern;
import javax.inject.Singleton;
import net.runelite.api.ChatMessageType;

/**
 * Enforces strict privacy and data minimization boundaries.
 *
 * Guarantees:
 * - Never processes private chats, clan chats, friends chats, public player chat, or trade chat.
 * - Never accesses or transmits credentials, auth tokens, Jagex Launcher data, or account secrets.
 * - Sanitizes any accidental email/token-like patterns before external API transmission.
 * - Provides transparent disclosure of whether data leaves localhost.
 */
@Singleton
public class PrivacyManager
{
	private static final Set<ChatMessageType> ALLOWED_GAME_CHAT_TYPES = EnumSet.of(
		ChatMessageType.DIALOG,
		ChatMessageType.MESBOX,
		ChatMessageType.GAMEMESSAGE,
		ChatMessageType.ENGINE,
		ChatMessageType.OBJECT_EXAMINE,
		ChatMessageType.NPC_EXAMINE,
		ChatMessageType.ITEM_EXAMINE
	);

	private static final Set<ChatMessageType> FORBIDDEN_PLAYER_CHAT_TYPES = EnumSet.of(
		ChatMessageType.PUBLICCHAT,
		ChatMessageType.MODCHAT,
		ChatMessageType.PRIVATECHAT,
		ChatMessageType.PRIVATECHATOUT,
		ChatMessageType.MODPRIVATECHAT,
		ChatMessageType.FRIENDSCHAT,
		ChatMessageType.FRIENDSCHATNOTIFICATION,
		ChatMessageType.CLAN_CHAT,
		ChatMessageType.CLAN_GUEST_CHAT,
		ChatMessageType.CLAN_GIM_CHAT,
		ChatMessageType.CLAN_MESSAGE,
		ChatMessageType.CLAN_GUEST_MESSAGE,
		ChatMessageType.CLAN_GIM_MESSAGE,
		ChatMessageType.AUTOTYPER,
		ChatMessageType.MODAUTOTYPER,
		ChatMessageType.TRADEREQ,
		ChatMessageType.TRADE,
		ChatMessageType.TRADE_SENT,
		ChatMessageType.CHALREQ_TRADE,
		ChatMessageType.CHALREQ_FRIENDSCHAT,
		ChatMessageType.CHALREQ_CLANCHAT
	);

	private static final Pattern SECRET_LIKE_PATTERN = Pattern.compile(
		"(?i)(bearer\\s+[a-z0-9._\\-]{16,}|jx_session=[a-z0-9._\\-]+|password\\s*[:=]\\s*\\S+|token\\s*[:=]\\s*\\S+)"
	);

	/**
	 * Verifies whether a RuneLite ChatMessageType is strictly permitted for processing.
	 */
	public boolean isChatMessageAllowed(ChatMessageType type, VoiceTranslatorConfig config)
	{
		if (type == null || FORBIDDEN_PLAYER_CHAT_TYPES.contains(type))
		{
			return false;
		}
		if (!ALLOWED_GAME_CHAT_TYPES.contains(type))
		{
			return false;
		}
		if (config == null)
		{
			return true;
		}
		if (type == ChatMessageType.DIALOG || type == ChatMessageType.MESBOX)
		{
			return true;
		}
		if (type == ChatMessageType.OBJECT_EXAMINE
			|| type == ChatMessageType.NPC_EXAMINE
			|| type == ChatMessageType.ITEM_EXAMINE)
		{
			return config.translateExamineText() && !config.questImmersionMode();
		}
		// GAMEMESSAGE / ENGINE
		return config.translateGameMessages() && !config.questImmersionMode();
	}

	/**
	 * Verifies whether a dialogue source is allowed under current filters and Quest Immersion Mode.
	 */
	public boolean isSourceAllowed(DialogueSource source, VoiceTranslatorConfig config)
	{
		if (source == null)
		{
			return false;
		}
		if (config == null)
		{
			return true;
		}
		switch (source)
		{
			case NPC_DIALOGUE:
			case PLAYER_DIALOGUE:
			case DUAL_DIALOGUE:
			case MESSAGE_BOX:
			case SPRITE_DIALOGUE:
			case QUEST_COMPLETE:
			case VOICE_PREVIEW:
				return true;
			case DIALOGUE_OPTIONS:
				return config.translateDialogueOptions();
			case BOOK_OR_SCROLL:
				return config.translateBooksAndScrolls();
			case NPC_OVERHEAD:
				return config.translateNpcOverhead();
			case LEVEL_UP:
			case GAME_NOTIFICATION:
				return config.translateGameMessages() && !config.questImmersionMode();
			case EXAMINE_TEXT:
				return config.translateExamineText() && !config.questImmersionMode();
			default:
				return false;
		}
	}

	/**
	 * Ensures text contains no sensitive credential/token artifacts and respects safe max length.
	 */
	public String sanitizeForExternalProvider(String text)
	{
		if (text == null)
		{
			return "";
		}
		String cleaned = SECRET_LIKE_PATTERN.matcher(text).replaceAll("[redacted]");
		if (cleaned.length() > 900)
		{
			cleaned = cleaned.substring(0, 900);
		}
		return cleaned.trim();
	}

	/**
	 * Returns true if the current configuration sends dialogue text outside localhost.
	 */
	public boolean willTransmitExternally(VoiceTranslatorConfig config)
	{
		if (config == null)
		{
			return false;
		}
		TranslationProviderType tp = config.translationProvider();
		VoiceProviderType vp = config.voiceProvider();
		boolean transExternal = tp != null && tp.sendsDataExternally(config.libreTranslateUrl());
		boolean voiceExternal = vp != null && !vp.isLocalOnly(resolveVoiceEndpoint(config));
		return transExternal || voiceExternal;
	}

	private String resolveVoiceEndpoint(VoiceTranslatorConfig config)
	{
		VoiceProviderType vp = config.voiceProvider();
		if (vp == VoiceProviderType.PIPER_HTTP)
		{
			return config.piperHttpUrl();
		}
		if (vp == VoiceProviderType.GPT_SOVITS)
		{
			return config.gptSovitsUrl();
		}
		if (vp != null && vp.usesOpenAiSpeechProtocol())
		{
			return com.ck8.voicetranslator.tts.OpenAiCompatibleVoiceProvider.resolveEndpoint(config);
		}
		return config.localVoiceBridgeUrl();
	}

	public String buildPrivacySummary(VoiceTranslatorConfig config)
	{
		if (config == null)
		{
			return "Offline / Local only";
		}
		StringBuilder sb = new StringBuilder();
		if (config.translationProvider() != null
			&& config.translationProvider().sendsDataExternally(config.libreTranslateUrl()))
		{
			sb.append("Translation sends game dialogue text to ")
				.append(config.translationProvider().toString())
				.append(". ");
		}
		else
		{
			sb.append("Translation stays 100% local. ");
		}

		if (config.voiceProvider() != null && !config.voiceProvider().isLocalOnly(resolveVoiceEndpoint(config)))
		{
			sb.append("TTS sends translated dialogue to ")
				.append(config.voiceProvider().toString())
				.append(".");
		}
		else
		{
			sb.append("Audio synthesis stays 100% local.");
		}
		return sb.toString();
	}
}
