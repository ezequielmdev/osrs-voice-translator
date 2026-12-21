package com.ck8.voicetranslator.translation;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import javax.inject.Singleton;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Official MyMemory Public REST Translation API provider (https://api.mymemory.translated.net/get).
 * Free tier: 5,000 chars/day anonymous or 50,000 chars/day with optional email parameter.
 * Uses RuneLite's injected OkHttpClient and Gson (strictly Plugin Hub compliant).
 */
@Singleton
public class MyMemoryTranslationProvider implements TranslationProvider
{
	private static final String DEFAULT_BASE_URL = "https://api.mymemory.translated.net/get";

	private final OkHttpClient okHttpClient;
	private final Gson gson;
	private final String baseUrl;

	@Inject
	public MyMemoryTranslationProvider(OkHttpClient okHttpClient, Gson gson)
	{
		this(okHttpClient, gson, DEFAULT_BASE_URL);
	}

	public MyMemoryTranslationProvider(OkHttpClient okHttpClient, Gson gson, String baseUrl)
	{
		this.okHttpClient = okHttpClient;
		this.gson = gson;
		this.baseUrl = baseUrl != null ? baseUrl : DEFAULT_BASE_URL;
	}

	@Override
	public String getProviderName()
	{
		return "MyMemory (Free)";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return true;
	}

	@Override
	public String translate(String text, SupportedLanguage sourceLang, SupportedLanguage targetLang, VoiceTranslatorConfig config)
		throws IOException
	{
		if (text == null || text.trim().isEmpty() || targetLang == null || targetLang == SupportedLanguage.EN)
		{
			return text;
		}

		// MyMemory /get has a 500-byte per-request limit; split long books/scrolls into sentences
		if (text.length() > 420)
		{
			return translateChunked(text, sourceLang, targetLang, config);
		}
		return translateSingleChunk(text, sourceLang, targetLang, config);
	}

	private String translateChunked(String text, SupportedLanguage sourceLang, SupportedLanguage targetLang, VoiceTranslatorConfig config)
		throws IOException
	{
		String[] sentences = text.split("(?<=[.!?])\\s+");
		StringBuilder result = new StringBuilder();
		StringBuilder batch = new StringBuilder();

		for (String sentence : sentences)
		{
			if (batch.length() + sentence.length() + 1 > 400 && batch.length() > 0)
			{
				if (result.length() > 0)
				{
					result.append(' ');
				}
				result.append(translateSingleChunk(batch.toString(), sourceLang, targetLang, config));
				batch.setLength(0);
			}
			if (batch.length() > 0)
			{
				batch.append(' ');
			}
			batch.append(sentence);
		}
		if (batch.length() > 0)
		{
			if (result.length() > 0)
			{
				result.append(' ');
			}
			result.append(translateSingleChunk(batch.toString(), sourceLang, targetLang, config));
		}
		return result.toString();
	}

	private String translateSingleChunk(String chunk, SupportedLanguage sourceLang, SupportedLanguage targetLang, VoiceTranslatorConfig config)
		throws IOException
	{
		HttpUrl parsed = HttpUrl.parse(baseUrl);
		if (parsed == null)
		{
			throw new IOException("Invalid MyMemory URL: " + baseUrl);
		}
		String src = sourceLang != null ? sourceLang.getTranslationCode() : "en";
		HttpUrl.Builder urlBuilder = parsed.newBuilder()
			.addQueryParameter("q", chunk)
			.addQueryParameter("langpair", src + "|" + targetLang.getTranslationCode())
			.addQueryParameter("mt", "1");

		if (config != null && config.myMemoryEmail() != null && !config.myMemoryEmail().trim().isEmpty())
		{
			urlBuilder.addQueryParameter("de", config.myMemoryEmail().trim());
		}

		int timeoutSec = config != null ? Math.max(2, config.networkTimeoutSeconds()) : 8;
		OkHttpClient client = okHttpClient.newBuilder()
			.callTimeout(timeoutSec, TimeUnit.SECONDS)
			.build();

		Request request = new Request.Builder()
			.url(urlBuilder.build())
			.header("User-Agent", "OSRS-Voice-Translator-RuneLite/1.0")
			.get()
			.build();

		try (Response response = client.newCall(request).execute())
		{
			if (!response.isSuccessful())
			{
				throw new IOException("MyMemory HTTP " + response.code());
			}
			ResponseBody body = response.body();
			if (body == null)
			{
				throw new IOException("MyMemory empty response body");
			}
			JsonObject json = gson.fromJson(body.string(), JsonObject.class);
			if (json == null || !json.has("responseData") || !json.get("responseData").isJsonObject())
			{
				throw new IOException("Unexpected MyMemory JSON payload");
			}
			if (json.has("quotaFinished") && !json.get("quotaFinished").isJsonNull() && json.get("quotaFinished").getAsBoolean())
			{
				throw new IOException("MyMemory daily quota reached (configure email or LibreTranslate)");
			}
			JsonObject data = json.getAsJsonObject("responseData");
			String translated = data.has("translatedText") && !data.get("translatedText").isJsonNull()
				? data.get("translatedText").getAsString()
				: "";
			if (translated.isEmpty())
			{
				throw new IOException("MyMemory returned empty translation");
			}
			return translated.trim();
		}
	}
}
