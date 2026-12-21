package com.ck8.voicetranslator.overlay;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.DialogueRecord;
import com.ck8.voicetranslator.model.SubtitleMode;
import com.ck8.voicetranslator.model.SubtitlePosition;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Optional in-game translated subtitle overlay using official RuneLite Overlay APIs.
 * Never mutates client dialogue widgets directly.
 *
 * Supports all 5 modes:
 * - AUDIO_ONLY (hidden)
 * - SUBTITLE_ONLY
 * - AUDIO_AND_SUBTITLE
 * - ORIGINAL_AND_TRANSLATED
 * - DISABLED (hidden)
 *
 * Automatically switches to system SansSerif font for non-Latin scripts (Japanese).
 */
@Singleton
public class SubtitleOverlay extends Overlay
{
	private static final int MAX_BOX_WIDTH = 470;
	private static final int PADDING_X = 12;
	private static final int PADDING_Y = 8;
	private static final int LINE_GAP = 3;

	private final VoiceTranslatorConfig config;

	private volatile DialogueRecord currentSubtitle;
	private volatile long expiresAtMillis;

	@Inject
	public SubtitleOverlay(VoiceTranslatorConfig config)
	{
		this.config = config;
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(Overlay.PRIORITY_HIGH);
		setMovable(true);
		applyConfiguredPosition();
	}

	public void applyConfiguredPosition()
	{
		SubtitlePosition pos = config != null && config.subtitlePosition() != null
			? config.subtitlePosition()
			: SubtitlePosition.ABOVE_CHATBOX;
		switch (pos)
		{
			case TOP_CENTER:
				setPosition(OverlayPosition.TOP_CENTER);
				break;
			case BOTTOM_LEFT:
				setPosition(OverlayPosition.BOTTOM_LEFT);
				break;
			case ABOVE_CHATBOX:
			default:
				setPosition(OverlayPosition.ABOVE_CHATBOX_RIGHT);
				break;
		}
	}

	public void showSubtitle(DialogueRecord record)
	{
		if (record == null)
		{
			return;
		}
		int seconds = config != null ? Math.max(3, config.subtitleDurationSeconds()) : 10;
		this.currentSubtitle = record;
		this.expiresAtMillis = System.currentTimeMillis() + (seconds * 1000L);
	}

