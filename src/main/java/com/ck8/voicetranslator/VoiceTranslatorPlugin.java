package com.ck8.voicetranslator;

import com.ck8.voicetranslator.audio.AudioPlaybackManager;
import com.ck8.voicetranslator.audio.AudioQueueManager;
import com.ck8.voicetranslator.cache.AudioCache;
import com.ck8.voicetranslator.cache.TranslationCache;
import com.ck8.voicetranslator.dialogue.DialogueDetector;
import com.ck8.voicetranslator.dialogue.InGameDialogTranslator;
import com.ck8.voicetranslator.i18n.LanguageManager;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.DialogueEvent;
import com.ck8.voicetranslator.model.DialogueRecord;
import com.ck8.voicetranslator.model.DialogueSource;
import com.ck8.voicetranslator.model.PlaybackMode;
import com.ck8.voicetranslator.model.SubtitleMode;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.model.VoiceProfile;
import com.ck8.voicetranslator.overlay.SubtitleOverlay;
import com.ck8.voicetranslator.privacy.PrivacyManager;
import com.ck8.voicetranslator.translation.TranslationService;
import com.ck8.voicetranslator.tts.TextToSpeechService;
import com.ck8.voicetranslator.ui.VoiceTranslatorPanel;
import com.ck8.voicetranslator.voice.VoiceProfileManager;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.OverheadTextChanged;
import net.runelite.client.RuneLite;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ClientShutdown;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

/**
 * OSRS Voice Translator — Official RuneLite Plugin (Developer: CK8).
 * Slogan: "Your adventure. Your language. Your voice."
 *
 * Accessibility, real-time multilingual translation, translated subtitles, and automatic
 * voice dubbing for Old School RuneScape in 7 languages (EN, ES, PT-BR, DE, FR, NL, JA).
 *
 * Strictly complies with RuneLite Plugin Hub & Jagex Third-Party Client Guidelines:
 * - Zero gameplay automation, zero auto-advancing dialogues, zero client/packet mutation.
 * - Zero external subprocess execution, native JNI/JNA, or reflection.
 * - Strictly excludes private, clan, friends, and player chats.
 */
@Slf4j
@PluginDescriptor(
	name = "OSRS Voice Translator",
	internalName = "osrs-voice-translator",
	description = "Real-time multilingual dialogue translation, subtitles, and automatic voice dubbing in 7 languages.",
	tags = {"voice", "translator", "translation", "tts", "dubbing", "subtitles", "dialogue", "quest", "accessibility", "ck8"}
)
public class VoiceTranslatorPlugin extends Plugin
{
	@Inject private Client client;
	@Inject private ClientThread clientThread;
	@Inject private ClientToolbar clientToolbar;
	@Inject private ConfigManager configManager;
	@Inject private OverlayManager overlayManager;
	@Inject private VoiceTranslatorConfig config;

	@Inject private LanguageManager languageManager;
	@Inject private PrivacyManager privacyManager;
	@Inject private DialogueDetector dialogueDetector;
	@Inject private InGameDialogTranslator inGameDialogTranslator;
	@Inject private VoiceProfileManager voiceProfileManager;
	@Inject private TranslationCache translationCache;
	@Inject private AudioCache audioCache;
	@Inject private TranslationService translationService;
	@Inject private TextToSpeechService textToSpeechService;
	@Inject private AudioPlaybackManager audioPlaybackManager;
	@Inject private AudioQueueManager audioQueueManager;
	@Inject private SubtitleOverlay subtitleOverlay;

	private VoiceTranslatorPanel panel;
	private NavigationButton navButton;
	private boolean wasDialogOpen = false;
	private String lastAccountName = "";
	private final AtomicLong dialogueSequence = new AtomicLong(0);

