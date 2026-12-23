package com.ck8.voicetranslator;

import com.ck8.voicetranslator.audio.AudioPlaybackManager;
import com.ck8.voicetranslator.cache.AudioCache;
import com.ck8.voicetranslator.cache.TranslationCache;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.TranslationProviderType;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.model.VoiceProfile;
import com.ck8.voicetranslator.model.VoiceProviderType;
import com.ck8.voicetranslator.net.VoiceHttpClient;
import com.ck8.voicetranslator.privacy.PrivacyManager;
import com.ck8.voicetranslator.translation.DeepLTranslationProvider;
import com.ck8.voicetranslator.translation.LibreTranslateProvider;
import com.ck8.voicetranslator.translation.MyMemoryTranslationProvider;
import com.ck8.voicetranslator.translation.OfflineGlossaryTranslationProvider;
import com.ck8.voicetranslator.translation.TranslationService;
import com.ck8.voicetranslator.tts.ElevenLabsVoiceProvider;
import com.ck8.voicetranslator.tts.GptSovitsVoiceProvider;
import com.ck8.voicetranslator.tts.OpenAiCompatibleVoiceProvider;
import com.ck8.voicetranslator.tts.PiperHttpVoiceProvider;
import com.ck8.voicetranslator.tts.TextToSpeechService;
import com.google.gson.Gson;
import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.runelite.client.util.Filepath;
import okhttp3.OkHttpClient;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Real HTTP loopback integration tests verifying end-to-end TranslationService & TextToSpeechService
 * behavior, caching, in-flight deduplication, timeouts, and graceful provider failure handling.
 */
public class TranslationAndTtsIntegrationTest
{
	private HttpServer server;
	private int port;
	private OkHttpClient okHttpClient;
	private VoiceHttpClient voiceHttpClient;
	private Gson gson;
	private AtomicInteger translateHits;
	private AtomicInteger ttsHits;
	private AtomicReference<String> lastUserAgent;

	@Before
	public void setUp() throws Exception
	{
		okHttpClient = new OkHttpClient();
		voiceHttpClient = new VoiceHttpClient(okHttpClient);
		gson = new Gson();
		translateHits = new AtomicInteger();
		ttsHits = new AtomicInteger();
		lastUserAgent = new AtomicReference<>("");

		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		port = server.getAddress().getPort();

		server.createContext("/mymemory", exchange -> {
			lastUserAgent.set(exchange.getRequestHeaders().getFirst("User-Agent"));
			translateHits.incrementAndGet();
			byte[] resp = "{\"responseData\":{\"translatedText\":\"Bem-vindo a Lumbridge!\"},\"quotaFinished\":false}".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, resp.length);
			try (OutputStream os = exchange.getResponseBody())
			{
				os.write(resp);
			}
		});

