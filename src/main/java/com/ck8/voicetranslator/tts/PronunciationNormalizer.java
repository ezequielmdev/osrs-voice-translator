package com.ck8.voicetranslator.tts;

import com.ck8.voicetranslator.i18n.SupportedLanguage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Singleton;

/**
 * Language-aware OSRS pronunciation normalizer applied ONLY to the text sent to TTS engines.
 * Visual text inside the game dialogue parchment, subtitles, and session history stays untouched
 * with official OSRS spelling (e.g., "Gielinor", "Ardougne", "Lumbridge"), while spoken audio
 * pronounces OSRS lore terms naturally in all 7 supported languages.
 */
@Singleton
public class PronunciationNormalizer
{
	private static final Map<SupportedLanguage, List<Rule>> RULES = new EnumMap<>(SupportedLanguage.class);

	static
	{
		// --- Português (BR) ---
		List<Rule> pt = new ArrayList<>();
		addWord(pt, "Old School RuneScape", "Old Escul Runesqueipe");
		addWord(pt, "RuneScape", "Runesqueipe");
		addWord(pt, "OSRS", "Old Escul Runesqueipe");
		addWord(pt, "Varrock Herald", "Várroque Réraldi");
		addWord(pt, "Grand Exchange", "Grândi Exchêindji");
		addWord(pt, "Gielinor", "Guilenor");
		addWord(pt, "Lumbridge", "Lâmbridji");
		addWord(pt, "Varrock", "Várroque");
		addWord(pt, "Falador", "Faladór");
		addWord(pt, "Ardougne", "Ardóin");
		addWord(pt, "Prifddinas", "Prifdínas");
		addWord(pt, "Tirannwn", "Tiranun");
		addWord(pt, "Draynor", "Drêinor");
		addWord(pt, "Edgeville", "Édjivile");
		addWord(pt, "Al Kharid", "Al Carídi");
		addWord(pt, "Catherby", "Cáterbi");
		addWord(pt, "Yanille", "Ianíli");
		addWord(pt, "Karamja", "Carâmdja");
		addWord(pt, "Morytania", "Moritânia");
		addWord(pt, "Fremennik", "Fremeníqui");
		addWord(pt, "Kourend", "Curêndi");
		addWord(pt, "Zeah", "Zêia");
		addWord(pt, "Rimmington", "Ríminton");
		addWord(pt, "Canifis", "Canífis");
		addWord(pt, "TzTok-Jad", "Tztóqui Jádi");
		addWord(pt, "TzKal-Zuk", "Tzcál Zúqui");
		addWord(pt, "TzHaar", "Tzár");
		addWord(pt, "Vorkath", "Vórcafi");
		addWord(pt, "Zulrah", "Zúlra");
		addWord(pt, "Elvarg", "Élvargui");
		addWord(pt, "Saradomin", "Saradômin");
		addWord(pt, "Zamorak", "Zamoráqui");
		addWord(pt, "Guthix", "Gútics");
		addWord(pt, "Zaros", "Záros");
		addWord(pt, "Armadyl", "Armádil");
		addWord(pt, "Bandos", "Bândos");
		addWord(pt, "Mahjarrat", "Madjarráti");
		addWord(pt, "Wilderness", "Uílderness");
		addWord(pt, "Barrows", "Bérrous");
		addWord(pt, "Slayer", "Islêier");
		addWord(pt, "Ironman", "Áironmen");
		addWord(pt, "gp", "moedas de ouro");
		addWord(pt, "xp", "experiência");
		RULES.put(SupportedLanguage.PT_BR, pt);

		// --- English (US / UK / AU) ---
		List<Rule> en = new ArrayList<>();
		addWord(en, "OSRS", "Old School RuneScape");
		addWord(en, "Gielinor", "Gill-eh-nor");
		addWord(en, "Ardougne", "Ar-doyn");
		addWord(en, "Prifddinas", "Prif-thee-nas");
		addWord(en, "Tirannwn", "Tir-an-oon");
		addWord(en, "TzTok-Jad", "Tz-tock Jad");
		addWord(en, "TzKal-Zuk", "Tz-kal Zook");
		addWord(en, "TzHaar", "Tzar");
		addWord(en, "Karamja", "Ka-ram-jah");
		addWord(en, "Catherby", "Kath-er-bee");
		addWord(en, "Yanille", "Yah-neel");
		addWord(en, "Morytania", "Mor-ih-tay-nee-ah");
		addWord(en, "Kourend", "Koo-rend");
		addWord(en, "Zeah", "Zay-ah");
		addWord(en, "Mahjarrat", "Mah-jah-rat");
		addWord(en, "Al Kharid", "Al Kah-reed");
		addWord(en, "Guthix", "Guth-iks");
		addWord(en, "Saradomin", "Sarah-dom-in");
		addWord(en, "Zamorak", "Zam-or-ack");
		addWord(en, "Zulrah", "Zool-rah");
		addWord(en, "Vorkath", "Vor-kath");
		addWord(en, "gp", "gold pieces");
		addWord(en, "xp", "experience");
		RULES.put(SupportedLanguage.EN, en);

		// --- Español ---
		List<Rule> es = new ArrayList<>();
		addWord(es, "Old School RuneScape", "Old Escul Runesqueip");
		addWord(es, "RuneScape", "Runesqueip");
		addWord(es, "OSRS", "Old Escul Runesqueip");
		addWord(es, "Gielinor", "Guilenor");
		addWord(es, "Lumbridge", "Lambrich");
		addWord(es, "Varrock", "Várroc");
		addWord(es, "Ardougne", "Ardóin");
		addWord(es, "Prifddinas", "Prifdinas");
		addWord(es, "Tirannwn", "Tiranun");
		addWord(es, "Draynor", "Dréinor");
		addWord(es, "Edgeville", "Echvil");
		addWord(es, "Al Kharid", "Al Jarid");
		addWord(es, "Karamja", "Caramya");
		addWord(es, "Kourend", "Curénd");
		addWord(es, "Zeah", "Zéa");
		addWord(es, "TzTok-Jad", "Tztoc Yad");
		addWord(es, "TzKal-Zuk", "Tzcal Zuc");
		addWord(es, "TzHaar", "Tzar");
		addWord(es, "Zamorak", "Zamorac");
		addWord(es, "Guthix", "Gútics");
		addWord(es, "Mahjarrat", "Mayarat");
		addWord(es, "gp", "monedas de oro");
		addWord(es, "xp", "experiencia");
		RULES.put(SupportedLanguage.ES, es);

		// --- Deutsch ---
		List<Rule> de = new ArrayList<>();
		addWord(de, "OSRS", "Old School RuneScape");
		addWord(de, "Gielinor", "Gielenor");
		addWord(de, "Ardougne", "Ardoin");
		addWord(de, "Prifddinas", "Prifdinas");
		addWord(de, "Lumbridge", "Lambridsch");
		addWord(de, "Edgeville", "Edschwill");
		addWord(de, "Draynor", "Drehnor");
		addWord(de, "Karamja", "Karamscha");
		addWord(de, "TzTok-Jad", "Tztok Dschad");
		addWord(de, "TzKal-Zuk", "Tzkal Suk");
		addWord(de, "TzHaar", "Tzar");
		addWord(de, "Zeah", "Seia");
		addWord(de, "Mahjarrat", "Madscharat");
		addWord(de, "gp", "Goldmünzen");
		addWord(de, "xp", "Erfahrung");
		RULES.put(SupportedLanguage.DE, de);

		// --- Français ---
		List<Rule> fr = new ArrayList<>();
		addWord(fr, "OSRS", "Old School RuneScape");
		addWord(fr, "Gielinor", "Guilénor");
		addWord(fr, "Ardougne", "Ardoïne");
		addWord(fr, "Prifddinas", "Prifdinas");
		addWord(fr, "Lumbridge", "Lombridje");
		addWord(fr, "Draynor", "Drénor");
		addWord(fr, "Edgeville", "Edjville");
		addWord(fr, "Karamja", "Karamdja");
		addWord(fr, "TzTok-Jad", "Tztok Djad");
		addWord(fr, "TzKal-Zuk", "Tzkal Zouk");
		addWord(fr, "TzHaar", "Tzar");
		addWord(fr, "Guthix", "Goutix");
		addWord(fr, "Mahjarrat", "Madjarat");
		addWord(fr, "gp", "pièces d'or");
		addWord(fr, "xp", "expérience");
		RULES.put(SupportedLanguage.FR, fr);

		// --- Nederlands ---
		List<Rule> nl = new ArrayList<>();
		addWord(nl, "OSRS", "Old School RuneScape");
		addWord(nl, "Gielinor", "Gielenor");
		addWord(nl, "Ardougne", "Ardoin");
		addWord(nl, "Prifddinas", "Prifdinas");
		addWord(nl, "Lumbridge", "Lambridsj");
		addWord(nl, "Draynor", "Dreenor");
		addWord(nl, "Edgeville", "Edsjvil");
		addWord(nl, "Karamja", "Karamdja");
		addWord(nl, "TzTok-Jad", "Tztok Djad");
		addWord(nl, "TzKal-Zuk", "Tzkal Zoek");
		addWord(nl, "TzHaar", "Tzar");
		addWord(nl, "gp", "goudstukken");
		addWord(nl, "xp", "ervaring");
		RULES.put(SupportedLanguage.NL, nl);

		// --- 日本語 (Katakana phonetics for native misaki[ja] G2P) ---
		List<Rule> ja = new ArrayList<>();
		addWord(ja, "Old School RuneScape", "オールドスクール・ルーンスケープ");
		addWord(ja, "RuneScape", "ルーンスケープ");
		addWord(ja, "OSRS", "ルーンスケープ");
		addWord(ja, "Varrock Herald", "ヴァロック・ヘラルド");
		addWord(ja, "Grand Exchange", "グランド・エクスチェンジ");
		addWord(ja, "Gielinor", "ギエリノール");
		addWord(ja, "Lumbridge", "ランブリッジ");
		addWord(ja, "Varrock", "ヴァロック");
		addWord(ja, "Falador", "ファラドール");
		addWord(ja, "Ardougne", "アルドイン");
		addWord(ja, "Prifddinas", "プリフディナス");
		addWord(ja, "Tirannwn", "ティラヌン");
		addWord(ja, "Draynor", "ドレイナー");
		addWord(ja, "Edgeville", "エッジヴィル");
		addWord(ja, "Al Kharid", "アルカリド");
		addWord(ja, "Catherby", "キャザービー");
		addWord(ja, "Yanille", "ヤニール");
		addWord(ja, "Karamja", "カランジャ");
		addWord(ja, "Morytania", "モリタニア");
		addWord(ja, "Fremennik", "フレメニック");
		addWord(ja, "Kourend", "クーレンド");
		addWord(ja, "Zeah", "ゼア");
		addWord(ja, "TzTok-Jad", "ツトック・ジャド");
		addWord(ja, "TzKal-Zuk", "ツカル・ズク");
		addWord(ja, "TzHaar", "ツァール");
		addWord(ja, "Vorkath", "ヴォーカス");
		addWord(ja, "Zulrah", "ズルラ");
		addWord(ja, "Elvarg", "エルヴァーグ");
		addWord(ja, "Saradomin", "サラドミン");
		addWord(ja, "Zamorak", "ザモラック");
		addWord(ja, "Guthix", "ガシックス");
		addWord(ja, "Zaros", "ザロス");
		addWord(ja, "Armadyl", "アーマディル");
		addWord(ja, "Bandos", "バンドス");
		addWord(ja, "Mahjarrat", "マジャラット");
		addWord(ja, "Wilderness", "ウィルダネス");
		addWord(ja, "Barrows", "バロウズ");
		addWord(ja, "gp", "ゴールド");
		addWord(ja, "xp", "経験値");
		RULES.put(SupportedLanguage.JA, ja);
	}

