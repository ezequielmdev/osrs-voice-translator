package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.model.VoiceProfile;
import com.ck8.voicetranslator.model.VoiceProviderType;
import com.ck8.voicetranslator.net.VoiceHttpClient;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import javax.inject.Inject;
import javax.inject.Singleton;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * OpenAI-compatible /v1/audio/speech WAV provider.
 * Works with hosted or self-hosted OpenAI-compatible TTS APIs with an optional user-supplied API key.
 */
@Singleton
public class OpenAiCompatibleVoiceProvider implements VoiceProvider
{
	private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

	private final VoiceHttpClient httpClient;
	private final Gson gson;

	@Inject
	public OpenAiCompatibleVoiceProvider(VoiceHttpClient httpClient, Gson gson)
	{
		this.httpClient = httpClient;
		this.gson = gson;
	}

	@Override
	public String getProviderId()
	{
		return "openai-compatible";
	}

	@Override
	public String getDisplayName()
	{
		return "OpenAI-Compatible TTS";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		if (config == null)
		{
			return false;
		}
		String resolved = resolveEndpoint(config);
		return resolved != null && !resolved.trim().isEmpty();
	}

	@Override
	public byte[] synthesizeWav(String text, VoiceProfile profile, VoiceTranslatorConfig config) throws IOException
	{
		VoiceProviderType type = config != null && config.voiceProvider() != null
			? config.voiceProvider()
			: VoiceProviderType.OPENAI_COMPATIBLE;

		String url = resolveEndpoint(config);
		String model = resolveModel(config, type);

		JsonObject payload = new JsonObject();
		payload.addProperty("model", model);
		payload.addProperty("input", text);
		payload.addProperty("voice", mapOpenAiVoice(profile));
		payload.addProperty("response_format", "wav");
		payload.addProperty("speed", profile.getSpeedMultiplier());
		if (profile.getLanguage() != null)
		{
			payload.addProperty("language", profile.getLanguage().getLocaleTag());
		}

		int timeoutSec = Math.max(20, config != null ? config.networkTimeoutSeconds() : 20);
		OkHttpClient client = httpClient.withTimeout(timeoutSec);

		Request.Builder req = new Request.Builder()
			.url(url)
			.post(RequestBody.create(JSON, gson.toJson(payload)))
			.header("Accept", "audio/wav");

		if (config != null && config.openAiCompatibleApiKey() != null && !config.openAiCompatibleApiKey().trim().isEmpty())
		{
			req.header("Authorization", "Bearer " + config.openAiCompatibleApiKey().trim());
		}

		try (Response response = client.newCall(req.build()).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException(type.toString() + " HTTP " + response.code());
			}
			ResponseBody body = response.body();
			if (body == null)
			{
				throw new IOException("Empty TTS audio response");
			}
			byte[] wav = body.bytes();
			if (wav.length < 44)
			{
				throw new IOException("Invalid WAV response (" + wav.length + " bytes)");
			}
			return wav;
		}
	}

	public static String resolveEndpoint(VoiceTranslatorConfig config)
	{
		if (config == null)
		{
			return VoiceProviderType.OPENAI_COMPATIBLE.getDefaultEndpoint();
		}
		VoiceProviderType type = config.voiceProvider();
		if (type == VoiceProviderType.OPENAI_COMPATIBLE)
		{
			String custom = config.openAiCompatibleTtsUrl() != null ? config.openAiCompatibleTtsUrl().trim() : "";
			return !custom.isEmpty() ? custom : type.getDefaultEndpoint();
		}
		if (type != null && type.usesOpenAiSpeechProtocol())
		{
			String custom = config.openAiCompatibleTtsUrl() != null ? config.openAiCompatibleTtsUrl().trim() : "";
			// Use preset engine endpoint unless the user explicitly customized a non-default URL
			if (!custom.isEmpty()
				&& !VoiceProviderType.OPENAI_COMPATIBLE.getDefaultEndpoint().equals(custom)
				&& !"http://127.0.0.1:8000/v1/audio/speech".equals(custom))
			{
				return custom;
			}
			return type.getDefaultEndpoint();
		}
		return config.openAiCompatibleTtsUrl() != null ? config.openAiCompatibleTtsUrl().trim() : "";
	}

	public static String resolveModel(VoiceTranslatorConfig config, VoiceProviderType type)
	{
		String configured = config != null && config.openAiCompatibleModel() != null
			? config.openAiCompatibleModel().trim()
			: "";
		if (type != null && type != VoiceProviderType.OPENAI_COMPATIBLE && type.usesOpenAiSpeechProtocol())
		{
			if (configured.isEmpty() || "tts-1".equals(configured))
			{
				return type.getDefaultModel();
			}
		}
		return !configured.isEmpty() ? configured : "tts-1";
	}

	private String mapOpenAiVoice(VoiceProfile profile)
	{
		String configured = profile.getVoiceId();
		if (configured != null && !configured.isEmpty() && !configured.startsWith("auto-"))
		{
			return configured;
		}
		VoiceArchetype a = profile.getArchetype();
		switch (a)
		{
			case NPC_FEMALE:
				return "nova";
			case PLAYER:
				return "alloy";
			case NARRATOR:
				return "fable";
			case BOSS:
				return "onyx";
			case CREATURE:
				return "echo";
			case MAGICAL:
				return "shimmer";
			case NPC_MALE:
			default:
				return "echo";
		}
	}
}
