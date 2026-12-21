package com.ck8.voicetranslator.dialogue;

import com.ck8.voicetranslator.i18n.LanguageManager;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.DialogueSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.FontID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

/**
 * Replaces text directly inside the original OSRS dialogue parchment widgets on the RuneLite client thread.
 *
 * Uses the exact same official Widget.setText() mechanism approved in RuneLite Plugin Hub plugins
 * (such as Quest Voiceover and RuneLingual). Never advances dialogues or automates clicks.
 *
 * Layout Safeguards:
 * - Relies on OSRS's native pixel-accurate widget word-wrapping (NO manual <br> injection that causes double-wrapping!).
 * - Automatically scales font/line-height cleanly for longer translated lines (>155 chars) so text never
 *   overflows onto the NPC name header or "Click here to continue" footer, and restores original font on normal lines.
 * - Only mutates a widget if it is still visible and still shows the expected original English text.
 * - Registers every injected string so DialogueDetector never re-triggers on our own translation.
 * - Automatically skips non-Latin scripts (Japanese) where OSRS bitmap fonts lack glyphs.
 */
@Singleton
public class InGameDialogTranslator
{
	private static final int DIALOG_COMPACT_THRESHOLD = 155;
	private static final int DIALOG_TINY_THRESHOLD = 230;
	private static final int OPTION_COMPACT_THRESHOLD = 62;

	private final DialogueParser parser;
	private final Map<String, Long> injectedFingerprints = new ConcurrentHashMap<>();
	private final Map<Integer, WidgetTypography> originalTypography = new ConcurrentHashMap<>();

	@Inject
	public InGameDialogTranslator(DialogueParser parser)
	{
		this.parser = parser;
	}

	/**
	 * Returns true if the target language can be cleanly rendered by OSRS's native CP1252 bitmap font.
	 */
	public boolean supportsInGameFont(SupportedLanguage language)
	{
		return language != null && !language.usesNonLatinScript() && language != SupportedLanguage.EN;
	}

	/**
	 * Checks whether normalized text matches a translation we recently wrote into a game widget.
	 */
	public boolean wasRecentlyInjected(String normalizedText)
	{
		if (normalizedText == null || normalizedText.isEmpty())
		{
			return false;
		}
		long now = System.currentTimeMillis();
		if (injectedFingerprints.size() > 256)
		{
			injectedFingerprints.entrySet().removeIf(e -> now - e.getValue() > 60_000L);
		}
		String key = DialogueParser.sha256Hex(normalizedText.trim().toLowerCase());
		Long ts = injectedFingerprints.get(key);
		return ts != null && (now - ts) < 60_000L;
	}

	public void clearTracking()
	{
		injectedFingerprints.clear();
		originalTypography.clear();
	}

	/**
	 * Replaces the text of a standard dialogue widget (NPC, Player, Dual, Messagebox, Objectbox, Scroll, Clue).
	 * Must be called on the RuneLite client thread.
	 *
	 * @return true if the original in-game widget was updated
	 */
	public boolean applyToStandardDialog(
		Client client,
		DialogueSource source,
		String expectedOriginalNormalized,
		String translatedText,
		SupportedLanguage targetLang)
	{
		if (client == null || source == null || translatedText == null || translatedText.trim().isEmpty())
		{
			return false;
		}
		if (!supportsInGameFont(targetLang))
		{
			return false;
		}

		int componentId = resolvePrimaryComponentId(client, source);
		if (componentId < 0)
		{
			return false;
		}
		Widget widget = client.getWidget(componentId);
		if (widget == null || widget.isHidden())
		{
			return false;
		}

		String currentNorm = parser.normalize(widget.getText());
		if (expectedOriginalNormalized != null
			&& !expectedOriginalNormalized.isEmpty()
			&& !currentNorm.equals(expectedOriginalNormalized))
		{
			// Player already advanced to another line before async translation finished
			return false;
		}

		String safe = sanitizeForOsrsFont(translatedText);
		// Let OSRS's native pixel-width wrapper wrap lines cleanly without double <br> breaks!
		adjustDialogTypography(widget, componentId, safe.length(), source != DialogueSource.BOOK_OR_SCROLL);

		markInjected(parser.normalize(safe));
		widget.setText(safe);
		return true;
	}

