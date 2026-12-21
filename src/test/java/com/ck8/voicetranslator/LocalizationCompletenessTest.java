package com.ck8.voicetranslator;

import com.ck8.voicetranslator.i18n.LanguageManager;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocalizationCompletenessTest
{
	@Test
	public void testExactSevenLanguagesMatchingIronmanHelper()
	{
		SupportedLanguage[] langs = SupportedLanguage.values();
		assertEquals(7, langs.length);
		assertEquals(SupportedLanguage.EN, langs[0]);
		assertEquals(SupportedLanguage.ES, langs[1]);
		assertEquals(SupportedLanguage.PT_BR, langs[2]);
		assertEquals(SupportedLanguage.DE, langs[3]);
		assertEquals(SupportedLanguage.FR, langs[4]);
		assertEquals(SupportedLanguage.NL, langs[5]);
		assertEquals(SupportedLanguage.JA, langs[6]);
		assertTrue(SupportedLanguage.JA.usesNonLatinScript());
		assertFalse(SupportedLanguage.PT_BR.usesNonLatinScript());
	}

	@Test
	public void testAllSevenLanguagesHaveEveryUiKeyAndVoicePreviewPhrase()
	{
		LanguageManager lm = new LanguageManager();
		assertTrue(LanguageManager.getAllKeys().size() > 40);

		for (SupportedLanguage lang : SupportedLanguage.values())
		{
			for (String key : LanguageManager.getAllKeys())
			{
				assertTrue("Missing i18n key '" + key + "' for " + lang, LanguageManager.hasKey(lang, key));
				String value = LanguageManager.get(lang, key);
				assertNotNull(value);
				assertFalse("Empty i18n key '" + key + "' for " + lang, value.trim().isEmpty());
			}
			String preview = lm.getVoicePreviewPhrase(lang);
			assertNotNull(preview);
			assertTrue("Voice preview phrase too short for " + lang, preview.length() > 15);
			assertNotNull("Flag resource missing for " + lang,
				LocalizationCompletenessTest.class.getResourceAsStream(lang.getFlagResourcePath()));
		}
	}
}
