package minicraft.entity;

import minicraft.entity.mob.Mob;
import minicraft.gfx.Screen;
import minicraft.gfx.SpriteLinker.SpriteType;
import minicraft.gfx.SpriteLinker.LinkedSprite;

public class Snowball extends Arrow {
	private final LinkedSprite sprite = new LinkedSprite(SpriteType.Item, "snowball").setSpriteSize(1, 1);

	public Snowball(Mob owner, Direction dir) {
		super(owner, dir, 1);
	}

	@Override
	public void render(Screen screen) {
		screen.render(x - 4, y - 4, sprite);
	}

}
