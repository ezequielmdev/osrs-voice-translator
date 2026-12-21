package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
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
 * Connects over local loopback HTTP (default http://127.0.0.1:5055/tts) to the optional
 * cross-platform OS Voice Bridge (Windows SAPI5/OneCore, macOS say, Linux espeak-ng/Piper).
 *
 * Strictly Plugin Hub compliant: performs only standard HTTP POST via injected OkHttpClient
 * (zero external subprocess execution, zero native JNI/JNA).
 */
@Singleton
public class LocalVoiceBridgeProvider implements VoiceProvider
{
	private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

	private final OkHttpClient okHttpClient;
	private final Gson gson;

	@Inject
	public LocalVoiceBridgeProvider(OkHttpClient okHttpClient, Gson gson)
	{
		this.okHttpClient = okHttpClient;
		this.gson = gson;
	}

	@Override
	public String getProviderId()
	{
		return "local-voice-bridge";
	}

	@Override
	public String getDisplayName()
	{
		return "Local OS Voice Bridge";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return config != null && config.localVoiceBridgeUrl() != null && !config.localVoiceBridgeUrl().trim().isEmpty();
	}

	@Override
	public byte[] synthesizeWav(String text, VoiceProfile profile, VoiceTranslatorConfig config) throws IOException
	{
		String url = config != null && config.localVoiceBridgeUrl() != null
			? config.localVoiceBridgeUrl().trim()
			: "http://127.0.0.1:5055/tts";

		JsonObject body = new JsonObject();
		body.addProperty("text", text);
		body.addProperty("language", profile.getLanguage().getLocaleTag());
		body.addProperty("voice", profile.getVoiceId());
		body.addProperty("gender", profile.getGenderHint());
		body.addProperty("archetype", profile.getArchetype().name());
		body.addProperty("speed", profile.getSpeedMultiplier());
		body.addProperty("pitch", profile.getPitchMultiplier());

		// Local neural engines (especially Japanese G2P / long lines on CPU) can take >8s on first run
		int timeoutSec = config != null ? Math.max(25, config.networkTimeoutSeconds()) : 25;
		OkHttpClient client = okHttpClient.newBuilder()
			.callTimeout(timeoutSec, TimeUnit.SECONDS)
			.build();

		Request request = new Request.Builder()
			.url(url)
			.post(RequestBody.create(JSON, gson.toJson(body)))
			.header("Accept", "audio/wav")
			.build();

		try (Response response = client.newCall(request).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException("Local Voice Bridge HTTP " + response.code());
			}
			ResponseBody respBody = response.body();
			if (respBody == null)
			{
				throw new IOException("Local Voice Bridge returned empty audio");
			}
			byte[] wav = respBody.bytes();
			if (wav.length < 44)
			{
				throw new IOException("Local Voice Bridge returned invalid WAV payload (" + wav.length + " bytes)");
			}
			return wav;
		}
	}
}
