package com.ck8.voicetranslator.i18n;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.inject.Singleton;

/**
 * Complete 7-language localization service (EN, ES, PT_BR, DE, FR, NL, JA) matching Ironman Helper's
 * architecture. Allows instant runtime language switching without restarting RuneLite.
 */
@Singleton
public class LanguageManager
{
	private static final Map<SupportedLanguage, Map<String, String>> STRINGS = new EnumMap<>(SupportedLanguage.class);
	private static final Map<SupportedLanguage, String> PREVIEW_PHRASES = new EnumMap<>(SupportedLanguage.class);

	private volatile SupportedLanguage currentLanguage = SupportedLanguage.PT_BR;

	static
	{
		PREVIEW_PHRASES.put(
			SupportedLanguage.EN,
			"Greetings, adventurer! Welcome to Gielinor. Your adventure, your language, your voice."
		);
		PREVIEW_PHRASES.put(
			SupportedLanguage.ES,
			"¡Saludos, aventurero! Bienvenido a Gielinor. Tu aventura, tu idioma, tu voz."
		);
		PREVIEW_PHRASES.put(
			SupportedLanguage.PT_BR,
			"Saudações, aventureiro! Bem-vindo a Gielinor. Sua aventura, seu idioma, sua voz."
		);
		PREVIEW_PHRASES.put(
			SupportedLanguage.DE,
			"Grüße, Abenteurer! Willkommen in Gielinor. Dein Abenteuer, deine Sprache, deine Stimme."
		);
		PREVIEW_PHRASES.put(
			SupportedLanguage.FR,
			"Salutations, aventurier ! Bienvenue à Gielinor. Votre aventure, votre langue, votre voix."
		);
		PREVIEW_PHRASES.put(
			SupportedLanguage.NL,
			"Gegroet, avonturier! Welkom in Gielinor. Jouw avontuur, jouw taal, jouw stem."
		);
		PREVIEW_PHRASES.put(
			SupportedLanguage.JA,
			"冒険者よ、ギエリノールへようこそ！あなたの冒険を、あなたの言語、あなたの声で楽しみましょう。"
		);

		Map<String, String> en = new HashMap<>();
		en.put("app.title", "OSRS Voice Translator");
		en.put("app.slogan", "Your adventure. Your language. Your voice.");
		en.put("header.account", "Account: ");
		en.put("header.not_logged_in", "Not logged in");
		en.put("header.quest_mode", "Quest Mode");
		en.put("btn.config.tip", "Open RuneLite Plugin Settings");
		en.put("btn.discord.tip", "Join Support Discord (Bugs & Help)");
		en.put("btn.github.tip", "Open GitHub Repository");
		en.put("tab.voice", "Voice");
		en.put("tab.dialogues", "Dialog");
		en.put("tab.characters", "Chars");
		en.put("tab.settings", "Config");
		en.put("tab.about", "About");
		en.put("voice.enable", "Enable Auto Dubbing");
		en.put("voice.language", "Target Language:");
		en.put("voice.profile", "Active Voice Profile:");
		en.put("voice.volume", "Volume:");
		en.put("voice.speed", "Speech Speed:");
		en.put("voice.pitch", "Voice Pitch:");
		en.put("voice.mode", "Playback Mode:");
		en.put("voice.btn_test", "Test Voice");
		en.put("voice.btn_pause", "Pause");
		en.put("voice.btn_resume", "Resume");
		en.put("voice.btn_stop", "Stop");
		en.put("voice.btn_replay", "Replay Last");
		en.put("voice.status.idle", "Status: Ready");
		en.put("voice.status.speaking", "Status: Speaking...");
		en.put("voice.status.paused", "Status: Paused");
		en.put("voice.status.translating", "Status: Translating...");
		en.put("voice.status.offline_tts", "Local Voice Bridge offline — showing subtitles. Start companion or choose another TTS provider.");
		en.put("dialogues.latest", "Latest Dialogue");
		en.put("dialogues.speaker", "Speaker:");
		en.put("dialogues.original", "Original:");
		en.put("dialogues.translated", "Translated:");
		en.put("dialogues.history", "Session History");
		en.put("dialogues.empty", "No dialogues detected yet. Talk to any NPC or start a quest!");
		en.put("dialogues.btn_play", "Play");
		en.put("dialogues.btn_clear", "Clear History");
		en.put("chars.defaults", "Default Archetype Voices");
		en.put("chars.male", "Default Male NPC:");
		en.put("chars.female", "Default Female NPC:");
		en.put("chars.player", "Player Character:");
		en.put("chars.narrator", "Narrator:");
		en.put("chars.boss", "Bosses:");
		en.put("chars.creature", "Creatures:");
		en.put("chars.magical", "Magical NPCs:");
		en.put("chars.custom_title", "Custom Per-NPC Voice Overrides");
		en.put("chars.npc_placeholder", "NPC name (e.g. Hans, Wise Old Man)");
		en.put("chars.btn_assign", "Save Override");
		en.put("chars.btn_remove", "Remove");
		en.put("chars.btn_preview", "Preview");
		en.put("chars.none", "No custom NPC overrides configured.");
		en.put("settings.providers", "Translation & Audio Providers");
		en.put("settings.trans_provider", "Translator:");
		en.put("settings.tts_provider", "Voice Engine:");
		en.put("settings.subtitles", "Subtitle Mode:");
		en.put("settings.cache", "Local Cache");
		en.put("settings.cache_stats", "Translations: %d | Audio clips: %d");
		en.put("settings.btn_clear_cache", "Clear Local Cache");
		en.put("settings.filters", "Content Filters");
		en.put("settings.filter_options", "Translate dialogue options");
		en.put("settings.filter_system", "Translate selected game messages");
		en.put("settings.filter_books", "Read books, letters & scrolls");
		en.put("settings.filter_replace_ingame", "Translate inside game dialogue");
		en.put("settings.filter_hide_hud_replaced", "Hide HUD when in-game active");
		en.put("dialog.select_option", "Select an option");
		en.put("settings.filter_ignore_ambient", "Ignore ambient NPC chatter");
		en.put("settings.filter_block_overhead_dialog", "No overhead during dialogue");
		en.put("settings.filter_boss", "Translate boss/NPC overhead");
		en.put("settings.privacy_title", "Privacy Protection");
		en.put("settings.privacy_note", "Private, Clan, Friends, and Player chats are strictly excluded. Credentials and Jagex tokens are never accessed.");
		en.put("settings.btn_open_rl", "Open Full RuneLite Config");
		en.put("about.dev_label", "Developer:");
		en.put("about.version_label", "Version:");
		en.put("about.desc", "Real-time multilingual dialogue translation, in-game subtitles, and automatic voice dubbing for Old School RuneScape in 7 languages.");
		en.put("about.stats", "7 Languages • 7 Voice Archetypes • Plugin Hub Ready");
		en.put("about.support_title", "Support & Community");
		en.put("about.support_desc", "Need help, found a bug, or want to suggest a feature? Join the official support Discord or check GitHub.");
		en.put("about.btn_discord", "Support Discord");
		en.put("about.btn_github", "View on GitHub");
		en.put("about.btn_config", "Plugin Settings");
		en.put("about.credits", "Credits: Built by CK8 for the OSRS community. Inspired by Ironman Helper's visual identity and RuneLite open-source standards.");
		en.put("about.license", "License: BSD-2-Clause. Respects Jagex Third-Party Client Guidelines and RuneLite Plugin Hub rules.");
		en.put("ready", "Ready. Talk to an NPC to translate & dub automatically.");
		STRINGS.put(SupportedLanguage.EN, en);

		Map<String, String> es = new HashMap<>();
		es.put("app.title", "OSRS Voice Translator");
		es.put("app.slogan", "Tu aventura. Tu idioma. Tu voz.");
		es.put("header.account", "Cuenta: ");
		es.put("header.not_logged_in", "Sin conexión");
		es.put("header.quest_mode", "Modo Quest");
		es.put("btn.config.tip", "Abrir Configuración de RuneLite");
		es.put("btn.discord.tip", "Unirse al Discord de Soporte");
		es.put("btn.github.tip", "Abrir Repositorio en GitHub");
		es.put("tab.voice", "Voz");
		es.put("tab.dialogues", "Diálog.");
		es.put("tab.characters", "Pers.");
		es.put("tab.settings", "Ajust.");
		es.put("tab.about", "Sobre");
		es.put("voice.enable", "Activar Doblaje Automático");
		es.put("voice.language", "Idioma Destino:");
		es.put("voice.profile", "Perfil de Voz Activo:");
		es.put("voice.volume", "Volumen:");
		es.put("voice.speed", "Velocidad:");
		es.put("voice.pitch", "Tono de Voz:");
		es.put("voice.mode", "Modo de Reproducción:");
		es.put("voice.btn_test", "Probar Voz");
		es.put("voice.btn_pause", "Pausar");
		es.put("voice.btn_resume", "Reanudar");
		es.put("voice.btn_stop", "Detener");
		es.put("voice.btn_replay", "Repetir Última");
		es.put("voice.status.idle", "Estado: Listo");
		es.put("voice.status.speaking", "Estado: Hablando...");
		es.put("voice.status.paused", "Estado: En pausa");
		es.put("voice.status.translating", "Estado: Traduciendo...");
		es.put("voice.status.offline_tts", "Puente de Voz local desconectado — mostrando subtítulos. Inicia el puente o elige otro motor.");
		es.put("dialogues.latest", "Último Diálogo");
		es.put("dialogues.speaker", "Personaje:");
		es.put("dialogues.original", "Original:");
		es.put("dialogues.translated", "Traducido:");
		es.put("dialogues.history", "Historial de Sesión");
		es.put("dialogues.empty", "Aún no hay diálogos. ¡Habla con cualquier NPC o inicia una misión!");
		es.put("dialogues.btn_play", "Reproducir");
		es.put("dialogues.btn_clear", "Limpiar Historial");
		es.put("chars.defaults", "Voces Predeterminadas");
		es.put("chars.male", "NPC Masculino:");
		es.put("chars.female", "NPC Femenino:");
		es.put("chars.player", "Personaje Jugador:");
		es.put("chars.narrator", "Narrador:");
		es.put("chars.boss", "Jefes (Bosses):");
		es.put("chars.creature", "Criaturas:");
		es.put("chars.magical", "NPCs Mágicos:");
		es.put("chars.custom_title", "Voces Personalizadas por NPC");
		es.put("chars.npc_placeholder", "Nombre del NPC (ej. Hans)");
		es.put("chars.btn_assign", "Guardar Voz");
		es.put("chars.btn_remove", "Quitar");
		es.put("chars.btn_preview", "Probar");
		es.put("chars.none", "Sin voces personalizadas por NPC.");
		es.put("settings.providers", "Proveedores de Traducción y Audio");
		es.put("settings.trans_provider", "Traductor:");
		es.put("settings.tts_provider", "Motor de Voz:");
		es.put("settings.subtitles", "Modo de Subtítulos:");
		es.put("settings.cache", "Caché Local");
		es.put("settings.cache_stats", "Traducciones: %d | Audios: %d");
		es.put("settings.btn_clear_cache", "Limpiar Caché Local");
		es.put("settings.filters", "Filtros de Contenido");
		es.put("settings.filter_options", "Traducir opciones de diálogo");
		es.put("settings.filter_system", "Traducir mensajes del juego");
		es.put("settings.filter_books", "Leer libros, cartas y pergaminos");
		es.put("settings.filter_replace_ingame", "Traducir en el diálogo original");
		es.put("settings.filter_hide_hud_replaced", "Ocultar HUD al traducir diálogo");
		es.put("dialog.select_option", "Selecciona una opción");
		es.put("settings.filter_ignore_ambient", "Ignorar NPCs hablando en la calle");
		es.put("settings.filter_block_overhead_dialog", "Sin overhead durante diálogo");
		es.put("settings.filter_boss", "Traducir frases de jefes/NPC");
		es.put("settings.privacy_title", "Protección de Privacidad");
		es.put("settings.privacy_note", "Chats privados, de clan, amigos y jugadores están excluidos. Nunca accedemos a credenciales ni tokens.");
		es.put("settings.btn_open_rl", "Abrir Config. Completa");
		es.put("about.dev_label", "Desarrollador:");
		es.put("about.version_label", "Versión:");
		es.put("about.desc", "Traducción de diálogos en tiempo real, subtítulos en el juego y doblaje automático para Old School RuneScape en 7 idiomas.");
		es.put("about.stats", "7 Idiomas • 7 Perfiles de Voz • Listo para Plugin Hub");
		es.put("about.support_title", "Soporte y Comunidad");
		es.put("about.support_desc", "¿Necesitas ayuda, encontraste un error o tienes sugerencias? Únete al Discord oficial.");
		es.put("about.btn_discord", "Discord de Soporte");
		es.put("about.btn_github", "Ver en GitHub");
		es.put("about.btn_config", "Configuración");
		es.put("about.credits", "Créditos: Desarrollado por CK8 para la comunidad de OSRS. Inspirado en la identidad visual de Ironman Helper.");
		es.put("about.license", "Licencia: BSD-2-Clause. Cumple las reglas de Jagex y RuneLite Plugin Hub.");
		es.put("ready", "Listo. Habla con un NPC para traducir y doblar automáticamente.");
		STRINGS.put(SupportedLanguage.ES, es);

		Map<String, String> pt = new HashMap<>();
		pt.put("app.title", "OSRS Voice Translator");
		pt.put("app.slogan", "Sua aventura. Seu idioma. Sua voz.");
		pt.put("header.account", "Conta: ");
		pt.put("header.not_logged_in", "Desconectado");
		pt.put("header.quest_mode", "Modo Quest");
		pt.put("btn.config.tip", "Abrir Configurações do RuneLite");
		pt.put("btn.discord.tip", "Entrar no Discord de Suporte");
		pt.put("btn.github.tip", "Abrir Repositório no GitHub");
		pt.put("tab.voice", "Voz");
		pt.put("tab.dialogues", "Diálog.");
		pt.put("tab.characters", "Pers.");
		pt.put("tab.settings", "Config");
		pt.put("tab.about", "Sobre");
		pt.put("voice.enable", "Ativar Dublagem Automática");
		pt.put("voice.language", "Idioma Selecionado:");
		pt.put("voice.profile", "Perfil de Voz Ativo:");
		pt.put("voice.volume", "Volume:");
		pt.put("voice.speed", "Velocidade:");
		pt.put("voice.pitch", "Tom de Voz:");
		pt.put("voice.mode", "Modo de Reprodução:");
		pt.put("voice.btn_test", "Testar Voz");
		pt.put("voice.btn_pause", "Pausar");
		pt.put("voice.btn_resume", "Continuar");
		pt.put("voice.btn_stop", "Parar");
		pt.put("voice.btn_replay", "Repetir Última");
		pt.put("voice.status.idle", "Status: Pronto");
		pt.put("voice.status.speaking", "Status: Dublando...");
		pt.put("voice.status.paused", "Status: Pausado");
		pt.put("voice.status.translating", "Status: Traduzindo...");
		pt.put("voice.status.offline_tts", "Ponte de Voz local offline — exibindo legendas. Inicie o Voice Bridge ou escolha outro provedor.");
		pt.put("dialogues.latest", "Último Diálogo");
		pt.put("dialogues.speaker", "Personagem:");
		pt.put("dialogues.original", "Original:");
		pt.put("dialogues.translated", "Traduzido:");
		pt.put("dialogues.history", "Histórico da Sessão");
		pt.put("dialogues.empty", "Nenhum diálogo detectado ainda. Converse com qualquer NPC ou inicie uma quest!");
		pt.put("dialogues.btn_play", "Ouvir");
		pt.put("dialogues.btn_clear", "Limpar Histórico");
		pt.put("chars.defaults", "Perfis de Voz Padrão");
		pt.put("chars.male", "NPC Masculino:");
		pt.put("chars.female", "NPC Feminino:");
		pt.put("chars.player", "Personagem Principal:");
		pt.put("chars.narrator", "Narrador:");
		pt.put("chars.boss", "Bosses:");
		pt.put("chars.creature", "Criaturas:");
		pt.put("chars.magical", "Personagens Mágicos:");
		pt.put("chars.custom_title", "Vozes Personalizadas por NPC");
		pt.put("chars.npc_placeholder", "Nome do NPC (ex: Hans, Wise Old Man)");
		pt.put("chars.btn_assign", "Salvar Voz");
		pt.put("chars.btn_remove", "Remover");
		pt.put("chars.btn_preview", "Testar");
		pt.put("chars.none", "Nenhuma voz personalizada cadastrada.");
		pt.put("settings.providers", "Provedores de Tradução e Áudio");
		pt.put("settings.trans_provider", "Tradutor:");
		pt.put("settings.tts_provider", "Motor de Voz:");
		pt.put("settings.subtitles", "Modo de Legendas:");
		pt.put("settings.cache", "Cache Local");
		pt.put("settings.cache_stats", "Traduções: %d | Áudios: %d");
		pt.put("settings.btn_clear_cache", "Limpar Cache Local");
		pt.put("settings.filters", "Filtros de Conteúdo");
		pt.put("settings.filter_options", "Traduzir opções de diálogo");
		pt.put("settings.filter_system", "Traduzir mensagens selecionadas");
		pt.put("settings.filter_books", "Ler livros, cartas e pergaminhos");
		pt.put("settings.filter_replace_ingame", "Traduzir no diálogo original");
		pt.put("settings.filter_hide_hud_replaced", "Ocultar HUD se já traduziu no jogo");
		pt.put("dialog.select_option", "Selecione uma opção");
		pt.put("settings.filter_ignore_ambient", "Ignorar NPCs conversando na rua");
		pt.put("settings.filter_block_overhead_dialog", "Não misturar durante diálogo");
		pt.put("settings.filter_boss", "Traduzir falas de bosses/NPCs");
		pt.put("settings.privacy_title", "Privacidade e Segurança");
		pt.put("settings.privacy_note", "Chats privados, de clã, amigos e jogadores são bloqueados por padrão. Credenciais e tokens nunca são acessados.");
		pt.put("settings.btn_open_rl", "Abrir Config. do RuneLite");
		pt.put("about.dev_label", "Desenvolvedor:");
		pt.put("about.version_label", "Versão:");
		pt.put("about.desc", "Tradução multilíngue em tempo real, legendas no jogo e dublagem automática de diálogos do Old School RuneScape em 7 idiomas.");
		pt.put("about.stats", "7 Idiomas • 7 Perfis de Voz • Padrão Plugin Hub");
		pt.put("about.support_title", "Suporte e Comunidade");
		pt.put("about.support_desc", "Precisa de ajuda, encontrou algum bug ou tem sugestões? Entre no Discord oficial de suporte!");
		pt.put("about.btn_discord", "Discord de Suporte");
		pt.put("about.btn_github", "Abrir no GitHub");
		pt.put("about.btn_config", "Configurações");
		pt.put("about.credits", "Créditos: Desenvolvido por CK8 para a comunidade OSRS. Identidade visual alinhada ao Ironman Helper.");
		pt.put("about.license", "Licença: BSD-2-Clause. Compatível com as diretrizes da Jagex e do RuneLite Plugin Hub.");
		pt.put("ready", "Pronto. Converse com um NPC para traduzir e dublar automaticamente.");
		STRINGS.put(SupportedLanguage.PT_BR, pt);

		Map<String, String> de = new HashMap<>();
		de.put("app.title", "OSRS Voice Translator");
		de.put("app.slogan", "Dein Abenteuer. Deine Sprache. Deine Stimme.");
		de.put("header.account", "Account: ");
		de.put("header.not_logged_in", "Nicht eingeloggt");
		de.put("header.quest_mode", "Quest-Modus");
		de.put("btn.config.tip", "RuneLite-Einstellungen öffnen");
		de.put("btn.discord.tip", "Support-Discord beitreten");
		de.put("btn.github.tip", "GitHub-Repository öffnen");
		de.put("tab.voice", "Stimme");
		de.put("tab.dialogues", "Dialog");
		de.put("tab.characters", "Char.");
		de.put("tab.settings", "Einst.");
		de.put("tab.about", "Info");
		de.put("voice.enable", "Automatische Sprachausgabe");
		de.put("voice.language", "Zielsprache:");
		de.put("voice.profile", "Aktives Stimmprofil:");
		de.put("voice.volume", "Lautstärke:");
		de.put("voice.speed", "Geschwindigkeit:");
		de.put("voice.pitch", "Tonhöhe:");
		de.put("voice.mode", "Wiedergabemodus:");
		de.put("voice.btn_test", "Stimme testen");
		de.put("voice.btn_pause", "Pause");
		de.put("voice.btn_resume", "Fortsetzen");
		de.put("voice.btn_stop", "Stopp");
		de.put("voice.btn_replay", "Wiederholen");
		de.put("voice.status.idle", "Status: Bereit");
		de.put("voice.status.speaking", "Status: Spricht...");
		de.put("voice.status.paused", "Status: Pausiert");
		de.put("voice.status.translating", "Status: Übersetzt...");
		de.put("voice.status.offline_tts", "Lokale Voice Bridge offline — Untertitel aktiv. Starte die Bridge oder wähle einen anderen Anbieter.");
		de.put("dialogues.latest", "Letzter Dialog");
		de.put("dialogues.speaker", "Sprecher:");
		de.put("dialogues.original", "Original:");
		de.put("dialogues.translated", "Übersetzt:");
		de.put("dialogues.history", "Sitzungsverlauf");
		de.put("dialogues.empty", "Noch keine Dialoge erkannt. Sprich mit einem NPC!");
		de.put("dialogues.btn_play", "Abspielen");
		de.put("dialogues.btn_clear", "Verlauf leeren");
		de.put("chars.defaults", "Standard-Stimmprofile");
		de.put("chars.male", "Männlicher NPC:");
		de.put("chars.female", "Weiblicher NPC:");
		de.put("chars.player", "Spielercharakter:");
		de.put("chars.narrator", "Erzähler:");
		de.put("chars.boss", "Bosse:");
		de.put("chars.creature", "Kreaturen:");
		de.put("chars.magical", "Magische NPCs:");
		de.put("chars.custom_title", "Eigene NPC-Stimmen");
		de.put("chars.npc_placeholder", "NPC-Name (z.B. Hans)");
		de.put("chars.btn_assign", "Speichern");
		de.put("chars.btn_remove", "Entfernen");
		de.put("chars.btn_preview", "Testen");
		de.put("chars.none", "Keine eigenen NPC-Stimmen konfiguriert.");
		de.put("settings.providers", "Übersetzungs- & Audioanbieter");
		de.put("settings.trans_provider", "Übersetzer:");
		de.put("settings.tts_provider", "Sprach-Engine:");
		de.put("settings.subtitles", "Untertitelmodus:");
		de.put("settings.cache", "Lokaler Cache");
		de.put("settings.cache_stats", "Übersetzungen: %d | Audioclips: %d");
		de.put("settings.btn_clear_cache", "Cache leeren");
		de.put("settings.filters", "Inhaltsfilter");
		de.put("settings.filter_options", "Dialogoptionen übersetzen");
		de.put("settings.filter_system", "Ausgewählte Spielmeldungen übersetzen");
		de.put("settings.filter_books", "Bücher & Schriftrollen vorlesen");
		de.put("settings.filter_replace_ingame", "Im Spiel-Dialog übersetzen");
		de.put("settings.filter_hide_hud_replaced", "HUD ausblenden wenn ersetzt");
		de.put("dialog.select_option", "Wähle eine Option");
		de.put("settings.filter_ignore_ambient", "Umgebungs-NPCs ignorieren");
		de.put("settings.filter_block_overhead_dialog", "Kein Overhead im Dialog");
		de.put("settings.filter_boss", "Boss-/NPC-Texte übersetzen");
		de.put("settings.privacy_title", "Datenschutz");
		de.put("settings.privacy_note", "Privat-, Clan-, Freundes- und Spielerchats werden ausgeschlossen. Keine Zugangsdaten oder Tokens.");
		de.put("settings.btn_open_rl", "RuneLite-Einstellungen öffnen");
		de.put("about.dev_label", "Entwickler:");
		de.put("about.version_label", "Version:");
		de.put("about.desc", "Echtzeit-Dialogübersetzung, Untertitel und automatische Sprachausgabe für Old School RuneScape in 7 Sprachen.");
		de.put("about.stats", "7 Sprachen • 7 Stimmprofile • Plugin-Hub-kompatibel");
		de.put("about.support_title", "Support & Community");
		de.put("about.support_desc", "Hilfe benötigt oder einen Fehler gefunden? Tritt dem Support-Discord bei!");
		de.put("about.btn_discord", "Support-Discord");
		de.put("about.btn_github", "Auf GitHub ansehen");
		de.put("about.btn_config", "Einstellungen");
		de.put("about.credits", "Credits: Entwickelt von CK8 für die OSRS-Community. Inspiriert vom Ironman Helper Design.");
		de.put("about.license", "Lizenz: BSD-2-Clause. Kompatibel mit Jagex- und RuneLite-Plugin-Hub-Regeln.");
		de.put("ready", "Bereit. Sprich mit einem NPC für automatische Übersetzung & Stimme.");
		STRINGS.put(SupportedLanguage.DE, de);

		Map<String, String> fr = new HashMap<>();
		fr.put("app.title", "OSRS Voice Translator");
		fr.put("app.slogan", "Votre aventure. Votre langue. Votre voix.");
		fr.put("header.account", "Compte : ");
		fr.put("header.not_logged_in", "Déconnecté");
		fr.put("header.quest_mode", "Mode Quête");
		fr.put("btn.config.tip", "Ouvrir les paramètres RuneLite");
		fr.put("btn.discord.tip", "Rejoindre le Discord de support");
		fr.put("btn.github.tip", "Ouvrir le dépôt GitHub");
		fr.put("tab.voice", "Voix");
		fr.put("tab.dialogues", "Dialog.");
		fr.put("tab.characters", "Perso.");
		fr.put("tab.settings", "Param.");
		fr.put("tab.about", "Infos");
		fr.put("voice.enable", "Activer le Doublage Auto");
		fr.put("voice.language", "Langue Cible :");
		fr.put("voice.profile", "Profil Vocal Actif :");
		fr.put("voice.volume", "Volume :");
		fr.put("voice.speed", "Vitesse :");
		fr.put("voice.pitch", "Hauteur :");
		fr.put("voice.mode", "Mode de Lecture :");
		fr.put("voice.btn_test", "Tester Voix");
		fr.put("voice.btn_pause", "Pause");
		fr.put("voice.btn_resume", "Reprendre");
		fr.put("voice.btn_stop", "Arrêter");
		fr.put("voice.btn_replay", "Répéter");
		fr.put("voice.status.idle", "Statut : Prêt");
		fr.put("voice.status.speaking", "Statut : Lecture...");
		fr.put("voice.status.paused", "Statut : En pause");
		fr.put("voice.status.translating", "Statut : Traduction...");
		fr.put("voice.status.offline_tts", "Pont Vocal local hors ligne — sous-titres actifs. Lancez le pont ou changez de moteur.");
		fr.put("dialogues.latest", "Dernier Dialogue");
		fr.put("dialogues.speaker", "Personnage :");
		fr.put("dialogues.original", "Original :");
		fr.put("dialogues.translated", "Traduit :");
		fr.put("dialogues.history", "Historique de Session");
		fr.put("dialogues.empty", "Aucun dialogue détecté. Parlez à un PNJ ou démarrez une quête !");
		fr.put("dialogues.btn_play", "Écouter");
		fr.put("dialogues.btn_clear", "Effacer");
		fr.put("chars.defaults", "Voix par Défaut");
		fr.put("chars.male", "PNJ Masculin :");
		fr.put("chars.female", "PNJ Féminin :");
		fr.put("chars.player", "Personnage Joueur :");
		fr.put("chars.narrator", "Narrateur :");
		fr.put("chars.boss", "Boss :");
		fr.put("chars.creature", "Créatures :");
		fr.put("chars.magical", "PNJ Magiques :");
		fr.put("chars.custom_title", "Voix Personnalisées par PNJ");
		fr.put("chars.npc_placeholder", "Nom du PNJ (ex. Hans)");
		fr.put("chars.btn_assign", "Enregistrer");
		fr.put("chars.btn_remove", "Supprimer");
		fr.put("chars.btn_preview", "Tester");
		fr.put("chars.none", "Aucune voix PNJ personnalisée.");
		fr.put("settings.providers", "Fournisseurs Traduction & Audio");
		fr.put("settings.trans_provider", "Traducteur :");
		fr.put("settings.tts_provider", "Moteur Vocal :");
		fr.put("settings.subtitles", "Sous-titres :");
		fr.put("settings.cache", "Cache Local");
		fr.put("settings.cache_stats", "Traductions : %d | Audios : %d");
		fr.put("settings.btn_clear_cache", "Vider le Cache");
		fr.put("settings.filters", "Filtres de Contenu");
		fr.put("settings.filter_options", "Traduire options de dialogue");
		fr.put("settings.filter_system", "Traduire messages sélectionnés");
		fr.put("settings.filter_books", "Lire livres et parchemins");
		fr.put("settings.filter_replace_ingame", "Traduire dans le dialogue du jeu");
		fr.put("settings.filter_hide_hud_replaced", "Masquer HUD si traduit en jeu");
		fr.put("dialog.select_option", "Choisissez une option");
		fr.put("settings.filter_ignore_ambient", "Ignorer les PNJ ambiants");
		fr.put("settings.filter_block_overhead_dialog", "Bloquer pendant un dialogue");
		fr.put("settings.filter_boss", "Traduire textes de boss/PNJ");
		fr.put("settings.privacy_title", "Confidentialité");
		fr.put("settings.privacy_note", "Les discussions privées, de clan, d'amis et de joueurs sont exclues. Aucun identifiant collecté.");
		fr.put("settings.btn_open_rl", "Paramètres RuneLite");
		fr.put("about.dev_label", "Développeur :");
		fr.put("about.version_label", "Version :");
		fr.put("about.desc", "Traduction en temps réel, sous-titres en jeu et doublage automatique pour Old School RuneScape en 7 langues.");
		fr.put("about.stats", "7 Langues • 7 Profils Vocaux • Prêt Plugin Hub");
		fr.put("about.support_title", "Support & Communauté");
		fr.put("about.support_desc", "Besoin d'aide ou trouvé un bug ? Rejoignez notre Discord officiel !");
		fr.put("about.btn_discord", "Discord Support");
		fr.put("about.btn_github", "Voir sur GitHub");
		fr.put("about.btn_config", "Paramètres");
		fr.put("about.credits", "Crédits : Développé par CK8 pour la communauté OSRS. Inspiré par Ironman Helper.");
		fr.put("about.license", "Licence : BSD-2-Clause. Conforme aux règles Jagex et RuneLite Plugin Hub.");
		fr.put("ready", "Prêt. Parlez à un PNJ pour traduire et doubler automatiquement.");
		STRINGS.put(SupportedLanguage.FR, fr);

		Map<String, String> nl = new HashMap<>();
		nl.put("app.title", "OSRS Voice Translator");
		nl.put("app.slogan", "Jouw avontuur. Jouw taal. Jouw stem.");
		nl.put("header.account", "Account: ");
		nl.put("header.not_logged_in", "Niet ingelogd");
		nl.put("header.quest_mode", "Quest-modus");
		nl.put("btn.config.tip", "RuneLite-instellingen openen");
		nl.put("btn.discord.tip", "Support Discord openen");
		nl.put("btn.github.tip", "GitHub-repository openen");
		nl.put("tab.voice", "Stem");
		nl.put("tab.dialogues", "Dialoog");
		nl.put("tab.characters", "Pers.");
		nl.put("tab.settings", "Inst.");
		nl.put("tab.about", "Info");
		nl.put("voice.enable", "Automatische Nasynchronisatie");
		nl.put("voice.language", "Doeltaal:");
		nl.put("voice.profile", "Actief Stemprofiel:");
		nl.put("voice.volume", "Volume:");
		nl.put("voice.speed", "Snelheid:");
		nl.put("voice.pitch", "Toonhoogte:");
		nl.put("voice.mode", "Afspeelmodus:");
		nl.put("voice.btn_test", "Stem Testen");
		nl.put("voice.btn_pause", "Pauze");
		nl.put("voice.btn_resume", "Hervatten");
		nl.put("voice.btn_stop", "Stop");
		nl.put("voice.btn_replay", "Herhaal");
		nl.put("voice.status.idle", "Status: Gereed");
		nl.put("voice.status.speaking", "Status: Spreekt...");
		nl.put("voice.status.paused", "Status: Gepauzeerd");
		nl.put("voice.status.translating", "Status: Vertalen...");
		nl.put("voice.status.offline_tts", "Lokale Voice Bridge offline — ondertitels actief. Start de bridge of kies een andere provider.");
		nl.put("dialogues.latest", "Laatste Dialoog");
		nl.put("dialogues.speaker", "Spreker:");
		nl.put("dialogues.original", "Origineel:");
		nl.put("dialogues.translated", "Vertaald:");
		nl.put("dialogues.history", "Sessiegeschiedenis");
		nl.put("dialogues.empty", "Nog geen dialogen gedetecteerd. Praat met een NPC!");
		nl.put("dialogues.btn_play", "Afspelen");
		nl.put("dialogues.btn_clear", "Geschiedenis wissen");
		nl.put("chars.defaults", "Standaard Stemprofielen");
		nl.put("chars.male", "Mannelijke NPC:");
		nl.put("chars.female", "Vrouwelijke NPC:");
		nl.put("chars.player", "Speler:");
		nl.put("chars.narrator", "Verteller:");
		nl.put("chars.boss", "Bosses:");
		nl.put("chars.creature", "Wezens:");
		nl.put("chars.magical", "Magische NPC's:");
		nl.put("chars.custom_title", "Aangepaste NPC-stemmen");
		nl.put("chars.npc_placeholder", "NPC-naam (bijv. Hans)");
		nl.put("chars.btn_assign", "Opslaan");
		nl.put("chars.btn_remove", "Verwijder");
		nl.put("chars.btn_preview", "Testen");
		nl.put("chars.none", "Geen aangepaste NPC-stemmen ingesteld.");
		nl.put("settings.providers", "Vertaal- & Audioproviders");
		nl.put("settings.trans_provider", "Vertaler:");
		nl.put("settings.tts_provider", "Stem-engine:");
		nl.put("settings.subtitles", "Ondertiteling:");
		nl.put("settings.cache", "Lokale Cache");
		nl.put("settings.cache_stats", "Vertalingen: %d | Audioclips: %d");
		nl.put("settings.btn_clear_cache", "Cache Wissen");
		nl.put("settings.filters", "Inhoudsfilters");
		nl.put("settings.filter_options", "Dialoogopties vertalen");
		nl.put("settings.filter_system", "Geselecteerde spelberichten vertalen");
		nl.put("settings.filter_books", "Boeken & brieven voorlezen");
		nl.put("settings.filter_replace_ingame", "Vertaal in spel-dialoog");
		nl.put("settings.filter_hide_hud_replaced", "Verberg HUD bij spelvertaling");
		nl.put("dialog.select_option", "Kies een optie");
		nl.put("settings.filter_ignore_ambient", "Straat-NPC gepraat negeren");
		nl.put("settings.filter_block_overhead_dialog", "Geen overhead tijdens dialoog");
		nl.put("settings.filter_boss", "Boss-/NPC-teksten vertalen");
		nl.put("settings.privacy_title", "Privacybescherming");
		nl.put("settings.privacy_note", "Privé-, clan-, vrienden- en spelerchats worden uitgesloten. Geen inloggegevens opgeslagen.");
		nl.put("settings.btn_open_rl", "RuneLite-instellingen");
		nl.put("about.dev_label", "Ontwikkelaar:");
		nl.put("about.version_label", "Versie:");
		nl.put("about.desc", "Realtime dialoogvertaling, ondertitels en automatische stemmen voor Old School RuneScape in 7 talen.");
		nl.put("about.stats", "7 Talen • 7 Stemprofielen • Plugin Hub Klaar");
		nl.put("about.support_title", "Support & Community");
		nl.put("about.support_desc", "Hulp nodig of een bug gevonden? Bezoek de officiële Support Discord!");
		nl.put("about.btn_discord", "Support Discord");
		nl.put("about.btn_github", "Bekijk op GitHub");
		nl.put("about.btn_config", "Instellingen");
		nl.put("about.credits", "Credits: Gemaakt door CK8 voor de OSRS-community. Gebaseerd op de stijl van Ironman Helper.");
		nl.put("about.license", "Licentie: BSD-2-Clause. Voldoet aan Jagex- en RuneLite Plugin Hub-regels.");
		nl.put("ready", "Gereed. Praat met een NPC om automatisch te vertalen & voor te lezen.");
		STRINGS.put(SupportedLanguage.NL, nl);

		Map<String, String> ja = new HashMap<>();
		ja.put("app.title", "OSRS Voice Translator");
		ja.put("app.slogan", "あなたの冒険を、あなたの言語と声で。");
		ja.put("header.account", "アカウント: ");
		ja.put("header.not_logged_in", "未ログイン");
		ja.put("header.quest_mode", "クエスト");
		ja.put("btn.config.tip", "RuneLiteプラグイン設定を開く");
		ja.put("btn.discord.tip", "サポートDiscordに参加");
		ja.put("btn.github.tip", "GitHubリポジトリを開く");
		ja.put("tab.voice", "音声");
		ja.put("tab.dialogues", "会話");
		ja.put("tab.characters", "キャラ");
		ja.put("tab.settings", "設定");
		ja.put("tab.about", "情報");
		ja.put("voice.enable", "自動吹き替えを有効化");
		ja.put("voice.language", "翻訳先の言語:");
		ja.put("voice.profile", "現在の音声プロファイル:");
		ja.put("voice.volume", "音量:");
		ja.put("voice.speed", "再生速度:");
		ja.put("voice.pitch", "声の高さ:");
		ja.put("voice.mode", "再生モード:");
		ja.put("voice.btn_test", "音声テスト");
		ja.put("voice.btn_pause", "一時停止");
		ja.put("voice.btn_resume", "再開");
		ja.put("voice.btn_stop", "停止");
		ja.put("voice.btn_replay", "もう一度再生");
		ja.put("voice.status.idle", "状態: 待機中");
		ja.put("voice.status.speaking", "状態: 再生中...");
		ja.put("voice.status.paused", "状態: 一時停止");
		ja.put("voice.status.translating", "状態: 翻訳中...");
		ja.put("voice.status.offline_tts", "ローカルVoice Bridge未起動 — 字幕のみ表示中。Bridgeを起動するか他の音声エンジンを選択してください。");
		ja.put("dialogues.latest", "最新の会話");
		ja.put("dialogues.speaker", "話者:");
		ja.put("dialogues.original", "原文:");
		ja.put("dialogues.translated", "翻訳:");
		ja.put("dialogues.history", "セッション履歴");
		ja.put("dialogues.empty", "まだ会話が検出されていません。NPCに話しかけてください！");
		ja.put("dialogues.btn_play", "再生");
		ja.put("dialogues.btn_clear", "履歴をクリア");
		ja.put("chars.defaults", "デフォルト音声プロファイル");
		ja.put("chars.male", "男性NPC:");
		ja.put("chars.female", "女性NPC:");
		ja.put("chars.player", "プレイヤー:");
		ja.put("chars.narrator", "ナレーター:");
		ja.put("chars.boss", "ボス:");
		ja.put("chars.creature", "クリーチャー:");
		ja.put("chars.magical", "魔法系NPC:");
		ja.put("chars.custom_title", "NPC個別音声設定");
		ja.put("chars.npc_placeholder", "NPC名 (例: Hans)");
		ja.put("chars.btn_assign", "保存");
		ja.put("chars.btn_remove", "削除");
		ja.put("chars.btn_preview", "テスト");
		ja.put("chars.none", "NPC個別設定はまだありません。");
		ja.put("settings.providers", "翻訳・音声プロバイダー");
		ja.put("settings.trans_provider", "翻訳エンジン:");
		ja.put("settings.tts_provider", "音声エンジン:");
		ja.put("settings.subtitles", "字幕モード:");
		ja.put("settings.cache", "ローカルキャッシュ");
		ja.put("settings.cache_stats", "翻訳キャッシュ: %d | 音声: %d");
		ja.put("settings.btn_clear_cache", "キャッシュ削除");
		ja.put("settings.filters", "コンテンツフィルター");
		ja.put("settings.filter_options", "会話の選択肢を翻訳");
		ja.put("settings.filter_system", "選択されたゲームメッセージを翻訳");
		ja.put("settings.filter_books", "本・手紙・巻物を読み上げる");
		ja.put("settings.filter_replace_ingame", "ゲーム内会話枠で翻訳 (ラテン文字)");
		ja.put("settings.filter_hide_hud_replaced", "置換時はHUD字幕を隠す");
		ja.put("dialog.select_option", "Select an option");
		ja.put("settings.filter_ignore_ambient", "周囲のNPCの雑談を無視");
		ja.put("settings.filter_block_overhead_dialog", "会話中は頭上セリフを無効");
		ja.put("settings.filter_boss", "ボス/NPCの頭上セリフを翻訳");
		ja.put("settings.privacy_title", "プライバシー保護");
		ja.put("settings.privacy_note", "プライベート・クラン・フレンド・公開チャットは送信されません。認証情報には一切アクセスしません。");
		ja.put("settings.btn_open_rl", "RuneLite詳細設定を開く");
		ja.put("about.dev_label", "開発者:");
		ja.put("about.version_label", "バージョン:");
		ja.put("about.desc", "Old School RuneScapeの会話を7言語にリアルタイム翻訳・字幕表示・自動吹き替えするプラグイン。");
		ja.put("about.stats", "7言語 • 7音声プロファイル • Plugin Hub準拠");
		ja.put("about.support_title", "サポートとコミュニティ");
		ja.put("about.support_desc", "不具合報告やご要望は公式サポートDiscordまたはGitHubへどうぞ。");
		ja.put("about.btn_discord", "サポートDiscord");
		ja.put("about.btn_github", "GitHubで見る");
		ja.put("about.btn_config", "設定");
		ja.put("about.credits", "クレジット: CK8制作。Ironman HelperのUIデザイン思想を継承。");
		ja.put("about.license", "ライセンス: BSD-2-Clause。JagexおよびRuneLite Plugin Hub規約準拠。");
		ja.put("ready", "準備完了。NPCと会話すると自動で翻訳・吹き替えされます。");
		STRINGS.put(SupportedLanguage.JA, ja);
	}

