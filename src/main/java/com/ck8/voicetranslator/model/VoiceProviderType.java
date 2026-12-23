package com.ck8.voicetranslator.model;

/**
 * Supported Plugin-Hub-compliant Text-to-Speech providers (HTTP-based or local loopback, zero subprocess execution or native JNI).
 * Adding HTTP engine presets adds <4 KB to the plugin JAR with zero extra dependencies or runtime overhead.
 */
public enum VoiceProviderType
{
	OPENAI_COMPATIBLE("Voice Helper Cloud TTS (Free / OpenAI-Compatible)", "https://voice-helper-tts.onrender.com/v1/audio/speech", "tts-1"),
	ELEVENLABS_OPTIONAL("ElevenLabs API (Video Game AI Voices)", "https://api.elevenlabs.io/v1/text-to-speech/", "eleven_multilingual_v2"),
	PIPER_HTTP("Piper TTS HTTP Server", "http://127.0.0.1:5002/synthesize", "piper"),
	OMNIVOICE("OmniVoice (vLLM-Omni HTTP)", "http://127.0.0.1:8000/v1/audio/speech", "omnivoice"),
	COSYVOICE_3("CosyVoice 3 (OpenAI-Compatible HTTP)", "http://127.0.0.1:50000/v1/audio/speech", "cosyvoice-3"),
	INDEXTTS_2_5("IndexTTS 2.5 (OpenAI-Compatible HTTP)", "http://127.0.0.1:8001/v1/audio/speech", "indextts-2.5"),
	GPT_SOVITS("GPT-SoVITS (api_v2 HTTP)", "http://127.0.0.1:9880/tts", "gpt-sovits-v2"),
	SUPERTONIC_3("Supertonic 3 (ONNX HTTP)", "http://127.0.0.1:8002/v1/audio/speech", "supertonic-3"),
	MOSS_TTS("MOSS-TTS (vLLM-Omni HTTP)", "http://127.0.0.1:8003/v1/audio/speech", "moss-tts"),
	KITTENTTS("KittenTTS (OpenAI-Compatible HTTP)", "http://127.0.0.1:8005/v1/audio/speech", "kitten-tts"),
	SUBTITLES_ONLY("Disabled / Subtitles Only", "", "");

	private final String displayName;
	private final String defaultEndpoint;
	private final String defaultModel;

	VoiceProviderType(String displayName, String defaultEndpoint, String defaultModel)
	{
		this.displayName = displayName;
		this.defaultEndpoint = defaultEndpoint;
		this.defaultModel = defaultModel;
	}

	public String getDefaultEndpoint()
	{
		return defaultEndpoint;
	}

	public String getDefaultModel()
	{
		return defaultModel;
	}

	public boolean usesOpenAiSpeechProtocol()
	{
		return this == OMNIVOICE
			|| this == COSYVOICE_3
			|| this == INDEXTTS_2_5
			|| this == SUPERTONIC_3
			|| this == MOSS_TTS
			|| this == KITTENTTS
			|| this == OPENAI_COMPATIBLE;
	}

	public boolean isLocalOnly(String endpoint)
	{
		if (this == SUBTITLES_ONLY)
		{
			return true;
		}
		if (this == ELEVENLABS_OPTIONAL)
		{
			return false;
		}
		String url = (endpoint != null && !endpoint.trim().isEmpty()) ? endpoint : defaultEndpoint;
		String lower = url.trim().toLowerCase();
		return lower.startsWith("http://localhost")
			|| lower.startsWith("http://127.0.0.1")
			|| lower.startsWith("https://localhost")
			|| lower.startsWith("https://127.0.0.1");
	}

	@Override
	public String toString()
	{
		return displayName;
	}
}
