package com.ck8.voicetranslator.voice;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.model.VoiceProfile;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

/**
 * Manages character voice archetypes, per-language voice defaults, and custom per-NPC voice overrides.
 * Persists custom NPC assignments locally in JSON inside the plugin's RuneLite data directory.
 */
@Slf4j
@Singleton
public class VoiceProfileManager
{
	private static final Type MAP_TYPE = new TypeToken<Map<String, NpcVoiceOverride>>()
	{
	}.getType();

	private final Gson gson;
	private final Map<String, NpcVoiceOverride> customNpcOverrides = new ConcurrentHashMap<>();
	private final Map<SupportedLanguage, Map<VoiceArchetype, String>> perLanguageDefaultVoices = new EnumMap<>(SupportedLanguage.class);
	private Path storageFile;

	@Inject
	public VoiceProfileManager(Gson gson)
	{
		this.gson = gson;
		initPerLanguageDefaults();
	}

	private void initPerLanguageDefaults()
	{
		for (SupportedLanguage lang : SupportedLanguage.values())
		{
			Map<VoiceArchetype, String> map = new EnumMap<>(VoiceArchetype.class);
			String code = lang.getLocaleTag();
			map.put(VoiceArchetype.NPC_MALE, "auto-male-" + code);
			map.put(VoiceArchetype.NPC_FEMALE, "auto-female-" + code);
			map.put(VoiceArchetype.PLAYER, "auto-player-" + code);
			map.put(VoiceArchetype.NARRATOR, "auto-narrator-" + code);
			map.put(VoiceArchetype.BOSS, "auto-boss-" + code);
			map.put(VoiceArchetype.CREATURE, "auto-creature-" + code);
			map.put(VoiceArchetype.MAGICAL, "auto-magical-" + code);
			perLanguageDefaultVoices.put(lang, map);
		}
	}

	public void setStorageDirectory(Path directory)
	{
		if (directory == null)
		{
			return;
		}
		this.storageFile = directory.resolve("npc-voice-overrides.json");
		loadOverrides();
	}

	public void loadOverrides()
	{
		if (storageFile == null || !Files.exists(storageFile))
		{
			return;
		}
		try (Reader reader = Files.newBufferedReader(storageFile, StandardCharsets.UTF_8))
		{
			Map<String, NpcVoiceOverride> loaded = gson.fromJson(reader, MAP_TYPE);
			if (loaded != null)
			{
				customNpcOverrides.clear();
				customNpcOverrides.putAll(loaded);
			}
		}
		catch (Exception e)
		{
			log.warn("Failed to load custom NPC voice overrides: {}", e.getMessage());
		}
	}

	public void saveOverrides()
	{
		if (storageFile == null)
		{
			return;
		}
		try
		{
			Files.createDirectories(storageFile.getParent());
			try (Writer writer = Files.newBufferedWriter(storageFile, StandardCharsets.UTF_8))
			{
				gson.toJson(new LinkedHashMap<>(customNpcOverrides), MAP_TYPE, writer);
			}
		}
		catch (IOException e)
		{
			log.warn("Failed to save custom NPC voice overrides: {}", e.getMessage());
		}
	}

	public void setNpcOverride(String npcName, VoiceArchetype archetype, String customVoiceId)
	{
		if (npcName == null || npcName.trim().isEmpty())
		{
			return;
		}
		String key = normalizeNpcKey(npcName);
		VoiceArchetype resolvedArchetype = archetype != null ? archetype : VoiceArchetype.NPC_MALE;
		String voice = customVoiceId != null ? customVoiceId.trim() : "";
		customNpcOverrides.put(key, new NpcVoiceOverride(npcName.trim(), resolvedArchetype, voice));
		saveOverrides();
	}

	public void removeNpcOverride(String npcName)
	{
		if (npcName == null)
		{
			return;
		}
		customNpcOverrides.remove(normalizeNpcKey(npcName));
		saveOverrides();
	}

	public NpcVoiceOverride getNpcOverride(String npcName)
	{
		if (npcName == null || npcName.trim().isEmpty())
		{
			return null;
		}
		return customNpcOverrides.get(normalizeNpcKey(npcName));
	}

