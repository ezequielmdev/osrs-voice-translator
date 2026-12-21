package com.ck8.voicetranslator.translation;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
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
 * Optional official DeepL API Free/Pro translation provider.
 * Requires the user's own API key configured in RuneLite settings (never hardcoded).
 */
@Singleton
public class DeepLTranslationProvider implements TranslationProvider
{
	private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
	private static final String FREE_ENDPOINT = "https://api-free.deepl.com/v2/translate";
	private static final String PRO_ENDPOINT = "https://api.deepl.com/v2/translate";

	private final OkHttpClient okHttpClient;
	private final Gson gson;
	private final String overrideEndpoint;

	@Inject
	public DeepLTranslationProvider(OkHttpClient okHttpClient, Gson gson)
	{
		this(okHttpClient, gson, null);
	}

	public DeepLTranslationProvider(OkHttpClient okHttpClient, Gson gson, String overrideEndpoint)
	{
		this.okHttpClient = okHttpClient;
		this.gson = gson;
		this.overrideEndpoint = overrideEndpoint;
	}

	@Override
	public String getProviderName()
	{
		return "DeepL";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return config != null && config.deeplApiKey() != null && !config.deeplApiKey().trim().isEmpty();
	}

	@Override
	public String translate(String text, SupportedLanguage sourceLang, SupportedLanguage targetLang, VoiceTranslatorConfig config)
		throws IOException
	{
		if (text == null || text.trim().isEmpty() || targetLang == null || targetLang == SupportedLanguage.EN)
		{
			return text;
		}
		if (!isAvailable(config))
		{
			throw new IOException("DeepL API key not configured");
		}
		String apiKey = config.deeplApiKey().trim();
		String endpoint = overrideEndpoint != null
			? overrideEndpoint
			: (apiKey.endsWith(":fx") ? FREE_ENDPOINT : PRO_ENDPOINT);

		JsonArray textArr = new JsonArray();
		textArr.add(text);
		JsonObject payload = new JsonObject();
		payload.add("text", textArr);
		payload.addProperty("source_lang", "EN");
		payload.addProperty("target_lang", targetLang.getDeeplCode());

		int timeoutSec = Math.max(2, config.networkTimeoutSeconds());
		OkHttpClient client = okHttpClient.newBuilder()
			.callTimeout(timeoutSec, TimeUnit.SECONDS)
			.build();

		Request request = new Request.Builder()
			.url(endpoint)
			.header("Authorization", "DeepL-Auth-Key " + apiKey)
			.post(RequestBody.create(JSON, gson.toJson(payload)))
			.build();

		try (Response response = client.newCall(request).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException("DeepL HTTP " + response.code());
			}
			ResponseBody body = response.body();
			if (body == null)
			{
				throw new IOException("DeepL empty body");
			}
			JsonObject json = gson.fromJson(body.string(), JsonObject.class);
			JsonArray translations = json != null ? json.getAsJsonArray("translations") : null;
			if (translations == null || translations.size() == 0)
			{
				throw new IOException("DeepL returned no translations");
			}
			return translations.get(0).getAsJsonObject().get("text").getAsString().trim();
		}
	}
}
