package com.ck8.voicetranslator.model;

/**
 * Supported translation engines (all official documented REST APIs or local offline engines).
 */
public enum TranslationProviderType
{
	MYMEMORY_FREE("MyMemory (Free Public API)"),
	LIBRETRANSLATE("LibreTranslate / Argos (Local or Custom)"),
	DEEPL_OPTIONAL("DeepL API (Optional User Key)"),
	OFFLINE_GLOSSARY("Offline OSRS Glossary Only");

	private final String displayName;

	TranslationProviderType(String displayName)
	{
		this.displayName = displayName;
	}

	public boolean sendsDataExternally(String customEndpoint)
	{
		if (this == OFFLINE_GLOSSARY)
		{
			return false;
		}
		if (this == LIBRETRANSLATE && customEndpoint != null)
		{
			String lower = customEndpoint.trim().toLowerCase();
			if (lower.startsWith("http://localhost") || lower.startsWith("http://127.0.0.1")
				|| lower.startsWith("https://localhost") || lower.startsWith("https://127.0.0.1"))
			{
				return false;
			}
		}
		return true;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
