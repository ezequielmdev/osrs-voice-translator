package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.model.VoiceProfile;
import java.io.IOException;

/**
 * Pluggable Text-to-Speech provider interface.
 * Every provider returns standard RIFF/WAV bytes playable natively by Java Sound (javax.sound.sampled),
 * keeping the RuneLite plugin 100% free of external subprocesses, native JNI/JNA, and unverified third-party JARs.
 */
public interface VoiceProvider
{
	String getProviderId();

	String getDisplayName();

	boolean isAvailable(VoiceTranslatorConfig config);

	/**
	 * Synthesizes the given text into WAV audio bytes.
	 */
	byte[] synthesizeWav(String text, VoiceProfile profile, VoiceTranslatorConfig config) throws IOException;
}