	public void clear()
	{
		this.currentSubtitle = null;
		this.expiresAtMillis = 0L;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (config == null)
		{
			return null;
		}
		SubtitleMode mode = config.subtitleMode();
		if (mode == null || !mode.isSubtitleEnabled())
		{
			return null;
		}
		DialogueRecord record = currentSubtitle;
		if (record == null || System.currentTimeMillis() > expiresAtMillis)
		{
			return null;
		}

		SupportedLanguage lang = record.getTargetLanguage() != null ? record.getTargetLanguage() : config.language();
		int fontSize = Math.max(10, Math.min(26, config.subtitleFontSize()));
		Font speakerFont = buildFont(lang, Font.BOLD, fontSize);
		Font bodyFont = buildFont(lang, Font.PLAIN, fontSize);
		Font originalFont = buildFont(SupportedLanguage.EN, Font.ITALIC, Math.max(10, fontSize - 2));

		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		int contentWidth = MAX_BOX_WIDTH - (PADDING_X * 2);

		graphics.setFont(bodyFont);
		FontMetrics bodyFm = graphics.getFontMetrics();
		List<String> translatedLines = wrapText(record.getTranslatedText(), bodyFm, contentWidth);

		List<String> originalLines = new ArrayList<>();
		FontMetrics origFm = null;
		if (mode.showsOriginalText()
			&& record.getOriginalText() != null
			&& !record.getOriginalText().equals(record.getTranslatedText()))
		{
			graphics.setFont(originalFont);
			origFm = graphics.getFontMetrics();
			originalLines = wrapText(record.getOriginalText(), origFm, contentWidth);
		}

		graphics.setFont(speakerFont);
		FontMetrics speakerFm = graphics.getFontMetrics();
		String speakerLine = (record.getSpeakerName() != null ? record.getSpeakerName() : "NPC")
			+ "  [" + (lang != null ? lang.name().replace('_', '-') : "EN") + "]";

		int maxLineWidth = speakerFm.stringWidth(speakerLine);
		for (String l : translatedLines)
		{
			maxLineWidth = Math.max(maxLineWidth, bodyFm.stringWidth(l));
		}
		if (origFm != null)
		{
			for (String l : originalLines)
			{
				maxLineWidth = Math.max(maxLineWidth, origFm.stringWidth(l));
			}
		}

		int boxWidth = Math.min(MAX_BOX_WIDTH, Math.max(200, maxLineWidth + (PADDING_X * 2)));
		int boxHeight = (PADDING_Y * 2) + speakerFm.getHeight() + 4;
		boxHeight += translatedLines.size() * (bodyFm.getHeight() + LINE_GAP);
		if (!originalLines.isEmpty() && origFm != null)
		{
			boxHeight += 4 + (originalLines.size() * (origFm.getHeight() + LINE_GAP));
		}

		Color bg = config.subtitleBackgroundColor() != null
			? config.subtitleBackgroundColor()
			: new Color(16, 20, 26, 205);
		Color speakerColor = config.subtitleSpeakerColor() != null
			? config.subtitleSpeakerColor()
			: new Color(0, 215, 230);
		Color textColor = config.subtitleTextColor() != null
			? config.subtitleTextColor()
			: new Color(255, 250, 230);

		graphics.setColor(bg);
		graphics.fillRoundRect(0, 0, boxWidth, boxHeight, 10, 10);

		graphics.setColor(new Color(0, 200, 215, Math.min(255, Math.max(90, bg.getAlpha()))));
		graphics.drawRoundRect(0, 0, boxWidth - 1, boxHeight - 1, 10, 10);

		int y = PADDING_Y + speakerFm.getAscent();
		graphics.setFont(speakerFont);
		drawShadowedString(graphics, speakerLine, PADDING_X, y, speakerColor);
		y += speakerFm.getDescent() + 6;

		graphics.setFont(bodyFont);
		for (String line : translatedLines)
		{
			y += bodyFm.getAscent();
			drawShadowedString(graphics, line, PADDING_X, y, textColor);
			y += bodyFm.getDescent() + LINE_GAP;
		}

		if (!originalLines.isEmpty() && origFm != null)
		{
			y += 3;
			graphics.setFont(originalFont);
			Color muted = new Color(185, 195, 205);
			for (String line : originalLines)
			{
				y += origFm.getAscent();
				drawShadowedString(graphics, line, PADDING_X, y, muted);
				y += origFm.getDescent() + LINE_GAP;
			}
		}

		return new Dimension(boxWidth, boxHeight);
	}

	private void drawShadowedString(Graphics2D g, String text, int x, int y, Color color)
	{
		g.setColor(new Color(0, 0, 0, 190));
		g.drawString(text, x + 1, y + 1);
		g.setColor(color);
		g.drawString(text, x, y);
	}

	private Font buildFont(SupportedLanguage lang, int style, int size)
	{
		if (lang != null && lang.usesNonLatinScript())
		{
			return new Font(Font.SANS_SERIF, style, size);
		}
		Font base = style == Font.BOLD ? FontManager.getRunescapeBoldFont() : FontManager.getRunescapeFont();
		return base != null ? base.deriveFont(style, (float) size) : new Font(Font.SANS_SERIF, style, size);
	}

	static List<String> wrapText(String text, FontMetrics fm, int maxWidth)
	{
		List<String> lines = new ArrayList<>();
		if (text == null || text.trim().isEmpty())
		{
			return lines;
		}
		String trimmed = text.trim();
		// Support languages without spaces (e.g. Japanese) as well as space-delimited words
		if (!trimmed.contains(" "))
		{
			StringBuilder current = new StringBuilder();
			for (int i = 0; i < trimmed.length(); i++)
			{
				char c = trimmed.charAt(i);
				if (current.length() > 0 && fm.stringWidth(current.toString() + c) > maxWidth)
				{
					lines.add(current.toString());
					current.setLength(0);
				}
				current.append(c);
			}
			if (current.length() > 0)
			{
				lines.add(current.toString());
			}
			return lines;
		}

		String[] words = trimmed.split("\\s+");
		StringBuilder current = new StringBuilder();
		for (String word : words)
		{
			String candidate = current.length() == 0 ? word : current + " " + word;
			if (current.length() > 0 && fm.stringWidth(candidate) > maxWidth)
			{
				lines.add(current.toString());
				current.setLength(0);
				current.append(word);
			}
			else
			{
				current.setLength(0);
				current.append(candidate);
			}
		}
		if (current.length() > 0)
		{
			lines.add(current.toString());
		}
		return lines;
	}
}