		server.createContext("/libre", exchange -> {
			lastUserAgent.set(exchange.getRequestHeaders().getFirst("User-Agent"));
			translateHits.incrementAndGet();
			byte[] resp = "{\"translatedText\":\"Willkommen in Lumbridge!\"}".getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, resp.length);
			try (OutputStream os = exchange.getResponseBody())
			{
				os.write(resp);
			}
		});

		server.createContext("/tts", exchange -> {
			lastUserAgent.set(exchange.getRequestHeaders().getFirst("User-Agent"));
			ttsHits.incrementAndGet();
			byte[] wav = AudioPlaybackManager.wrapPcmAsWav(new byte[320], 22050, 16, 1);
			exchange.getResponseHeaders().add("Content-Type", "audio/wav");
			exchange.sendResponseHeaders(200, wav.length);
			try (OutputStream os = exchange.getResponseBody())
			{
				os.write(wav);
			}
		});

		server.createContext("/fail", exchange -> {
			exchange.sendResponseHeaders(503, -1);
			exchange.close();
		});

		server.start();
	}

	@After
	public void tearDown()
	{
		if (server != null)
		{
			server.stop(0);
		}
		okHttpClient.dispatcher().executorService().shutdown();
		okHttpClient.connectionPool().evictAll();
	}

	@Test
	public void testTranslationPipelineCachesAndFallsBackGracefully() throws Exception
	{
		Path tempDir = Files.createTempDirectory("osrs-vt-int-trans");
		TranslationCache cache = new TranslationCache(gson);
		cache.configure(Filepath.Unchecked.getRooted(tempDir), 500);

		TranslationService service = new TranslationService(
			cache,
			new PrivacyManager(),
			new OfflineGlossaryTranslationProvider(),
			new MyMemoryTranslationProvider(voiceHttpClient, gson, "http://127.0.0.1:" + port + "/mymemory"),
			new LibreTranslateProvider(voiceHttpClient, gson),
			new DeepLTranslationProvider(voiceHttpClient, gson)
		);

		VoiceTranslatorConfig config = mock(VoiceTranslatorConfig.class);
		when(config.enableTranslationCache()).thenReturn(true);
		when(config.networkTimeoutSeconds()).thenReturn(5);
		when(config.translationProvider()).thenReturn(TranslationProviderType.MYMEMORY_FREE);

		// First call hits HTTP endpoint
		TranslationService.TranslationResult r1 = service
			.translateAsync("Welcome to Lumbridge!", SupportedLanguage.PT_BR, config)
			.get(5, TimeUnit.SECONDS);
		assertTrue(r1.isSucceeded());
		assertEquals("Bem-vindo a Lumbridge!", r1.getTranslatedText());
		assertEquals(1, translateHits.get());

		// Second identical call served from local cache (zero extra HTTP calls)
		TranslationService.TranslationResult r2 = service
			.translateAsync("Welcome to Lumbridge!", SupportedLanguage.PT_BR, config)
			.get(5, TimeUnit.SECONDS);
		assertEquals("Cache", r2.getProviderName());
		assertEquals("Bem-vindo a Lumbridge!", r2.getTranslatedText());
		assertEquals(1, translateHits.get());

		// LibreTranslate local endpoint
		when(config.translationProvider()).thenReturn(TranslationProviderType.LIBRETRANSLATE);
		when(config.libreTranslateUrl()).thenReturn("http://127.0.0.1:" + port + "/libre");
		TranslationService.TranslationResult r3 = service
			.translateAsync("Welcome to Lumbridge!", SupportedLanguage.DE, config)
			.get(5, TimeUnit.SECONDS);
		assertTrue(r3.isSucceeded());
		assertEquals("Willkommen in Lumbridge!", r3.getTranslatedText());

		// Automatic resilient fallback to MyMemory when LibreTranslate returns 503
		when(config.libreTranslateUrl()).thenReturn("http://127.0.0.1:" + port + "/fail");
		TranslationService.TranslationResult fallbackRes = service
			.translateAsync("A mysterious rune glows.", SupportedLanguage.FR, config)
			.get(5, TimeUnit.SECONDS);
		assertTrue(fallbackRes.isSucceeded());
		assertTrue(fallbackRes.getProviderName().contains("Fallback"));

		// Graceful degradation when ALL providers fail (returns original text without throwing)
		TranslationService failingService = new TranslationService(
			cache,
			new PrivacyManager(),
			new OfflineGlossaryTranslationProvider(),
			new MyMemoryTranslationProvider(voiceHttpClient, gson, "http://127.0.0.1:" + port + "/fail"),
			new LibreTranslateProvider(voiceHttpClient, gson),
			new DeepLTranslationProvider(voiceHttpClient, gson)
		);
		TranslationService.TranslationResult failRes = failingService
			.translateAsync("A brand new untranslated sentence.", SupportedLanguage.FR, config)
			.get(5, TimeUnit.SECONDS);
		assertFalse(failRes.isSucceeded());
		assertEquals("A brand new untranslated sentence.", failRes.getTranslatedText());
		assertEquals(VoiceHttpClient.USER_AGENT, lastUserAgent.get());
		failingService.shutDown();

		service.shutDown();
	}

	@Test
	public void testTtsPipelineSynthesizesAndCachesWav() throws Exception
	{
		Path tempDir = Files.createTempDirectory("osrs-vt-int-tts");
		AudioCache audioCache = new AudioCache();
		audioCache.configure(Filepath.Unchecked.getRooted(tempDir), 20);

		TextToSpeechService tts = new TextToSpeechService(
			audioCache,
			new PiperHttpVoiceProvider(voiceHttpClient, gson),
			new GptSovitsVoiceProvider(voiceHttpClient, gson),
			new OpenAiCompatibleVoiceProvider(voiceHttpClient, gson),
			new ElevenLabsVoiceProvider(voiceHttpClient, gson)
		);

		VoiceTranslatorConfig config = mock(VoiceTranslatorConfig.class);
		when(config.voiceProvider()).thenReturn(VoiceProviderType.PIPER_HTTP);
		when(config.piperHttpUrl()).thenReturn("http://127.0.0.1:" + port + "/tts");
		when(config.enableAudioCache()).thenReturn(true);
		when(config.networkTimeoutSeconds()).thenReturn(5);

		VoiceProfile profile = new VoiceProfile("pt-male", VoiceArchetype.NPC_MALE, SupportedLanguage.PT_BR, "auto", "male", 1.0f, 0.94f);

		TextToSpeechService.SynthesisResult s1 = tts.synthesizeAsync("Bem-vindo a Lumbridge!", profile, config)
			.get(5, TimeUnit.SECONDS);
		assertTrue(s1.isSucceeded());
		assertFalse(s1.isFromCache());
		assertNotNull(s1.getWavBytes());
		assertEquals(1, ttsHits.get());
		assertEquals(VoiceHttpClient.USER_AGENT, lastUserAgent.get());

		// Second call hits local WAV cache
		TextToSpeechService.SynthesisResult s2 = tts.synthesizeAsync("Bem-vindo a Lumbridge!", profile, config)
			.get(5, TimeUnit.SECONDS);
		assertTrue(s2.isSucceeded());
		assertTrue(s2.isFromCache());
		assertEquals(1, ttsHits.get());

		// Verify ElevenLabs expressive RPG archetype voice mapping
		VoiceProfile bossProfile = new VoiceProfile("boss", VoiceArchetype.BOSS, SupportedLanguage.PT_BR, "auto-boss", "male", 1.0f, 1.0f);
		VoiceProfile femaleProfile = new VoiceProfile("fem", VoiceArchetype.NPC_FEMALE, SupportedLanguage.PT_BR, "auto-female", "female", 1.0f, 1.0f);
		VoiceProfile customProfile = new VoiceProfile("custom", VoiceArchetype.NPC_MALE, SupportedLanguage.PT_BR, "customVoiceId123", "male", 1.0f, 1.0f);
		assertNotEquals(
			ElevenLabsVoiceProvider.resolveVoiceId(bossProfile, config),
			ElevenLabsVoiceProvider.resolveVoiceId(femaleProfile, config)
		);
		assertEquals("customVoiceId123", ElevenLabsVoiceProvider.resolveVoiceId(customProfile, config));

		// Verify GPT-SoVITS native api_v2 HTTP provider and all neural engine presets
		when(config.voiceProvider()).thenReturn(VoiceProviderType.GPT_SOVITS);
		when(config.gptSovitsUrl()).thenReturn("http://127.0.0.1:" + port + "/tts");
		TextToSpeechService.SynthesisResult sovitsRes = tts.synthesizeAsync("こんにちは！", profile, config)
			.get(5, TimeUnit.SECONDS);
		assertTrue(sovitsRes.isSucceeded());

		for (VoiceProviderType preset : new VoiceProviderType[]{
			VoiceProviderType.OMNIVOICE,
			VoiceProviderType.COSYVOICE_3,
			VoiceProviderType.INDEXTTS_2_5,
			VoiceProviderType.SUPERTONIC_3,
			VoiceProviderType.MOSS_TTS,
			VoiceProviderType.KITTENTTS
		})
		{
			assertTrue(preset.usesOpenAiSpeechProtocol());
			assertFalse(preset.getDefaultEndpoint().isEmpty());
			assertFalse(preset.getDefaultModel().isEmpty());
		}

		tts.shutDown();
	}
}
