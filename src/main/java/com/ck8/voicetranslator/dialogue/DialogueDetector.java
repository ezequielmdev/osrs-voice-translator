package com.ck8.voicetranslator.dialogue;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.model.DialogueEvent;
import com.ck8.voicetranslator.model.DialogueSource;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.privacy.PrivacyManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.OverheadTextChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;

/**
 * Generic, future-proof OSRS dialogue detector using exclusively official RuneLite APIs.
 *
 * Covers:
 * - NPC dialogues (ChatLeft)
 * - Player dialogues (ChatRight)
 * - Dual-speaker dialogues (ChatBoth)
 * - Dialogue choice options (Chatmenu)
 * - Narrative message boxes & cutscene captions (Messagebox)
 * - Item / Object / Sprite interaction dialogues (Objectbox & ObjectboxDouble)
 * - Quest completion scrolls (Questscroll)
 * - Level-up announcements (LevelupDisplay)
 * - Books, quest letters, long lore scrolls, and clue scrolls (Book, Letterscroll, Longscroll, TrailCluetext)
 * - NPC & Boss overhead speech in quests, raids, and cutscenes (OverheadTextChanged for NPC actors only)
 * - Selected game notifications & examines (ChatMessage, strictly filtered by PrivacyManager)
 *
 * Never mutates client widgets, never advances dialogues, and never relies on a manual quest list.
 */
@Singleton
public class DialogueDetector
{
	private static final long DEDUP_WINDOW_MS = 3500L;

	private final DialogueParser parser;
	private final SpeakerResolver speakerResolver;
	private final PrivacyManager privacyManager;
	private final InGameDialogTranslator inGameDialogTranslator;

	private final Map<String, Long> recentFingerprints = new ConcurrentHashMap<>();
	private final Map<String, Long> recentNormalizedTexts = new ConcurrentHashMap<>();
	private volatile String lastActiveWidgetFingerprint = "";
	private volatile boolean dialogCurrentlyOpen = false;

	public DialogueDetector(
		DialogueParser parser,
		SpeakerResolver speakerResolver,
		PrivacyManager privacyManager)
	{
		this(parser, speakerResolver, privacyManager, new InGameDialogTranslator(parser));
	}

	@Inject
	public DialogueDetector(
		DialogueParser parser,
		SpeakerResolver speakerResolver,
		PrivacyManager privacyManager,
		InGameDialogTranslator inGameDialogTranslator)
	{
		this.parser = parser;
		this.speakerResolver = speakerResolver;
		this.privacyManager = privacyManager;
		this.inGameDialogTranslator = inGameDialogTranslator;
	}

