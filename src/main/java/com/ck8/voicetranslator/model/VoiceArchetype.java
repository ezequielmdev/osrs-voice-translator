package com.ck8.voicetranslator.model;

/**
 * Character voice archetypes used for immersive multi-character dubbing.
 */
public enum VoiceArchetype
{
	NPC_MALE("Male NPC", 0.94f, 0.98f),
	NPC_FEMALE("Female NPC", 1.08f, 1.02f),
	PLAYER("Player Character", 1.00f, 1.00f),
	NARRATOR("Narrator", 0.96f, 0.95f),
	CREATURE("Creature", 0.84f, 0.94f),
	BOSS("Boss", 0.78f, 0.88f),
	MAGICAL("Magical Character", 1.05f, 0.94f);

	private final String displayName;
	private final float defaultPitchFactor;
	private final float defaultSpeedFactor;

	VoiceArchetype(String displayName, float defaultPitchFactor, float defaultSpeedFactor)
	{
		this.displayName = displayName;
		this.defaultPitchFactor = defaultPitchFactor;
		this.defaultSpeedFactor = defaultSpeedFactor;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public float getDefaultPitchFactor()
	{
		return defaultPitchFactor;
	}

	public float getDefaultSpeedFactor()
	{
		return defaultSpeedFactor;
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
