package com.ck8.voicetranslator.model;

/**
 * Preferred screen anchor position for the translated subtitle overlay.
 */
public enum SubtitlePosition
{
	ABOVE_CHATBOX("Above Chatbox"),
	BOTTOM_LEFT("Bottom Left"),
	TOP_CENTER("Top Center");

	private final String displayName;

	SubtitlePosition(String displayName)
	{
		this.displayName = displayName;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