	/**
	 * Polls active OSRS dialogue/book/scroll widgets safely on the RuneLite client thread.
	 * Returns a new DialogueEvent only when fresh text appears (preventing tick/widget-redraw spam).
	 */
	public Optional<DialogueEvent> pollActiveWidgets(Client client, VoiceTranslatorConfig config)
	{
		if (client == null || config == null)
		{
			return Optional.empty();
		}

		// 1. NPC Dialogue (ChatLeft)
		Widget npcText = getVisibleWidget(client, InterfaceID.ChatLeft.TEXT);
		if (npcText != null)
		{
			Widget npcNameW = getVisibleWidget(client, InterfaceID.ChatLeft.NAME);
			Widget npcHead = getVisibleWidget(client, InterfaceID.ChatLeft.HEAD);
			String speaker = npcNameW != null ? parser.normalize(npcNameW.getText()) : "";
			int npcModelId = npcHead != null ? npcHead.getModelId() : -1;
			return buildWidgetEvent(DialogueSource.NPC_DIALOGUE, speaker, npcModelId, npcText.getText(), client, config);
		}

		// 2. Player Dialogue (ChatRight)
		Widget playerText = getVisibleWidget(client, InterfaceID.ChatRight.TEXT);
		if (playerText != null)
		{
			Widget playerNameW = getVisibleWidget(client, InterfaceID.ChatRight.NAME);
			String speaker = playerNameW != null ? parser.normalize(playerNameW.getText()) : getLocalPlayerName(client);
			return buildWidgetEvent(DialogueSource.PLAYER_DIALOGUE, speaker, -1, playerText.getText(), client, config);
		}

		// 3. Dual-character Dialogue (ChatBoth)
		Widget bothText = getVisibleWidget(client, InterfaceID.ChatBoth.TEXT);
		if (bothText != null)
		{
			Widget bothNames = getVisibleWidget(client, InterfaceID.ChatBoth.NAMES);
			String speaker = bothNames != null ? parser.normalize(bothNames.getText()) : "";
			return buildWidgetEvent(DialogueSource.DUAL_DIALOGUE, speaker, -1, bothText.getText(), client, config);
		}

		// 4. Narrative Messagebox / Cutscene / Tutorial box
		Widget msgBox = getVisibleWidget(client, InterfaceID.Messagebox.TEXT);
		if (msgBox != null)
		{
			return buildWidgetEvent(DialogueSource.MESSAGE_BOX, "Narrator", -1, msgBox.getText(), client, config);
		}

		// 5. Sprite / Item / Object Dialogue
		Widget spriteText = getVisibleWidget(client, InterfaceID.Objectbox.TEXT);
		if (spriteText != null)
		{
			return buildWidgetEvent(DialogueSource.SPRITE_DIALOGUE, "Narrator", -1, spriteText.getText(), client, config);
		}
		Widget doubleSpriteText = getVisibleWidget(client, InterfaceID.ObjectboxDouble.TEXT);
		if (doubleSpriteText != null)
		{
			return buildWidgetEvent(DialogueSource.SPRITE_DIALOGUE, "Narrator", -1, doubleSpriteText.getText(), client, config);
		}

		// 6. Dialogue Options (Chatmenu)
		Widget optionsParent = getVisibleWidget(client, InterfaceID.Chatmenu.OPTIONS);
		if (optionsParent != null && privacyManager.isSourceAllowed(DialogueSource.DIALOGUE_OPTIONS, config))
		{
			Widget[] children = optionsParent.getDynamicChildren();
			if (children != null && children.length > 0)
			{
				List<String> optionTexts = new ArrayList<>();
				for (Widget child : children)
				{
					if (child != null && !child.isHidden() && child.getText() != null && !child.getText().isEmpty())
					{
						String normOpt = parser.normalize(child.getText());
						if (!normOpt.isEmpty() && !parser.isIgnoredUiPrompt(normOpt)
							&& !inGameDialogTranslator.wasRecentlyInjected(normOpt))
						{
							optionTexts.add(normOpt);
						}
					}
				}
				String formatted = parser.formatDialogueOptions(optionTexts);
				if (!formatted.isEmpty())
				{
					return buildWidgetEvent(DialogueSource.DIALOGUE_OPTIONS, "Options", -1, formatted, optionTexts, client, config);
				}
			}
		}

		// 7. Quest Complete Scroll
		Widget questTitle = getVisibleWidget(client, InterfaceID.Questscroll.QUEST_TITLE);
		if (questTitle != null)
		{
			Widget congrats = getVisibleWidget(client, InterfaceID.Questscroll.CONGRATULATIONS);
			String combined = (congrats != null ? congrats.getText() + " " : "") + questTitle.getText();
			return buildWidgetEvent(DialogueSource.QUEST_COMPLETE, "Narrator", -1, combined, client, config);
		}

		// 8. Level-Up Display
		Widget lvl1 = getVisibleWidget(client, InterfaceID.LevelupDisplay.TEXT1);
		if (lvl1 != null && privacyManager.isSourceAllowed(DialogueSource.LEVEL_UP, config))
		{
			Widget lvl2 = getVisibleWidget(client, InterfaceID.LevelupDisplay.TEXT2);
			String combined = lvl1.getText() + (lvl2 != null && lvl2.getText() != null ? " " + lvl2.getText() : "");
			return buildWidgetEvent(DialogueSource.LEVEL_UP, "Narrator", -1, combined, client, config);
		}

		// 9. Books, Letters, Scrolls, Clue Scrolls (generic coverage!)
		if (privacyManager.isSourceAllowed(DialogueSource.BOOK_OR_SCROLL, config))
		{
			Optional<DialogueEvent> bookEvent = pollBooksAndScrolls(client, config);
			if (bookEvent.isPresent())
			{
				return bookEvent;
			}
		}

		// No dialogue widget currently visible
		dialogCurrentlyOpen = false;
		lastActiveWidgetFingerprint = "";
		return Optional.empty();
	}