	/**
	 * Replaces individual clickable option rows inside OSRS's native Chatmenu ("Select an option") parchment.
	 * Must be called on the RuneLite client thread.
	 */
	public boolean applyToDialogueOptions(
		Client client,
		Map<String, String> originalToTranslated,
		SupportedLanguage targetLang)
	{
		if (client == null || originalToTranslated == null || originalToTranslated.isEmpty())
		{
			return false;
		}
		if (!supportsInGameFont(targetLang))
		{
			return false;
		}

		Widget optionsParent = client.getWidget(InterfaceID.Chatmenu.OPTIONS);
		if (optionsParent == null || optionsParent.isHidden())
		{
			return false;
		}
		Widget[] children = optionsParent.getDynamicChildren();
		if (children == null || children.length == 0)
		{
			return false;
		}

		boolean updatedAny = false;
		List<String> resultingOptions = new ArrayList<>();

		for (Widget child : children)
		{
			if (child == null || child.isHidden() || child.getText() == null || child.getText().trim().isEmpty())
			{
				continue;
			}
			String rawNorm = parser.normalize(child.getText());
			if ("select an option".equalsIgnoreCase(rawNorm) || "choose an option".equalsIgnoreCase(rawNorm))
			{
				String localizedHeader = sanitizeForOsrsFont(LanguageManager.get(targetLang, "dialog.select_option"));
				markInjected(parser.normalize(localizedHeader));
				child.setText(localizedHeader);
				continue;
			}

			String translated = originalToTranslated.get(rawNorm);
			if (translated != null && !translated.trim().isEmpty())
			{
				String safe = sanitizeForOsrsFont(translated);
				if (safe.length() > OPTION_COMPACT_THRESHOLD)
				{
					child.setFontId(FontID.PLAIN_11);
				}
				child.setText(safe);
				resultingOptions.add(parser.normalize(safe));
				markInjected(parser.normalize(safe));
				updatedAny = true;
			}
			else
			{
				resultingOptions.add(rawNorm);
			}
		}

		if (updatedAny && !resultingOptions.isEmpty())
		{
			String combined = parser.formatDialogueOptions(resultingOptions);
			if (!combined.isEmpty())
			{
				markInjected(combined);
			}
		}
		return updatedAny;
	}

	private void adjustDialogTypography(Widget widget, int componentId, int textLength, boolean isBoundedChatbox)
	{
		if (!isBoundedChatbox)
		{
			return;
		}
		WidgetTypography orig = originalTypography.computeIfAbsent(componentId, id -> {
			int fontId = widget.getFontId();
			int lineHeight = widget.getLineHeight();
			return new WidgetTypography(fontId > 0 ? fontId : FontID.QUILL_8, lineHeight > 0 ? lineHeight : 16);
		});

		if (textLength > DIALOG_TINY_THRESHOLD)
		{
			widget.setFontId(FontID.PLAIN_11);
			widget.setLineHeight(12);
		}
		else if (textLength > DIALOG_COMPACT_THRESHOLD)
		{
			widget.setFontId(FontID.PLAIN_12);
			widget.setLineHeight(13);
		}
		else
		{
			widget.setFontId(orig.fontId);
			widget.setLineHeight(orig.lineHeight);
		}
	}

	private int resolvePrimaryComponentId(Client client, DialogueSource source)
	{
		switch (source)
		{
			case NPC_DIALOGUE:
				return InterfaceID.ChatLeft.TEXT;
			case PLAYER_DIALOGUE:
				return InterfaceID.ChatRight.TEXT;
			case DUAL_DIALOGUE:
				return InterfaceID.ChatBoth.TEXT;
			case MESSAGE_BOX:
				return InterfaceID.Messagebox.TEXT;
			case SPRITE_DIALOGUE:
				Widget single = client.getWidget(InterfaceID.Objectbox.TEXT);
				if (single != null && !single.isHidden())
				{
					return InterfaceID.Objectbox.TEXT;
				}
				return InterfaceID.ObjectboxDouble.TEXT;
			case BOOK_OR_SCROLL:
				Widget longScroll = client.getWidget(InterfaceID.Longscroll.SCROLL_TEXT);
				if (longScroll != null && !longScroll.isHidden())
				{
					return InterfaceID.Longscroll.SCROLL_TEXT;
				}
				Widget clue = client.getWidget(InterfaceID.TrailCluetext.TEXT);
				if (clue != null && !clue.isHidden())
				{
					return InterfaceID.TrailCluetext.TEXT;
				}
				return -1;
			default:
				return -1;
		}
	}

	private void markInjected(String normalizedText)
	{
		if (normalizedText == null || normalizedText.trim().isEmpty())
		{
			return;
		}
		String key = DialogueParser.sha256Hex(normalizedText.trim().toLowerCase());
		injectedFingerprints.put(key, System.currentTimeMillis());
	}

	/**
	 * Normalizes smart punctuation and removes line breaks so OSRS's native widget wrapper
	 * lays out lines cleanly without double-wrapping or vertical overflow.
	 */
	public static String sanitizeForOsrsFont(String text)
	{
		if (text == null)
		{
			return "";
		}
		return text
			.replaceAll("(?i)<br\\s*/?>", " ")
			.replace('\r', ' ')
			.replace('\n', ' ')
			.replace('\u2018', '\'')
			.replace('\u2019', '\'')
			.replace('\u201C', '"')
			.replace('\u201D', '"')
			.replace('\u2013', '-')
			.replace('\u2014', '-')
			.replace("\u2026", "...")
			.replace('\u00A0', ' ')
			.replaceAll("\\s+", " ")
			.trim();
	}

	private static final class WidgetTypography
	{
		final int fontId;
		final int lineHeight;

		WidgetTypography(int fontId, int lineHeight)
		{
			this.fontId = fontId;
			this.lineHeight = lineHeight;
		}
	}
}
