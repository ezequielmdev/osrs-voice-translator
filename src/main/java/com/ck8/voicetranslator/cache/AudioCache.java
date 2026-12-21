package com.ck8.voicetranslator.cache;

import com.ck8.voicetranslator.dialogue.DialogueParser;
import com.ck8.voicetranslator.model.VoiceProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

/**
 * Bounded local disk cache for synthesized WAV audio clips with automatic LRU cleanup.
 */
@Slf4j
@Singleton
public class AudioCache
{
	private Path audioDir;
	private long maxBytes = 100L * 1024L * 1024L;

	public synchronized void configure(Path cacheDir, int maxMb)
	{
		this.maxBytes = Math.max(5L, maxMb) * 1024L * 1024L;
		if (cacheDir != null)
		{
			this.audioDir = cacheDir.resolve("audio");
			try
			{
				Files.createDirectories(this.audioDir);
			}
			catch (IOException e)
			{
				log.warn("Could not create audio cache directory: {}", e.getMessage());
			}
		}
	}

	public static String buildKey(String providerId, VoiceProfile profile, String text)
	{
		String payload = (providerId != null ? providerId : "")
			+ "|" + (profile != null ? profile.getProfileId() : "")
			+ "|" + (profile != null ? String.format("%.2f:%.2f", profile.getSpeedMultiplier(), profile.getPitchMultiplier()) : "")
			+ "|" + (text != null ? text.trim() : "");
		return DialogueParser.sha256Hex(payload);
	}

	public synchronized byte[] get(String key)
	{
		if (audioDir == null || key == null || key.isEmpty())
		{
			return null;
		}
		Path file = audioDir.resolve(key + ".wav");
		if (!Files.exists(file))
		{
			return null;
		}
		try
		{
			Files.setLastModifiedTime(file, FileTime.fromMillis(System.currentTimeMillis()));
			return Files.readAllBytes(file);
		}
		catch (IOException e)
		{
			log.debug("Failed reading cached audio {}: {}", key, e.getMessage());
			return null;
		}
	}

	public synchronized void put(String key, byte[] wavBytes)
	{
		if (audioDir == null || key == null || wavBytes == null || wavBytes.length < 44)
		{
			return;
		}
		try
		{
			Files.createDirectories(audioDir);
			Path file = audioDir.resolve(key + ".wav");
			Files.write(file, wavBytes);
			enforceSizeLimit();
		}
		catch (IOException e)
		{
			log.warn("Failed writing audio cache entry: {}", e.getMessage());
		}
	}

	public synchronized int countClips()
	{
		if (audioDir == null || !Files.exists(audioDir))
		{
			return 0;
		}
		try (Stream<Path> stream = Files.list(audioDir))
		{
			return (int) stream.filter(p -> p.getFileName().toString().endsWith(".wav")).count();
		}
		catch (IOException e)
		{
			return 0;
		}
	}

	public synchronized long getTotalBytes()
	{
		if (audioDir == null || !Files.exists(audioDir))
		{
			return 0L;
		}
		long total = 0L;
		try (Stream<Path> stream = Files.list(audioDir))
		{
			List<Path> files = new ArrayList<>();
			stream.filter(Files::isRegularFile).forEach(files::add);
			for (Path p : files)
			{
				total += Files.size(p);
			}
		}
		catch (IOException ignored)
		{
		}
		return total;
	}

	public synchronized void clear()
	{
		if (audioDir == null || !Files.exists(audioDir))
		{
			return;
		}
		try (Stream<Path> stream = Files.list(audioDir))
		{
			List<Path> files = new ArrayList<>();
			stream.filter(Files::isRegularFile).forEach(files::add);
			for (Path p : files)
			{
				Files.deleteIfExists(p);
			}
		}
		catch (IOException e)
		{
			log.warn("Failed clearing audio cache: {}", e.getMessage());
		}
	}

	public synchronized void enforceSizeLimit()
	{
		if (audioDir == null || !Files.exists(audioDir))
		{
			return;
		}
		try
		{
			List<Path> files = new ArrayList<>();
			try (Stream<Path> stream = Files.list(audioDir))
			{
				stream.filter(Files::isRegularFile).forEach(files::add);
			}

			long total = 0L;
			for (Path p : files)
			{
				total += Files.size(p);
			}
			if (total <= maxBytes)
			{
				return;
			}

			files.sort(Comparator.comparingLong(p -> {
				try
				{
					return Files.getLastModifiedTime(p).toMillis();
				}
				catch (IOException e)
				{
					return 0L;
				}
			}));

			for (Path p : files)
			{
				if (total <= maxBytes)
				{
					break;
				}
				long size = Files.size(p);
				if (Files.deleteIfExists(p))
				{
					total -= size;
				}
			}
		}
		catch (IOException e)
		{
			log.debug("Audio cache cleanup error: {}", e.getMessage());
		}
	}
}
