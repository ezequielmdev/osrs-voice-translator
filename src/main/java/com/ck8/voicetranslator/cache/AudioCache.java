package com.ck8.voicetranslator.cache;

import com.ck8.voicetranslator.dialogue.DialogueParser;
import com.ck8.voicetranslator.model.VoiceProfile;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.util.Filepath;

/**
 * Bounded local disk cache for synthesized WAV audio clips with automatic cleanup.
 * Uses RuneLite's {@link Filepath} API for all file I/O.
 */
@Slf4j
@Singleton
public class AudioCache
{
	private Filepath audioDir;
	private long maxBytes = 100L * 1024L * 1024L;

	public synchronized void configure(Filepath cacheDir, int maxMb)
	{
		this.maxBytes = Math.max(5L, maxMb) * 1024L * 1024L;
		if (cacheDir != null)
		{
			this.audioDir = cacheDir.join("audio");
			try
			{
				this.audioDir.createDirectories();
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
		Filepath file = audioDir.joinSegment(key + ".wav");
		if (!file.exists())
		{
			return null;
		}
		try (InputStream in = file.openInputStream())
		{
			return in.readAllBytes();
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
			audioDir.createDirectories();
			Filepath file = audioDir.joinSegment(key + ".wav");
			file.write(wavBytes);
			enforceSizeLimit();
		}
		catch (IOException e)
		{
			log.warn("Failed writing audio cache entry: {}", e.getMessage());
		}
	}

	public synchronized int countClips()
	{
		if (audioDir == null || !audioDir.exists())
		{
			return 0;
		}
		try (Stream<Filepath> stream = audioDir.walk(1))
		{
			return (int) stream.filter(p -> p.isFile() && p.getFileName().endsWith(".wav")).count();
		}
		catch (IOException e)
		{
			return 0;
		}
	}

	public synchronized long getTotalBytes()
	{
		if (audioDir == null || !audioDir.exists())
		{
			return 0L;
		}
		long total = 0L;
		try (Stream<Filepath> stream = audioDir.walk(1))
		{
			List<Filepath> files = new ArrayList<>();
			stream.filter(Filepath::isFile).forEach(files::add);
			for (Filepath p : files)
			{
				total += p.size();
			}
		}
		catch (IOException ignored)
		{
		}
		return total;
	}

	public synchronized void clear()
	{
		if (audioDir == null || !audioDir.exists())
		{
			return;
		}
		try (Stream<Filepath> stream = audioDir.walk(1))
		{
			List<Filepath> files = new ArrayList<>();
			stream.filter(Filepath::isFile).forEach(files::add);
			for (Filepath p : files)
			{
				p.deleteIfExists();
			}
		}
		catch (IOException e)
		{
			log.warn("Failed clearing audio cache: {}", e.getMessage());
		}
	}

	public synchronized void enforceSizeLimit()
	{
		if (audioDir == null || !audioDir.exists())
		{
			return;
		}
		try
		{
			List<Filepath> files = new ArrayList<>();
			try (Stream<Filepath> stream = audioDir.walk(1))
			{
				stream.filter(Filepath::isFile).forEach(files::add);
			}

			long total = 0L;
			for (Filepath p : files)
			{
				total += p.size();
			}
			if (total <= maxBytes)
			{
				return;
			}

			files.sort(Comparator.comparingLong(p -> {
				try
				{
					return p.getLastModifiedTime().toMillis();
				}
				catch (IOException e)
				{
					return 0L;
				}
			}));

			for (Filepath p : files)
			{
				if (total <= maxBytes)
				{
					break;
				}
				long size = p.size();
				p.deleteIfExists();
				total -= size;
			}
		}
		catch (IOException e)
		{
			log.debug("Audio cache cleanup error: {}", e.getMessage());
		}
	}
}
