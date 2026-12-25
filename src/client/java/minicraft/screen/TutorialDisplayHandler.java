package minicraft.screen;

import minicraft.core.Game;
import minicraft.core.io.InputHandler;
import minicraft.core.io.Localization;
import minicraft.core.io.Settings;
import minicraft.gfx.Color;
import minicraft.gfx.Font;
import minicraft.gfx.Point;
import minicraft.gfx.Rectangle;
import minicraft.gfx.Screen;
import minicraft.saveload.Load;
import minicraft.screen.entry.StringEntry;
import minicraft.util.AdvancementElement;
import minicraft.util.Logging;
import minicraft.util.TutorialElement;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.function.Supplier;

public class TutorialDisplayHandler {
	private static final ArrayList<ControlGuide> controlGuides = new ArrayList<>();
	private static ControlGuide currentGuide = null;

	static {
		controlGuides.add(new ControlGuide(300, "move-up|move-down|move-left|move-right",
			() -> Localization.getLocalized("minicraft.control_guide.move",
				String.format("%s|%s|%s|%s", Game.input.getMapping("move-up"),
					Game.input.getMapping("move-left"), Game.input.getMapping("move-down"),
					Game.input.getMapping("move-right")))));
		controlGuides.add(new ControlGuide(1, "attack",
			() -> Localization.getLocalized("minicraft.control_guide.attack", Game.input.getMapping("attack"))));
		controlGuides.add(new ControlGuide(1, "menu",
			() -> Localization.getLocalized("minicraft.control_guide.menu", Game.input.getMapping("menu"))));
		controlGuides.add(new ControlGuide(1, "craft",
			() -> Localization.getLocalized("minicraft.control_guide.craft", Game.input.getMapping("craft"))));
	}

	public static class ControlGuide {
		private static int animation = 60;

		private final int duration; // The duration pressing the key; in ticks.
		private final String key; // From mapping.
		private final Supplier<String> display;
		private int interactedDuration = 0;

		private ControlGuide(int duration, String key, Supplier<String> display) {
			this.duration = duration;
			this.key = key;
			this.display = display;
		}

		private void tick() {
			if (key.contains("|")) {
				for (String k : key.split("\\|")) {
					if (Game.input.inputDown(k)) interactedDuration++;
				}
			} else if (Game.input.inputDown(key))
				interactedDuration++;
		}
	}

	private static void turnOffGuides() {
		currentGuide = null; // Completed guide.
	}

	public static void tick(InputHandler input) {
		if (currentGuide != null) {
			if (ControlGuide.animation > 0) ControlGuide.animation--;
			if (input.getMappedKey("expandQuestDisplay").isClicked()) {
				Logging.TUTORIAL.debug("Force-completed the guides.");
				turnOffGuides();
				return;
			}

			if (currentGuide.interactedDuration >= currentGuide.duration) {
				if (controlGuides.indexOf(currentGuide) < controlGuides.size() - 1) {
					currentGuide = controlGuides.get(controlGuides.indexOf(currentGuide) + 1);
					ControlGuide.animation = 60;
				} else {
					turnOffGuides(); // Completed guide.
				}
				return;
			}

			if (Game.getDisplay() == null)
				currentGuide.tick();
		}
	}

	/**
	 * Rendering directly on the GUI/HUD.
	 */
	public static void render(Screen screen) {
		if (currentGuide != null) { // Is ongoing.
			String[] lines = Font.getLines(currentGuide.display.get(), Screen.w, Screen.h, 0);
			if (ControlGuide.animation > 0) {
				int textWidth = Font.textWidth(lines);
				int xPadding = Screen.w / 2 - (textWidth + 8) / 2;
				int yPadding = Screen.h / 2 - (lines.length * 8 + 8) / 2;
				screen.fillRect(xPadding + 1, yPadding + 1, textWidth + 6, lines.length * 8 + 6, Color.BLUE);
				screen.drawAxisLine(xPadding, yPadding, 0, textWidth + 8, Color.WHITE); // left border
				screen.drawAxisLine(xPadding, yPadding + lines.length * 8 + 7, 0, textWidth + 8, Color.WHITE); // right border
				screen.drawAxisLine(xPadding, yPadding, 1, lines.length * 8 + 8, Color.WHITE); // top border
				screen.drawAxisLine(xPadding + lines.length * 8 + 7, yPadding, 1, lines.length * 8 + 8, Color.WHITE); // bottom border
			} else {
				Menu menu = new Menu.Builder(true, 0, RelPos.RIGHT)
					.setPositioning(new Point(Screen.w - 9, 9), RelPos.BOTTOM_LEFT)
					.setSelectable(false)
					.setEntries(StringEntry.useLines(Color.WHITE, false, lines))
					.createMenu();
				menu.render(screen);
				Rectangle bounds = menu.getBounds();
				int length = bounds.getWidth() - 4;
				int bottom = bounds.getBottom() - 2;
				int left = bounds.getLeft() + 2;
				screen.drawAxisLine(left, bottom, 0, length * currentGuide.interactedDuration / currentGuide.duration, Color.WHITE);
				screen.drawAxisLine(left, bottom - 1, 0, length * currentGuide.interactedDuration / currentGuide.duration, Color.WHITE);
			}
		}
	}

	public static void reset(boolean initial) {
		if (initial) { // The guide is shown only when the world is first created.
			controlGuides.forEach(c -> c.interactedDuration = 0);
			currentGuide = controlGuides.get(0);
			ControlGuide.animation = 60;
		} else {
			currentGuide = null;
		}
	}
}
