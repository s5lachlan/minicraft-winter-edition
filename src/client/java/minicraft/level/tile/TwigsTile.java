package minicraft.level.tile;

import minicraft.entity.Direction;
import minicraft.entity.mob.Mob;
import minicraft.gfx.Screen;
import minicraft.gfx.SpriteAnimation;
import minicraft.gfx.SpriteLinker.SpriteType;
import minicraft.item.Items;
import minicraft.level.Level;

public class TwigsTile extends Tile {
	private static final SpriteAnimation sprite = new SpriteAnimation(SpriteType.Tile, "twigs")
		.setConnectionChecker((level, x, y, tile, side) -> tile.connectsToSnow(level, x, y))
		.setSingletonWithConnective(true);

	protected TwigsTile(String name) {
		super(name, sprite);
		maySpawn = true;
	}

	@Override
	public boolean connectsToSnow(Level level, int x, int y) {
		return true;
	}

	@Override
	public void render(Screen screen, Level level, int x, int y) {
		Tiles.get("snow").render(screen, level, x, y);
		sprite.render(screen, level, x, y);
	}

	public boolean hurt(Level level, int x, int y, Mob source, int dmg, Direction attackDir) {
		level.dropItem((x << 4) + 8, (y << 4) + 8, Items.get("Twigs"));
		level.setTile(x, y, Tiles.get("Snow"));
		return true;
	}
}
