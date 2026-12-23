package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.model.VoiceProfile;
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
 * Connects to a Piper TTS HTTP server (e.g., python -m piper.http_server).
 * Streams standard WAV bytes directly into AudioPlaybackManager.
 */
@Singleton
public class PiperHttpVoiceProvider implements VoiceProvider
{
	private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

	private final VoiceHttpClient httpClient;
	private final Gson gson;

	@Inject
	public PiperHttpVoiceProvider(VoiceHttpClient httpClient, Gson gson)
	{
		this.httpClient = httpClient;
		this.gson = gson;
	}

	@Override
	public String getProviderId()
	{
		return "piper-http";
	}

	@Override
	public String getDisplayName()
	{
		return "Piper HTTP Server";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return config != null && config.piperHttpUrl() != null && !config.piperHttpUrl().trim().isEmpty();
	}

	@Override
	public byte[] synthesizeWav(String text, VoiceProfile profile, VoiceTranslatorConfig config) throws IOException
	{
		String url = config != null && config.piperHttpUrl() != null
			? config.piperHttpUrl().trim()
			: "http://127.0.0.1:5002/";

		JsonObject payload = new JsonObject();
		payload.addProperty("text", text);
		// Piper length_scale is inverse of speed (1.0 = normal, <1.0 = faster, >1.0 = slower)
		float lengthScale = Math.max(0.5f, Math.min(2.0f, 1.0f / Math.max(0.5f, profile.getSpeedMultiplier())));
		payload.addProperty("length_scale", lengthScale);

		int timeoutSec = config != null ? Math.max(2, config.networkTimeoutSeconds()) : 8;
		OkHttpClient client = httpClient.withTimeout(timeoutSec);

		Request request = new Request.Builder()
			.url(url)
			.post(RequestBody.create(JSON, gson.toJson(payload)))
			.header("Accept", "audio/wav")
			.build();

		try (Response response = client.newCall(request).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException("Piper HTTP " + response.code());
			}
			ResponseBody body = response.body();
			if (body == null)
			{
				throw new IOException("Piper returned empty body");
			}
			byte[] wav = body.bytes();
			if (wav.length < 44)
			{
				throw new IOException("Piper returned invalid WAV payload");
			}
			return wav;
		}
	}
}
