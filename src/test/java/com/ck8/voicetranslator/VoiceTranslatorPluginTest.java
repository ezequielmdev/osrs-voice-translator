package com.ck8.voicetranslator;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Official RuneLite developer launcher entrypoint for OSRS Voice Translator.
 * Authenticate manually with CK8 (or any Jagex Account) via RuneLite's official built-in
 * Jagex Auth sidebar panel — zero credentials stored, zero launcher tampering.
 */
public class VoiceTranslatorPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(VoiceTranslatorPlugin.class);
		RuneLite.main(args);
	}
}
