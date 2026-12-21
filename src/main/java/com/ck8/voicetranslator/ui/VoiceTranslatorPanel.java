package com.ck8.voicetranslator.ui;

import com.ck8.voicetranslator.VoiceTranslatorConfig;
import com.ck8.voicetranslator.i18n.LanguageManager;
import com.ck8.voicetranslator.i18n.SupportedLanguage;
import com.ck8.voicetranslator.model.DialogueRecord;
import com.ck8.voicetranslator.model.PlaybackMode;
import com.ck8.voicetranslator.model.SubtitleMode;
import com.ck8.voicetranslator.model.TranslationProviderType;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.model.VoiceProviderType;
import com.ck8.voicetranslator.voice.VoiceProfileManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.DynamicGridLayout;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.ImageUtil;
import net.runelite.client.util.LinkBrowser;

/**
 * Interactive RuneLite sidebar panel for OSRS Voice Translator (Developer: CK8).
 * Visually consistent with Ironman Helper: dark RuneLite card hierarchy, #00C8D7 cyan accent,
 * #FFDC64 gold emphasis, 7-flag language bar, square header icon buttons, 5 navigation tabs
 * (Voice, Dialogues, Characters, Settings, About), and FixedWidthPanel scroll safety.
 */
public class VoiceTranslatorPanel extends PluginPanel
{
	public static final String PLUGIN_NAME = "OSRS Voice Translator";
	public static final String DEVELOPER_NAME = "CK8";
	public static final String PLUGIN_VERSION = "v1.0.0";
	public static final String DISCORD_INVITE_URL = "https://discord.gg/Y7AAmYTDJY";
	public static final String GITHUB_REPO_URL = "https://github.com/ezequielmdev/osrs-voice-translator";

	private static final String VIEW_VOICE = "VOICE";
	private static final String VIEW_DIALOGUES = "DIALOGUES";
	private static final String VIEW_CHARACTERS = "CHARACTERS";
	private static final String VIEW_SETTINGS = "SETTINGS";
	private static final String VIEW_ABOUT = "ABOUT";

	// Exact Ironman Helper visual palette
	private static final Color COLOR_COMPLETE = new Color(90, 215, 115);
	private static final Color COLOR_WARN = new Color(245, 200, 75);
	private static final Color COLOR_ACCENT = new Color(0, 200, 215);
	private static final Color COLOR_DISCORD = new Color(88, 101, 242);
	private static final Color COLOR_ICON_BTN_BG = new Color(45, 45, 45);
	private static final Color COLOR_ICON_BTN_HOVER = new Color(64, 64, 64);
	private static final Color COLOR_ICON_BTN_BORDER = new Color(20, 20, 20);
	private static final Color COLOR_ACTIVE_BG = new Color(36, 52, 64);
	private static final Color COLOR_ACTIVE_TITLE = new Color(255, 220, 100);
	private static final Color COLOR_CARD_BG = ColorScheme.DARKER_GRAY_COLOR;
	private static final Color COLOR_TAB_ACTIVE = new Color(0, 125, 145);
	private static final Color COLOR_TAB_INACTIVE = ColorScheme.DARKER_GRAY_COLOR;

	private final LanguageManager languageManager;
	private final VoiceProfileManager voiceProfileManager;

	// Header widgets
	private final JLabel accountLabel = new JLabel();
	private final JCheckBox questModeCheck = new JCheckBox();
	private final JButton headerConfigBtn = new JButton();
	private final JButton headerDiscordBtn = new JButton();
	private final JButton headerGithubBtn = new JButton();
	private final Map<SupportedLanguage, JButton> flagButtons = new EnumMap<>(SupportedLanguage.class);
	private final JButton tabVoiceBtn = new JButton();
	private final JButton tabDialoguesBtn = new JButton();
	private final JButton tabCharactersBtn = new JButton();
	private final JButton tabSettingsBtn = new JButton();
	private final JButton tabAboutBtn = new JButton();

	// CardLayout view switcher
	private final CardLayout viewCards = new CardLayout();
	private final JPanel viewContainer = new JPanel(viewCards)
	{
		@Override
		public Dimension getPreferredSize()
		{
			for (Component comp : getComponents())
			{
				if (comp.isVisible())
				{
					return comp.getPreferredSize();
				}
			}
			return super.getPreferredSize();
		}
	};
	private String activeView = VIEW_VOICE;

	// Voice tab controls
	private final JCheckBox enableDubbingCheck = new JCheckBox();
	private final JLabel voiceLangLabel = new JLabel();
	private final JComboBox<SupportedLanguage> voiceLangCombo = new JComboBox<>(SupportedLanguage.values());
	private final JLabel voiceProfileLabel = new JLabel();
	private final JComboBox<VoiceArchetype> previewArchetypeCombo = new JComboBox<>(VoiceArchetype.values());
	private final JLabel volumeLabel = new JLabel();
	private final JSlider volumeSlider = new JSlider(0, 100, 85);
	private final JLabel speedLabel = new JLabel();
	private final JSlider speedSlider = new JSlider(50, 200, 100);
	private final JLabel pitchLabel = new JLabel();
	private final JSlider pitchSlider = new JSlider(70, 135, 100);
	private final JLabel playbackModeLabel = new JLabel();
	private final JComboBox<PlaybackMode> playbackModeCombo = new JComboBox<>(PlaybackMode.values());
	private final JButton testVoiceBtn = createCompactButton("Test Voice", COLOR_TAB_ACTIVE);
	private final JButton pauseResumeBtn = createCompactButton("Pause", COLOR_ICON_BTN_BG);
	private final JButton stopBtn = createCompactButton("Stop", new Color(135, 50, 50));
	private final JButton replayBtn = createCompactButton("Replay Last", new Color(40, 115, 70));
	private final JLabel playbackStatusLabel = new JLabel();

	// Dialogues tab controls
	private final JLabel latestHeaderLabel = new JLabel();
	private final JLabel latestSpeakerLabel = new JLabel();
	private final JLabel latestOrigTitleLabel = new JLabel();
	private final JTextArea latestOriginalArea = createWrapTextArea(false, Color.LIGHT_GRAY);
	private final JLabel latestTransTitleLabel = new JLabel();
	private final JTextArea latestTranslatedArea = createWrapTextArea(false, Color.WHITE);
	private final JLabel historyHeaderLabel = new JLabel();
	private final JButton clearHistoryBtn = createCompactButton("Clear History", COLOR_ICON_BTN_BG);
	private final JPanel historyListPanel = new JPanel(new DynamicGridLayout(0, 1, 0, 4));

	// Characters tab controls
	private final JLabel defaultsTitleLabel = new JLabel();
	private final JLabel maleLbl = new JLabel();
	private final JTextField maleVoiceField = new JTextField();
	private final JLabel femaleLbl = new JLabel();
	private final JTextField femaleVoiceField = new JTextField();
	private final JLabel playerLbl = new JLabel();
	private final JTextField playerVoiceField = new JTextField();
	private final JLabel narratorLbl = new JLabel();
	private final JTextField narratorVoiceField = new JTextField();
	private final JButton saveDefaultVoicesBtn = createCompactButton("Save", COLOR_TAB_ACTIVE);
	private final JLabel customNpcTitleLabel = new JLabel();
	private final JTextField customNpcNameField = new JTextField();
	private final JComboBox<VoiceArchetype> customNpcArchetypeCombo = new JComboBox<>(VoiceArchetype.values());
	private final JTextField customNpcVoiceIdField = new JTextField();
	private final JButton saveNpcOverrideBtn = createCompactButton("Save Override", new Color(40, 115, 70));
	private final JPanel customNpcListPanel = new JPanel(new DynamicGridLayout(0, 1, 0, 4));

