package com.ck8.voicetranslator.model;

import java.util.Collections;
import java.util.List;
import lombok.Value;

/**
 * Immutable representation of a detected, normalized in-game dialogue event.
 */
@Value
public class DialogueEvent
{
	String fingerprint;
	DialogueSource source;
	String speakerName;
	int npcId;
	VoiceArchetype archetype;
	String rawText;
	String normalizedText;
	long detectedAtMillis;
	boolean questRelevant;
	List<String> optionLines;

	public DialogueEvent(
		String fingerprint,
		DialogueSource source,
		String speakerName,
		int npcId,
		VoiceArchetype archetype,
		String rawText,
		String normalizedText,
		long detectedAtMillis,
		boolean questRelevant)
	{
		this(fingerprint, source, speakerName, npcId, archetype, rawText, normalizedText, detectedAtMillis, questRelevant, Collections.emptyList());
	}

	public DialogueEvent(
		String fingerprint,
		DialogueSource source,
		String speakerName,
		int npcId,
		VoiceArchetype archetype,
		String rawText,
		String normalizedText,
		long detectedAtMillis,
		boolean questRelevant,
		List<String> optionLines)
	{
		this.fingerprint = fingerprint;
		this.source = source;
		this.speakerName = speakerName;
		this.npcId = npcId;
		this.archetype = archetype;
		this.rawText = rawText;
		this.normalizedText = normalizedText;
		this.detectedAtMillis = detectedAtMillis;
		this.questRelevant = questRelevant;
		this.optionLines = optionLines != null ? Collections.unmodifiableList(optionLines) : Collections.emptyList();
	}
}
