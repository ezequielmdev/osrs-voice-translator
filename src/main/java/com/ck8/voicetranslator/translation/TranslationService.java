package com.ck8.voicetranslator.translation;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.cache.TranslationCache;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.TranslationProviderType;
import com.ck8.voicetranslator.privacy.PrivacyManager;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

/**
 * Asynchronous, non-blocking translation orchestrator with:
 * - Cache-first lookup (memory + local disk)
 * - In-flight duplicate request coalescing
 * - Offline glossary fast-path
 * - Privacy sanitization
 * - Graceful degradation (never drops original text on provider failure)
 */
@Slf4j
@Singleton
public class TranslationService
{
	private final TranslationCache cache;
	private final PrivacyManager privacyManager;
	private final OfflineGlossaryTranslationProvider glossaryProvider;
	private final MyMemoryTranslationProvider myMemoryProvider;
	private final LibreTranslateProvider libreTranslateProvider;
	private final DeepLTranslationProvider deepLProvider;

	private final ConcurrentHashMap<String, CompletableFuture<TranslationResult>> inFlight = new ConcurrentHashMap<>();
	private volatile ExecutorService executor;

	@Inject
	public TranslationService(
		TranslationCache cache,
		PrivacyManager privacyManager,
		OfflineGlossaryTranslationProvider glossaryProvider,
		MyMemoryTranslationProvider myMemoryProvider,
		LibreTranslateProvider libreTranslateProvider,
		DeepLTranslationProvider deepLProvider)
	{
		this.cache = cache;
		this.privacyManager = privacyManager;
		this.glossaryProvider = glossaryProvider;
		this.myMemoryProvider = myMemoryProvider;
		this.libreTranslateProvider = libreTranslateProvider;
		this.deepLProvider = deepLProvider;
		this.executor = createExecutor();
	}

	private ExecutorService createExecutor()
	{
		return Executors.newFixedThreadPool(2, r -> {
			Thread t = new Thread(r, "osrs-vt-translator");
			t.setDaemon(true);
			return t;
		});
	}

	public CompletableFuture<TranslationResult> translateAsync(
		String normalizedText,
		SupportedLanguage targetLang,
		VoiceTranslatorConfig config)
	{
		if (normalizedText == null || normalizedText.trim().isEmpty())
		{
			return CompletableFuture.completedFuture(new TranslationResult("", "None", true, null));
		}

		SupportedLanguage lang = targetLang != null ? targetLang : SupportedLanguage.EN;
		String sanitized = privacyManager.sanitizeForExternalProvider(normalizedText);

		// English target needs zero external translation
		if (lang == SupportedLanguage.EN)
		{
			return CompletableFuture.completedFuture(new TranslationResult(sanitized, "Original (EN)", true, null));
		}

		// 1. Check local cache first
		boolean useCache = config == null || config.enableTranslationCache();
		if (useCache)
		{
			String cached = cache.get(lang, sanitized);
			if (cached != null)
			{
				return CompletableFuture.completedFuture(new TranslationResult(cached, "Cache", true, null));
			}
		}

		// 2. Fast offline glossary exact match
		String glossaryMatch = glossaryProvider.lookupExact(sanitized, lang);
		if (glossaryMatch != null)
		{
			if (useCache)
			{
				cache.put(lang, sanitized, glossaryMatch);
			}
			return CompletableFuture.completedFuture(new TranslationResult(glossaryMatch, glossaryProvider.getProviderName(), true, null));
		}

		// 3. Coalesce concurrent duplicate requests for the same text + language
		String inFlightKey = lang.name() + "|" + sanitized;
		return inFlight.computeIfAbsent(inFlightKey, k -> {
			ExecutorService exec = ensureExecutor();
			CompletableFuture<TranslationResult> future = CompletableFuture.supplyAsync(
				() -> executeProvider(sanitized, lang, config, useCache),
				exec
			);
			future.whenComplete((res, err) -> inFlight.remove(inFlightKey));
			return future;
		});
	}

	private TranslationResult executeProvider(
		String text,
		SupportedLanguage targetLang,
		VoiceTranslatorConfig config,
		boolean useCache)
	{
		TranslationProvider provider = selectProvider(config);
		if (!provider.isAvailable(config))
		{
			log.debug("Translation provider {} not available, falling back to original text", provider.getProviderName());
			return new TranslationResult(text, "Fallback (Unconfigured)", false, provider.getProviderName() + " not configured");
		}
		try
		{
			String translated = provider.translate(text, SupportedLanguage.EN, targetLang, config);
			if (translated != null && !translated.trim().isEmpty())
			{
				if (useCache && provider != glossaryProvider)
				{
					cache.put(targetLang, text, translated);
					cache.flushToDisk();
				}
				return new TranslationResult(translated, provider.getProviderName(), true, null);
			}
			return new TranslationResult(text, "Fallback (Empty)", false, "Empty response");
		}
		catch (Exception e)
		{
			log.warn("Translation failed via {}: {}", provider.getProviderName(), e.getMessage());
			// If a custom external/local provider (LibreTranslate/DeepL) is temporarily down,
			// transparently try MyMemory Free so gameplay translations don't stall (never used in Offline Glossary mode).
			if (provider != myMemoryProvider && provider != glossaryProvider)
			{
				try
				{
					String fallbackTranslated = myMemoryProvider.translate(text, SupportedLanguage.EN, targetLang, config);
					if (fallbackTranslated != null && !fallbackTranslated.trim().isEmpty())
					{
						if (useCache)
						{
							cache.put(targetLang, text, fallbackTranslated);
							cache.flushToDisk();
						}
						return new TranslationResult(fallbackTranslated, myMemoryProvider.getProviderName() + " (Fallback)", true, null);
					}
				}
				catch (Exception fallbackErr)
				{
					log.debug("MyMemory fallback also failed: {}", fallbackErr.getMessage());
				}
			}
			return new TranslationResult(text, "Fallback (Error)", false, e.getMessage());
		}
	}

	private TranslationProvider selectProvider(VoiceTranslatorConfig config)
	{
		TranslationProviderType type = config != null && config.translationProvider() != null
			? config.translationProvider()
			: TranslationProviderType.MYMEMORY_FREE;

		switch (type)
		{
			case LIBRETRANSLATE:
				return libreTranslateProvider;
			case DEEPL_OPTIONAL:
				return deepLProvider;
			case OFFLINE_GLOSSARY:
				return glossaryProvider;
			case MYMEMORY_FREE:
			default:
				return myMemoryProvider;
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
		for (CompletableFuture<TranslationResult> f : inFlight.values())
		{
			f.cancel(true);
		}
		inFlight.clear();
		cache.flushToDisk();
		if (executor != null)
		{
			executor.shutdownNow();
			executor = null;
		}
	}

	@Value
	public static class TranslationResult
	{
		String translatedText;
		String providerName;
		boolean succeeded;
		String errorMessage;
	}
}
