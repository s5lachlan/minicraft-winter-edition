package minicraft.entity.mob;

import minicraft.core.io.Settings;
import minicraft.entity.Entity;
import minicraft.gfx.SpriteLinker.LinkedSprite;
import minicraft.item.Items;

public class Snake extends EnemyMob {
	private static LinkedSprite[][][] sprites = new LinkedSprite[][][] {
		Mob.compileMobSpriteAnimations(0, 0, "snake"),
		Mob.compileMobSpriteAnimations(0, 2, "snake"),
		Mob.compileMobSpriteAnimations(0, 4, "snake"),
		Mob.compileMobSpriteAnimations(0, 6, "snake")
	};

	public Snake(int lvl) {
		super(lvl, sprites, lvl > 1 ? 8 : 7, 100);
	}

	@Override
	protected void touchedBy(Entity entity) {
		if (entity instanceof Player) {
			/// Difficulty removed.
			int damage = lvl + 2;
			((Player) entity).hurt(this, damage);
		}
	}

	public void die() {
		/// Difficulty removed.
		dropItem(1, 2, Items.get("scale"));
		/// Difficulty removed.
		if (random.nextInt(24 / lvl / 3) == 0)
			dropItem(1, 1, Items.get("key"));

		super.die();
	}
}
