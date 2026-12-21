package com.ck8.voicetranslator.i18n;

/**
 * Exact 7-language set matching Ironman Helper (EN, ES, PT_BR, DE, FR, NL, JA).
 * Each language carries its ISO translation codes, BCP-47 speech locale,
 * Ironman Helper flag icon path, and non-Latin font rendering flag.
 */
public enum SupportedLanguage
{
	EN(
		"English (US / UK / AU)",
		"en",
		"en-US",
		"EN",
		"/com/ck8/voicetranslator/flag_us.png",
		false
	),
	ES(
		"Español",
		"es",
		"es-ES",
		"ES",
		"/com/ck8/voicetranslator/flag_es.png",
		false
	),
	PT_BR(
		"Português (BR)",
		"pt-BR",
		"pt-BR",
		"PT-BR",
		"/com/ck8/voicetranslator/flag_br.png",
		false
	),
	DE(
		"Deutsch",
		"de",
		"de-DE",
		"DE",
		"/com/ck8/voicetranslator/flag_de.png",
		false
	),
	FR(
		"Français",
		"fr",
		"fr-FR",
		"FR",
		"/com/ck8/voicetranslator/flag_fr.png",
		false
	),
	NL(
		"Nederlands",
		"nl",
		"nl-NL",
		"NL",
		"/com/ck8/voicetranslator/flag_nl.png",
		false
	),
	JA(
		"日本語 (Japanese)",
		"ja",
		"ja-JP",
		"JA",
		"/com/ck8/voicetranslator/flag_jp.png",
		true
	);

	private final String displayName;
	private final String translationCode;
	private final String localeTag;
	private final String deeplCode;
	private final String flagResourcePath;
	private final boolean nonLatinScript;

	SupportedLanguage(
		String displayName,
		String translationCode,
		String localeTag,
		String deeplCode,
		String flagResourcePath,
		boolean nonLatinScript)
	{
		this.displayName = displayName;
		this.translationCode = translationCode;
		this.localeTag = localeTag;
		this.deeplCode = deeplCode;
		this.flagResourcePath = flagResourcePath;
		this.nonLatinScript = nonLatinScript;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getTranslationCode()
	{
		return translationCode;
	}

	/**
	 * Two-letter ISO 639-1 code for engines such as LibreTranslate/Argos that expect "pt" rather than "pt-BR".
	 */
	public String getIso639Code()
	{
		int dash = translationCode.indexOf('-');
		return dash > 0 ? translationCode.substring(0, dash) : translationCode;
	}

	public String getLocaleTag()
	{
		return localeTag;
	}

	public String getDeeplCode()
	{
		return deeplCode;
	}

	public String getFlagResourcePath()
	{
		return flagResourcePath;
	}

	/**
	 * True for scripts (such as Japanese) whose glyphs are not included in the RuneScape bitmap font
	 * and should render with Java's system SansSerif composite font instead.
	 */
	public boolean usesNonLatinScript()
	{
		return nonLatinScript;
	}

	public boolean isSourceEnglish()
	{
		return this == EN;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
