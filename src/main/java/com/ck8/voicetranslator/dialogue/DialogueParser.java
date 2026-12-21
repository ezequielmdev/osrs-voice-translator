package com.ck8.voicetranslator.dialogue;

import com.ck8.voicetranslator.model.DialogueSource;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import javax.inject.Singleton;
import net.runelite.client.util.Text;

/**
 * Cleans, normalizes, classifies, and fingerprints raw OSRS dialogue text.
 */
@Singleton
public class DialogueParser
{
	private static final Pattern BR_TAG = Pattern.compile("(?i)<br\\s*/?>");
	private static final Pattern OSRS_TAG = Pattern.compile("<[^>]+>");
	private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");
	private static final Pattern NUMERIC_OR_PUNCT_ONLY = Pattern.compile("^[\\d\\s\\p{Punct}]+$");

	private static final Set<String> IGNORED_PROMPTS = new HashSet<>(Arrays.asList(
		"click here to continue",
		"please wait...",
		"please wait",
		"select an option",
		"choose an option",
		"continue",
		"ok",
		"cancel"
	));

	private static final List<String> REPETITIVE_SKILLING_PREFIXES = Arrays.asList(
		"you swing your ",
		"you get some ",
		"you catch a ",
		"you catch some ",
		"you manage to mine ",
		"you attempt to ",
		"you fail to ",
		"your inventory is too full",
		"nothing interesting happens.",
		"you eat the ",
		"you drink some of your ",
		"you bury the bones.",
		"you light the ",
		"you add a ",
		"you clean the "
	);

	/**
	 * Strips RuneScape markup tags, decodes entities, joins line breaks cleanly, and trims whitespace.
	 */
	public String normalize(String raw)
	{
		if (raw == null || raw.isEmpty())
		{
			return "";
		}
		String s = BR_TAG.matcher(raw).replaceAll(" ");
		s = s.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
		s = Text.removeTags(s);
		s = OSRS_TAG.matcher(s).replaceAll("");
		s = s.replace('\u00A0', ' ');
		s = MULTI_SPACE.matcher(s).replaceAll(" ").trim();
		return s;
	}

	/**
	 * Formats multiple dialogue choice options into a single readable spoken/translated block.
	 */
	public String formatDialogueOptions(List<String> rawOptions)
	{
		if (rawOptions == null || rawOptions.isEmpty())
		{
			return "";
		}
		StringBuilder sb = new StringBuilder();
		int idx = 1;
		for (String opt : rawOptions)
		{
			String norm = normalize(opt);
			if (norm.isEmpty() || isIgnoredUiPrompt(norm))
			{
				continue;
			}
			if (sb.length() > 0)
			{
				sb.append(" | ");
			}
			sb.append(idx++).append(". ").append(norm);
		}
		return sb.toString();
	}

	/**
	 * Returns true if the normalized text is meaningful dialogue worth translating/speaking.
	 */
	public boolean isSpeakable(String normalized, DialogueSource source)
	{
		if (normalized == null)
		{
			return false;
		}
		String trimmed = normalized.trim();
		if (trimmed.length() < 2)
		{
			return false;
		}
		if (NUMERIC_OR_PUNCT_ONLY.matcher(trimmed).matches())
		{
			return false;
		}
		if (isIgnoredUiPrompt(trimmed))
		{
			return false;
		}
		if (source == DialogueSource.GAME_NOTIFICATION && isRepetitiveSkillingNoise(trimmed))
		{
			return false;
		}
		return true;
	}

	public boolean isIgnoredUiPrompt(String normalized)
	{
		if (normalized == null)
		{
			return true;
		}
		return IGNORED_PROMPTS.contains(normalized.trim().toLowerCase(Locale.ROOT));
	}

	public boolean isRepetitiveSkillingNoise(String normalized)
	{
		if (normalized == null)
		{
			return true;
		}
		String lower = normalized.trim().toLowerCase(Locale.ROOT);
		for (String prefix : REPETITIVE_SKILLING_PREFIXES)
		{
			if (lower.startsWith(prefix))
			{
				return true;
			}
		}
		return false;
	}

	public boolean isQuestRelevantSource(DialogueSource source)
	{
		return source == DialogueSource.NPC_DIALOGUE
			|| source == DialogueSource.PLAYER_DIALOGUE
			|| source == DialogueSource.DUAL_DIALOGUE
			|| source == DialogueSource.MESSAGE_BOX
			|| source == DialogueSource.SPRITE_DIALOGUE
			|| source == DialogueSource.BOOK_OR_SCROLL
			|| source == DialogueSource.QUEST_COMPLETE
			|| source == DialogueSource.DIALOGUE_OPTIONS
			|| source == DialogueSource.NPC_OVERHEAD;
	}

	/**
	 * Produces a deterministic deduplication key for a speaker + source + normalized text.
	 */
	public String fingerprint(DialogueSource source, String speakerName, String normalizedText)
	{
		String payload = (source != null ? source.name() : "")
			+ "|" + (speakerName != null ? speakerName.trim().toLowerCase(Locale.ROOT) : "")
			+ "|" + (normalizedText != null ? normalizedText.trim().toLowerCase(Locale.ROOT) : "");
		return sha256Hex(payload).substring(0, 24);
	}

	public static String sha256Hex(String input)
	{
		try
		{
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest((input != null ? input : "").getBytes(StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder(hash.length * 2);
			for (byte b : hash)
			{
				hex.append(String.format("%02x", b));
			}
			return hex.toString();
		}
		catch (NoSuchAlgorithmException e)
		{
			return Integer.toHexString(input != null ? input.hashCode() : 0);
		}
	}
}
