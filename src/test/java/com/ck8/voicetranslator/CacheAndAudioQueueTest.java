package com.ck8.voicetranslator;

import com.ck8.voicetranslator.audio.AudioPlaybackManager;
import com.ck8.voicetranslator.audio.AudioQueueManager;
import com.ck8.voicetranslator.cache.AudioCache;
import com.ck8.voicetranslator.cache.TranslationCache;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.PlaybackMode;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.model.VoiceProfile;
import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import net.runelite.client.util.Filepath;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CacheAndAudioQueueTest
{
	@Test
	public void testTranslationCachePersistenceAndEviction() throws Exception
	{
		Path tempDir = Files.createTempDirectory("osrs-vt-trans-cache");
		Filepath tempFilepath = Filepath.Unchecked.getRooted(tempDir);
		Gson gson = new Gson();
		TranslationCache cache = new TranslationCache(gson);
		cache.configure(tempFilepath, 100);

		cache.put(SupportedLanguage.PT_BR, "Hello adventurer!", "Olá aventureiro!");
		cache.flushToDisk();
		assertEquals("Olá aventureiro!", cache.get(SupportedLanguage.PT_BR, "Hello adventurer!"));

		// Reload in fresh instance
		TranslationCache reloaded = new TranslationCache(gson);
		reloaded.configure(tempFilepath, 100);
		assertEquals("Olá aventureiro!", reloaded.get(SupportedLanguage.PT_BR, "Hello adventurer!"));

		// Enforce bounded max entries
		for (int i = 0; i < 130; i++)
		{
			reloaded.put(SupportedLanguage.ES, "Line " + i, "Linea " + i);
		}
		assertEquals(100, reloaded.size());
		reloaded.clear();
		assertEquals(0, reloaded.size());
	}

	@Test
	public void testAudioCacheWriteReadAndClear() throws Exception
	{
		Path tempDir = Files.createTempDirectory("osrs-vt-audio-cache");
		Filepath tempFilepath = Filepath.Unchecked.getRooted(tempDir);
		AudioCache audioCache = new AudioCache();
		audioCache.configure(tempFilepath, 5);

		VoiceProfile profile = new VoiceProfile("test", VoiceArchetype.NPC_MALE, SupportedLanguage.PT_BR, "v1", "male", 1.0f, 1.0f);
		String key = AudioCache.buildKey("elevenlabs", profile, "Saudações!");
		byte[] dummyWav = AudioPlaybackManager.wrapPcmAsWav(new byte[400], 22050, 16, 1);

		audioCache.put(key, dummyWav);
		assertEquals(1, audioCache.countClips());
		byte[] readBack = audioCache.get(key);
		assertArrayEquals(dummyWav, readBack);

		audioCache.clear();
		assertEquals(0, audioCache.countClips());
	}

	@Test
	public void testAudioQueueModesAndLogoutClear()
	{
		AudioPlaybackManager playback = mock(AudioPlaybackManager.class);
		AudioQueueManager queueManager = new AudioQueueManager(playback);
		byte[] wav = AudioPlaybackManager.wrapPcmAsWav(new byte[200], 22050, 16, 1);

		// Manual mode never enqueues automatically, but stores lastItem for on-demand replay
		AudioQueueManager.QueuedAudio item1 = new AudioQueueManager.QueuedAudio("1", "Hans", wav, 1.0f, System.currentTimeMillis(), queueManager.getCurrentEpoch());
		queueManager.enqueue(item1, PlaybackMode.MANUAL);
		assertEquals(0, queueManager.getPendingCount());
		assertNotNull(queueManager.getLastItem());

		// Natural mode queues sequentially up to bounded limit (4) using distinct WAV payloads
		for (int i = 0; i < 6; i++)
		{
			byte[] distinctPcm = new byte[200];
			distinctPcm[0] = (byte) (i + 1);
			byte[] distinctWav = AudioPlaybackManager.wrapPcmAsWav(distinctPcm, 22050, 16, 1);
			queueManager.enqueue(new AudioQueueManager.QueuedAudio("n" + i, "Hans", distinctWav, 1.0f, System.currentTimeMillis(), queueManager.getCurrentEpoch()), PlaybackMode.NATURAL);
		}
		assertEquals(4, queueManager.getPendingCount());

		// Duplicate back-to-back identical audio payload must be ignored (prevents audio start stutter/doubling)
		byte[] dupPcm = new byte[200];
		dupPcm[0] = 99;
		byte[] dupWav = AudioPlaybackManager.wrapPcmAsWav(dupPcm, 22050, 16, 1);
		queueManager.enqueue(new AudioQueueManager.QueuedAudio("inst1", "Cook", dupWav, 1.0f, System.currentTimeMillis(), queueManager.getCurrentEpoch()), PlaybackMode.INSTANT);
		assertEquals(1, queueManager.getPendingCount());
		queueManager.enqueue(new AudioQueueManager.QueuedAudio("inst2", "Cook", dupWav, 1.0f, System.currentTimeMillis(), queueManager.getCurrentEpoch()), PlaybackMode.INSTANT);
		assertEquals(1, queueManager.getPendingCount());
		verify(playback, times(1)).stop();

		// Logout clears queue and advances epoch
		long beforeEpoch = queueManager.getCurrentEpoch();
		queueManager.stopAndClear();
		assertEquals(0, queueManager.getPendingCount());
		assertTrue(queueManager.getCurrentEpoch() > beforeEpoch);
	}

	@Test
	public void testWrapPcmAsWavProducesValidRiffHeader()
	{
		byte[] pcm = new byte[100];
		byte[] wav = AudioPlaybackManager.wrapPcmAsWav(pcm, 24000, 16, 1);
		assertEquals(144, wav.length);
		assertEquals('R', wav[0]);
		assertEquals('I', wav[1]);
		assertEquals('F', wav[2]);
		assertEquals('F', wav[3]);
		assertEquals('W', wav[8]);
		assertEquals('A', wav[9]);
		assertEquals('V', wav[10]);
		assertEquals('E', wav[11]);
	}
}