	@Provides
	VoiceTranslatorConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(VoiceTranslatorConfig.class);
	}

	@Override
	protected void startUp()
	{
		Path dataDir = Paths.get(RuneLite.RUNELITE_DIR.getAbsolutePath(), "osrs-voice-translator");
		translationCache.configure(dataDir, config.maxTranslationCacheEntries());
		audioCache.configure(dataDir, config.maxAudioCacheMb());
		voiceProfileManager.setStorageDirectory(dataDir);

		languageManager.setCurrentLanguage(config.language());
		audioPlaybackManager.setVolumePercent(config.volume());
		audioPlaybackManager.setOnStateChanged(() -> {
			if (panel != null)
			{
				panel.updatePlaybackState(audioPlaybackManager.isPlaying(), audioPlaybackManager.isPaused());
			}
		});
		audioQueueManager.setOnPlaybackError(err -> {
			if (panel != null)
			{
				panel.showStatusMessage("Audio error: " + err);
			}
		});
		audioQueueManager.start();

		subtitleOverlay.applyConfiguredPosition();
		overlayManager.add(subtitleOverlay);

		panel = new VoiceTranslatorPanel(languageManager, voiceProfileManager, config);
		bindPanelCallbacks();
		panel.updateCacheStats(translationCache.size(), audioCache.countClips());

		BufferedImage icon = ImageUtil.loadImageResource(
			VoiceTranslatorPlugin.class, "/com/ck8/voicetranslator/panel_icon.png");

		navButton = NavigationButton.builder()
			.tooltip("OSRS Voice Translator")
			.icon(icon)
			.priority(6)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);

		refreshAccountLabel();
		log.info("OSRS Voice Translator started (language={}, provider={}, tts={})",
			config.language(), config.translationProvider(), config.voiceProvider());
	}

	@Override
	protected void shutDown()
	{
		audioQueueManager.shutDown();
		translationService.shutDown();
		textToSpeechService.shutDown();
		dialogueDetector.resetSession();
		subtitleOverlay.clear();
		overlayManager.remove(subtitleOverlay);

		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		panel = null;
		log.info("OSRS Voice Translator stopped.");
	}

	@Subscribe
	public void onClientShutdown(ClientShutdown event)
	{
		audioQueueManager.stopAndClear();
		translationCache.flushToDisk();
		voiceProfileManager.saveOverrides();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING || state == GameState.CONNECTION_LOST)
		{
			audioQueueManager.stopAndClear();
			dialogueDetector.resetSession();
			subtitleOverlay.clear();
			wasDialogOpen = false;
			if (state == GameState.LOGIN_SCREEN)
			{
				lastAccountName = "";
				if (panel != null)
				{
					panel.setAccountName("");
				}
			}
		}
		else if (state == GameState.LOGGED_IN)
		{
			refreshAccountLabel();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		refreshAccountLabel();

		if (!config.dubbingEnabled() && config.subtitleMode() == SubtitleMode.DISABLED)
		{
			return;
		}

		Optional<DialogueEvent> detected = dialogueDetector.pollActiveWidgets(client, config);
		boolean nowOpen = dialogueDetector.isDialogCurrentlyOpen();

		if (wasDialogOpen && !nowOpen && config.stopOnDialogClose())
		{
			audioQueueManager.stopAndClear();
		}
		wasDialogOpen = nowOpen;

		detected.ifPresent(this::handleDialogueEvent);
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		if (!config.dubbingEnabled() && config.subtitleMode() == SubtitleMode.DISABLED)
		{
			return;
		}
		dialogueDetector.onChatMessage(event, client, config)
			.ifPresent(this::handleDialogueEvent);
	}

	@Subscribe
	public void onOverheadTextChanged(OverheadTextChanged event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		if (!config.dubbingEnabled() && config.subtitleMode() == SubtitleMode.DISABLED)
		{
			return;
		}
		dialogueDetector.onOverheadTextChanged(event, client, config)
			.ifPresent(this::handleDialogueEvent);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!VoiceTranslatorConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}
		languageManager.setCurrentLanguage(config.language());
		audioPlaybackManager.setVolumePercent(config.volume());
		subtitleOverlay.applyConfiguredPosition();
		translationCache.configure(null, config.maxTranslationCacheEntries());
		audioCache.configure(null, config.maxAudioCacheMb());

		if (!config.dubbingEnabled())
		{
			audioQueueManager.stopAndClear();
		}
		if (config.subtitleMode() == SubtitleMode.DISABLED || !config.subtitleMode().isSubtitleEnabled())
		{
			subtitleOverlay.clear();
		}
		if (panel != null)
		{
			panel.syncFromConfig(config);
		}
	}

	/**
	 * Full asynchronous pipeline: DialogueEvent -> Translate -> Subtitle + History -> TTS -> AudioQueue.
	 */
	void handleDialogueEvent(DialogueEvent event)
	{
		if (event == null)
		{
			return;
		}
		final SupportedLanguage targetLang = config.language() != null ? config.language() : SupportedLanguage.PT_BR;
		final long epochAtDetection = audioQueueManager.getCurrentEpoch();
		final long seqAtDetection = dialogueSequence.incrementAndGet();

		if (config.playbackMode() == PlaybackMode.INSTANT)
		{
			// Cut previous dialogue speech immediately as soon as a new line appears
			audioPlaybackManager.stop();
		}

		if (panel != null)
		{
			panel.showStatusMessage(languageManager.get("voice.status.translating"));
		}

		// Translate each clickable dialogue choice individually so it replaces cleanly in the native parchment
		if (event.getSource() == DialogueSource.DIALOGUE_OPTIONS
			&& !event.getOptionLines().isEmpty()
			&& config.replaceInGameDialogText()
			&& inGameDialogTranslator.supportsInGameFont(targetLang))
		{
			handleDialogueOptionsIndividually(event, targetLang, epochAtDetection, seqAtDetection);
			return;
		}

		translationService.translateAsync(event.getNormalizedText(), targetLang, config)
			.thenAccept(transResult -> {
				if (audioQueueManager.getCurrentEpoch() != epochAtDetection)
				{
					return;
				}
				if (config.playbackMode() == PlaybackMode.INSTANT && dialogueSequence.get() != seqAtDetection)
				{
					// A newer dialogue line already arrived while this line was translating; drop stale result
					return;
				}
				String translatedText = transResult.getTranslatedText();
				DialogueRecord record = new DialogueRecord(
					UUID.randomUUID().toString(),
					event.getSource(),
					event.getSpeakerName(),
					event.getArchetype(),
					event.getNormalizedText(),
					translatedText,
					targetLang,
					transResult.getProviderName(),
					System.currentTimeMillis()
				);

				SubtitleMode mode = config.subtitleMode() != null ? config.subtitleMode() : SubtitleMode.AUDIO_AND_SUBTITLE;
				boolean wantInGameReplace = config.replaceInGameDialogText() && inGameDialogTranslator.supportsInGameFont(targetLang);

				if (wantInGameReplace)
				{
					clientThread.invokeLater(() -> {
						boolean replaced = inGameDialogTranslator.applyToStandardDialog(
							client,
							event.getSource(),
							event.getNormalizedText(),
							translatedText,
							targetLang
						);
						if (replaced && config.hideHudWhenDialogReplaced())
						{
							subtitleOverlay.clear();
						}
						else if (mode.isSubtitleEnabled())
						{
							subtitleOverlay.showSubtitle(record);
						}
					});
				}
				else if (mode.isSubtitleEnabled())
				{
					subtitleOverlay.showSubtitle(record);
				}

				if (panel != null)
				{
					panel.recordDialogue(record);
					panel.updateCacheStats(translationCache.size(), audioCache.countClips());
					if (!transResult.isSucceeded() && transResult.getErrorMessage() != null)
					{
						panel.showStatusMessage("Translator fallback: " + transResult.getErrorMessage());
					}
					else
					{
						panel.showStatusMessage(record.getSpeakerName() + " (" + transResult.getProviderName() + ")");
					}
				}

				boolean shouldSpeak = config.dubbingEnabled()
					&& mode.isAudioEnabled()
					&& (targetLang != SupportedLanguage.EN || config.speakEnglishOriginal());

				if (shouldSpeak)
				{
					synthesizeAndEnqueue(record, epochAtDetection, seqAtDetection, false);
				}
			});
	}

	private void handleDialogueOptionsIndividually(
		DialogueEvent event,
		SupportedLanguage targetLang,
		long epochAtDetection,
		long seqAtDetection)
	{
		List<String> originals = event.getOptionLines();
		List<CompletableFuture<TranslationService.TranslationResult>> futures = new ArrayList<>(originals.size());
		for (String opt : originals)
		{
			futures.add(translationService.translateAsync(opt, targetLang, config));
		}

		CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
			.thenRun(() -> {
				if (audioQueueManager.getCurrentEpoch() != epochAtDetection)
				{
					return;
				}
				if (config.playbackMode() == PlaybackMode.INSTANT && dialogueSequence.get() != seqAtDetection)
				{
					return;
				}
				Map<String, String> map = new LinkedHashMap<>();
				StringBuilder combinedTranslated = new StringBuilder();
				String providerUsed = "Cache";

				for (int i = 0; i < originals.size(); i++)
				{
					TranslationService.TranslationResult r = futures.get(i).join();
					String orig = originals.get(i);
					String tr = r.getTranslatedText();
					map.put(orig, tr);
					if (combinedTranslated.length() > 0)
					{
						combinedTranslated.append(" | ");
					}
					combinedTranslated.append(i + 1).append(". ").append(tr);
					if (!"Cache".equals(r.getProviderName()))
					{
						providerUsed = r.getProviderName();
					}
				}

				DialogueRecord record = new DialogueRecord(
					UUID.randomUUID().toString(),
					event.getSource(),
					event.getSpeakerName(),
					event.getArchetype(),
					event.getNormalizedText(),
					combinedTranslated.toString(),
					targetLang,
					providerUsed,
					System.currentTimeMillis()
				);

				SubtitleMode mode = config.subtitleMode() != null ? config.subtitleMode() : SubtitleMode.AUDIO_AND_SUBTITLE;

				clientThread.invokeLater(() -> {
					boolean replaced = inGameDialogTranslator.applyToDialogueOptions(client, map, targetLang);
					if (replaced && config.hideHudWhenDialogReplaced())
					{
						subtitleOverlay.clear();
					}
					else if (mode.isSubtitleEnabled())
					{
						subtitleOverlay.showSubtitle(record);
					}
				});

				if (panel != null)
				{
					panel.recordDialogue(record);
					panel.updateCacheStats(translationCache.size(), audioCache.countClips());
					panel.showStatusMessage("Options (" + providerUsed + ")");
				}
			});
	}

	private void synthesizeAndEnqueue(DialogueRecord record, long epoch, long sequence, boolean forceImmediate)
	{
		VoiceProfile profile = voiceProfileManager.resolveProfile(
			record.getSpeakerName(),
			record.getArchetype(),
			record.getTargetLanguage(),
			config
		);

		textToSpeechService.synthesizeAsync(record.getTranslatedText(), profile, config)
			.thenAccept(synth -> {
				if (!forceImmediate && audioQueueManager.getCurrentEpoch() != epoch)
				{
					return;
				}
				if (forceImmediate && dialogueSequence.get() != sequence)
				{
					return;
				}
				if (!forceImmediate && config.playbackMode() == PlaybackMode.INSTANT && dialogueSequence.get() != sequence)
				{
					return;
				}
				if (synth.isSucceeded() && synth.getWavBytes() != null)
				{
					// Local Voice Bridge applies SSML/neural styles natively without speeding up speech;
					// apply Java software pitch resampling for providers without native pitch control.
					float playbackPitch = config.applyArchetypePitchDsp()
						&& config.voiceProvider() != com.ck8.voicetranslator.model.VoiceProviderType.LOCAL_VOICE_BRIDGE
						? profile.getPitchMultiplier()
						: 1.0f;
					AudioQueueManager.QueuedAudio item = new AudioQueueManager.QueuedAudio(
						record.getId(),
						record.getSpeakerName(),
						synth.getWavBytes(),
						playbackPitch,
						System.currentTimeMillis(),
						audioQueueManager.getCurrentEpoch()
					);
					if (forceImmediate)
					{
						audioQueueManager.playImmediately(item);
					}
					else
					{
						audioQueueManager.enqueue(item, config.playbackMode());
					}
					if (panel != null)
					{
						panel.updateCacheStats(translationCache.size(), audioCache.countClips());
					}
				}
				else if (panel != null && synth.getErrorMessage() != null)
				{
					panel.showStatusMessage(languageManager.get("voice.status.offline_tts"));
				}
			});
	}

	/**
	 * Plays an original localized voice preview phrase without requiring an active quest or NPC.
	 */
	public void triggerVoicePreview(VoiceArchetype archetype)
	{
		SupportedLanguage lang = config.language() != null ? config.language() : SupportedLanguage.PT_BR;
		String phrase = languageManager.getVoicePreviewPhrase(lang);
		VoiceArchetype resolved = archetype != null ? archetype : VoiceArchetype.NARRATOR;
		long seq = dialogueSequence.incrementAndGet();
		audioQueueManager.stopAndClear();

		DialogueRecord previewRecord = new DialogueRecord(
			UUID.randomUUID().toString(),
			DialogueSource.VOICE_PREVIEW,
			"Voice Preview (" + resolved.getDisplayName() + ")",
			resolved,
			phrase,
			phrase,
			lang,
			"Preview",
			System.currentTimeMillis()
		);

		if (config.subtitleMode() != null && config.subtitleMode().isSubtitleEnabled())
		{
			subtitleOverlay.showSubtitle(previewRecord);
		}
		if (panel != null)
		{
			panel.showStatusMessage("Voice Preview: " + lang.getDisplayName() + " / " + resolved.getDisplayName());
		}
		synthesizeAndEnqueue(previewRecord, audioQueueManager.getCurrentEpoch(), seq, true);
	}

	private void bindPanelCallbacks()
	{
		panel.bindCallbacks(
			lang -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "language", lang),
			enabled -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "dubbingEnabled", enabled),
			questMode -> {
				configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "questImmersionMode", questMode);
				if (questMode && config.subtitleMode() == SubtitleMode.AUDIO_ONLY)
				{
					configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "subtitleMode", SubtitleMode.AUDIO_AND_SUBTITLE);
				}
			},
			vol -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "volume", vol),
			spd -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "speechSpeedPercent", spd),
			pitch -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "voicePitchPercent", pitch),
			mode -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "playbackMode", mode),
			this::triggerVoicePreview,
			() -> audioPlaybackManager.togglePause(),
			() -> audioQueueManager.stopAndClear(),
			() -> {
				if (!audioQueueManager.replayLast() && panel != null)
				{
					panel.showStatusMessage("No previous audio clip to replay yet.");
				}
			},
			record -> {
				long seq = dialogueSequence.incrementAndGet();
				audioQueueManager.stopAndClear();
				synthesizeAndEnqueue(record, audioQueueManager.getCurrentEpoch(), seq, true);
			},
			tp -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "translationProvider", tp),
			vp -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "voiceProvider", vp),
			sm -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, "subtitleMode", sm),
			() -> {
				translationCache.clear();
				audioCache.clear();
				if (panel != null)
				{
					panel.updateCacheStats(0, 0);
					panel.showStatusMessage("Local translation & audio caches cleared.");
				}
			},
			(key, val) -> configManager.setConfiguration(VoiceTranslatorConfig.GROUP, key, val),
			defaults -> {
				for (Map.Entry<String, String> entry : defaults.entrySet())
				{
					configManager.setConfiguration(VoiceTranslatorConfig.GROUP, entry.getKey(), entry.getValue());
				}
				if (panel != null)
				{
					panel.showStatusMessage("Saved default archetype voices.");
				}
			},
			() -> {
				if (panel != null)
				{
					panel.showStatusMessage(privacyManager.buildPrivacySummary(config));
				}
			}
		);
	}

	private void refreshAccountLabel()
	{
		if (client == null || panel == null)
		{
			return;
		}
		Player local = client.getLocalPlayer();
		String name = local != null && local.getName() != null ? local.getName() : "";
		if (!name.equals(lastAccountName))
		{
			lastAccountName = name;
			panel.setAccountName(name);
		}
	}
}
