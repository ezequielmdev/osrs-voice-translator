package com.ck8.voicetranslator.model;

import com.ck8.voicetranslator.i18n.SupportedLanguage;
import lombok.Value;

/**
 * Concrete resolved voice configuration used to synthesize a specific utterance.
 */
@Value
public class VoiceProfile
{
	String profileId;
	VoiceArchetype archetype;
	SupportedLanguage language;
	String voiceId;
	String genderHint;
	float speedMultiplier;
	float pitchMultiplier;
}
