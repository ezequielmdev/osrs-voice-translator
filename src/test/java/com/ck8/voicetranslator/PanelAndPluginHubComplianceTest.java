package com.ck8.voicetranslator;

import com.ck8.voicetranslator.i18n.LanguageManager;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.PlaybackMode;
import com.ck8.voicetranslator.model.SubtitleMode;
import com.ck8.voicetranslator.model.TranslationProviderType;
import com.ck8.voicetranslator.model.VoiceProviderType;
import com.ck8.voicetranslator.ui.VoiceTranslatorPanel;
import com.ck8.voicetranslator.voice.VoiceProfileManager;
import com.google.gson.Gson;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Verifies panel construction, 5-tab layout consistency with Ironman Helper,
 * and strict RuneLite Plugin Hub static compliance rules.
 */
public class PanelAndPluginHubComplianceTest
{
	@Test
	public void testPanelInitializesCleanlyWithFiveTabs() throws Exception
	{
		VoiceTranslatorConfig config = mock(VoiceTranslatorConfig.class);
		when(config.language()).thenReturn(SupportedLanguage.PT_BR);
		when(config.dubbingEnabled()).thenReturn(true);
		when(config.volume()).thenReturn(85);
		when(config.speechSpeedPercent()).thenReturn(100);
		when(config.voicePitchPercent()).thenReturn(100);
		when(config.playbackMode()).thenReturn(PlaybackMode.INSTANT);
		when(config.translationProvider()).thenReturn(TranslationProviderType.MYMEMORY_FREE);
		when(config.voiceProvider()).thenReturn(VoiceProviderType.ELEVENLABS_OPTIONAL);
		when(config.subtitleMode()).thenReturn(SubtitleMode.AUDIO_AND_SUBTITLE);
		when(config.defaultMaleVoice()).thenReturn("auto-male");
		when(config.defaultFemaleVoice()).thenReturn("auto-female");
		when(config.playerVoice()).thenReturn("auto-player");
		when(config.narratorVoice()).thenReturn("auto-narrator");

		final VoiceTranslatorPanel[] holder = new VoiceTranslatorPanel[1];
		SwingUtilities.invokeAndWait(() -> {
			LanguageManager lm = new LanguageManager();
			VoiceProfileManager pm = new VoiceProfileManager(new Gson());
			holder[0] = new VoiceTranslatorPanel(lm, pm, config);
		});

		assertNotNull(holder[0]);
		List<JButton> tabs = holder[0].getTabButtonsInOrder();
		assertEquals(5, tabs.size());
		assertEquals("Voz", tabs.get(0).getText());
		assertEquals("Sobre", tabs.get(4).getText());

		// Switching between all 7 languages (including Japanese SansSerif) must NEVER change panel preferred/min size
		java.awt.Dimension basePref = holder[0].getPreferredSize();
		java.awt.Dimension baseMin = holder[0].getMinimumSize();
		for (SupportedLanguage lang : SupportedLanguage.values())
		{
			when(config.language()).thenReturn(lang);
			SwingUtilities.invokeAndWait(() -> holder[0].syncFromConfig(config));
			assertEquals("Panel preferred size changed for " + lang, basePref, holder[0].getPreferredSize());
			assertEquals("Panel minimum size changed for " + lang, baseMin, holder[0].getMinimumSize());
		}
	}

	@Test
	public void testPluginSourceStrictlyCompliesWithRuneLitePluginHubRules() throws IOException
	{
		Path mainJava = Paths.get("src/main/java");
		assertTrue("src/main/java must exist", Files.exists(mainJava));

		String[] forbiddenPatterns = new String[]{
			"ProcessBuilder",
			"Runtime.getRuntime().exec",
			"System.loadLibrary",
			"com.sun.jna",
			"new OkHttpClient(",
			"new Gson(",
			".interrupt()",
			"Thread.sleep(",
			"java.nio.file.Files",
			"java.nio.file.Paths",
			"Filepath.Unchecked",
			"LocalVoiceBridge"
		};

		try (Stream<Path> stream = Files.walk(mainJava))
		{
			List<Path> javaFiles = stream.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
			assertTrue("Expected production Java sources", javaFiles.size() >= 20);

			for (Path file : javaFiles)
			{
				String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
				for (String forbidden : forbiddenPatterns)
				{
					assertFalse(
						"Forbidden RuneLite Plugin Hub pattern '" + forbidden + "' found in " + file,
						content.contains(forbidden)
					);
				}
			}
		}
	}
}
