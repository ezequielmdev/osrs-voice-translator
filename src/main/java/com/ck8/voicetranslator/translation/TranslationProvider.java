package com.ck8.voicetranslator.translation;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import java.io.IOException;

/**
 * Pluggable translation engine contract.
 * Implementations can be swapped without modifying dialogue detection or audio pipelines.
 */
public interface TranslationProvider
{
	String getProviderName();

	boolean isAvailable(VoiceTranslatorConfig config);

	String translate(String text, SupportedLanguage sourceLang, SupportedLanguage targetLang, VoiceTranslatorConfig config)
		throws IOException;
}