	// Settings tab controls
	private final JLabel providersTitleLabel = new JLabel();
	private final JLabel transProviderLabel = new JLabel();
	private final JComboBox<TranslationProviderType> transProviderCombo = new JComboBox<>(TranslationProviderType.values());
	private final JLabel ttsProviderLabel = new JLabel();
	private final JComboBox<VoiceProviderType> ttsProviderCombo = new JComboBox<>(VoiceProviderType.values());
	private final JLabel subtitleModeLabel = new JLabel();
	private final JComboBox<SubtitleMode> subtitleModeCombo = new JComboBox<>(SubtitleMode.values());
	private final JLabel cacheTitleLabel = new JLabel();
	private final JLabel cacheStatsLabel = new JLabel();
	private final JButton clearCacheBtn = createCompactButton("Clear Local Cache", new Color(135, 50, 50));
	private final JLabel filtersTitleLabel = new JLabel();
	private final JCheckBox filterReplaceInGameCheck = new JCheckBox();
	private final JCheckBox filterHideHudReplacedCheck = new JCheckBox();
	private final JCheckBox filterOptionsCheck = new JCheckBox();
	private final JCheckBox filterSystemCheck = new JCheckBox();
	private final JCheckBox filterBooksCheck = new JCheckBox();
	private final JCheckBox filterIgnoreAmbientCheck = new JCheckBox();
	private final JCheckBox filterBlockOverheadDuringDialogCheck = new JCheckBox();
	private final JCheckBox filterBossCheck = new JCheckBox();
	private final JLabel privacyTitleLabel = new JLabel();
	private final JTextArea privacyNoteArea = createWrapTextArea(false, Color.LIGHT_GRAY);
	private final JButton openRlConfigBtn = createCompactButton("Open Full RuneLite Config", COLOR_ICON_BTN_BG);

	// About tab controls
	private final JLabel aboutDevLabel = new JLabel();
	private final JLabel aboutVersionLabel = new JLabel();
	private final JTextArea aboutSloganArea = createWrapTextArea(true, COLOR_ACTIVE_TITLE);
	private final JTextArea aboutDescArea = createWrapTextArea(false, new Color(225, 225, 225));
	private final JLabel aboutStatsLabel = new JLabel();
	private final JLabel aboutSupportTitleLabel = new JLabel();
	private final JTextArea aboutSupportDescArea = createWrapTextArea(false, Color.LIGHT_GRAY);
	private final JButton aboutDiscordBtn = createCompactButton("Support Discord", COLOR_DISCORD);
	private final JButton aboutGithubBtn = createCompactButton("View on GitHub", COLOR_ICON_BTN_BG);
	private final JButton aboutConfigBtn = createCompactButton("Plugin Settings", COLOR_ICON_BTN_BG);
	private final JTextArea aboutCreditsArea = createWrapTextArea(false, Color.LIGHT_GRAY);
	private final JTextArea aboutLicenseArea = createWrapTextArea(false, Color.GRAY);

	// Bottom status footer
	private final JTextArea statusFeedbackArea = createWrapTextArea(false, COLOR_ACCENT);

	// State
	private final List<DialogueRecord> sessionHistory = new ArrayList<>();
	private boolean updatingFromConfig = false;
	private String currentAccountName = "";

	// Controller callbacks
	private Consumer<SupportedLanguage> onLanguageSelected;
	private Consumer<Boolean> onDubbingToggled;
	private Consumer<Boolean> onQuestModeToggled;
	private Consumer<Integer> onVolumeChanged;
	private Consumer<Integer> onSpeedChanged;
	private Consumer<Integer> onPitchChanged;
	private Consumer<PlaybackMode> onPlaybackModeChanged;
	private Consumer<VoiceArchetype> onTestVoice;
	private Runnable onPauseResume;
	private Runnable onStopAudio;
	private Runnable onReplayLast;
	private Consumer<DialogueRecord> onReplayRecord;
	private Consumer<TranslationProviderType> onTranslationProviderChanged;
	private Consumer<VoiceProviderType> onVoiceProviderChanged;
	private Consumer<SubtitleMode> onSubtitleModeChanged;
	private Runnable onClearCache;
	private BiConsumer<String, Boolean> onFilterChanged;
	private Consumer<Map<String, String>> onSaveDefaultVoices;
	private Runnable onOpenSettings;

	public VoiceTranslatorPanel(
		LanguageManager languageManager,
		VoiceProfileManager voiceProfileManager,
		VoiceTranslatorConfig config)
	{
		super(false);
		this.languageManager = languageManager;
		this.voiceProfileManager = voiceProfileManager;

		setLayout(new BorderLayout());
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		// Fixed Header + Tabs
		FixedWidthPanel topFixed = new FixedWidthPanel();
		topFixed.setLayout(new BoxLayout(topFixed, BoxLayout.Y_AXIS));
		topFixed.setBackground(ColorScheme.DARK_GRAY_COLOR);
		topFixed.setBorder(new EmptyBorder(6, 6, 4, 6));

		JPanel headerCard = buildHeaderCard();
		headerCard.setAlignmentX(LEFT_ALIGNMENT);
		topFixed.add(headerCard);
		topFixed.add(Box.createVerticalStrut(4));

		JPanel tabBar = buildTabBar();
		tabBar.setAlignmentX(LEFT_ALIGNMENT);
		topFixed.add(tabBar);
		add(topFixed, BorderLayout.NORTH);

		// Scrollable Tab Views
		viewContainer.setBackground(ColorScheme.DARK_GRAY_COLOR);
		viewContainer.add(buildVoiceView(), VIEW_VOICE);
		viewContainer.add(buildDialoguesView(), VIEW_DIALOGUES);
		viewContainer.add(buildCharactersView(), VIEW_CHARACTERS);
		viewContainer.add(buildSettingsView(), VIEW_SETTINGS);
		viewContainer.add(buildAboutView(), VIEW_ABOUT);

		FixedWidthPanel scrollHost = new FixedWidthPanel(new BorderLayout());
		scrollHost.setBackground(ColorScheme.DARK_GRAY_COLOR);
		scrollHost.setBorder(new EmptyBorder(0, 6, 6, 6));
		scrollHost.add(viewContainer, BorderLayout.NORTH);

		JScrollPane mainScrollPane = new JScrollPane(scrollHost);
		mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		mainScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		mainScrollPane.setBorder(null);
		mainScrollPane.getVerticalScrollBar().setUnitIncrement(20);
		mainScrollPane.getViewport().setBackground(ColorScheme.DARK_GRAY_COLOR);
		add(mainScrollPane, BorderLayout.CENTER);

		// Bottom compact feedback bar (fixed height so long status messages never resize RuneLite's window)
		JPanel footer = new JPanel(new BorderLayout());
		footer.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		footer.setPreferredSize(new Dimension(PluginPanel.PANEL_WIDTH, 38));
		footer.setMinimumSize(new Dimension(PluginPanel.PANEL_WIDTH, 38));
		footer.setMaximumSize(new Dimension(PluginPanel.PANEL_WIDTH, 38));
		footer.setBorder(new CompoundBorder(
			new MatteBorder(1, 0, 0, 0, ColorScheme.MEDIUM_GRAY_COLOR),
			new EmptyBorder(3, 6, 3, 6)
		));
		statusFeedbackArea.setRows(2);
		footer.add(statusFeedbackArea, BorderLayout.CENTER);
		add(footer, BorderLayout.SOUTH);

		constrainComboBox(voiceLangCombo);
		constrainComboBox(previewArchetypeCombo);
		constrainComboBox(playbackModeCombo);
		constrainComboBox(customNpcArchetypeCombo);
		constrainComboBox(transProviderCombo);
		constrainComboBox(ttsProviderCombo);
		constrainComboBox(subtitleModeCombo);

		syncFromConfig(config);
		applyLanguage();
		refreshCustomNpcList();
		refreshHistoryPanel();
		switchView(VIEW_VOICE);
	}

