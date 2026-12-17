package minicraft.entity.mob;

import minicraft.core.io.Settings;
import minicraft.gfx.SpriteLinker.LinkedSprite;
import minicraft.item.Items;

public class Knight extends EnemyMob {
	private static LinkedSprite[][][] sprites = new LinkedSprite[][][] {
		Mob.compileMobSpriteAnimations(0, 0, "knight"),
		Mob.compileMobSpriteAnimations(0, 2, "knight"),
		Mob.compileMobSpriteAnimations(0, 4, "knight"),
		Mob.compileMobSpriteAnimations(0, 6, "knight")
	};

	/**
	 * Creates a knight of a given level.
	 * @param lvl The knights level.
	 */
	public Knight(int lvl) {
		super(lvl, sprites, 9, 100);
	}

	public void die() {
		dropItem(0, 2, Items.get("shard"));
		/// Difficulty removed.
		if (random.nextInt(24 / lvl / 3) == 0)
			dropItem(1, 1, Items.get("key"));

		super.die();
	}
}
