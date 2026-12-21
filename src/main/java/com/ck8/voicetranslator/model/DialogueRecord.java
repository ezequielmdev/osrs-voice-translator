package com.ck8.voicetranslator.model;

import com.ck8.voicetranslator.i18n.SupportedLanguage;
import lombok.Value;

/**
 * History item representing a processed dialogue with original + translated text and metadata.
 */
@Value
public class DialogueRecord
{
	String id;
	DialogueSource source;
	String speakerName;
	VoiceArchetype archetype;
	String originalText;
	String translatedText;
	SupportedLanguage targetLanguage;
	String translatorUsed;
	long timestampMillis;
}
