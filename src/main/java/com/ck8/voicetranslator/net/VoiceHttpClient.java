package com.ck8.voicetranslator.net;

import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import javax.inject.Singleton;
import okhttp3.OkHttpClient;
import okhttp3.Request;

/**
 * Centralized OkHttpClient wrapper for Voice Helper.
 * Ensures every outbound HTTP request carries a single consistent User-Agent
 * identifying the plugin and linking to its public repository.
 */
@Singleton
public class VoiceHttpClient
{
	public static final String USER_AGENT = "VoiceHelper/1.0 (+https://github.com/ezequielmdev/osrs-voice-translator)";

	private final OkHttpClient baseClient;

	@Inject
	public VoiceHttpClient(OkHttpClient okHttpClient)
	{
		this.baseClient = okHttpClient.newBuilder()
			.addInterceptor(chain -> {
				Request original = chain.request();
				Request withUserAgent = original.newBuilder()
					.header("User-Agent", USER_AGENT)
					.build();
				return chain.proceed(withUserAgent);
			})
			.build();
	}

	public OkHttpClient withTimeout(int timeoutSeconds)
	{
		int clamped = Math.max(2, timeoutSeconds);
		return baseClient.newBuilder()
			.callTimeout(clamped, TimeUnit.SECONDS)
			.readTimeout(clamped, TimeUnit.SECONDS)
			.connectTimeout(Math.min(15, clamped), TimeUnit.SECONDS)
			.writeTimeout(Math.min(15, clamped), TimeUnit.SECONDS)
			.build();
	}
}
