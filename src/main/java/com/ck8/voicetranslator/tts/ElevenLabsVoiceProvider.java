package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.audio.AudioPlaybackManager;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.model.VoiceProfile;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import javax.inject.Singleton;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Optional official ElevenLabs REST TTS provider (user supplies their own API key).
 *
 * Maps each OSRS character archetype to an expressive, video-game-ready ElevenLabs voice
 * using the eleven_multilingual_v2 model (supports all 7 languages including PT-BR),
 * with per-archetype expressive voice_settings (stability, similarity_boost, style, speaker_boost).
 * Users can also paste any Voice ID from https://elevenlabs.io/voice-library/voices-for-video-games
 * into any archetype or custom per-NPC override.
 *
 * Requests raw pcm_24000 (16-bit signed mono PCM at 24 kHz) and wraps it in a standard WAV header
 * so Java Sound plays it natively with zero MP3 decoder dependency.
 */
@Singleton
public class ElevenLabsVoiceProvider implements VoiceProvider
{
	private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
	private static final String BASE_URL = "https://api.elevenlabs.io/v1/text-to-speech/";

	// Curated expressive RPG / fantasy cast from ElevenLabs' official catalog (multilingual_v2)
	static final String VOICE_MALE_NPC = "JBFqnCBsd6RMkjVDRZzb";    // George (warm medieval British)
	static final String VOICE_FEMALE_NPC = "XB0fDUnXU5powFXDhCwa";  // Charlotte (expressive RPG female)
	static final String VOICE_PLAYER = "iP95p4xoKVk53GoZ742B";      // Chris (natural heroic adventurer)
	static final String VOICE_NARRATOR = "onwK4e9ZLuTAKqWW03F9";    // Daniel (deep RPG storyteller)
	static final String VOICE_BOSS = "N2lVS1w4EtoT3dr4eOWO";        // Callum (intense villain/boss)
	static final String VOICE_CREATURE = "nPczCjzI2devNBz1zQrb";    // Brian (expressive character)
	static final String VOICE_MAGICAL = "21m00Tcm4TlvDq8ikWAM";     // Rachel (mystical/calm)

	private final OkHttpClient okHttpClient;
	private final Gson gson;
	private final String overrideBaseUrl;

	@Inject
	public ElevenLabsVoiceProvider(OkHttpClient okHttpClient, Gson gson)
	{
		this(okHttpClient, gson, null);
	}

	public ElevenLabsVoiceProvider(OkHttpClient okHttpClient, Gson gson, String overrideBaseUrl)
	{
		this.okHttpClient = okHttpClient;
		this.gson = gson;
		this.overrideBaseUrl = overrideBaseUrl;
	}

	@Override
	public String getProviderId()
	{
		return "elevenlabs";
	}

	@Override
	public String getDisplayName()
	{
		return "ElevenLabs (Video Game AI Voices)";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return config != null && config.elevenLabsApiKey() != null && !config.elevenLabsApiKey().trim().isEmpty();
	}

	@Override
	public byte[] synthesizeWav(String text, VoiceProfile profile, VoiceTranslatorConfig config) throws IOException
	{
		if (!isAvailable(config))
		{
			throw new IOException("ElevenLabs API key not configured");
		}

		String voiceId = resolveVoiceId(profile, config);
		String endpoint = (overrideBaseUrl != null ? overrideBaseUrl : BASE_URL)
			+ voiceId + "?output_format=pcm_24000";

		JsonObject voiceSettings = buildExpressiveSettings(profile != null ? profile.getArchetype() : VoiceArchetype.NPC_MALE);

		JsonObject payload = new JsonObject();
		payload.addProperty("text", text);
		payload.addProperty("model_id", "eleven_multilingual_v2");
		payload.add("voice_settings", voiceSettings);

		int timeoutSec = Math.max(4, config.networkTimeoutSeconds());
		OkHttpClient client = okHttpClient.newBuilder()
			.callTimeout(timeoutSec, TimeUnit.SECONDS)
			.build();

		Request request = new Request.Builder()
			.url(endpoint)
			.header("xi-api-key", config.elevenLabsApiKey().trim())
			.header("Accept", "application/octet-stream")
			.post(RequestBody.create(JSON, gson.toJson(payload)))
			.build();

		try (Response response = client.newCall(request).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException("ElevenLabs HTTP " + response.code());
			}
			ResponseBody body = response.body();
			if (body == null)
			{
				throw new IOException("ElevenLabs empty audio body");
			}
			byte[] pcm = body.bytes();
			if (pcm.length < 16)
			{
				throw new IOException("ElevenLabs returned empty PCM stream");
			}
			return AudioPlaybackManager.wrapPcmAsWav(pcm, 24000, 16, 1);
		}
	}

	public static String resolveVoiceId(VoiceProfile profile, VoiceTranslatorConfig config)
	{
		// 1. User-supplied custom voice ID (e.g., copied from ElevenLabs Voice Library)
		if (profile != null && profile.getVoiceId() != null)
		{
			String configured = profile.getVoiceId().trim();
			if (!configured.isEmpty() && !configured.startsWith("auto-"))
			{
				return configured;
			}
		}

		// 2. Archetype-specific RPG cast
		VoiceArchetype archetype = profile != null && profile.getArchetype() != null
			? profile.getArchetype()
			: VoiceArchetype.NPC_MALE;

		switch (archetype)
		{
			case NPC_FEMALE:
				return VOICE_FEMALE_NPC;
			case PLAYER:
				return VOICE_PLAYER;
			case NARRATOR:
				return VOICE_NARRATOR;
			case BOSS:
				return VOICE_BOSS;
			case CREATURE:
				return VOICE_CREATURE;
			case MAGICAL:
				return VOICE_MAGICAL;
			case NPC_MALE:
			default:
				if (config != null
					&& config.elevenLabsDefaultVoiceId() != null
					&& !config.elevenLabsDefaultVoiceId().trim().isEmpty()
					&& !VOICE_MAGICAL.equals(config.elevenLabsDefaultVoiceId().trim()))
				{
					return config.elevenLabsDefaultVoiceId().trim();
				}
				return VOICE_MALE_NPC;
		}
	}

	private static JsonObject buildExpressiveSettings(VoiceArchetype archetype)
	{
		JsonObject settings = new JsonObject();
		VoiceArchetype a = archetype != null ? archetype : VoiceArchetype.NPC_MALE;
		switch (a)
		{
			case BOSS:
				settings.addProperty("stability", 0.34);
				settings.addProperty("similarity_boost", 0.80);
				settings.addProperty("style", 0.60);
				settings.addProperty("use_speaker_boost", true);
				break;
			case CREATURE:
				settings.addProperty("stability", 0.30);
				settings.addProperty("similarity_boost", 0.75);
				settings.addProperty("style", 0.65);
				settings.addProperty("use_speaker_boost", true);
				break;
			case MAGICAL:
				settings.addProperty("stability", 0.45);
				settings.addProperty("similarity_boost", 0.80);
				settings.addProperty("style", 0.48);
				settings.addProperty("use_speaker_boost", true);
				break;
			case NARRATOR:
				settings.addProperty("stability", 0.52);
				settings.addProperty("similarity_boost", 0.82);
				settings.addProperty("style", 0.35);
				settings.addProperty("use_speaker_boost", true);
				break;
			default:
				// Natural lively dialogue delivery for NPCs & Player
				settings.addProperty("stability", 0.40);
				settings.addProperty("similarity_boost", 0.78);
				settings.addProperty("style", 0.42);
				settings.addProperty("use_speaker_boost", true);
				break;
		}
		return settings;
	}
}
