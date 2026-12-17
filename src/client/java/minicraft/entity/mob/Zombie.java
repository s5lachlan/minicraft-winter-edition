package minicraft.entity.mob;

import minicraft.gfx.SpriteLinker.LinkedSprite;
import minicraft.item.Items;

import static minicraft.core.Difficulty.zombieBaseHealth;

public class Zombie extends EnemyMob {
	private static LinkedSprite[][][] sprites = new LinkedSprite[][][] {
		Mob.compileMobSpriteAnimations(0, 0, "zombie"),
		Mob.compileMobSpriteAnimations(0, 2, "zombie"),
		Mob.compileMobSpriteAnimations(0, 4, "zombie"),
		Mob.compileMobSpriteAnimations(0, 6, "zombie")
	};

	/**
	 * Creates a zombie of the given level.
	 * @param lvl Zombie's level.
	 */
	public Zombie(int lvl) {
		super(lvl, sprites, zombieBaseHealth, true, 100, defaultRwTime, defaultRwChance);
	}

	public void die() {
		/// Difficulty removed.
		dropItem(1, 2, Items.get("cloth"));

		if (random.nextInt(60) == 2) {
			level.dropItem(x, y, Items.get("iron"));
		}

		if (random.nextInt(40) == 19) {
			int rand = random.nextInt(3);
			if (rand == 0) {
				level.dropItem(x, y, Items.get("green clothes"));
			} else if (rand == 1) {
				level.dropItem(x, y, Items.get("red clothes"));
			} else if (rand == 2) {
				level.dropItem(x, y, Items.get("blue clothes"));
			}
		}

		if (random.nextInt(100) < 4) {
			level.dropItem(x, y, Items.get("Potato"));
		}

		super.die();
	}
}
