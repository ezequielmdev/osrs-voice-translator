package com.ck8.voicetranslator.dialogue;

import com.ck8.voicetranslator.model.DialogueSource;
import com.ck8.voicetranslator.model.VoiceArchetype;
import com.ck8.voicetranslator.voice.VoiceProfileManager;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Classifies OSRS speakers into immersive VoiceArchetypes using custom overrides first,
 * followed by source type, curated OSRS NPC knowledge, and semantic name heuristics.
 */
@Singleton
public class SpeakerResolver
{
	private static final Set<String> KNOWN_BOSSES = new HashSet<>(Arrays.asList(
		"vorkath", "zulrah", "great olm", "verzik vitur", "lady verzik vitur", "elvarg",
		"tztok-jad", "tzkal-zuk", "galvek", "vanstrom klause", "nex", "general graardor",
		"kree'arra", "commander zilyana", "k'ril tsutsaroth", "phantom muspah", "vardorvis",
		"the whisperer", "the leviathan", "duke sucellus", "sol heredit", "tumeken's warden",
		"elidinis' warden", "kephri", "baba", "akkha", "zebak", "count draynor", "delrith",
		"sotetseg", "xarpus", "maiden of sugadinti", "pestilent bloat", "nylocas vasilias",
		"kalphite queen", "cerberus", "alchemical hydra", "skotizo", "corporeal beast",
		"sliske", "lucien", "fragment of seren", "robert the strong", "klank", "glough"
	));

	private static final List<String> BOSS_KEYWORDS = Arrays.asList(
		"boss", "general ", "lord ", "overlord", "king black", "chaos elemental",
		"chaos fanatic", "warden", "commander ", "tztok", "tzkal", "mahjarrat", "avatar of"
	);

	private static final List<String> CREATURE_KEYWORDS = Arrays.asList(
		"goblin", "imp", "demon", "dragon", "troll", "ogre", "dwarf", "gnome",
		"giant", "spider", "skeleton", "zombie", "werewolf", "vampyre", "vampire",
		"lizardman", "monkey", "cat", "kitten", "dog", "duck", "sheep", "frog",
		"penguin", "rat", "cow", "chicken", "bear", "wolf", "kobold", "orc",
		"tzhaar", "vyre", "cave goblin", "zanik", "grubfoot", "wartface", "bentnoze"
	);

	private static final List<String> MAGICAL_KEYWORDS = Arrays.asList(
		"wizard", "mage", "sorcerer", "sorceress", "witch", "druid", "ghost", "spirit",
		"fairy", "genie", "oracle", "necromancer", "wise old man", "priest", "priestess",
		"monk", "saradomin", "zamorak", "guthix", "zaros", "seren", "armadyl", "bandos",
		"azzanadra", "sedridor", "aubury", "zaff", "betty", "aggie", "hetty", "merlin",
		"morgan le faye", "lady of the lake", "father ", "brother ", "sister ", "mystic",
		"apprentice", "enchanter", "enchantress", "seer", "shaman", "angel", "phantom"
	);

	private static final Set<String> KNOWN_FEMALE_NPCS = new HashSet<>(Arrays.asList(
		"gertrude", "juliet", "elena", "ava", "veronica", "thessalia", "cassie", "ranael",
		"nieve", "konar quo maten", "kuradal", "ariane", "emily", "sarah", "anna", "maria",
		"wendy", "hetty", "aggie", "betty", "katrine", "charlotte", "ellen", "susan",
		"krystilia", "mazchna", "celastrus", "esther", "eva", "fayeth", "gillian",
		"het", "helena", "helen", "jane", "guildmaster jane", "jennifer", "kaylee",
		"laura", "lilly", "lucy", "maggie", "martha", "megan", "molly", "morgan",
		"nora", "olivia", "paula", "peggy", "penny", "rose", "ruth", "sandra",
		"shanty", "sophie", "stella", "sylvia", "tessa", "victoria", "vivian",
		"yvonne", "zenevivia", "eluned", "islwyn", "arianwyn", "queen ellamaria",
		"princess astrid", "lady keli", "lady table", "duchess"
	));