	public SupportedLanguage getCurrentLanguage()
	{
		return currentLanguage;
	}

	public void setCurrentLanguage(SupportedLanguage language)
	{
		if (language != null)
		{
			this.currentLanguage = language;
		}
	}

	public String get(String key)
	{
		return get(currentLanguage, key);
	}

	public static String get(SupportedLanguage language, String key)
	{
		SupportedLanguage lang = language != null ? language : SupportedLanguage.EN;
		Map<String, String> map = STRINGS.get(lang);
		if (map != null && map.containsKey(key))
		{
			return map.get(key);
		}
		Map<String, String> fallback = STRINGS.get(SupportedLanguage.EN);
		return fallback != null ? fallback.getOrDefault(key, key) : key;
	}

	public String getVoicePreviewPhrase(SupportedLanguage language)
	{
		SupportedLanguage lang = language != null ? language : currentLanguage;
		return PREVIEW_PHRASES.getOrDefault(lang, PREVIEW_PHRASES.get(SupportedLanguage.EN));
	}

	public static Set<String> getAllKeys()
	{
		return Collections.unmodifiableSet(STRINGS.get(SupportedLanguage.EN).keySet());
	}

	public static boolean hasKey(SupportedLanguage language, String key)
	{
		Map<String, String> map = STRINGS.get(language);
		return map != null && map.containsKey(key);
	}
}
