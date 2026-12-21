package com.ck8.voicetranslator;

import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.tts.PronunciationNormalizer;
import org.junit.Test;
import static org.junit.Assert.*;

public class PronunciationNormalizerTest
{
	@Test
	public void testPortuguesePronunciationNormalizesOsrsLoreTerms()
	{
		PronunciationNormalizer norm = new PronunciationNormalizer();
		String spoken = norm.normalizeForSpeech(
			"Bem-vindo a Gielinor! Compre o Varrock Herald em Lumbridge ou Ardougne por 50 gp.",
			SupportedLanguage.PT_BR
		);
		assertTrue(spoken.contains("Guilenor"));
		assertTrue(spoken.contains("Várroque Réraldi"));
		assertTrue(spoken.contains("Lâmbridji"));
		assertTrue(spoken.contains("Ardóin"));
		assertTrue(spoken.contains("moedas de ouro"));
	}

	@Test
	public void testAllSevenLanguagesPronounceGielinorAndArdougneCorrectly()
	{
		PronunciationNormalizer norm = new PronunciationNormalizer();

		assertTrue(norm.normalizeForSpeech("Welcome to Gielinor and Ardougne!", SupportedLanguage.EN).contains("Ar-doyn"));
		assertTrue(norm.normalizeForSpeech("Bienvenido a Gielinor y Ardougne.", SupportedLanguage.ES).contains("Guilenor"));
		assertTrue(norm.normalizeForSpeech("Willkommen in Gielinor und Ardougne.", SupportedLanguage.DE).contains("Gielenor"));
		assertTrue(norm.normalizeForSpeech("Bienvenue à Gielinor et Ardougne.", SupportedLanguage.FR).contains("Guilénor"));
		assertTrue(norm.normalizeForSpeech("Welkom in Gielinor en Ardougne.", SupportedLanguage.NL).contains("Gielenor"));

		String ja = norm.normalizeForSpeech("GielinorのVarrockとArdougneへようこそ！", SupportedLanguage.JA);
		assertTrue(ja.contains("ギエリノール"));
		assertTrue(ja.contains("ヴァロック"));
		assertTrue(ja.contains("アルドイン"));
	}

	@Test
	public void testWordBoundaryPreventsAccidentalSubstringReplacement()
	{
		PronunciationNormalizer norm = new PronunciationNormalizer();
		// "xp" inside a word like "explorar" must NOT be replaced!
		String pt = norm.normalizeForSpeech("Vamos explorar Gielinor!", SupportedLanguage.PT_BR);
		assertTrue(pt.contains("explorar"));
		assertTrue(pt.contains("Guilenor"));
	}
}
