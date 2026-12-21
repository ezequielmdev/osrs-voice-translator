package com.ck8.voicetranslator;

import com.ck8.voicetranslator.dialogue.DialogueDetector;
import com.ck8.voicetranslator.dialogue.DialogueParser;
import com.ck8.voicetranslator.dialogue.InGameDialogTranslator;
import com.ck8.voicetranslator.dialogue.SpeakerResolver;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.DialogueSource;
import com.ck8.voicetranslator.privacy.PrivacyManager;
import com.ck8.voicetranslator.voice.VoiceProfileManager;
import com.google.gson.Gson;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InGameDialogTranslatorTest
{
	@Test
	public void testReplacesNpcDialogInPlaceAndPreventsReDetectionLoop()
	{
		DialogueParser parser = new DialogueParser();
		InGameDialogTranslator inGame = new InGameDialogTranslator(parser);
		DialogueDetector detector = new DialogueDetector(
			parser,
			new SpeakerResolver(new VoiceProfileManager(new Gson())),
			new PrivacyManager(),
			inGame
		);

		VoiceTranslatorConfig config = mock(VoiceTranslatorConfig.class);
		when(config.translateDialogueOptions()).thenReturn(true);

		Client client = mock(Client.class);
		AtomicReference<String> widgetText = new AtomicReference<>("Hello adventurer, welcome to Varrock!");
		Widget npcText = mock(Widget.class);
		when(npcText.isHidden()).thenReturn(false);
		when(npcText.getText()).thenAnswer(inv -> widgetText.get());
		doAnswer(inv -> {
			widgetText.set(inv.getArgument(0));
			return null;
		}).when(npcText).setText(anyString());

		Widget npcName = mock(Widget.class);
		when(npcName.isHidden()).thenReturn(false);
		when(npcName.getText()).thenReturn("Benny");

		when(client.getWidget(InterfaceID.ChatLeft.TEXT)).thenReturn(npcText);
		when(client.getWidget(InterfaceID.ChatLeft.NAME)).thenReturn(npcName);

		// 1. Detector sees English original
		assertTrue(detector.pollActiveWidgets(client, config).isPresent());

		// 2. Replace directly inside original OSRS widget
		boolean replaced = inGame.applyToStandardDialog(
			client,
			DialogueSource.NPC_DIALOGUE,
			"Hello adventurer, welcome to Varrock!",
			"Olá aventureiro, bem-vindo a Varrock!",
			SupportedLanguage.PT_BR
		);
		assertTrue(replaced);
		assertEquals("Olá aventureiro, bem-vindo a Varrock!", widgetText.get());

		// 3. Next GameTick must NOT re-trigger translation on our own Portuguese text!
		assertFalse(detector.pollActiveWidgets(client, config).isPresent());
	}

	@Test
	public void testReplacesChatmenuOptionsIndividuallyInsideOriginalParchment()
	{
		DialogueParser parser = new DialogueParser();
		InGameDialogTranslator inGame = new InGameDialogTranslator(parser);

		Client client = mock(Client.class);
		Widget parent = mock(Widget.class);
		when(parent.isHidden()).thenReturn(false);

		Widget header = mockMutableWidget("Select an option");
		Widget opt1 = mockMutableWidget("Can I have a newspaper, please?");
		Widget opt2 = mockMutableWidget("How much does a paper cost?");
		when(parent.getDynamicChildren()).thenReturn(new Widget[]{header, opt1, opt2});
		when(client.getWidget(InterfaceID.Chatmenu.OPTIONS)).thenReturn(parent);

		Map<String, String> translations = new LinkedHashMap<>();
		translations.put("Can I have a newspaper, please?", "Posso ter um jornal, por favor?");
		translations.put("How much does a paper cost?", "Quanto custa um jornal?");

		boolean updated = inGame.applyToDialogueOptions(client, translations, SupportedLanguage.PT_BR);
		assertTrue(updated);
		assertEquals("Selecione uma opção", header.getText());
		assertEquals("Posso ter um jornal, por favor?", opt1.getText());
		assertEquals("Quanto custa um jornal?", opt2.getText());
	}

	@Test
	public void testSkipsJapaneseInGameFontSoSubtitleOverlayHandlesIt()
	{
		InGameDialogTranslator inGame = new InGameDialogTranslator(new DialogueParser());
		assertFalse(inGame.supportsInGameFont(SupportedLanguage.JA));
		assertTrue(inGame.supportsInGameFont(SupportedLanguage.PT_BR));
		assertTrue(inGame.supportsInGameFont(SupportedLanguage.ES));
	}

	@Test
	public void testSanitizesSmartQuotesAndPreventsDoubleWrappingOverflow()
	{
		String clean = InGameDialogTranslator.sanitizeForOsrsFont("\u201CHello\u201D<br>\u2014 it\u2019s great\u2026");
		assertEquals("\"Hello\" - it's great...", clean);
		assertFalse("Must not inject manual <br> tags into OSRS auto-wrapping widgets", clean.contains("<br>"));

		// Verify long translated text automatically shrinks font/line-height to stay inside parchment bounds
		InGameDialogTranslator inGame = new InGameDialogTranslator(new DialogueParser());
		Client client = mock(Client.class);
		String original = "For the illiterates amongst us, I shall elucidate. The Varrock Herald is a new newspaper. It is edited, printed and published by myself, Benny Gutenberg, and each edition promises to enthrall.";
		String longPt = "Para os analfabetos entre nós, vou esclarecer. O Varrock Herald é um novo jornal. É editado, impresso e publicado por mim, Benny Gutenberg, e cada edição promete cativar todos os leitores!";

		Widget npcText = mockMutableWidget(original);
		when(npcText.getFontId()).thenReturn(net.runelite.api.FontID.QUILL_8);
		when(npcText.getLineHeight()).thenReturn(16);
		when(client.getWidget(InterfaceID.ChatLeft.TEXT)).thenReturn(npcText);

		assertTrue(inGame.applyToStandardDialog(client, DialogueSource.NPC_DIALOGUE, original, longPt, SupportedLanguage.PT_BR));
		assertFalse(npcText.getText().contains("<br>"));
		verify(npcText).setFontId(net.runelite.api.FontID.PLAIN_12);
		verify(npcText).setLineHeight(13);
	}

	private static Widget mockMutableWidget(String initial)
	{
		AtomicReference<String> ref = new AtomicReference<>(initial);
		Widget w = mock(Widget.class);
		when(w.isHidden()).thenReturn(false);
		when(w.getText()).thenAnswer(inv -> ref.get());
		doAnswer(inv -> {
			ref.set(inv.getArgument(0));
			return null;
		}).when(w).setText(anyString());
		return w;
	}
}