	public Map<String, NpcVoiceOverride> getAllOverrides()
	{
		return Collections.unmodifiableMap(new LinkedHashMap<>(customNpcOverrides));
	}

	/**
	 * Resolves the concrete VoiceProfile for a given speaker, archetype, language, and user config.
	 */
	public VoiceProfile resolveProfile(
		String speakerName,
		VoiceArchetype detectedArchetype,
		SupportedLanguage language,
		VoiceTranslatorConfig config)
	{
		SupportedLanguage lang = language != null ? language : SupportedLanguage.EN;
		NpcVoiceOverride override = getNpcOverride(speakerName);

		VoiceArchetype archetype = override != null && override.getArchetype() != null
			? override.getArchetype()
			: (detectedArchetype != null ? detectedArchetype : VoiceArchetype.NPC_MALE);

		String voiceId = null;
		if (override != null && override.getCustomVoiceId() != null && !override.getCustomVoiceId().isEmpty())
		{
			voiceId = override.getCustomVoiceId();
		}
		if (voiceId == null || voiceId.isEmpty())
		{
			voiceId = resolveConfiguredVoice(archetype, config);
		}
		if (voiceId == null || voiceId.isEmpty() || voiceId.startsWith("auto-"))
		{
			Map<VoiceArchetype, String> langMap = perLanguageDefaultVoices.get(lang);
			voiceId = langMap != null ? langMap.getOrDefault(archetype, "auto-default") : "auto-default";
		}

		float baseSpeed = config != null ? (config.speechSpeedPercent() / 100.0f) : 1.0f;
		float basePitch = config != null ? (config.voicePitchPercent() / 100.0f) : 1.0f;
		boolean useArchetypeDsp = config == null || config.applyArchetypePitchDsp();

		float finalSpeed = clamp(baseSpeed * (useArchetypeDsp ? archetype.getDefaultSpeedFactor() : 1.0f), 0.5f, 2.0f);
		float finalPitch = clamp(basePitch * (useArchetypeDsp ? archetype.getDefaultPitchFactor() : 1.0f), 0.65f, 1.45f);
		String genderHint = resolveGenderHint(archetype);

		String profileId = lang.name() + ":" + archetype.name() + ":" + voiceId;
		return new VoiceProfile(profileId, archetype, lang, voiceId, genderHint, finalSpeed, finalPitch);
	}

	private String resolveConfiguredVoice(VoiceArchetype archetype, VoiceTranslatorConfig config)
	{
		if (config == null || archetype == null)
		{
			return "";
		}
		switch (archetype)
		{
			case NPC_FEMALE:
				return config.defaultFemaleVoice();
			case PLAYER:
				return config.playerVoice();
			case NARRATOR:
				return config.narratorVoice();
			case BOSS:
				return config.bossVoice();
			case CREATURE:
				return config.creatureVoice();
			case MAGICAL:
				return config.magicalVoice();
			case NPC_MALE:
			default:
				return config.defaultMaleVoice();
		}
	}

	private String resolveGenderHint(VoiceArchetype archetype)
	{
		if (archetype == VoiceArchetype.NPC_FEMALE)
		{
			return "female";
		}
		if (archetype == VoiceArchetype.MAGICAL || archetype == VoiceArchetype.NARRATOR)
		{
			return "neutral";
		}
		return "male";
	}

	private static String normalizeNpcKey(String name)
	{
		return name.trim().toLowerCase(Locale.ROOT);
	}

	private static float clamp(float value, float min, float max)
	{
		return Math.max(min, Math.min(max, value));
	}

	public static class NpcVoiceOverride
	{
		private final String displayName;
		private final VoiceArchetype archetype;
		private final String customVoiceId;

		public NpcVoiceOverride(String displayName, VoiceArchetype archetype, String customVoiceId)
		{
			this.displayName = displayName;
			this.archetype = archetype;
			this.customVoiceId = customVoiceId;
		}

		public String getDisplayName()
		{
			return displayName;
		}

		public VoiceArchetype getArchetype()
		{
			return archetype;
		}

		public String getCustomVoiceId()
		{
			return customVoiceId;
		}
	}
}
