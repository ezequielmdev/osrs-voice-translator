package com.ck8.voicetranslator;

import com.ck8.voicetranslator.dialogue.DialogueDetector;
import com.ck8.voicetranslator.dialogue.DialogueParser;
import com.ck8.voicetranslator.dialogue.SpeakerResolver;
import com.ck8.voicetranslator.model.DialogueEvent;
import com.ck8.voicetranslator.model.DialogueSource;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.privacy.PrivacyManager;
import com.ck8.voicetranslator.voice.VoiceProfileManager;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Optional;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.OverheadTextChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DialogueDetectionAndSpeakerTest
{
	private DialogueParser parser;
	private VoiceProfileManager profileManager;
	private SpeakerResolver speakerResolver;
	private PrivacyManager privacyManager;
	private DialogueDetector detector;
	private VoiceTranslatorConfig config;
	private Client client;

	@Before
	public void setUp()
	{
		parser = new DialogueParser();
		profileManager = new VoiceProfileManager(new Gson());
		speakerResolver = new SpeakerResolver(profileManager);
		privacyManager = new PrivacyManager();
		detector = new DialogueDetector(parser, speakerResolver, privacyManager);

		config = mock(VoiceTranslatorConfig.class);
		when(config.translateDialogueOptions()).thenReturn(true);
		when(config.translateBooksAndScrolls()).thenReturn(true);
		when(config.ignoreAmbientNpcChatter()).thenReturn(true);
		when(config.ignoreOverheadDuringDialog()).thenReturn(true);
		when(config.translateNpcOverhead()).thenReturn(true);
		when(config.translateGameMessages()).thenReturn(true);
		when(config.translateExamineText()).thenReturn(false);
		when(config.questImmersionMode()).thenReturn(false);

		client = mock(Client.class);
		Player local = mock(Player.class);
		when(local.getName()).thenReturn("CK8");
		when(client.getLocalPlayer()).thenReturn(local);
	}

	@Test
	public void testDialogueNormalizationAndFiltering()
	{
		String normalized = parser.normalize("<col=0000ff>Welcome<br>to Lumbridge,  CK8!</col>");
		assertEquals("Welcome to Lumbridge, CK8!", normalized);
		assertTrue(parser.isSpeakable(normalized, DialogueSource.NPC_DIALOGUE));

		assertFalse(parser.isSpeakable("Click here to continue", DialogueSource.NPC_DIALOGUE));
		assertFalse(parser.isSpeakable("You swing your pick at the rock.", DialogueSource.GAME_NOTIFICATION));
		assertFalse(parser.isSpeakable("12345", DialogueSource.NPC_DIALOGUE));

		String options = parser.formatDialogueOptions(Arrays.asList("Select an Option", "Yes, I will help!", "No thanks."));
		assertEquals("1. Yes, I will help! | 2. No thanks.", options);
	}

	@Test
	public void testSpeakerArchetypeClassificationAndCustomOverride()
	{
		assertEquals(VoiceArchetype.PLAYER, speakerResolver.resolveArchetype(DialogueSource.PLAYER_DIALOGUE, "CK8"));
		assertEquals(VoiceArchetype.NARRATOR, speakerResolver.resolveArchetype(DialogueSource.MESSAGE_BOX, "Narrator"));
		assertEquals(VoiceArchetype.BOSS, speakerResolver.resolveArchetype(DialogueSource.NPC_DIALOGUE, "General Graardor"));
		assertEquals(VoiceArchetype.BOSS, speakerResolver.resolveArchetype(DialogueSource.NPC_OVERHEAD, "Verzik Vitur"));
		assertEquals(VoiceArchetype.CREATURE, speakerResolver.resolveArchetype(DialogueSource.NPC_DIALOGUE, "Goblin General"));
		assertEquals(VoiceArchetype.MAGICAL, speakerResolver.resolveArchetype(DialogueSource.NPC_DIALOGUE, "Wise Old Man"));
		assertEquals(VoiceArchetype.NPC_FEMALE, speakerResolver.resolveArchetype(DialogueSource.NPC_DIALOGUE, "Gertrude"));
		assertEquals(VoiceArchetype.NPC_MALE, speakerResolver.resolveArchetype(DialogueSource.NPC_DIALOGUE, "Hans"));

		// Custom override takes top priority
		profileManager.setNpcOverride("Hans", VoiceArchetype.MAGICAL, "custom-hans-voice");
		assertEquals(VoiceArchetype.MAGICAL, speakerResolver.resolveArchetype(DialogueSource.NPC_DIALOGUE, "Hans"));
	}

	@Test
	public void testNpcDialogueWidgetDetectionAndDeduplication()
	{
		Widget textW = mock(Widget.class);
		when(textW.isHidden()).thenReturn(false);
		when(textW.getText()).thenReturn("Hello there, adventurer!<br>Can you help me?");
		Widget nameW = mock(Widget.class);
		when(nameW.isHidden()).thenReturn(false);
		when(nameW.getText()).thenReturn("Cook");

		when(client.getWidget(InterfaceID.ChatLeft.TEXT)).thenReturn(textW);
		when(client.getWidget(InterfaceID.ChatLeft.NAME)).thenReturn(nameW);

		Optional<DialogueEvent> first = detector.pollActiveWidgets(client, config);
		assertTrue(first.isPresent());
		assertEquals("Cook", first.get().getSpeakerName());
		assertEquals("Hello there, adventurer! Can you help me?", first.get().getNormalizedText());
		assertEquals(DialogueSource.NPC_DIALOGUE, first.get().getSource());

		// Second tick with identical widget must NOT duplicate
		Optional<DialogueEvent> duplicate = detector.pollActiveWidgets(client, config);
		assertFalse(duplicate.isPresent());

		// Parallel DIALOG chat event emitted by OSRS for the same dialogue must NEVER duplicate audio
		ChatMessage dialogChat = new ChatMessage(null, ChatMessageType.DIALOG, "", "Cook|Hello there, adventurer! Can you help me?", null, 0);
		assertFalse(detector.onChatMessage(dialogChat, client, config).isPresent());
	}

	@Test
	public void testPrivacyBlocksAllPlayerAndClanChatsAndPlayerOverhead()
	{
		ChatMessageType[] blocked = new ChatMessageType[]{
			ChatMessageType.PUBLICCHAT,
			ChatMessageType.PRIVATECHAT,
			ChatMessageType.PRIVATECHATOUT,
			ChatMessageType.FRIENDSCHAT,
			ChatMessageType.CLAN_CHAT,
			ChatMessageType.CLAN_GIM_CHAT,
			ChatMessageType.TRADEREQ
		};
		for (ChatMessageType type : blocked)
		{
			assertFalse("Type must be blocked: " + type, privacyManager.isChatMessageAllowed(type, config));
			ChatMessage msg = new ChatMessage(null, type, "PlayerX", "secret message", null, 0);
			assertFalse(detector.onChatMessage(msg, client, config).isPresent());
		}

		// Player overhead text must NEVER be processed
		Player otherPlayer = mock(Player.class);
		when(otherPlayer.getName()).thenReturn("RandomPlayer");
		OverheadTextChanged playerOverhead = new OverheadTextChanged(otherPlayer, "Selling lobsters 200gp");
		assertFalse(detector.onOverheadTextChanged(playerOverhead, client, config).isPresent());

		// Boss/NPC overhead text IS processed
		NPC boss = mock(NPC.class);
		when(boss.getName()).thenReturn("Vorkath");
		when(boss.getId()).thenReturn(8061);
		OverheadTextChanged npcOverhead = new OverheadTextChanged(boss, "Feel my icy wrath!");
		Optional<DialogueEvent> bossEvt = detector.onOverheadTextChanged(npcOverhead, client, config);
		assertTrue(bossEvt.isPresent());
		assertEquals(VoiceArchetype.BOSS, bossEvt.get().getArchetype());
		assertEquals("Vorkath", bossEvt.get().getSpeakerName());
	}

	@Test
	public void testQuestImmersionModeSuppressesSystemMessagesButKeepsQuestDialogue()
	{
		when(config.questImmersionMode()).thenReturn(true);
		assertFalse(privacyManager.isChatMessageAllowed(ChatMessageType.GAMEMESSAGE, config));
		assertTrue(privacyManager.isSourceAllowed(DialogueSource.NPC_DIALOGUE, config));
		assertTrue(privacyManager.isSourceAllowed(DialogueSource.PLAYER_DIALOGUE, config));
		assertTrue(privacyManager.isSourceAllowed(DialogueSource.MESSAGE_BOX, config));
		assertFalse(privacyManager.isSourceAllowed(DialogueSource.GAME_NOTIFICATION, config));
	}

	@Test
	public void testIgnoreAmbientNpcChatterAndBlockOverheadDuringActiveDialog()
	{
		// Street NPC (Benny) overhead spam is ignored when ignoreAmbientNpcChatter is true
		NPC benny = mock(NPC.class);
		when(benny.getName()).thenReturn("Benny");
		when(benny.getId()).thenReturn(5216);
		OverheadTextChanged bennyShout = new OverheadTextChanged(benny, "Varrock Herald, now only 50 coins!");
		assertFalse(detector.onOverheadTextChanged(bennyShout, client, config).isPresent());

		// When user disables ignoreAmbientNpcChatter, street NPC overhead is allowed (when no dialog is open)
		when(config.ignoreAmbientNpcChatter()).thenReturn(false);
		assertTrue(detector.onOverheadTextChanged(bennyShout, client, config).isPresent());

		// Open an active NPC dialogue box: now ANY overhead speech (even boss!) must be blocked to prevent mixing
		Widget textW = mock(Widget.class);
		when(textW.isHidden()).thenReturn(false);
		when(textW.getText()).thenReturn("Welcome to Varrock Palace, adventurer.");
		Widget nameW = mock(Widget.class);
		when(nameW.isHidden()).thenReturn(false);
		when(nameW.getText()).thenReturn("King Roald");
		when(client.getWidget(InterfaceID.ChatLeft.TEXT)).thenReturn(textW);
		when(client.getWidget(InterfaceID.ChatLeft.NAME)).thenReturn(nameW);

		assertTrue(detector.pollActiveWidgets(client, config).isPresent());
		assertTrue(detector.isDialogCurrentlyOpen());

		NPC boss = mock(NPC.class);
		when(boss.getName()).thenReturn("Vorkath");
		when(boss.getId()).thenReturn(8061);
		OverheadTextChanged bossDuringDialog = new OverheadTextChanged(boss, "Roar!");
		assertFalse(detector.onOverheadTextChanged(bossDuringDialog, client, config).isPresent());
	}

	@Test
	public void testSecretSanitization()
	{
		String cleaned = privacyManager.sanitizeForExternalProvider("Hello Bearer abcdefghijklmnopqrstuvwxyz123456 world");
		assertFalse(cleaned.contains("abcdefghijklmnopqrstuvwxyz"));
		assertTrue(cleaned.contains("[redacted]"));
	}
}