	/**
	 * Keep the sidebar panel strictly bounded to RuneLite's standard PANEL_WIDTH and a compact
	 * preferred/minimum height so switching languages (e.g. to Japanese SansSerif) never causes
	 * RuneLite's main JFrame to stretch or resize.
	 */
	@Override
	public Dimension getPreferredSize()
	{
		return new Dimension(PluginPanel.PANEL_WIDTH, 100);
	}

	@Override
	public Dimension getMinimumSize()
	{
		return new Dimension(PluginPanel.PANEL_WIDTH, 100);
	}

	private static void constrainComboBox(JComboBox<?> combo)
	{
		Dimension dim = new Dimension(PluginPanel.PANEL_WIDTH - 34, 24);
		combo.setPreferredSize(dim);
		combo.setMinimumSize(new Dimension(80, 24));
		combo.setMaximumSize(new Dimension(PluginPanel.PANEL_WIDTH - 24, 24));
	}

	public void bindCallbacks(
		Consumer<SupportedLanguage> onLanguageSelected,
		Consumer<Boolean> onDubbingToggled,
		Consumer<Boolean> onQuestModeToggled,
		Consumer<Integer> onVolumeChanged,
		Consumer<Integer> onSpeedChanged,
		Consumer<Integer> onPitchChanged,
		Consumer<PlaybackMode> onPlaybackModeChanged,
		Consumer<VoiceArchetype> onTestVoice,
		Runnable onPauseResume,
		Runnable onStopAudio,
		Runnable onReplayLast,
		Consumer<DialogueRecord> onReplayRecord,
		Consumer<TranslationProviderType> onTranslationProviderChanged,
		Consumer<VoiceProviderType> onVoiceProviderChanged,
		Consumer<SubtitleMode> onSubtitleModeChanged,
		Runnable onClearCache,
		BiConsumer<String, Boolean> onFilterChanged,
		Consumer<Map<String, String>> onSaveDefaultVoices,
		Runnable onOpenSettings)
	{
		this.onLanguageSelected = onLanguageSelected;
		this.onDubbingToggled = onDubbingToggled;
		this.onQuestModeToggled = onQuestModeToggled;
		this.onVolumeChanged = onVolumeChanged;
		this.onSpeedChanged = onSpeedChanged;
		this.onPitchChanged = onPitchChanged;
		this.onPlaybackModeChanged = onPlaybackModeChanged;
		this.onTestVoice = onTestVoice;
		this.onPauseResume = onPauseResume;
		this.onStopAudio = onStopAudio;
		this.onReplayLast = onReplayLast;
		this.onReplayRecord = onReplayRecord;
		this.onTranslationProviderChanged = onTranslationProviderChanged;
		this.onVoiceProviderChanged = onVoiceProviderChanged;
		this.onSubtitleModeChanged = onSubtitleModeChanged;
		this.onClearCache = onClearCache;
		this.onFilterChanged = onFilterChanged;
		this.onSaveDefaultVoices = onSaveDefaultVoices;
		this.onOpenSettings = onOpenSettings;
	}

	public List<JButton> getTabButtonsInOrder()
	{
		return Arrays.asList(tabVoiceBtn, tabDialoguesBtn, tabCharactersBtn, tabSettingsBtn, tabAboutBtn);
	}

	public void syncFromConfig(VoiceTranslatorConfig config)
	{
		if (config == null)
		{
			return;
		}
		Runnable task = () -> {
			updatingFromConfig = true;
			try
			{
				SupportedLanguage lang = config.language() != null ? config.language() : SupportedLanguage.PT_BR;
				languageManager.setCurrentLanguage(lang);
				voiceLangCombo.setSelectedItem(lang);
				enableDubbingCheck.setSelected(config.dubbingEnabled());
				questModeCheck.setSelected(config.questImmersionMode());
				volumeSlider.setValue(config.volume());
				speedSlider.setValue(config.speechSpeedPercent());
				pitchSlider.setValue(config.voicePitchPercent());
				playbackModeCombo.setSelectedItem(config.playbackMode());
				transProviderCombo.setSelectedItem(config.translationProvider());
				ttsProviderCombo.setSelectedItem(config.voiceProvider());
				subtitleModeCombo.setSelectedItem(config.subtitleMode());
				filterReplaceInGameCheck.setSelected(config.replaceInGameDialogText());
				filterHideHudReplacedCheck.setSelected(config.hideHudWhenDialogReplaced());
				filterOptionsCheck.setSelected(config.translateDialogueOptions());
				filterSystemCheck.setSelected(config.translateGameMessages());
				filterBooksCheck.setSelected(config.translateBooksAndScrolls());
				filterIgnoreAmbientCheck.setSelected(config.ignoreAmbientNpcChatter());
				filterBlockOverheadDuringDialogCheck.setSelected(config.ignoreOverheadDuringDialog());
				filterBossCheck.setSelected(config.translateNpcOverhead());
				maleVoiceField.setText(config.defaultMaleVoice());
				femaleVoiceField.setText(config.defaultFemaleVoice());
				playerVoiceField.setText(config.playerVoice());
				narratorVoiceField.setText(config.narratorVoice());
				applyLanguage();
			}
			finally
			{
				updatingFromConfig = false;
			}
		};
		if (SwingUtilities.isEventDispatchThread())
		{
			task.run();
		}
		else
		{
			SwingUtilities.invokeLater(task);
		}
	}

	public void setAccountName(String accountName)
	{
		this.currentAccountName = accountName != null ? accountName : "";
		SwingUtilities.invokeLater(this::updateAccountLabel);
	}

	public void updatePlaybackState(boolean playing, boolean paused)
	{
		SwingUtilities.invokeLater(() -> {
			if (paused)
			{
				playbackStatusLabel.setText(t("voice.status.paused"));
				playbackStatusLabel.setForeground(COLOR_WARN);
				pauseResumeBtn.setText(t("voice.btn_resume"));
			}
			else if (playing)
			{
				playbackStatusLabel.setText(t("voice.status.speaking"));
				playbackStatusLabel.setForeground(COLOR_COMPLETE);
				pauseResumeBtn.setText(t("voice.btn_pause"));
			}
			else
			{
				playbackStatusLabel.setText(t("voice.status.idle"));
				playbackStatusLabel.setForeground(COLOR_ACCENT);
				pauseResumeBtn.setText(t("voice.btn_pause"));
			}
		});
	}

	public void updateCacheStats(int translationsCount, int audioClipsCount)
	{
		SwingUtilities.invokeLater(() ->
			cacheStatsLabel.setText(String.format(t("settings.cache_stats"), translationsCount, audioClipsCount)));
	}

