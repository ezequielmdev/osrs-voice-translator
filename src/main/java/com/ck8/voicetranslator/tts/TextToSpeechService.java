package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.cache.AudioCache;
import com.ck8.voicetranslator.model.VoiceProfile;
import com.ck8.voicetranslator.model.VoiceProviderType;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

/**
 * Asynchronous Text-to-Speech coordinator with:
 * - Local WAV AudioCache lookup & storage
 * - In-flight duplicate synthesis coalescing
 * - Clean provider routing across all Plugin-Hub-compliant TTS backends
 * - Graceful failure reporting (never blocks the RuneLite client thread)
 */
@Slf4j
@Singleton
public class TextToSpeechService
{
	private final AudioCache audioCache;
	private final PronunciationNormalizer pronunciationNormalizer;
	private final LocalVoiceBridgeProvider localVoiceBridgeProvider;
	private final PiperHttpVoiceProvider piperHttpVoiceProvider;
	private final GptSovitsVoiceProvider gptSovitsVoiceProvider;
	private final OpenAiCompatibleVoiceProvider openAiCompatibleVoiceProvider;
	private final ElevenLabsVoiceProvider elevenLabsVoiceProvider;

	private final ConcurrentHashMap<String, CompletableFuture<SynthesisResult>> inFlight = new ConcurrentHashMap<>();
	private volatile ExecutorService executor;

	public TextToSpeechService(
		AudioCache audioCache,
		LocalVoiceBridgeProvider localVoiceBridgeProvider,
		PiperHttpVoiceProvider piperHttpVoiceProvider,
		GptSovitsVoiceProvider gptSovitsVoiceProvider,
		OpenAiCompatibleVoiceProvider openAiCompatibleVoiceProvider,
		ElevenLabsVoiceProvider elevenLabsVoiceProvider)
	{
		this(
			audioCache,
			new PronunciationNormalizer(),
			localVoiceBridgeProvider,
			piperHttpVoiceProvider,
			gptSovitsVoiceProvider,
			openAiCompatibleVoiceProvider,
			elevenLabsVoiceProvider
		);
	}

	@Inject
	public TextToSpeechService(
		AudioCache audioCache,
		PronunciationNormalizer pronunciationNormalizer,
		LocalVoiceBridgeProvider localVoiceBridgeProvider,
		PiperHttpVoiceProvider piperHttpVoiceProvider,
		GptSovitsVoiceProvider gptSovitsVoiceProvider,
		OpenAiCompatibleVoiceProvider openAiCompatibleVoiceProvider,
		ElevenLabsVoiceProvider elevenLabsVoiceProvider)
	{
		this.audioCache = audioCache;
		this.pronunciationNormalizer = pronunciationNormalizer;
		this.localVoiceBridgeProvider = localVoiceBridgeProvider;
		this.piperHttpVoiceProvider = piperHttpVoiceProvider;
		this.gptSovitsVoiceProvider = gptSovitsVoiceProvider;
		this.openAiCompatibleVoiceProvider = openAiCompatibleVoiceProvider;
		this.elevenLabsVoiceProvider = elevenLabsVoiceProvider;
		this.executor = createExecutor();
	}

	private ExecutorService createExecutor()
	{
		return Executors.newFixedThreadPool(2, r -> {
			Thread t = new Thread(r, "osrs-vt-tts");
			t.setDaemon(true);
			return t;
		});
	}

	public CompletableFuture<SynthesisResult> synthesizeAsync(
		String text,
		VoiceProfile profile,
		VoiceTranslatorConfig config)
	{
		if (text == null || text.trim().isEmpty() || profile == null)
		{
			return CompletableFuture.completedFuture(new SynthesisResult(null, "None", false, false, "Empty text"));
		}

		VoiceProviderType type = config != null && config.voiceProvider() != null
			? config.voiceProvider()
			: VoiceProviderType.LOCAL_VOICE_BRIDGE;

		if (type == VoiceProviderType.SUBTITLES_ONLY)
		{
			return CompletableFuture.completedFuture(new SynthesisResult(null, "Subtitles Only", false, false, null));
		}

		VoiceProvider provider = selectProvider(type);
		if (provider == null || !provider.isAvailable(config))
		{
			String name = provider != null ? provider.getDisplayName() : type.name();
			return CompletableFuture.completedFuture(new SynthesisResult(null, name, false, false, name + " not configured"));
		}

		final String spokenText = pronunciationNormalizer.normalizeForSpeech(text, profile.getLanguage());
		boolean useCache = config == null || config.enableAudioCache();
		String cacheKey = AudioCache.buildKey(type.name() + ":" + provider.getProviderId(), profile, spokenText);

		if (useCache)
		{
			byte[] cached = audioCache.get(cacheKey);
			if (cached != null)
			{
				return CompletableFuture.completedFuture(new SynthesisResult(cached, provider.getDisplayName(), true, true, null));
			}
		}

		return inFlight.computeIfAbsent(cacheKey, k -> {
			ExecutorService exec = ensureExecutor();
			CompletableFuture<SynthesisResult> future = CompletableFuture.supplyAsync(() -> {
				try
				{
					byte[] wav = provider.synthesizeWav(spokenText, profile, config);
					if (wav != null && wav.length >= 44)
					{
						if (useCache)
						{
							audioCache.put(cacheKey, wav);
						}
						return new SynthesisResult(wav, provider.getDisplayName(), true, false, null);
					}
					return new SynthesisResult(null, provider.getDisplayName(), false, false, "Empty WAV output");
				}
				catch (Exception e)
				{
					log.warn("TTS synthesis failed via {}: {}", provider.getDisplayName(), e.getMessage());
					return new SynthesisResult(null, provider.getDisplayName(), false, false, e.getMessage());
				}
			}, exec);
			future.whenComplete((r, e) -> inFlight.remove(cacheKey));
			return future;
		});
	}

	private VoiceProvider selectProvider(VoiceProviderType type)
	{
		switch (type)
		{
			case PIPER_HTTP:
				return piperHttpVoiceProvider;
			case GPT_SOVITS:
				return gptSovitsVoiceProvider;
			case OMNIVOICE:
			case COSYVOICE_3:
			case INDEXTTS_2_5:
			case SUPERTONIC_3:
			case MOSS_TTS:
			case KITTENTTS:
			case OPENAI_COMPATIBLE:
				return openAiCompatibleVoiceProvider;
			case ELEVENLABS_OPTIONAL:
				return elevenLabsVoiceProvider;
			case LOCAL_VOICE_BRIDGE:
			default:
				return localVoiceBridgeProvider;
		}
	}

	private synchronized ExecutorService ensureExecutor()
	{
		if (executor == null || executor.isShutdown())
		{
			executor = createExecutor();
		}
		return executor;
	}

	public synchronized void shutDown()
	{
		for (CompletableFuture<SynthesisResult> f : inFlight.values())
		{
			f.cancel(true);
		}
		inFlight.clear();
		if (executor != null)
		{
			executor.shutdownNow();
			executor = null;
		}
	}

	@Value
	public static class SynthesisResult
	{
		byte[] wavBytes;
		String providerName;
		boolean succeeded;
		boolean fromCache;
		String errorMessage;
	}
}
