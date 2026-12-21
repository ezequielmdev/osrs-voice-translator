package com.ck8.voicetranslator.audio;

import com.ck8.voicetranslator.model.PlaybackMode;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

/**
 * Smart playback queue manager preventing duplicate playback, overlapping voices,
 * runaway dialogue backlog, stale playback after dialogue advance, and playback after logout.
 *
 * Supports:
 * - Natural Mode: sequential non-overlapping queue with bounded depth & stale expiry
 * - Instant Mode: interrupts previous utterance immediately when a new dialogue arrives
 * - Manual Mode: retains the latest clip without auto-playing until requested by the player
 */
@Slf4j
@Singleton
public class AudioQueueManager
{
	private static final int MAX_NATURAL_QUEUE_SIZE = 4;
	private static final long STALE_ITEM_MS = 20_000L;

	private final AudioPlaybackManager playbackManager;
	private final BlockingQueue<QueuedAudio> queue = new LinkedBlockingQueue<>();
	private final AtomicBoolean running = new AtomicBoolean(false);
	private final AtomicLong sessionEpoch = new AtomicLong(0);

	private volatile ExecutorService worker;
	private volatile QueuedAudio lastItem;
	private volatile String lastPlayedContentHash = "";
	private volatile long lastPlayedAtMillis = 0L;
	private volatile Consumer<String> onPlaybackError;

	@Inject
	public AudioQueueManager(AudioPlaybackManager playbackManager)
	{
		this.playbackManager = playbackManager;
	}

	public void setOnPlaybackError(Consumer<String> onPlaybackError)
	{
		this.onPlaybackError = onPlaybackError;
	}

	public synchronized void start()
	{
		if (running.compareAndSet(false, true))
		{
			worker = Executors.newSingleThreadExecutor(r -> {
				Thread t = new Thread(r, "osrs-vt-audio-queue");
				t.setDaemon(true);
				return t;
			});
			worker.submit(this::drainLoop);
		}
	}

	public synchronized void shutDown()
	{
		running.set(false);
		stopAndClear();
		if (worker != null)
		{
			worker.shutdownNow();
			worker = null;
		}
	}

	/**
	 * Submits a synthesized clip according to the configured PlaybackMode.
	 */
	public void enqueue(QueuedAudio item, PlaybackMode mode)
	{
		if (item == null || item.getWavBytes() == null || item.getWavBytes().length < 44)
		{
			return;
		}
		long now = System.currentTimeMillis();
		String contentHash = Integer.toHexString(java.util.Arrays.hashCode(item.getWavBytes()));
		if (contentHash.equals(lastPlayedContentHash) && (now - lastPlayedAtMillis) < 2500L)
		{
			// Prevent duplicate playback stuttering for identical audio submitted back-to-back
			return;
		}
		lastPlayedContentHash = contentHash;
		lastPlayedAtMillis = now;
		this.lastItem = item;

		PlaybackMode resolvedMode = mode != null ? mode : PlaybackMode.INSTANT;
		if (resolvedMode == PlaybackMode.MANUAL)
		{
			return;
		}

		if (resolvedMode == PlaybackMode.INSTANT)
		{
			queue.clear();
			playbackManager.stop();
			queue.offer(item);
			return;
		}

		// Natural Mode: keep bounded queue so rapid skipping never builds an endless backlog
		while (queue.size() >= MAX_NATURAL_QUEUE_SIZE)
		{
			queue.poll();
		}
		queue.offer(item);
	}

	/**
	 * Forces immediate playback of a specific item (used for Voice Preview, Manual Play, and History Replay).
	 */
	public void playImmediately(QueuedAudio item)
	{
		if (item == null || item.getWavBytes() == null || item.getWavBytes().length < 44)
		{
			return;
		}
		this.lastItem = item;
		queue.clear();
		playbackManager.stop();
		queue.offer(item);
	}

	public boolean replayLast()
	{
		QueuedAudio item = lastItem;
		if (item == null)
		{
			return false;
		}
		QueuedAudio refreshed = new QueuedAudio(
			item.getId(),
			item.getSpeakerName(),
			item.getWavBytes(),
			item.getPitchFactor(),
			System.currentTimeMillis(),
			sessionEpoch.get()
		);
		playImmediately(refreshed);
		return true;
	}

	/**
	 * Stops current audio and clears all pending queued clips (called on logout, world hop, or user Stop).
	 */
	public void stopAndClear()
	{
		sessionEpoch.incrementAndGet();
		queue.clear();
		lastPlayedContentHash = "";
		lastPlayedAtMillis = 0L;
		playbackManager.stop();
	}

	public long getCurrentEpoch()
	{
		return sessionEpoch.get();
	}

	public int getPendingCount()
	{
		return queue.size();
	}

	public QueuedAudio getLastItem()
	{
		return lastItem;
	}

	private void drainLoop()
	{
		while (running.get() && !Thread.currentThread().isInterrupted())
		{
			try
			{
				QueuedAudio next = queue.take();
				if (!running.get())
				{
					break;
				}
				if (next.getEpoch() < sessionEpoch.get())
				{
					continue;
				}
				if (System.currentTimeMillis() - next.getEnqueuedAtMillis() > STALE_ITEM_MS)
				{
					continue;
				}
				try
				{
					playbackManager.playWavBlocking(next.getWavBytes(), next.getPitchFactor());
				}
				catch (Exception e)
				{
					log.warn("Audio playback failed for {}: {}", next.getSpeakerName(), e.getMessage());
					Consumer<String> cb = onPlaybackError;
					if (cb != null)
					{
						cb.accept(e.getMessage());
					}
				}
			}
			catch (InterruptedException ie)
			{
				Thread.currentThread().interrupt();
				break;
			}
		}
	}

	@Value
	public static class QueuedAudio
	{
		String id;
		String speakerName;
		byte[] wavBytes;
		float pitchFactor;
		long enqueuedAtMillis;
		long epoch;
	}
}