	private static void addWord(List<Rule> list, String term, String spokenForm)
	{
		// ASCII alphanumeric boundaries allow matching OSRS English terms even next to Japanese particles (e.g. "Gielinorの")
		// while still preventing accidental substring matches inside Latin words (e.g. "xp" inside "explorar").
		Pattern pattern = Pattern.compile(
			"(?i)(?<![A-Za-z0-9])" + Pattern.quote(term) + "(?![A-Za-z0-9])"
		);
		list.add(new Rule(pattern, spokenForm));
	}

	/**
	 * Converts OSRS lore terms into natural spoken phonetics for the specified target language.
	 */
	public String normalizeForSpeech(String text, SupportedLanguage language)
	{
		if (text == null || text.isEmpty())
		{
			return "";
		}
		SupportedLanguage lang = language != null ? language : SupportedLanguage.EN;
		List<Rule> langRules = RULES.get(lang);
		if (langRules == null || langRules.isEmpty())
		{
			return text;
		}
		String result = text;
		for (Rule rule : langRules)
		{
			result = rule.pattern.matcher(result).replaceAll(Matcher.quoteReplacement(rule.replacement));
		}
		return result;
	}

	private static final class Rule
	{
		final Pattern pattern;
		final String replacement;

		Rule(Pattern pattern, String replacement)
		{
			this.pattern = pattern;
			this.replacement = replacement;
		}
	}
}