	public void showStatusMessage(String message)
	{
		SwingUtilities.invokeLater(() -> statusFeedbackArea.setText(message != null ? message : ""));
	}

	public void recordDialogue(DialogueRecord record)
	{
		if (record == null)
		{
			return;
		}
		SwingUtilities.invokeLater(() -> {
			sessionHistory.add(0, record);
			if (sessionHistory.size() > 60)
			{
				sessionHistory.remove(sessionHistory.size() - 1);
			}
			latestSpeakerLabel.setText(t("dialogues.speaker") + " " + record.getSpeakerName()
				+ " [" + record.getArchetype().getDisplayName() + "]");
			latestOriginalArea.setText(record.getOriginalText());
			latestTranslatedArea.setText(record.getTranslatedText());
			refreshHistoryPanel();
		});
	}

	private JPanel buildHeaderCard()
	{
		JPanel card = new JPanel(new DynamicGridLayout(0, 1, 0, 5));
		card.setBackground(COLOR_CARD_BG);
		card.setBorder(new CompoundBorder(
			BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR),
			new EmptyBorder(6, 6, 6, 6)
		));

		JPanel titleRow = new JPanel(new BorderLayout(4, 0));
		titleRow.setBackground(COLOR_CARD_BG);
		JLabel title = new JLabel("Voice Translator");
		title.setToolTipText(PLUGIN_NAME);
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(COLOR_ACCENT);
		titleRow.add(title, BorderLayout.WEST);

		JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 3, 0));
		headerActions.setBackground(COLOR_CARD_BG);
		configureHeaderIconButton(headerConfigBtn, "/com/ck8/voicetranslator/config_icon.png", "C", COLOR_ICON_BTN_HOVER);
		headerConfigBtn.addActionListener(e -> {
			if (onOpenSettings != null)
			{
				onOpenSettings.run();
			}
		});
		configureHeaderIconButton(headerDiscordBtn, "/com/ck8/voicetranslator/discord_icon.png", "D", COLOR_DISCORD);
		headerDiscordBtn.addActionListener(e -> LinkBrowser.browse(DISCORD_INVITE_URL));
		configureHeaderIconButton(headerGithubBtn, "/com/ck8/voicetranslator/github_icon.png", "G", COLOR_ICON_BTN_HOVER);
		headerGithubBtn.addActionListener(e -> LinkBrowser.browse(GITHUB_REPO_URL));
		headerActions.add(headerConfigBtn);
		headerActions.add(headerDiscordBtn);
		headerActions.add(headerGithubBtn);
		titleRow.add(headerActions, BorderLayout.EAST);
		card.add(titleRow);

		// Row 2: Account name + Quest Immersion Mode quick toggle
		JPanel accountRow = new JPanel(new BorderLayout(4, 0));
		accountRow.setBackground(COLOR_CARD_BG);
		accountLabel.setForeground(Color.WHITE);
		accountRow.add(accountLabel, BorderLayout.WEST);

		questModeCheck.setBackground(COLOR_CARD_BG);
		questModeCheck.setForeground(COLOR_ACTIVE_TITLE);
		questModeCheck.setFocusPainted(false);
		questModeCheck.setBorder(null);
		questModeCheck.addActionListener(e -> {
			if (!updatingFromConfig && onQuestModeToggled != null)
			{
				onQuestModeToggled.accept(questModeCheck.isSelected());
			}
		});
		accountRow.add(questModeCheck, BorderLayout.EAST);
		card.add(accountRow);

		// Row 3: Exact 7-flag language bar matching Ironman Helper
		JPanel flagsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		flagsPanel.setBackground(COLOR_CARD_BG);
		flagsPanel.setBorder(new EmptyBorder(2, 0, 2, 0));
		for (SupportedLanguage lang : SupportedLanguage.values())
		{
			JButton flagBtn = new JButton();
			flagBtn.setPreferredSize(new Dimension(23, 17));
			flagBtn.setFocusPainted(false);
			flagBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			flagBtn.setToolTipText(lang.getDisplayName());
			try
			{
				BufferedImage img = ImageUtil.loadImageResource(VoiceTranslatorPanel.class, lang.getFlagResourcePath());
				if (img != null)
				{
					flagBtn.setIcon(new ImageIcon(img));
				}
				else
				{
					flagBtn.setText(lang.name().substring(0, 2));
				}
			}
			catch (Exception ex)
			{
				flagBtn.setText(lang.name().substring(0, 2));
			}
			flagBtn.addActionListener(e -> {
				languageManager.setCurrentLanguage(lang);
				applyLanguage();
				if (onLanguageSelected != null)
				{
					onLanguageSelected.accept(lang);
				}
			});
			flagButtons.put(lang, flagBtn);
			flagsPanel.add(flagBtn);
		}
		card.add(flagsPanel);

		return card;
	}

	private JPanel buildTabBar()
	{
		JPanel bar = new JPanel(new GridLayout(1, 5, 2, 0));
		bar.setBackground(ColorScheme.DARK_GRAY_COLOR);

		styleTabButton(tabVoiceBtn, true);
		styleTabButton(tabDialoguesBtn, false);
		styleTabButton(tabCharactersBtn, false);
		styleTabButton(tabSettingsBtn, false);
		styleTabButton(tabAboutBtn, false);

		tabVoiceBtn.addActionListener(e -> switchView(VIEW_VOICE));
		tabDialoguesBtn.addActionListener(e -> switchView(VIEW_DIALOGUES));
		tabCharactersBtn.addActionListener(e -> switchView(VIEW_CHARACTERS));
		tabSettingsBtn.addActionListener(e -> switchView(VIEW_SETTINGS));
		tabAboutBtn.addActionListener(e -> switchView(VIEW_ABOUT));

		bar.add(tabVoiceBtn);
		bar.add(tabDialoguesBtn);
		bar.add(tabCharactersBtn);
		bar.add(tabSettingsBtn);
		bar.add(tabAboutBtn);
		return bar;
	}

	private JPanel buildVoiceView()
	{
		JPanel root = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
		root.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel card = createCardPanel();
		enableDubbingCheck.setBackground(COLOR_CARD_BG);
		enableDubbingCheck.setForeground(COLOR_COMPLETE);
		enableDubbingCheck.setFocusPainted(false);
		enableDubbingCheck.addActionListener(e -> {
			if (!updatingFromConfig && onDubbingToggled != null)
			{
				onDubbingToggled.accept(enableDubbingCheck.isSelected());
			}
		});
		card.add(enableDubbingCheck);

		voiceLangLabel.setForeground(Color.LIGHT_GRAY);
		card.add(voiceLangLabel);
		voiceLangCombo.addActionListener(e -> {
			if (!updatingFromConfig && voiceLangCombo.getSelectedItem() instanceof SupportedLanguage)
			{
				SupportedLanguage selected = (SupportedLanguage) voiceLangCombo.getSelectedItem();
				languageManager.setCurrentLanguage(selected);
				applyLanguage();
				if (onLanguageSelected != null)
				{
					onLanguageSelected.accept(selected);
				}
			}
		});
		card.add(voiceLangCombo);

		voiceProfileLabel.setForeground(Color.LIGHT_GRAY);
		card.add(voiceProfileLabel);
		card.add(previewArchetypeCombo);

		playbackModeLabel.setForeground(Color.LIGHT_GRAY);
		card.add(playbackModeLabel);
		playbackModeCombo.addActionListener(e -> {
			if (!updatingFromConfig && playbackModeCombo.getSelectedItem() instanceof PlaybackMode && onPlaybackModeChanged != null)
			{
				onPlaybackModeChanged.accept((PlaybackMode) playbackModeCombo.getSelectedItem());
			}
		});
		card.add(playbackModeCombo);

		volumeLabel.setForeground(Color.WHITE);
		card.add(volumeLabel);
		volumeSlider.setBackground(COLOR_CARD_BG);
		volumeSlider.addChangeListener(e -> {
			updateSliderLabels();
			if (!updatingFromConfig && !volumeSlider.getValueIsAdjusting() && onVolumeChanged != null)
			{
				onVolumeChanged.accept(volumeSlider.getValue());
			}
		});
		card.add(volumeSlider);

		speedLabel.setForeground(Color.WHITE);
		card.add(speedLabel);
		speedSlider.setBackground(COLOR_CARD_BG);
		speedSlider.addChangeListener(e -> {
			updateSliderLabels();
			if (!updatingFromConfig && !speedSlider.getValueIsAdjusting() && onSpeedChanged != null)
			{
				onSpeedChanged.accept(speedSlider.getValue());
			}
		});
		card.add(speedSlider);

		pitchLabel.setForeground(Color.WHITE);
		card.add(pitchLabel);
		pitchSlider.setBackground(COLOR_CARD_BG);
		pitchSlider.addChangeListener(e -> {
			updateSliderLabels();
			if (!updatingFromConfig && !pitchSlider.getValueIsAdjusting() && onPitchChanged != null)
			{
				onPitchChanged.accept(pitchSlider.getValue());
			}
		});
		card.add(pitchSlider);

		JPanel btnGrid = new JPanel(new GridLayout(2, 2, 4, 4));
		btnGrid.setBackground(COLOR_CARD_BG);
		testVoiceBtn.addActionListener(e -> {
			if (onTestVoice != null)
			{
				VoiceArchetype arch = previewArchetypeCombo.getSelectedItem() instanceof VoiceArchetype
					? (VoiceArchetype) previewArchetypeCombo.getSelectedItem()
					: VoiceArchetype.NARRATOR;
				onTestVoice.accept(arch);
			}
		});
		pauseResumeBtn.addActionListener(e -> {
			if (onPauseResume != null)
			{
				onPauseResume.run();
			}
		});
		stopBtn.addActionListener(e -> {
			if (onStopAudio != null)
			{
				onStopAudio.run();
			}
		});
		replayBtn.addActionListener(e -> {
			if (onReplayLast != null)
			{
				onReplayLast.run();
			}
		});
		btnGrid.add(testVoiceBtn);
		btnGrid.add(replayBtn);
		btnGrid.add(pauseResumeBtn);
		btnGrid.add(stopBtn);
		card.add(btnGrid);

		playbackStatusLabel.setForeground(COLOR_ACCENT);
		card.add(playbackStatusLabel);

		root.add(card);
		return root;
	}

	private JPanel buildDialoguesView()
	{
		JPanel root = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
		root.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel latestCard = createCardPanel();
		latestHeaderLabel.setForeground(COLOR_ACTIVE_TITLE);
		latestCard.add(latestHeaderLabel);
		latestSpeakerLabel.setForeground(COLOR_ACCENT);
		latestCard.add(latestSpeakerLabel);
		latestOrigTitleLabel.setForeground(Color.GRAY);
		latestCard.add(latestOrigTitleLabel);
		latestOriginalArea.setText("—");
		latestCard.add(latestOriginalArea);
		latestTransTitleLabel.setForeground(COLOR_COMPLETE);
		latestCard.add(latestTransTitleLabel);
		latestTranslatedArea.setText("—");
		latestCard.add(latestTranslatedArea);
		root.add(latestCard);

		JPanel historyCard = createCardPanel();
		JPanel histHeadRow = new JPanel(new BorderLayout(4, 0));
		histHeadRow.setBackground(COLOR_CARD_BG);
		historyHeaderLabel.setForeground(COLOR_ACTIVE_TITLE);
		histHeadRow.add(historyHeaderLabel, BorderLayout.WEST);
		clearHistoryBtn.addActionListener(e -> {
			sessionHistory.clear();
			latestSpeakerLabel.setText(t("dialogues.speaker") + " —");
			latestOriginalArea.setText("—");
			latestTranslatedArea.setText("—");
			refreshHistoryPanel();
		});
		histHeadRow.add(clearHistoryBtn, BorderLayout.EAST);
		historyCard.add(histHeadRow);

		historyListPanel.setBackground(COLOR_CARD_BG);
		historyCard.add(historyListPanel);
		root.add(historyCard);

		return root;
	}

	private JPanel buildCharactersView()
	{
		JPanel root = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
		root.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel defaultsCard = createCardPanel();
		defaultsTitleLabel.setForeground(COLOR_ACTIVE_TITLE);
		defaultsCard.add(defaultsTitleLabel);

		defaultsCard.add(maleLbl);
		defaultsCard.add(maleVoiceField);
		defaultsCard.add(femaleLbl);
		defaultsCard.add(femaleVoiceField);
		defaultsCard.add(playerLbl);
		defaultsCard.add(playerVoiceField);
		defaultsCard.add(narratorLbl);
		defaultsCard.add(narratorVoiceField);

		saveDefaultVoicesBtn.addActionListener(e -> {
			if (onSaveDefaultVoices != null)
			{
				Map<String, String> values = new java.util.HashMap<>();
				values.put("defaultMaleVoice", maleVoiceField.getText().trim());
				values.put("defaultFemaleVoice", femaleVoiceField.getText().trim());
				values.put("playerVoice", playerVoiceField.getText().trim());
				values.put("narratorVoice", narratorVoiceField.getText().trim());
				onSaveDefaultVoices.accept(values);
			}
		});
		defaultsCard.add(saveDefaultVoicesBtn);
		root.add(defaultsCard);

		JPanel customCard = createCardPanel();
		customNpcTitleLabel.setForeground(COLOR_ACTIVE_TITLE);
		customCard.add(customNpcTitleLabel);
		customCard.add(customNpcNameField);
		customCard.add(customNpcArchetypeCombo);
		customNpcVoiceIdField.setToolTipText("Optional voice ID (leave empty to use archetype default)");
		customCard.add(customNpcVoiceIdField);

		saveNpcOverrideBtn.addActionListener(e -> {
			String name = customNpcNameField.getText().trim();
			if (!name.isEmpty())
			{
				VoiceArchetype arch = customNpcArchetypeCombo.getSelectedItem() instanceof VoiceArchetype
					? (VoiceArchetype) customNpcArchetypeCombo.getSelectedItem()
					: VoiceArchetype.NPC_MALE;
				voiceProfileManager.setNpcOverride(name, arch, customNpcVoiceIdField.getText().trim());
				customNpcNameField.setText("");
				customNpcVoiceIdField.setText("");
				refreshCustomNpcList();
				showStatusMessage("Saved custom voice for " + name + " (" + arch.getDisplayName() + ")");
			}
		});
		customCard.add(saveNpcOverrideBtn);

		customNpcListPanel.setBackground(COLOR_CARD_BG);
		customCard.add(customNpcListPanel);
		root.add(customCard);

		return root;
	}

	private JPanel buildSettingsView()
	{
		JPanel root = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
		root.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel provCard = createCardPanel();
		providersTitleLabel.setForeground(COLOR_ACTIVE_TITLE);
		provCard.add(providersTitleLabel);

		transProviderLabel.setForeground(Color.LIGHT_GRAY);
		provCard.add(transProviderLabel);
		transProviderCombo.addActionListener(e -> {
			if (!updatingFromConfig && transProviderCombo.getSelectedItem() instanceof TranslationProviderType && onTranslationProviderChanged != null)
			{
				onTranslationProviderChanged.accept((TranslationProviderType) transProviderCombo.getSelectedItem());
			}
		});
		provCard.add(transProviderCombo);

		ttsProviderLabel.setForeground(Color.LIGHT_GRAY);
		provCard.add(ttsProviderLabel);
		ttsProviderCombo.addActionListener(e -> {
			if (!updatingFromConfig && ttsProviderCombo.getSelectedItem() instanceof VoiceProviderType && onVoiceProviderChanged != null)
			{
				onVoiceProviderChanged.accept((VoiceProviderType) ttsProviderCombo.getSelectedItem());
			}
		});
		provCard.add(ttsProviderCombo);

		subtitleModeLabel.setForeground(Color.LIGHT_GRAY);
		provCard.add(subtitleModeLabel);
		subtitleModeCombo.addActionListener(e -> {
			if (!updatingFromConfig && subtitleModeCombo.getSelectedItem() instanceof SubtitleMode && onSubtitleModeChanged != null)
			{
				onSubtitleModeChanged.accept((SubtitleMode) subtitleModeCombo.getSelectedItem());
			}
		});
		provCard.add(subtitleModeCombo);
		root.add(provCard);

		JPanel filterCard = createCardPanel();
		filtersTitleLabel.setForeground(COLOR_ACTIVE_TITLE);
		filterCard.add(filtersTitleLabel);
		setupFilterCheck(filterReplaceInGameCheck, "replaceInGameDialogText", filterCard);
		setupFilterCheck(filterHideHudReplacedCheck, "hideHudWhenDialogReplaced", filterCard);
		setupFilterCheck(filterIgnoreAmbientCheck, "ignoreAmbientNpcChatter", filterCard);
		setupFilterCheck(filterBlockOverheadDuringDialogCheck, "ignoreOverheadDuringDialog", filterCard);
		setupFilterCheck(filterOptionsCheck, "translateDialogueOptions", filterCard);
		setupFilterCheck(filterBooksCheck, "translateBooksAndScrolls", filterCard);
		setupFilterCheck(filterBossCheck, "translateNpcOverhead", filterCard);
		setupFilterCheck(filterSystemCheck, "translateGameMessages", filterCard);
		root.add(filterCard);

		JPanel cacheCard = createCardPanel();
		cacheTitleLabel.setForeground(COLOR_ACTIVE_TITLE);
		cacheCard.add(cacheTitleLabel);
		cacheStatsLabel.setForeground(Color.WHITE);
		cacheCard.add(cacheStatsLabel);
		clearCacheBtn.addActionListener(e -> {
			if (onClearCache != null)
			{
				onClearCache.run();
			}
		});
		cacheCard.add(clearCacheBtn);
		root.add(cacheCard);

		JPanel privacyCard = createCardPanel();
		privacyTitleLabel.setForeground(COLOR_COMPLETE);
		privacyCard.add(privacyTitleLabel);
		privacyCard.add(privacyNoteArea);
		openRlConfigBtn.addActionListener(e -> {
			if (onOpenSettings != null)
			{
				onOpenSettings.run();
			}
		});
		privacyCard.add(openRlConfigBtn);
		root.add(privacyCard);

		return root;
	}

	private JPanel buildAboutView()
	{
		JPanel root = new JPanel(new DynamicGridLayout(0, 1, 0, 6));
		root.setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel infoCard = createCardPanel();
		JLabel nameLbl = new JLabel(PLUGIN_NAME);
		nameLbl.setFont(FontManager.getRunescapeBoldFont());
		nameLbl.setForeground(COLOR_ACCENT);
		infoCard.add(nameLbl);
		infoCard.add(aboutSloganArea);
		aboutDevLabel.setForeground(Color.WHITE);
		infoCard.add(aboutDevLabel);
		aboutVersionLabel.setForeground(Color.LIGHT_GRAY);
		infoCard.add(aboutVersionLabel);
		infoCard.add(aboutDescArea);
		aboutStatsLabel.setForeground(COLOR_COMPLETE);
		infoCard.add(aboutStatsLabel);
		root.add(infoCard);

		JPanel supportCard = createCardPanel();
		aboutSupportTitleLabel.setForeground(COLOR_ACTIVE_TITLE);
		supportCard.add(aboutSupportTitleLabel);
		supportCard.add(aboutSupportDescArea);
		aboutDiscordBtn.addActionListener(e -> LinkBrowser.browse(DISCORD_INVITE_URL));
		aboutGithubBtn.addActionListener(e -> LinkBrowser.browse(GITHUB_REPO_URL));
		aboutConfigBtn.addActionListener(e -> {
			if (onOpenSettings != null)
			{
				onOpenSettings.run();
			}
		});
		supportCard.add(aboutDiscordBtn);
		supportCard.add(aboutGithubBtn);
		supportCard.add(aboutConfigBtn);
		root.add(supportCard);

		JPanel legalCard = createCardPanel();
		legalCard.add(aboutCreditsArea);
		legalCard.add(aboutLicenseArea);
		root.add(legalCard);

		return root;
	}

	private void setupFilterCheck(JCheckBox box, String configKey, JPanel host)
	{
		box.setBackground(COLOR_CARD_BG);
		box.setForeground(Color.WHITE);
		box.setFocusPainted(false);
		box.addActionListener(e -> {
			if (!updatingFromConfig && onFilterChanged != null)
			{
				onFilterChanged.accept(configKey, box.isSelected());
			}
		});
		host.add(box);
	}

	private void refreshHistoryPanel()
	{
		historyListPanel.removeAll();
		if (sessionHistory.isEmpty())
		{
			historyListPanel.add(createWrapTextAreaWithText(t("dialogues.empty"), Color.GRAY));
		}
		else
		{
			int limit = Math.min(20, sessionHistory.size());
			for (int i = 0; i < limit; i++)
			{
				DialogueRecord rec = sessionHistory.get(i);
				JPanel row = new JPanel(new BorderLayout(4, 2));
				row.setBackground(ColorScheme.DARK_GRAY_COLOR);
				row.setBorder(new CompoundBorder(
					BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR),
					new EmptyBorder(4, 5, 4, 5)
				));

				JLabel speaker = new JLabel(rec.getSpeakerName());
				speaker.setFont(uiBoldFont());
				speaker.setForeground(COLOR_ACCENT);

				JButton playBtn = createCompactButton(t("dialogues.btn_play"), COLOR_TAB_ACTIVE);
				playBtn.addActionListener(e -> {
					if (onReplayRecord != null)
					{
						onReplayRecord.accept(rec);
					}
				});

				JPanel top = new JPanel(new BorderLayout(4, 0));
				top.setBackground(ColorScheme.DARK_GRAY_COLOR);
				top.add(speaker, BorderLayout.CENTER);
				top.add(playBtn, BorderLayout.EAST);

				JTextArea text = createWrapTextArea(false, Color.WHITE);
				text.setFont(uiSmallFont());
				text.setText(rec.getTranslatedText());

				row.add(top, BorderLayout.NORTH);
				row.add(text, BorderLayout.CENTER);
				historyListPanel.add(row);
			}
		}
		historyListPanel.revalidate();
		historyListPanel.repaint();
	}

	private void refreshCustomNpcList()
	{
		customNpcListPanel.removeAll();
		Map<String, VoiceProfileManager.NpcVoiceOverride> overrides = voiceProfileManager.getAllOverrides();
		if (overrides.isEmpty())
		{
			customNpcListPanel.add(createWrapTextAreaWithText(t("chars.none"), Color.GRAY));
		}
		else
		{
			for (VoiceProfileManager.NpcVoiceOverride ov : overrides.values())
			{
				JPanel row = new JPanel(new BorderLayout(4, 0));
				row.setBackground(ColorScheme.DARK_GRAY_COLOR);
				row.setBorder(new CompoundBorder(
					BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR),
					new EmptyBorder(3, 5, 3, 5)
				));
				JLabel lbl = new JLabel(ov.getDisplayName() + " (" + ov.getArchetype().getDisplayName() + ")");
				lbl.setFont(uiSmallFont());
				lbl.setForeground(Color.WHITE);

				JButton removeBtn = createCompactButton("X", new Color(135, 50, 50));
				removeBtn.setToolTipText(t("chars.btn_remove"));
				removeBtn.addActionListener(e -> {
					voiceProfileManager.removeNpcOverride(ov.getDisplayName());
					refreshCustomNpcList();
				});
				row.add(lbl, BorderLayout.CENTER);
				row.add(removeBtn, BorderLayout.EAST);
				customNpcListPanel.add(row);
			}
		}
		customNpcListPanel.revalidate();
		customNpcListPanel.repaint();
	}

	private void applyLanguage()
	{
		Font small = uiSmallFont();
		Font bold = uiBoldFont();

		updateAccountLabel();
		accountLabel.setFont(small);
		questModeCheck.setFont(small);
		questModeCheck.setText(t("header.quest_mode"));
		headerConfigBtn.setToolTipText(t("btn.config.tip"));
		headerDiscordBtn.setToolTipText(t("btn.discord.tip"));
		headerGithubBtn.setToolTipText(t("btn.github.tip"));

		tabVoiceBtn.setFont(small);
		tabDialoguesBtn.setFont(small);
		tabCharactersBtn.setFont(small);
		tabSettingsBtn.setFont(small);
		tabAboutBtn.setFont(small);
		tabVoiceBtn.setText(t("tab.voice"));
		tabDialoguesBtn.setText(t("tab.dialogues"));
		tabCharactersBtn.setText(t("tab.characters"));
		tabSettingsBtn.setText(t("tab.settings"));
		tabAboutBtn.setText(t("tab.about"));

		enableDubbingCheck.setFont(bold);
		enableDubbingCheck.setText(t("voice.enable"));
		voiceLangLabel.setFont(small);
		voiceLangLabel.setText(t("voice.language"));
		voiceProfileLabel.setFont(small);
		voiceProfileLabel.setText(t("voice.profile"));
		playbackModeLabel.setFont(small);
		playbackModeLabel.setText(t("voice.mode"));
		updateSliderLabels();
		volumeLabel.setFont(small);
		speedLabel.setFont(small);
		pitchLabel.setFont(small);
		testVoiceBtn.setFont(bold);
		testVoiceBtn.setText(t("voice.btn_test"));
		pauseResumeBtn.setFont(small);
		pauseResumeBtn.setText(t("voice.btn_pause"));
		stopBtn.setFont(small);
		stopBtn.setText(t("voice.btn_stop"));
		replayBtn.setFont(small);
		replayBtn.setText(t("voice.btn_replay"));
		playbackStatusLabel.setFont(small);
		if (playbackStatusLabel.getText() == null || playbackStatusLabel.getText().isEmpty())
		{
			playbackStatusLabel.setText(t("voice.status.idle"));
		}

		latestHeaderLabel.setFont(bold);
		latestHeaderLabel.setText(t("dialogues.latest"));
		latestSpeakerLabel.setFont(bold);
		if (sessionHistory.isEmpty())
		{
			latestSpeakerLabel.setText(t("dialogues.speaker") + " —");
		}
		latestOrigTitleLabel.setFont(small);
		latestOrigTitleLabel.setText(t("dialogues.original"));
		latestOriginalArea.setFont(small);
		latestTransTitleLabel.setFont(small);
		latestTransTitleLabel.setText(t("dialogues.translated"));
		latestTranslatedArea.setFont(small);
		historyHeaderLabel.setFont(bold);
		historyHeaderLabel.setText(t("dialogues.history"));
		clearHistoryBtn.setFont(small);
		clearHistoryBtn.setText(t("dialogues.btn_clear"));

		defaultsTitleLabel.setFont(bold);
		defaultsTitleLabel.setText(t("chars.defaults"));
		maleLbl.setFont(small);
		maleLbl.setText(t("chars.male"));
		femaleLbl.setFont(small);
		femaleLbl.setText(t("chars.female"));
		playerLbl.setFont(small);
		playerLbl.setText(t("chars.player"));
		narratorLbl.setFont(small);
		narratorLbl.setText(t("chars.narrator"));
		saveDefaultVoicesBtn.setFont(bold);
		saveDefaultVoicesBtn.setText(t("chars.btn_assign"));
		customNpcTitleLabel.setFont(bold);
		customNpcTitleLabel.setText(t("chars.custom_title"));
		customNpcNameField.setToolTipText(t("chars.npc_placeholder"));
		saveNpcOverrideBtn.setFont(bold);
		saveNpcOverrideBtn.setText(t("chars.btn_assign"));

		providersTitleLabel.setFont(bold);
		providersTitleLabel.setText(t("settings.providers"));
		transProviderLabel.setFont(small);
		transProviderLabel.setText(t("settings.trans_provider"));
		ttsProviderLabel.setFont(small);
		ttsProviderLabel.setText(t("settings.tts_provider"));
		subtitleModeLabel.setFont(small);
		subtitleModeLabel.setText(t("settings.subtitles"));
		filtersTitleLabel.setFont(bold);
		filtersTitleLabel.setText(t("settings.filters"));
		filterReplaceInGameCheck.setFont(small);
		filterReplaceInGameCheck.setText(t("settings.filter_replace_ingame"));
		filterHideHudReplacedCheck.setFont(small);
		filterHideHudReplacedCheck.setText(t("settings.filter_hide_hud_replaced"));
		filterOptionsCheck.setFont(small);
		filterOptionsCheck.setText(t("settings.filter_options"));
		filterSystemCheck.setFont(small);
		filterSystemCheck.setText(t("settings.filter_system"));
		filterBooksCheck.setFont(small);
		filterBooksCheck.setText(t("settings.filter_books"));
		filterIgnoreAmbientCheck.setFont(small);
		filterIgnoreAmbientCheck.setText(t("settings.filter_ignore_ambient"));
		filterBlockOverheadDuringDialogCheck.setFont(small);
		filterBlockOverheadDuringDialogCheck.setText(t("settings.filter_block_overhead_dialog"));
		filterBossCheck.setFont(small);
		filterBossCheck.setText(t("settings.filter_boss"));
		cacheTitleLabel.setFont(bold);
		cacheTitleLabel.setText(t("settings.cache"));
		cacheStatsLabel.setFont(small);
		clearCacheBtn.setFont(small);
		clearCacheBtn.setText(t("settings.btn_clear_cache"));
		privacyTitleLabel.setFont(bold);
		privacyTitleLabel.setText(t("settings.privacy_title"));
		privacyNoteArea.setFont(small);
		privacyNoteArea.setText(t("settings.privacy_note"));
		openRlConfigBtn.setFont(small);
		openRlConfigBtn.setText(t("settings.btn_open_rl"));

		aboutSloganArea.setFont(bold);
		aboutSloganArea.setText(t("app.slogan"));
		aboutDevLabel.setFont(bold);
		aboutDevLabel.setText(t("about.dev_label") + " " + DEVELOPER_NAME);
		aboutVersionLabel.setFont(small);
		aboutVersionLabel.setText(t("about.version_label") + " " + PLUGIN_VERSION);
		aboutDescArea.setFont(small);
		aboutDescArea.setText(t("about.desc"));
		aboutStatsLabel.setFont(small);
		aboutStatsLabel.setText(t("about.stats"));
		aboutSupportTitleLabel.setFont(bold);
		aboutSupportTitleLabel.setText(t("about.support_title"));
		aboutSupportDescArea.setFont(small);
		aboutSupportDescArea.setText(t("about.support_desc"));
		aboutDiscordBtn.setFont(bold);
		aboutDiscordBtn.setText(t("about.btn_discord"));
		aboutGithubBtn.setFont(small);
		aboutGithubBtn.setText(t("about.btn_github"));
		aboutConfigBtn.setFont(small);
		aboutConfigBtn.setText(t("about.btn_config"));
		aboutCreditsArea.setFont(small);
		aboutCreditsArea.setText(t("about.credits"));
		aboutLicenseArea.setFont(small);
		aboutLicenseArea.setText(t("about.license"));

		statusFeedbackArea.setFont(small);
		if (statusFeedbackArea.getText() == null || statusFeedbackArea.getText().isEmpty())
		{
			statusFeedbackArea.setText(t("ready"));
		}

		updateFlagBorders();
		refreshHistoryPanel();
		refreshCustomNpcList();
	}

	private void updateAccountLabel()
	{
		String name = currentAccountName != null && !currentAccountName.isEmpty()
			? currentAccountName
			: t("header.not_logged_in");
		accountLabel.setText(t("header.account") + name);
	}

	private void updateSliderLabels()
	{
		volumeLabel.setText(t("voice.volume") + " " + volumeSlider.getValue() + "%");
		speedLabel.setText(t("voice.speed") + " " + speedSlider.getValue() + "%");
		pitchLabel.setText(t("voice.pitch") + " " + pitchSlider.getValue() + "%");
	}

	private void updateFlagBorders()
	{
		SupportedLanguage current = languageManager.getCurrentLanguage();
		for (Map.Entry<SupportedLanguage, JButton> entry : flagButtons.entrySet())
		{
			boolean active = entry.getKey() == current;
			entry.getValue().setBorder(BorderFactory.createLineBorder(
				active ? COLOR_ACCENT : ColorScheme.MEDIUM_GRAY_COLOR, active ? 2 : 1));
			entry.getValue().setBackground(active ? COLOR_ACTIVE_BG : ColorScheme.DARK_GRAY_COLOR);
		}
	}

	private void switchView(String view)
	{
		activeView = view;
		viewCards.show(viewContainer, view);
		styleTabButton(tabVoiceBtn, VIEW_VOICE.equals(view));
		styleTabButton(tabDialoguesBtn, VIEW_DIALOGUES.equals(view));
		styleTabButton(tabCharactersBtn, VIEW_CHARACTERS.equals(view));
		styleTabButton(tabSettingsBtn, VIEW_SETTINGS.equals(view));
		styleTabButton(tabAboutBtn, VIEW_ABOUT.equals(view));
		viewContainer.revalidate();
		viewContainer.repaint();
	}

	private String t(String key)
	{
		return languageManager.get(key);
	}

	private Font uiSmallFont()
	{
		SupportedLanguage lang = languageManager.getCurrentLanguage();
		return lang != null && lang.usesNonLatinScript()
			? new Font(Font.SANS_SERIF, Font.PLAIN, 11)
			: FontManager.getRunescapeSmallFont();
	}

	private Font uiBoldFont()
	{
		SupportedLanguage lang = languageManager.getCurrentLanguage();
		return lang != null && lang.usesNonLatinScript()
			? new Font(Font.SANS_SERIF, Font.BOLD, 12)
			: FontManager.getRunescapeBoldFont();
	}

	private JPanel createCardPanel()
	{
		JPanel card = new JPanel(new DynamicGridLayout(0, 1, 0, 5));
		card.setBackground(COLOR_CARD_BG);
		card.setBorder(new CompoundBorder(
			BorderFactory.createLineBorder(ColorScheme.MEDIUM_GRAY_COLOR),
			new EmptyBorder(6, 6, 6, 6)
		));
		return card;
	}

	private void configureHeaderIconButton(JButton btn, String resourcePath, String fallbackText, Color hoverColor)
	{
		btn.setPreferredSize(new Dimension(22, 22));
		btn.setBackground(COLOR_ICON_BTN_BG);
		btn.setForeground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.setBorder(BorderFactory.createLineBorder(COLOR_ICON_BTN_BORDER));
		btn.setMargin(new Insets(0, 0, 0, 0));
		try
		{
			BufferedImage img = ImageUtil.loadImageResource(VoiceTranslatorPanel.class, resourcePath);
			if (img != null)
			{
				btn.setIcon(new ImageIcon(img));
			}
			else
			{
				btn.setText(fallbackText);
			}
		}
		catch (Exception ex)
		{
			btn.setText(fallbackText);
		}
		btn.addMouseListener(new java.awt.event.MouseAdapter()
		{
			@Override
			public void mouseEntered(java.awt.event.MouseEvent e)
			{
				btn.setBackground(hoverColor);
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e)
			{
				btn.setBackground(COLOR_ICON_BTN_BG);
			}
		});
	}

	private static void styleTabButton(JButton btn, boolean active)
	{
		btn.setBackground(active ? COLOR_TAB_ACTIVE : COLOR_TAB_INACTIVE);
		btn.setForeground(active ? Color.WHITE : Color.LIGHT_GRAY);
		btn.setFocusPainted(false);
		btn.setMargin(new Insets(3, 2, 3, 2));
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btn.setBorder(BorderFactory.createLineBorder(active ? COLOR_ACCENT : ColorScheme.MEDIUM_GRAY_COLOR));
	}

	private static JButton createCompactButton(String text, Color bg)
	{
		JButton btn = new JButton(text);
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setFocusPainted(false);
		btn.setMargin(new Insets(3, 6, 3, 6));
		btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		return btn;
	}

	private static JTextArea createWrapTextArea(boolean bold, Color fg)
	{
		JTextArea area = new JTextArea();
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setForeground(fg);
		area.setFont(bold ? FontManager.getRunescapeBoldFont() : FontManager.getRunescapeSmallFont());
		area.setBorder(null);
		return area;
	}

	private JTextArea createWrapTextAreaWithText(String text, Color fg)
	{
		JTextArea area = createWrapTextArea(false, fg);
		area.setFont(uiSmallFont());
		area.setText(text);
		return area;
	}
}
