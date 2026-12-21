package com.ck8.voicetranslator.cache;

import com.ck8.voicetranslator.dialogue.DialogueParser;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

/**
 * Bounded LRU local cache for dialogue translations with JSON disk persistence.
 * Eliminates duplicate API calls and makes repeated quest/NPC dialogues instantaneous and offline.
 */
@Slf4j
@Singleton
public class TranslationCache
{
	private static final Type CACHE_TYPE = new TypeToken<Map<String, String>>()
	{
	}.getType();

	private final Gson gson;
	private final Map<String, String> lruMap = new LinkedHashMap<>(256, 0.75f, true);
	private int maxEntries = 5000;
	private Path storageFile;
	private boolean dirty = false;

	@Inject
	public TranslationCache(Gson gson)
	{
		this.gson = gson;
	}

	public synchronized void configure(Path cacheDir, int maxEntries)
	{
		this.maxEntries = Math.max(100, maxEntries);
		if (cacheDir != null)
		{
			Path newFile = cacheDir.resolve("translations-cache.json");
			if (!newFile.equals(this.storageFile))
			{
				this.storageFile = newFile;
				loadFromDisk();
			}
		}
		evictIfNeeded();
	}

	public static String buildKey(SupportedLanguage targetLang, String normalizedSourceText)
	{
		String lang = targetLang != null ? targetLang.name() : "EN";
		return lang + ":" + DialogueParser.sha256Hex(normalizedSourceText != null ? normalizedSourceText.trim() : "");
	}

	public synchronized String get(SupportedLanguage targetLang, String normalizedSourceText)
	{
		return lruMap.get(buildKey(targetLang, normalizedSourceText));
	}

	public synchronized void put(SupportedLanguage targetLang, String normalizedSourceText, String translatedText)
	{
		if (normalizedSourceText == null || translatedText == null || translatedText.trim().isEmpty())
		{
			return;
		}
		lruMap.put(buildKey(targetLang, normalizedSourceText), translatedText.trim());
		dirty = true;
		evictIfNeeded();
	}

	public synchronized int size()
	{
		return lruMap.size();
	}

	public synchronized void clear()
	{
		lruMap.clear();
		dirty = false;
		if (storageFile != null)
		{
			try
			{
				Files.deleteIfExists(storageFile);
			}
			catch (IOException e)
			{
				log.warn("Could not delete translation cache file: {}", e.getMessage());
			}
		}
	}

	public synchronized void flushToDisk()
	{
		if (!dirty || storageFile == null)
		{
			return;
		}
		try
		{
			Files.createDirectories(storageFile.getParent());
			try (Writer writer = Files.newBufferedWriter(storageFile, StandardCharsets.UTF_8))
			{
				gson.toJson(lruMap, CACHE_TYPE, writer);
			}
			dirty = false;
		}
		catch (IOException e)
		{
			log.warn("Failed to persist translation cache: {}", e.getMessage());
		}
	}

	private void loadFromDisk()
	{
		if (storageFile == null || !Files.exists(storageFile))
		{
			return;
		}
		try (Reader reader = Files.newBufferedReader(storageFile, StandardCharsets.UTF_8))
		{
			Map<String, String> loaded = gson.fromJson(reader, CACHE_TYPE);
			if (loaded != null)
			{
				lruMap.clear();
				lruMap.putAll(loaded);
				evictIfNeeded();
			}
		}
		catch (Exception e)
		{
			log.warn("Failed to load translation cache (starting clean): {}", e.getMessage());
		}
	}

	private void evictIfNeeded()
	{
		while (lruMap.size() > maxEntries)
		{
			String eldestKey = lruMap.keySet().iterator().next();
			lruMap.remove(eldestKey);
			dirty = true;
		}
	}
}
