package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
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
 * Native HTTP integration for GPT-SoVITS (official api_v2.py server, default http://127.0.0.1:9880/tts).
 * Zero extra JAR dependencies; streams standard WAV bytes directly into AudioPlaybackManager.
 */
@Singleton
public class GptSovitsVoiceProvider implements VoiceProvider
{
	private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

	private final OkHttpClient okHttpClient;
	private final Gson gson;

	@Inject
	public GptSovitsVoiceProvider(OkHttpClient okHttpClient, Gson gson)
	{
		this.okHttpClient = okHttpClient;
		this.gson = gson;
	}

	@Override
	public String getProviderId()
	{
		return "gpt-sovits";
	}

	@Override
	public String getDisplayName()
	{
		return "GPT-SoVITS (api_v2)";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return config != null && config.gptSovitsUrl() != null && !config.gptSovitsUrl().trim().isEmpty();
	}

	@Override
	public byte[] synthesizeWav(String text, VoiceProfile profile, VoiceTranslatorConfig config) throws IOException
	{
		String url = config != null && config.gptSovitsUrl() != null && !config.gptSovitsUrl().trim().isEmpty()
			? config.gptSovitsUrl().trim()
			: "http://127.0.0.1:9880/tts";

		JsonObject payload = new JsonObject();
		payload.addProperty("text", text);
		payload.addProperty("text_lang", mapGptSovitsLang(profile.getLanguage()));
		payload.addProperty("media_type", "wav");
		payload.addProperty("speed_factor", Math.max(0.6f, Math.min(1.65f, profile.getSpeedMultiplier())));

		String refAudio = config != null && config.gptSovitsRefAudioPath() != null
			? config.gptSovitsRefAudioPath().trim()
			: "";
		if (!refAudio.isEmpty())
		{
			payload.addProperty("ref_audio_path", refAudio);
			payload.addProperty("prompt_lang", mapGptSovitsLang(profile.getLanguage()));
			if (config.gptSovitsPromptText() != null && !config.gptSovitsPromptText().trim().isEmpty())
			{
				payload.addProperty("prompt_text", config.gptSovitsPromptText().trim());
			}
		}

		int timeoutSec = config != null ? Math.max(20, config.networkTimeoutSeconds()) : 20;
		OkHttpClient client = okHttpClient.newBuilder()
			.callTimeout(timeoutSec, TimeUnit.SECONDS)
			.build();

		Request request = new Request.Builder()
			.url(url)
			.post(RequestBody.create(JSON, gson.toJson(payload)))
			.header("Accept", "audio/wav")
			.build();

		try (Response response = client.newCall(request).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException("GPT-SoVITS HTTP " + response.code());
			}
			ResponseBody body = response.body();
			if (body == null)
			{
				throw new IOException("GPT-SoVITS returned empty body");
			}
			byte[] wav = body.bytes();
			if (wav.length < 44)
			{
				throw new IOException("GPT-SoVITS returned invalid WAV payload");
			}
			return wav;
		}
	}

	private static String mapGptSovitsLang(SupportedLanguage lang)
	{
		if (lang == null)
		{
			return "en";
		}
		switch (lang)
		{
			case JA:
				return "ja";
			case EN:
				return "en";
			default:
				return "auto";
		}
	}
}
