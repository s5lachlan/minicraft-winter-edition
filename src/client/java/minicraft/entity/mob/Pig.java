package minicraft.entity.mob;

import minicraft.core.io.Settings;
import minicraft.gfx.SpriteLinker.LinkedSprite;
import minicraft.item.Items;

public class Pig extends PassiveMob {
	private static LinkedSprite[][] sprites = Mob.compileMobSpriteAnimations(0, 0, "pig");

	/**
	 * Creates a pig.
	 */
	public Pig() {
		super(sprites);
	}

	public void die() {
		/// Difficulty removed.
		int min = 1, max = 2;
		dropItem(min, max, Items.get("raw pork"));
		super.die();
	}
}
