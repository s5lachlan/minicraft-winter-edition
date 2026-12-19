package minicraft.saveload;

import minicraft.core.Game;
import minicraft.core.Updater;
import minicraft.core.World;
import minicraft.core.io.FileHandler;
import minicraft.core.io.Localization;
import minicraft.core.io.Settings;
import minicraft.entity.Arrow;
import minicraft.entity.Direction;
import minicraft.entity.Entity;
import minicraft.entity.FireSpark;
import minicraft.entity.ItemEntity;
import minicraft.entity.Spark;
import minicraft.entity.furniture.Bed;
import minicraft.entity.furniture.Chest;
import minicraft.entity.furniture.Crafter;
import minicraft.entity.furniture.DeadSurvivor;
import minicraft.entity.furniture.DeathChest;
import minicraft.entity.furniture.DungeonChest;
import minicraft.entity.furniture.KnightStatue;
import minicraft.entity.furniture.Lantern;
import minicraft.entity.furniture.Spawner;
import minicraft.entity.furniture.Tnt;
import minicraft.entity.mob.AirWizard;
import minicraft.entity.mob.Cow;
import minicraft.entity.mob.Creeper;
import minicraft.entity.mob.EnemyMob;
import minicraft.entity.mob.Knight;
import minicraft.entity.mob.Mob;
import minicraft.entity.mob.MobAi;
import minicraft.entity.mob.ObsidianKnight;
import minicraft.entity.mob.Pig;
import minicraft.entity.mob.Player;
import minicraft.entity.mob.Sheep;
import minicraft.entity.mob.Skeleton;
import minicraft.entity.mob.Slime;
import minicraft.entity.mob.Snake;
import minicraft.entity.mob.Zombie;
import minicraft.entity.particle.FireParticle;
import minicraft.entity.particle.SmashParticle;
import minicraft.entity.particle.TextParticle;
import minicraft.gfx.Color;
import minicraft.gfx.Point;
import minicraft.item.ArmorItem;
import minicraft.item.DyeItem;
import minicraft.item.Inventory;
import minicraft.item.Item;
import minicraft.item.Items;
import minicraft.item.PotionItem;
import minicraft.item.PotionType;
import minicraft.item.Recipe;
import minicraft.item.StackableItem;
import minicraft.level.ChunkManager;
import minicraft.level.Level;
import minicraft.level.tile.Tiles;
import minicraft.network.Network;
import minicraft.screen.AchievementsDisplay;
import minicraft.screen.CraftingDisplay;
import minicraft.screen.LoadingDisplay;
import minicraft.screen.MultiplayerDisplay;
import minicraft.screen.PopupDisplay;
import minicraft.screen.QuestsDisplay;
import minicraft.screen.ResourcePackDisplay;
import minicraft.screen.SignDisplay;
import minicraft.screen.SkinDisplay;
import minicraft.screen.TutorialDisplayHandler;
import minicraft.screen.WorldSelectDisplay;
import minicraft.screen.entry.ListEntry;
import minicraft.screen.entry.StringEntry;
import minicraft.util.AdvancementElement;
import minicraft.util.Logging;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Load {

	private String location = Game.gameDir;

	private static final String dataExtension = Save.dataExtension;
	private static final String tilesExtension = Save.tilesExtension;
	private float percentInc;

	private ArrayList<String> data;
	private ArrayList<String> extradata; // These two are changed when loading a new file. (see loadFromFile())

	private Version worldVer;

	private DeathChest deathChest;

	{
		worldVer = null;

		data = new ArrayList<>();
		extradata = new ArrayList<>();
	}

	public Load(String worldname) {
		this(worldname, true);
	}

	public Load(String worldname, boolean loadGame) {
		try {
			JSONObject json = new JSONObject(loadFromFile(location + "/saves/" + worldname + "/Game.json", false));
			worldVer = new Version(json.has("Version") ? json.getString("Version") : "Unknown",false); // Gets the world version
		} catch (JSONException | IOException ex) {
			ex.printStackTrace();
			worldVer = new Version("Unknown");
		}

		if (!loadGame) return;

		location += "/saves/" + worldname + "/";

		percentInc = 5 + World.levels.length - 1; // For the methods below, and world.

		percentInc = 100f / percentInc;

		LoadingDisplay.setPercentage(0);
		loadGame("Game"); // More of the version will be determined here
		loadWorld("Level");
		loadEntities("Entities");
		loadPlayer("Player", Game.player);

		if (deathChest != null && deathChest.getInventory().invSize() > 0) {
			Game.player.getLevel().add(deathChest, Game.player.x, Game.player.y);
			Logging.SAVELOAD.debug("Added DeathChest which contains exceed items.");
		}
	}

	public Load() {
		this(Game.VERSION);
	}

	public Load(Version worldVersion) {
		this(false, false);
		worldVer = worldVersion;
	}

	public Load(boolean loadConfig, boolean partialLoad) {
		if (!loadConfig) return;
		boolean resave = false;

		location += "/";

		// Check if Preferences.json exists. (new version)
		if (new File(location + "Preferences.json").exists()) {
			loadPrefs("Preferences", partialLoad);
		} else {
			Logging.SAVELOAD.warn("No preferences found, creating new file.");
			resave = true;
		}

		if (partialLoad) return; // Partial loading only loads partial preferences

		// Load unlocks. (new version)
		if (new File(location + "Unlocks.json").exists()) {
			loadUnlocks("Unlocks");
		} else {
			Logging.SAVELOAD.warn("No unlocks found, creating new file.");
			resave = true;
		}

		// We need to load everything before we save, so it doesn't overwrite anything.
		if (resave) {
			new Save();
		}
	}

	public Version getWorldVersion() {
		return worldVer;
	}

	public static ArrayList<String> loadFile(String filename) throws IOException {
		ArrayList<String> lines = new ArrayList<>();

		InputStream fileStream = Load.class.getResourceAsStream(filename);

		try (BufferedReader br = new BufferedReader(new InputStreamReader(fileStream))) {

			String line;
			while ((line = br.readLine()) != null)
				lines.add(line);

		}

		return lines;
	}

	private void loadFromFile(String filename) {
		data.clear();
		extradata.clear();

		String total;
		try {
			total = loadFromFile(filename, true);
			if (total.length() > 0) { // Safe splitting with JSON styled element.
				data.addAll(splitUnwrappedCommas(total));
			}
		} catch (IOException ex) {
			ex.printStackTrace();
		}

		if (filename.contains("Level")) {
			try {
				total = Load.loadFromFile(filename.substring(0, filename.lastIndexOf("/") + 7) + dataExtension, true);
				extradata.addAll(Arrays.asList(total.split(",")));
			} catch (IOException ex) {
				ex.printStackTrace();
			}
		}

		LoadingDisplay.progress(percentInc);
	}

	/**
	 * Source: Note: This method is copied from MiniMods.
	 */
	private static ArrayList<String> splitUnwrappedCommas(String input) {
		ArrayList<String> out = new ArrayList<>();
		int lastIdx = 0;
		// 0 {}; 1 []; 2 ()
		Stack<Integer> bracketCounter = new Stack<>();
		char openBracket0 = '{';
		char openBracket1 = '[';
		char openBracket2 = '(';
		char closeBracket0 = '}';
		char closeBracket1 = ']';
		char closeBracket2 = ')';
		char commaChar = ',';
		Predicate<Integer> checkDiff = ch -> {
			if (bracketCounter.isEmpty()) return true;
			return !bracketCounter.peek().equals(ch);
		};

		for (int i = 0; i < input.length(); i++) {
			char ch = input.charAt(i);
			if (ch == commaChar && bracketCounter.isEmpty()) {
				String str = input.substring(lastIdx + (input.charAt(lastIdx) == commaChar ? 1 : 0), i).trim();
				lastIdx = i;
				out.add(str); // Empty strings are expected.
			} else if (ch == openBracket0) {
				bracketCounter.push(0);
			} else if (ch == closeBracket0) {
				if (checkDiff.test(0))
					throw new RuntimeException(String.format("Invalid closing char %s index %s. Input: \"%s\"", ch, i, input));
				bracketCounter.pop();
			} else if (ch == openBracket1) {
				bracketCounter.push(1);
			} else if (ch == closeBracket1) {
				if (checkDiff.test(1))
					throw new RuntimeException(String.format("Invalid closing char %s index %s. Input: \"%s\"", ch, i, input));
				bracketCounter.pop();
			} else if (ch == openBracket2) {
				bracketCounter.push(2);
			} else if (ch == closeBracket2) {
				if (checkDiff.test(2))
					throw new RuntimeException(String.format("Invalid closing char %s index %s. Input: \"%s\"", ch, i, input));
				bracketCounter.pop();
			}
		}

		String str = input.substring(lastIdx).trim();
		if (!str.isEmpty() && !str.chars().allMatch(Character::isWhitespace) &&
			!(str.length() == 1 && str.charAt(0) == commaChar)) {
			out.add(str);
		}

		if (bracketCounter.size() > 0)
			throw new RuntimeException(String.format("Bracket not closed. Input: \"%s\"", input));

		return out;
	}

	public static String loadFromFile(String filename, boolean isWorldSave) throws IOException {
		StringBuilder total = new StringBuilder();

		try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
			String curLine;
			while ((curLine = br.readLine()) != null)
				total.append(curLine).append(isWorldSave ? "" : "\n");
		}

		return total.toString();
	}

	private void loadGame(String filename) {
		try {
			JSONObject json = new JSONObject(loadFromFile(location + filename + ".json", false));
			worldVer = new Version(json.getString("Version")); // Sets the world version

			World.setWorldSeed(json.getLong("Seed")); // Sets the world's seed
			loadMode(json.getString("Mode")); // Sets the gamemode

			Updater.setTime(json.getInt("TickCount")); // Sets the tick count
			Updater.gameTime = json.getInt("GameTime"); // Sets the game time
			Updater.pastDay1 = Updater.gameTime > (Updater.dayLength + 200);  // Sets if the game has passed Day 1

			AirWizard.beaten = json.getBoolean("AirWizardBeaten");

			Settings.set("quests", json.getBoolean("Quests"));
			Settings.set("tutorials",json.getBoolean("Tutorials"));
		} catch (JSONException | IOException ex) {
			throw new RuntimeException(ex);
		}
	}

	private void loadMode(String modedata) {
		int mode;
		if (modedata.contains(";")) {
			String[] modeinfo = modedata.split(";");
			mode = Integer.parseInt(modeinfo[0]);
			if (mode == 3) {
				Updater.scoreTime = Integer.parseInt(modeinfo[1]);
				Settings.set("scoretime", modeinfo[2]);
			}
		} else {
			mode = Integer.parseInt(modedata);
			if (mode == 3) Updater.scoreTime = 300;
		}

		Settings.setIdx("mode", mode);
	}

	private void loadPrefs(String filename, boolean partialLoad) {
		JSONObject json;
		try {
			json = new JSONObject(loadFromFile(location + filename + ".json", false));
		} catch (JSONException | IOException ex) {
			ex.printStackTrace();
			return;
		}

		// Settings
		Settings.set("sound", json.getBoolean("sound"));
		Settings.set("autosave", json.getBoolean("autosave"));
		Settings.set("fps", json.getInt("fps"));
		Settings.set("showquests", json.optBoolean("showquests", true));
		if (json.has("hwa")) Settings.set("hwa", json.getBoolean("hwa")); // Default should have been configured

		if (partialLoad) return; // Partial loading only loads basic settings.

		if (json.has("lang")) {
			String lang = json.getString("lang");
			Localization.changeLanguage(lang);
		}

		SkinDisplay.setSelectedSkin(json.optString("skin", "minicraft.skin.paul"));
		SkinDisplay.releaseSkins();

		// Load keymap
		JSONArray keyData = json.getJSONArray("keymap");
		List<Object> subdata = keyData.toList();

		for (Object key : subdata) {
			String str = key.toString();

			// Split key and value
			String[] map = str.split(";");
			Game.input.setKey(map[0], map[1]);
		}

		JSONArray packsJSON = json.optJSONArray("resourcePacks");
		if (packsJSON != null) {
			String[] packs = new String[packsJSON.length()];
			for (int i = 0; i < packs.length; i++) {
				packs[i] = packsJSON.getString(i);
			}

			ResourcePackDisplay.loadResourcePacks(packs);
			ResourcePackDisplay.reloadResources();
		}

		ResourcePackDisplay.releaseUnloadedPacks();
	}

	private void loadUnlocks(String filename) {
		JSONObject json;
		try {
			json = new JSONObject(loadFromFile(location + filename + ".json", false));
		} catch (JSONException | IOException ex) {
			ex.printStackTrace();
			return;
		}

		for (Object i : json.getJSONArray("visibleScoreTimes")) {
			Settings.getEntry("scoretime").setValueVisibility(i, true); // Minutes
		}

		// Load unlocked achievements.
		if (json.has("unlockedAchievements"))
			AchievementsDisplay.unlockAchievements(json.getJSONArray("unlockedAchievements"));
	}

	private void loadWorld(String filename) {
		for (int l = World.maxLevelDepth; l >= World.minLevelDepth; l--) {
			LoadingDisplay.setMessage(Level.getDepthString(l), false);
			int lvlidx = World.lvlIdx(l);
			loadFromFile(location + filename + lvlidx + tilesExtension);

			int lvlw = Integer.parseInt(data.get(0));
			int lvlh = Integer.parseInt(data.get(1));

			long seed = Long.parseLong(data.get(2));
			Settings.set("size", lvlw);

			ChunkManager map = new ChunkManager(lvlw, lvlh);

			for (int x = 0; x < lvlw; x++) {
				for (int y = 0; y < lvlh; y++) {
					int tileidx = y + x * lvlh; // the tiles are saved with x outer loop, and y inner loop, meaning that the list reads down, then right one, rather than right, then down one.
					String tilename = data.get(tileidx + 4);

					if (tilename.equalsIgnoreCase("Cloud Cactus")) {
						// Check the eight tiles around the cloud cactus to see if it is empty.
						for (int yy = y - 1; yy <= y + 1; yy++) {
							for (int xx = x - 1; xx <= x + 1; xx++) {
								if (data.get(xx + yy * lvlw + 4).equalsIgnoreCase("Infinite Fall")) {
									tilename = "Infinite Fall";
									break;
								}
							}
						}
					}

					// Tiles are read in an ord
					loadTile(worldVer, map, x, y, tilename, extradata.get(tileidx));
				}
			}

			Level parent = World.levels[World.lvlIdx(l + 1)];
			World.levels[lvlidx] = new Level(lvlw, lvlh, seed, l, parent, false);

			Level curLevel = World.levels[lvlidx];
			curLevel.chunkManager = map;

			// Tile initialization
			for (int x = 0; x < curLevel.w; ++x) {
				for (int y = 0; y < curLevel.h; ++y) {
					curLevel.getTile(x, y).onTileSet(curLevel, x, y);
				}
			}

			if (Logging.logLevel) curLevel.printTileLocs(Tiles.get("Stairs Down"));

			if (parent == null) continue;
			/// confirm that there are stairs in all the places that should have stairs.
			for (Point p : parent.getMatchingTiles(Tiles.get("Stairs Down"))) {
				if (curLevel.getTile(p.x, p.y) != Tiles.get("Stairs Up")) {
					curLevel.printLevelLoc("INCONSISTENT STAIRS detected; placing stairsUp", p.x, p.y);
					curLevel.setTile(p.x, p.y, Tiles.get("Stairs Up"));
				}
			}
			for (Point p : curLevel.getMatchingTiles(Tiles.get("Stairs Up"))) {
				if (parent.getTile(p.x, p.y) != Tiles.get("Stairs Down")) {
					parent.printLevelLoc("INCONSISTENT STAIRS detected; placing stairsDown", p.x, p.y);
					parent.setTile(p.x, p.y, Tiles.get("Stairs Down"));
				}
			}
		}

		LoadingDisplay.setMessage("minicraft.displays.loading.message.quests");

		if (new File(location + "Quests.json").exists()) {
			Logging.SAVELOAD.warn("Quest.json exists and it has been deprecated; renaming...");
			try {
				Files.move(Paths.get(location, "Quests.json"), Paths.get(location, "Quests.json_old"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				Logging.SAVELOAD.warn("Quest.json renamed failed.");
			}
		}

		boolean advancementsLoadSucceeded = false;
		if (new File(location + "Advancements.json").exists()) {
			try {
				JSONObject questsObj = new JSONObject(loadFromFile(location + "Advancements.json", true));
				@SuppressWarnings("unused")
				Version dataVersion = new Version(questsObj.getString("Version"));
				TutorialDisplayHandler.load(questsObj);
				AdvancementElement.loadRecipeUnlockingElements(questsObj);
				QuestsDisplay.load(questsObj);
				advancementsLoadSucceeded = true;
			} catch (IOException e) {
				Logging.SAVELOAD.error(e, "Unable to load Advancements.json, loading default quests instead.");
			}
		} else {
			Logging.SAVELOAD.debug("Advancements.json not found, loading default quests instead.");
		}

		if (!advancementsLoadSucceeded) {
			TutorialDisplayHandler.reset(false);
			AdvancementElement.resetRecipeUnlockingElements();
			QuestsDisplay.resetGameQuests();
		}

		boolean signsLoadSucceeded = false;
		if (new File(location + "Signs.json").exists()) {
			try {
				JSONObject fileObj = new JSONObject(loadFromFile(location + "Signs.json", true));
				@SuppressWarnings("unused")
				Version dataVersion = new Version(fileObj.getString("Version"));
				JSONArray dataObj = fileObj.getJSONArray("signs");
				HashMap<Map.Entry<Integer, Point>, List<String>> signTexts = new HashMap<>();
				for (int i = 0; i < dataObj.length(); i++) {
					JSONObject signObj = dataObj.getJSONObject(i);
					signTexts.put(
						new AbstractMap.SimpleImmutableEntry<>(signObj.getInt("level"), new Point(signObj.getInt("x"), signObj.getInt("y"))),
						signObj.getJSONArray("lines").toList().stream().map(e -> (String) e).collect(Collectors.toList())
					);
				}

				SignDisplay.loadSignTexts(signTexts);
				signsLoadSucceeded = true;
			} catch (IOException e) {
				Logging.SAVELOAD.error(e, "Unable to load Signs.json, reset sign data instead.");
			}
		} else {
			Logging.SAVELOAD.debug("Signs.json not found, reset sign data instead.");
		}

		if (!signsLoadSucceeded) {
			SignDisplay.resetSignTexts();
		}
	}

	public static void loadTile(Version worldVer, ChunkManager map, int x, int y, String tileName, String tileData) {
		short data = Short.parseShort(tileData);
		map.setTile(x, y, Tiles.get(tileName), data);
	}

	public void loadPlayer(String filename, Player player) {
		LoadingDisplay.setMessage("Player");
		try {
			JSONObject json = new JSONObject(loadFromFile(location + filename + ".json", false));

			// Stats
			player.x = json.getJSONObject("Position").getInt("X");
			player.y = json.getJSONObject("Position").getInt("Y");
			player.spawnx = json.getJSONObject("Position").getInt("SpawnX");
			player.spawny = json.getJSONObject("Position").getInt("SpawnY");
			player.health = json.getJSONObject("Stats").getInt("Health");
			player.extraHealth = json.getJSONObject("Stats").getInt("ExtraHealth");
			player.hunger = json.getJSONObject("Stats").getInt("Hunger");
			player.setScore(json.getJSONObject("Stats").getInt("Score"));
			Game.currentLevel = json.getJSONObject("Stats").getInt("Level");

			// Equipment
			player.shirtColor = json.getJSONObject("Equipment").getInt("ShirtColour");
			player.armor = json.getJSONObject("Equipment").getInt("Armour");
			player.armorDamageBuffer = json.getJSONObject("Equipment").getInt("ArmourDamageBuffer");
			player.curArmor = (ArmorItem) Items.get(json.getJSONObject("Equipment").getString("CurrentArmour"), true);

			ArrayList<String> inventoryList = new ArrayList<String>(
				Arrays.asList(
					json.getJSONObject("Equipment").getString("Inventory").split(",")
				)
			);

			// Inventory
			deathChest = new DeathChest();
			loadInventory(player.getInventory(),inventoryList);

			// Potion Effects
			String potioneffects = json.getJSONObject("Stats").getString("PotionEffects");
			if (!potioneffects.equals("PotionEffects[]")) {
				String[] effects = potioneffects.replace("PotionEffects[", "").replace("]", "").split(":");

				for (String s : effects) {
					String[] effect = s.split(";");
					PotionType pName = Enum.valueOf(PotionType.class, effect[0]);
					PotionItem.applyPotion(player, pName, Integer.parseInt(effect[1]));
				}
			}

			// Unlocked recipes
			ArrayList<Recipe> recipes = new ArrayList<>();
			JSONObject unlockedRecipes = json.getJSONObject("UnlockedRecipes");
			for (String key : unlockedRecipes.keySet()) {
				JSONArray costsJson = unlockedRecipes.getJSONArray(key);
				String[] costs = new String[costsJson.length()];
				for (int j = 0; j < costsJson.length(); j++) {
					costs[j] = costsJson.getString(j);
				}

				recipes.add(new Recipe(key, costs));
			}

			Level level = World.levels[Game.currentLevel];
			if (!player.isRemoved())
				player.remove(); // Removes the user player from the level, in case they would be added twice.
			if (level != null)
				level.add(player);
			else
				Logging.SAVELOAD.trace("Game level to add player {} to is null.", player);

			CraftingDisplay.loadUnlockedRecipes(recipes);
		} catch (JSONException | IOException ex) {
			throw new RuntimeException(ex);
		}
	}

	public void loadInventory(Inventory inventory, List<String> data) {
		inventory.clearInv();

		for (String item : data) {
			if (item.length() == 0) {
				Logging.SAVELOAD.error("loadInventory: Item in data list is \"\", skipping item");
				continue;
			}

			if (item.contains("Power Glove")) continue; // Ignore the power glove.
			if (item.contains("Totem of Wind")) continue; // Ignore the totem of wind.

			loadItem(inventory, Items.get(item));
		}
	}

	private void loadItem(Inventory inventory, Item item) {
		if (inventory.add(item) != null) {
			deathChest.getInventory().add(item.copy());
		}
	}

	private void loadEntities(String filename) {
		LoadingDisplay.setMessage("minicraft.displays.loading.message.entities");
		loadFromFile(location + filename + dataExtension);

		for (int i = 0; i < World.levels.length; i++) {
			World.levels[i].clearEntities();
		}
		for (String name : data) {
			if (name.startsWith("Player")) continue;
			loadEntity(name, worldVer, true);
		}

		for (int i = 0; i < World.levels.length; i++) {
			World.levels[i].checkChestCount();
			World.levels[i].checkAirWizard();
		}
	}

	@Nullable
	public static Entity loadEntity(String entityData, Version worldVer, boolean isLocalSave) {
		entityData = entityData.trim();
		if (entityData.length() == 0) return null;

		String[] stuff = entityData.substring(entityData.indexOf("[") + 1, entityData.indexOf("]")).split(":"); // This gets everything inside the "[...]" after the entity name.
		List<String> info = new ArrayList<>(Arrays.asList(stuff));

		String entityName = entityData.substring(0, entityData.indexOf("[")); // This gets the text before "[", which is the entity name.

		int x = Integer.parseInt(info.get(0));
		int y = Integer.parseInt(info.get(1));

		int eid = -1;
		if (!isLocalSave) {
			eid = Integer.parseInt(info.remove(2));

			// If I find an entity that is loaded locally, but on another level in the entity data provided, then I ditch the current entity and make a new one from the info provided.
			Entity existing = Network.getEntity(eid);

			if (existing != null) {
				// Existing one is out of date; replace it.
				existing.remove();
				Game.levels[Game.currentLevel].add(existing);
				return null;
			}
		}

		Entity newEntity;

		if (entityName.equals("Spark") && !isLocalSave) {
			int awID = Integer.parseInt(info.get(2));
			Entity sparkOwner = Network.getEntity(awID);
			if (sparkOwner instanceof AirWizard)
				newEntity = new Spark((AirWizard) sparkOwner, x, y);
			else {
				Logging.SAVELOAD.error("Failed to load Spark; owner id doesn't point to a correct entity");
				return null;
			}
		} else if (entityName.contains(" Bed")) { // with a space, meaning that the bed has a color name in the front
			String colorName = entityName.substring(0, entityName.length() - 4).toUpperCase().replace(' ', '_');
			try {
				newEntity = new Bed(DyeItem.DyeColor.valueOf(colorName));
			} catch (IllegalArgumentException e) {
				Logging.SAVELOAD.error("Invalid bed variant: `{}`, skipping.", entityName);
				return null;
			}
		} else {
			int mobLvl = 1;
			if (!Crafter.names.contains(entityName)) { // Entity missing debugging
				try {
					Class.forName("minicraft.entity.mob." + entityName);
				} catch (ClassNotFoundException ignored) {
				}
			}

			// Check for level of AirWizard
			if (entityName.equals("AirWizard")) {
				mobLvl = Integer.parseInt(stuff[3]);
			}

			newEntity = getEntity(entityName.substring(entityName.lastIndexOf(".") + 1), mobLvl);
		}

		if (entityName.equals("FireSpark") && !isLocalSave) {
			int obID = Integer.parseInt(info.get(2));
			Entity sparkOwner = Network.getEntity(obID);
			if (sparkOwner instanceof ObsidianKnight)
				newEntity = new FireSpark((ObsidianKnight) sparkOwner, x, y);
			else {
				Logging.SAVELOAD.error("Failed to load FireSpark; owner id doesn't point to a correct entity");
				return null;
			}
		}

		if (newEntity == null)
			return null;

		if (newEntity instanceof Mob) { // This is structured the same way as in Save.java.
			Mob mob = (Mob) newEntity;
			mob.health = Integer.parseInt(info.get(2));

			Class<?> c = null;
			try {
				c = Class.forName("minicraft.entity.mob." + entityName);
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			}

			if (EnemyMob.class.isAssignableFrom(c)) {
				EnemyMob enemyMob = ((EnemyMob) mob);
				enemyMob.lvl = Integer.parseInt(info.get(info.size() - 2));

				if (enemyMob.lvl == 0) {
					Logging.SAVELOAD.debug("Level 0 mob: " + entityName);
					enemyMob.lvl = 1;
				} else if (enemyMob.lvl > enemyMob.getMaxLevel()) {
					enemyMob.lvl = enemyMob.getMaxLevel();
				}

				mob = enemyMob;
			} else {
				if (newEntity instanceof Sheep) {
					Sheep sheep = ((Sheep) mob);
					if (info.get(3).equalsIgnoreCase("true")) {
						sheep.cut = true;
					}

					mob = sheep;
				}
			}

			newEntity = mob;
		} else if (newEntity instanceof Chest) {
			Chest chest = (Chest) newEntity;
			boolean isDeathChest = chest instanceof DeathChest;
			boolean isDungeonChest = chest instanceof DungeonChest;
			List<String> chestInfo = info.subList(2, info.size() - 1);

			int endIdx = chestInfo.size() - (isDeathChest || isDungeonChest ? 1 : 0);
			for (int idx = 0; idx < endIdx; idx++) {
				String itemData = chestInfo.get(idx);

				if (itemData.contains("Power Glove")) continue;
				if (itemData.contains("Totem of Wind")) continue;

				Item item = Items.get(itemData);
				chest.getInventory().add(item);
			}

			if (isDeathChest) {
				((DeathChest) chest).time = Integer.parseInt(chestInfo.get(chestInfo.size() - 1));
			} else if (isDungeonChest) {
				((DungeonChest) chest).setLocked(Boolean.parseBoolean(chestInfo.get(chestInfo.size() - 1)));
				if (((DungeonChest) chest).isLocked())
					World.levels[Integer.parseInt(info.get(info.size() - 1))].chestCount++;
			}

			newEntity = chest;
		} else if (newEntity instanceof Spawner) {
			MobAi mob = (MobAi) getEntity(info.get(2).substring(info.get(2).lastIndexOf(".") + 1), Integer.parseInt(info.get(3)));
			if (mob != null)
				newEntity = new Spawner(mob);
		} else if (newEntity instanceof Lantern && info.size() > 3) {
			newEntity = new Lantern(Lantern.Type.values()[Integer.parseInt(info.get(2))]);
		} else if (newEntity instanceof KnightStatue) {
			int health = Integer.parseInt(info.get(2));
			newEntity = new KnightStatue(health);
		}

		if (!isLocalSave) {
			if (newEntity instanceof Arrow) {
				int ownerID = Integer.parseInt(info.get(2));
				Mob m = (Mob) Network.getEntity(ownerID);
				if (m != null) {
					Direction dir = Direction.values[Integer.parseInt(info.get(3))];
					int dmg = Integer.parseInt(info.get(5));
					newEntity = new Arrow(m, x, y, dir, dmg);
				}
			}
			if (newEntity instanceof ItemEntity) {
				Item item = Items.get(info.get(2));
				double zz = Double.parseDouble(info.get(3));
				int lifetime = Integer.parseInt(info.get(4));
				int timeleft = Integer.parseInt(info.get(5));
				double xa = Double.parseDouble(info.get(6));
				double ya = Double.parseDouble(info.get(7));
				double za = Double.parseDouble(info.get(8));
				newEntity = new ItemEntity(item, x, y, zz, lifetime, timeleft, xa, ya, za);
			}
			if (newEntity instanceof TextParticle) {
				int textcol = Integer.parseInt(info.get(3));
				newEntity = new TextParticle(info.get(2), x, y, textcol);
				//if (Game.debug) System.out.println("Loaded text particle; color: "+Color.toString(textcol)+", text: " + info.get(2));
			}
		}

		newEntity.eid = eid; // This will be -1 unless set earlier, so a new one will be generated when adding it to the level.
		if (newEntity instanceof ItemEntity && eid == -1)
			Logging.SAVELOAD.warn("Item entity was loaded with no eid");

		int curLevel = Integer.parseInt(info.get(info.size() - 1));
		if (World.levels[curLevel] != null) {
			World.levels[curLevel].add(newEntity, x, y);
		}

		return newEntity;
	}

	@Nullable
	private static Entity getEntity(String string, int mobLevel) {
		switch (string) {
			case "Player":
			case "RemotePlayer":
				return null;
			case "Cow":
				return new Cow();
			case "Sheep":
				return new Sheep();
			case "Pig":
				return new Pig();
			case "Zombie":
				return new Zombie(mobLevel);
			case "Slime":
				return new Slime(mobLevel);
			case "Creeper":
				return new Creeper(mobLevel);
			case "Skeleton":
				return new Skeleton(mobLevel);
			case "Knight":
				return new Knight(mobLevel);
			case "Snake":
				return new Snake(mobLevel);
			case "AirWizard":
				if (mobLevel > 1) return null;
				return new AirWizard();
			case "Spawner":
				return new Spawner(new Zombie(1));
			case "Workbench":
				return new Crafter(Crafter.Type.Workbench);
			case "Chest":
				return new Chest();
			case "DeathChest":
				return new DeathChest();
			case "DungeonChest":
				return new DungeonChest(null);
			case "Anvil":
				return new Crafter(Crafter.Type.Anvil);
			case "Enchanter":
				return new Crafter(Crafter.Type.Enchanter);
			case "Loom":
				return new Crafter(Crafter.Type.Loom);
			case "Furnace":
				return new Crafter(Crafter.Type.Furnace);
			case "Oven":
				return new Crafter(Crafter.Type.Oven);
			case "Bed":
				return new Bed();
			case "Tnt":
				return new Tnt();
			case "Lantern":
				return new Lantern(Lantern.Type.NORM);
			case "Arrow":
				return new Arrow(new Skeleton(0), 0, 0, Direction.NONE, 0);
			case "ItemEntity":
				return new ItemEntity(Items.get("unknown"), 0, 0);
			case "FireParticle":
				return new FireParticle(0, 0);
			case "SmashParticle":
				return new SmashParticle(0, 0);
			case "TextParticle":
				return new TextParticle("", 0, 0, 0);
			case "KnightStatue":
				return new KnightStatue(0);
			case "ObsidianKnight":
				return new ObsidianKnight(0);
			case "DyeVat":
				return new Crafter(Crafter.Type.DyeVat);
			case "DeadSurvivor":
				return new DeadSurvivor();
			default:
				Logging.SAVELOAD.error("LOAD ERROR: Unknown or outdated entity requested: " + string);
				return null;
		}
	}
}