	private static final List<String> FEMALE_TITLES = Arrays.asList(
		"lady ", "queen ", "princess ", "duchess ", "mistress ", "mother ", "aunt ",
		"woman", "girl", "maiden", "waitress", "barmaid", "seamstress", "daughter",
		"wife", "mrs ", "ms ", "miss ", "empress ", "baroness ", "countess "
	);

	private final VoiceProfileManager profileManager;

	@Inject
	public SpeakerResolver(VoiceProfileManager profileManager)
	{
		this.profileManager = profileManager;
	}

	/**
	 * Resolves the speaker's display name cleanly when a dialogue source has no explicit name.
	 */
	public String resolveSpeakerName(DialogueSource source, String rawSpeakerName, String localPlayerName)
	{
		if (source == DialogueSource.PLAYER_DIALOGUE)
		{
			return (localPlayerName != null && !localPlayerName.trim().isEmpty())
				? localPlayerName.trim()
				: "Player";
		}
		if (rawSpeakerName != null && !rawSpeakerName.trim().isEmpty())
		{
			return rawSpeakerName.trim();
		}
		switch (source)
		{
			case MESSAGE_BOX:
			case SPRITE_DIALOGUE:
			case BOOK_OR_SCROLL:
			case QUEST_COMPLETE:
			case LEVEL_UP:
			case DIALOGUE_OPTIONS:
			case GAME_NOTIFICATION:
			case EXAMINE_TEXT:
				return "Narrator";
			case VOICE_PREVIEW:
				return "Voice Preview";
			default:
				return "Unknown NPC";
		}
	}

	/**
	 * Determines the VoiceArchetype for an NPC/speaker, giving top priority to custom per-NPC overrides.
	 */
	public VoiceArchetype resolveArchetype(DialogueSource source, String speakerName)
	{
		if (source == DialogueSource.PLAYER_DIALOGUE)
		{
			return VoiceArchetype.PLAYER;
		}
		if (source == DialogueSource.MESSAGE_BOX
			|| source == DialogueSource.SPRITE_DIALOGUE
			|| source == DialogueSource.BOOK_OR_SCROLL
			|| source == DialogueSource.QUEST_COMPLETE
			|| source == DialogueSource.LEVEL_UP
			|| source == DialogueSource.DIALOGUE_OPTIONS
			|| source == DialogueSource.GAME_NOTIFICATION
			|| source == DialogueSource.EXAMINE_TEXT)
		{
			return VoiceArchetype.NARRATOR;
		}

		if (speakerName == null || speakerName.trim().isEmpty())
		{
			return VoiceArchetype.NARRATOR;
		}

		// 1. Custom per-NPC user override always wins
		if (profileManager != null)
		{
			VoiceProfileManager.NpcVoiceOverride override = profileManager.getNpcOverride(speakerName);
			if (override != null && override.getArchetype() != null)
			{
				return override.getArchetype();
			}
		}

		String lower = speakerName.trim().toLowerCase(Locale.ROOT);

		// 2. Bosses & raid encounters
		if (KNOWN_BOSSES.contains(lower) || containsAny(lower, BOSS_KEYWORDS))
		{
			return VoiceArchetype.BOSS;
		}

		// 3. Creatures / non-humanoid species
		if (containsAny(lower, CREATURE_KEYWORDS))
		{
			return VoiceArchetype.CREATURE;
		}

		// 4. Magical / mystical characters
		if (containsAny(lower, MAGICAL_KEYWORDS))
		{
			return VoiceArchetype.MAGICAL;
		}

		// 5. Female NPCs
		if (KNOWN_FEMALE_NPCS.contains(lower) || containsAny(lower, FEMALE_TITLES))
		{
			return VoiceArchetype.NPC_FEMALE;
		}

		// 6. Default configurable male NPC voice
		return VoiceArchetype.NPC_MALE;
	}

	private static boolean containsAny(String haystack, List<String> needles)
	{
		for (String n : needles)
		{
			if (haystack.contains(n))
			{
				return true;
			}
		}
		return false;
	}
}
