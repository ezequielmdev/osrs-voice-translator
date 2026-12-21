package com.ck8.voicetranslator.model;

/**
 * Output presentation modes for audio and in-game translated subtitles.
 */
public enum SubtitleMode
{
	AUDIO_ONLY("Audio Only"),
	SUBTITLE_ONLY("Translated Subtitle Only"),
	AUDIO_AND_SUBTITLE("Audio + Translated Subtitle"),
	ORIGINAL_AND_TRANSLATED("Original + Translated Subtitle"),
	DISABLED("Disabled");

	private final String displayName;

	SubtitleMode(String displayName)
	{
		this.displayName = displayName;
	}

	public boolean isAudioEnabled()
	{
		return this == AUDIO_ONLY || this == AUDIO_AND_SUBTITLE || this == ORIGINAL_AND_TRANSLATED;
	}

	public boolean isSubtitleEnabled()
	{
		return this == SUBTITLE_ONLY || this == AUDIO_AND_SUBTITLE || this == ORIGINAL_AND_TRANSLATED;
	}

	public boolean showsOriginalText()
	{
		return this == ORIGINAL_AND_TRANSLATED;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