	private Optional<DialogueEvent> pollBooksAndScrolls(Client client, VoiceTranslatorConfig config)
	{
		// Open Book (left + right pages)
		Widget bookContent = getVisibleWidget(client, InterfaceID.Book.CONTENT);
		if (bookContent != null)
		{
			Widget title = getVisibleWidget(client, InterfaceID.Book.TITLE);
			StringBuilder sb = new StringBuilder();
			if (title != null && title.getText() != null)
			{
				sb.append(title.getText()).append(". ");
			}
			appendWidgetRange(client, sb, InterfaceID.Book.PAGE_LEFT_TEXT_1, InterfaceID.Book.PAGE_LEFT_TEXT_15);
			appendWidgetRange(client, sb, InterfaceID.Book.PAGE_RIGHT_TEXT_1, InterfaceID.Book.PAGE_RIGHT_TEXT_15);
			String text = sb.toString().trim();
			if (!text.isEmpty())
			{
				return buildWidgetEvent(DialogueSource.BOOK_OR_SCROLL, "Book", -1, text, client, config);
			}
		}

		// Long Scroll
		Widget longScrollText = getVisibleWidget(client, InterfaceID.Longscroll.SCROLL_TEXT);
		if (longScrollText != null && longScrollText.getText() != null && !longScrollText.getText().isEmpty())
		{
			Widget title = getVisibleWidget(client, InterfaceID.Longscroll.SCROLL_TITLE);
			String combined = (title != null && title.getText() != null ? title.getText() + ". " : "") + longScrollText.getText();
			return buildWidgetEvent(DialogueSource.BOOK_OR_SCROLL, "Scroll", -1, combined, client, config);
		}

		// Letter Scroll
		Widget letterContainer = getVisibleWidget(client, InterfaceID.Letterscroll.TEXTCONTAINER);
		if (letterContainer != null)
		{
			StringBuilder sb = new StringBuilder();
			Widget title = getVisibleWidget(client, InterfaceID.Letterscroll.LJ_TITLE);
			if (title != null && title.getText() != null)
			{
				sb.append(title.getText()).append(". ");
			}
			appendWidgetRange(client, sb, InterfaceID.Letterscroll.LJ1, InterfaceID.Letterscroll.LJ30);
			String text = sb.toString().trim();
			if (!text.isEmpty())
			{
				return buildWidgetEvent(DialogueSource.BOOK_OR_SCROLL, "Letter", -1, text, client, config);
			}
		}

		// Clue Scroll text
		Widget clueText = getVisibleWidget(client, InterfaceID.TrailCluetext.TEXT);
		if (clueText != null && clueText.getText() != null && !clueText.getText().isEmpty())
		{
			return buildWidgetEvent(DialogueSource.BOOK_OR_SCROLL, "Clue Scroll", -1, clueText.getText(), client, config);
		}

		return Optional.empty();
	}

	private void appendWidgetRange(Client client, StringBuilder sb, int startComponentId, int endComponentId)
	{
		for (int id = startComponentId; id <= endComponentId; id++)
		{
			Widget w = client.getWidget(id);
			if (w != null && !w.isHidden() && w.getText() != null && !w.getText().trim().isEmpty())
			{
				sb.append(w.getText().trim()).append(' ');
			}
		}
	}

	/**
	 * Processes RuneLite ChatMessage events (strictly gated through PrivacyManager).
	 */
	public Optional<DialogueEvent> onChatMessage(ChatMessage event, Client client, VoiceTranslatorConfig config)
	{
		if (event == null || config == null)
		{
			return Optional.empty();
		}
		ChatMessageType type = event.getType();
		if (!privacyManager.isChatMessageAllowed(type, config))
		{
			return Optional.empty();
		}

		DialogueSource source;
		if (type == ChatMessageType.DIALOG || type == ChatMessageType.MESBOX)
		{
			// OSRS emits DIALOG/MESBOX chat events in parallel with ChatLeft/ChatRight/Messagebox widgets.
			// Widget polling already captures these with exact speaker names, NPC IDs, and in-game replacement.
			// Skipping DIALOG/MESBOX here eliminates double-triggering & audio stuttering at dialogue start.
			return Optional.empty();
		}
		else if (type == ChatMessageType.OBJECT_EXAMINE
			|| type == ChatMessageType.NPC_EXAMINE
			|| type == ChatMessageType.ITEM_EXAMINE)
		{
			source = DialogueSource.EXAMINE_TEXT;
		}
		else
		{
			source = DialogueSource.GAME_NOTIFICATION;
		}

		String rawMessage = event.getMessage();
		return buildEvent(source, "", -1, rawMessage, client, config, false);
	}

	/**
	 * Processes NPC/Boss overhead speech (e.g., raid callouts, boss taunts, quest cutscenes).
	 * Strictly ignores Player actors to protect player chat privacy.
	 * Also respects ambient NPC chatter suppression and active dialogue anti-mixing rules.
	 */
	public Optional<DialogueEvent> onOverheadTextChanged(OverheadTextChanged event, Client client, VoiceTranslatorConfig config)
	{
		if (event == null || config == null)
		{
			return Optional.empty();
		}
		if (!privacyManager.isSourceAllowed(DialogueSource.NPC_OVERHEAD, config))
		{
			return Optional.empty();
		}
		if (config.ignoreOverheadDuringDialog() && dialogCurrentlyOpen)
		{
			return Optional.empty();
		}
		Actor actor = event.getActor();
		if (!(actor instanceof NPC))
		{
			// Strictly ignore Players (privacy rule)
			return Optional.empty();
		}
		NPC npc = (NPC) actor;
		String npcName = npc.getName() != null ? parser.normalize(npc.getName()) : "NPC";
		if (config.ignoreAmbientNpcChatter())
		{
			VoiceArchetype resolved = speakerResolver.resolveArchetype(DialogueSource.NPC_OVERHEAD, npcName);
			if (resolved != VoiceArchetype.BOSS)
			{
				return Optional.empty();
			}
		}
		return buildEvent(DialogueSource.NPC_OVERHEAD, npcName, npc.getId(), event.getOverheadText(), client, config, false);
	}

