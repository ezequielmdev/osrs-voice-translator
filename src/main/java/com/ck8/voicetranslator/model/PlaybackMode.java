package com.ck8.voicetranslator.model;

/**
 * Audio queue playback modes.
 */
public enum PlaybackMode
{
	NATURAL("Natural Mode (Sequential)"),
	INSTANT("Instant Mode (Interrupt)"),
	MANUAL("Manual Mode (On Demand)");

	private final String displayName;

	PlaybackMode(String displayName)
	{
		this.displayName = displayName;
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
