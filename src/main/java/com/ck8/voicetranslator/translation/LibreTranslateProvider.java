package com.ck8.voicetranslator.translation;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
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
 * Official LibreTranslate / Argos Translate REST API provider.
 * Works 100% locally and offline against http://127.0.0.1:5000/translate or any self-hosted instance.
 */
@Singleton
public class LibreTranslateProvider implements TranslationProvider
{
	private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

	private final OkHttpClient okHttpClient;
	private final Gson gson;

	@Inject
	public LibreTranslateProvider(OkHttpClient okHttpClient, Gson gson)
	{
		this.okHttpClient = okHttpClient;
		this.gson = gson;
	}

	@Override
	public String getProviderName()
	{
		return "LibreTranslate";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return config != null && config.libreTranslateUrl() != null && !config.libreTranslateUrl().trim().isEmpty();
	}

	@Override
	public String translate(String text, SupportedLanguage sourceLang, SupportedLanguage targetLang, VoiceTranslatorConfig config)
		throws IOException
	{
		if (text == null || text.trim().isEmpty() || targetLang == null || targetLang == SupportedLanguage.EN)
		{
			return text;
		}
		String url = config != null && config.libreTranslateUrl() != null
			? config.libreTranslateUrl().trim()
			: "http://127.0.0.1:5000/translate";

		JsonObject payload = new JsonObject();
		payload.addProperty("q", text);
		payload.addProperty("source", sourceLang != null ? sourceLang.getIso639Code() : "en");
		payload.addProperty("target", targetLang.getIso639Code());
		payload.addProperty("format", "text");
		if (config != null && config.libreTranslateApiKey() != null && !config.libreTranslateApiKey().trim().isEmpty())
		{
			payload.addProperty("api_key", config.libreTranslateApiKey().trim());
		}

		int timeoutSec = config != null ? Math.max(2, config.networkTimeoutSeconds()) : 8;
		OkHttpClient client = okHttpClient.newBuilder()
			.callTimeout(timeoutSec, TimeUnit.SECONDS)
			.build();

		Request request = new Request.Builder()
			.url(url)
			.post(RequestBody.create(JSON, gson.toJson(payload)))
			.header("Accept", "application/json")
			.build();

		try (Response response = client.newCall(request).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException("LibreTranslate HTTP " + response.code());
			}
			ResponseBody body = response.body();
			if (body == null)
			{
				throw new IOException("LibreTranslate empty body");
			}
			JsonObject json = gson.fromJson(body.string(), JsonObject.class);
			if (json == null || !json.has("translatedText") || json.get("translatedText").isJsonNull())
			{
				throw new IOException("LibreTranslate missing translatedText field");
			}
			return json.get("translatedText").getAsString().trim();
		}
	}
}
