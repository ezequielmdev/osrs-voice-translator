package com.ck8.voicetranslator.translation;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.inject.Singleton;

/**
 * 100% offline OSRS glossary & common phrase translator.
 * Provides instant offline translations for common greetings, quest prompts, and UI responses
 * across all 7 languages, and acts as the guaranteed zero-failure offline fallback.
 */
@Singleton
public class OfflineGlossaryTranslationProvider implements TranslationProvider
{
	private static final Map<SupportedLanguage, Map<String, String>> PHRASES = new EnumMap<>(SupportedLanguage.class);

	static
	{
		addPhrase("hello!", "¡Hola!", "Olá!", "Hallo!", "Bonjour !", "Hallo!", "こんにちは！");
		addPhrase("greetings, adventurer!", "¡Saludos, aventurero!", "Saudações, aventureiro!", "Grüße, Abenteurer!", "Salutations, aventurier !", "Gegroet, avonturier!", "ようこそ、冒険者よ！");
		addPhrase("can you help me?", "¿Puedes ayudarme?", "Você pode me ajudar?", "Kannst du mir helfen?", "Pouvez-vous m'aider ?", "Kun je me helpen?", "助けてくれますか？");
		addPhrase("yes, please.", "Sí, por favor.", "Sim, por favor.", "Ja, bitte.", "Oui, s'il vous plaît.", "Ja, graag.", "はい、お願いします。");
		addPhrase("no, thank you.", "No, gracias.", "Não, obrigado.", "Nein, danke.", "Non, merci.", "Nee, bedankt.", "いいえ、結構です。");
		addPhrase("what is this place?", "¿Qué es este lugar?", "Que lugar é este?", "Was ist das für ein Ort?", "Quel est cet endroit ?", "Wat is deze plek?", "ここは何という場所ですか？");
		addPhrase("who are you?", "¿Quién eres tú?", "Quem é você?", "Wer bist du?", "Qui êtes-vous ?", "Wie ben jij?", "あなたは誰ですか？");
		addPhrase("goodbye.", "Adiós.", "Adeus.", "Auf Wiedersehen.", "Au revoir.", "Tot ziens.", "さようなら。");
		addPhrase("thank you!", "¡Gracias!", "Obrigado!", "Danke!", "Merci !", "Bedankt!", "ありがとう！");
		addPhrase("what's wrong?", "¿Qué pasa?", "O que há de errado?", "Was ist los?", "Qu'est-ce qui ne va pas ?", "Wat is er mis?", "どうかしましたか？");
		addPhrase("congratulations!", "¡Felicidades!", "Parabéns!", "Herzlichen Glückwunsch!", "Félicitations !", "Gefeliciteerd!", "おめでとうございます！");
		addPhrase("you have completed the quest!", "¡Has completado la misión!", "Você completou a missão!", "Du hast die Quest abgeschlossen!", "Vous avez terminé la quête !", "Je hebt de quest voltooid!", "クエストを完了しました！");
	}

	private static void addPhrase(String en, String es, String ptBr, String de, String fr, String nl, String ja)
	{
		String key = en.trim().toLowerCase(Locale.ROOT);
		PHRASES.computeIfAbsent(SupportedLanguage.EN, k -> new HashMap<>()).put(key, en);
		PHRASES.computeIfAbsent(SupportedLanguage.ES, k -> new HashMap<>()).put(key, es);
		PHRASES.computeIfAbsent(SupportedLanguage.PT_BR, k -> new HashMap<>()).put(key, ptBr);
		PHRASES.computeIfAbsent(SupportedLanguage.DE, k -> new HashMap<>()).put(key, de);
		PHRASES.computeIfAbsent(SupportedLanguage.FR, k -> new HashMap<>()).put(key, fr);
		PHRASES.computeIfAbsent(SupportedLanguage.NL, k -> new HashMap<>()).put(key, nl);
		PHRASES.computeIfAbsent(SupportedLanguage.JA, k -> new HashMap<>()).put(key, ja);
	}

	@Override
	public String getProviderName()
	{
		return "Offline Glossary";
	}

	@Override
	public boolean isAvailable(VoiceTranslatorConfig config)
	{
		return true;
	}

	public String lookupExact(String text, SupportedLanguage targetLang)
	{
		if (text == null || targetLang == null)
		{
			return null;
		}
		if (targetLang == SupportedLanguage.EN)
		{
			return text;
		}
		Map<String, String> langMap = PHRASES.get(targetLang);
		if (langMap == null)
		{
			return null;
		}
		return langMap.get(text.trim().toLowerCase(Locale.ROOT));
	}

	@Override
	public String translate(String text, SupportedLanguage sourceLang, SupportedLanguage targetLang, VoiceTranslatorConfig config)
	{
		String match = lookupExact(text, targetLang);
		return match != null ? match : text;
	}
}