	private Optional<DialogueEvent> buildWidgetEvent(
		DialogueSource source,
		String rawSpeaker,
		int npcId,
		String rawText,
		Client client,
		VoiceTranslatorConfig config)
	{
		return buildWidgetEvent(source, rawSpeaker, npcId, rawText, java.util.Collections.emptyList(), client, config);
	}

	private Optional<DialogueEvent> buildWidgetEvent(
		DialogueSource source,
		String rawSpeaker,
		int npcId,
		String rawText,
		List<String> optionLines,
		Client client,
		VoiceTranslatorConfig config)
	{
		dialogCurrentlyOpen = true;
		return buildEvent(source, rawSpeaker, npcId, rawText, optionLines, client, config, true);
	}

	private Optional<DialogueEvent> buildEvent(
		DialogueSource source,
		String rawSpeaker,
		int npcId,
		String rawText,
		Client client,
		VoiceTranslatorConfig config,
		boolean isWidgetSource)
	{
		return buildEvent(source, rawSpeaker, npcId, rawText, java.util.Collections.emptyList(), client, config, isWidgetSource);
	}

	private Optional<DialogueEvent> buildEvent(
		DialogueSource source,
		String rawSpeaker,
		int npcId,
		String rawText,
		List<String> optionLines,
		Client client,
		VoiceTranslatorConfig config,
		boolean isWidgetSource)
	{
		if (!privacyManager.isSourceAllowed(source, config))
		{
			return Optional.empty();
		}
		String normalized = parser.normalize(rawText);
		if (!parser.isSpeakable(normalized, source))
		{
			return Optional.empty();
		}
		if (isWidgetSource && inGameDialogTranslator != null && inGameDialogTranslator.wasRecentlyInjected(normalized))
		{
			return Optional.empty();
		}

		String speaker = speakerResolver.resolveSpeakerName(source, rawSpeaker, getLocalPlayerName(client));
		String fp = parser.fingerprint(source, speaker, normalized);

		if (isWidgetSource)
		{
			if (fp.equals(lastActiveWidgetFingerprint))
			{
				return Optional.empty();
			}
			lastActiveWidgetFingerprint = fp;
		}

		long now = System.currentTimeMillis();
		if (isDuplicateWithinWindow(fp, normalized, now))
		{
			return Optional.empty();
		}

		VoiceArchetype archetype = speakerResolver.resolveArchetype(source, speaker);
		boolean questRelevant = parser.isQuestRelevantSource(source);

		DialogueEvent dialogueEvent = new DialogueEvent(
			fp,
			source,
			speaker,
			npcId,
			archetype,
			rawText != null ? rawText : "",
			normalized,
			now,
			questRelevant,
			optionLines
		);
		return Optional.of(dialogueEvent);
	}

	public boolean isDialogCurrentlyOpen()
	{
		return dialogCurrentlyOpen;
	}

	public void resetSession()
	{
		recentFingerprints.clear();
		recentNormalizedTexts.clear();
		lastActiveWidgetFingerprint = "";
		dialogCurrentlyOpen = false;
		if (inGameDialogTranslator != null)
		{
			inGameDialogTranslator.clearTracking();
		}
	}

	private boolean isDuplicateWithinWindow(String fp, String normalizedText, long now)
	{
		if (recentFingerprints.size() > 256)
		{
			recentFingerprints.entrySet().removeIf(e -> now - e.getValue() > DEDUP_WINDOW_MS * 4);
		}
		if (recentNormalizedTexts.size() > 256)
		{
			recentNormalizedTexts.entrySet().removeIf(e -> now - e.getValue() > DEDUP_WINDOW_MS * 4);
		}

		Long prevFp = recentFingerprints.put(fp, now);
		String textKey = DialogueParser.sha256Hex(normalizedText.trim().toLowerCase());
		Long prevText = recentNormalizedTexts.put(textKey, now);

		boolean dupFp = prevFp != null && (now - prevFp) < DEDUP_WINDOW_MS;
		boolean dupText = prevText != null && (now - prevText) < DEDUP_WINDOW_MS;
		return dupFp || dupText;
	}

	private Widget getVisibleWidget(Client client, int componentId)
	{
		Widget w = client.getWidget(componentId);
		if (w == null || w.isHidden())
		{
			return null;
		}
		return w;
	}

	private String getLocalPlayerName(Client client)
	{
		if (client == null)
		{
			return null;
		}
		Player p = client.getLocalPlayer();
		return p != null ? p.getName() : null;
	}
}
