package minicraft.level.tile;

import minicraft.entity.Direction;
import minicraft.entity.mob.Mob;
import minicraft.gfx.Screen;
import minicraft.gfx.SpriteAnimation;
import minicraft.gfx.SpriteLinker;
import minicraft.item.Items;
import minicraft.level.Level;

public class PebblesTile extends Tile {
	private static final SpriteAnimation sprite = new SpriteAnimation(SpriteLinker.SpriteType.Tile, "pebbles")
		.setConnectionChecker((level, x, y, tile, side) -> tile.connectsToSnow(level, x, y))
		.setSingletonWithConnective(true);

	protected PebblesTile(String name) {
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
		level.dropItem((x << 4) + 8, (y << 4) + 8,1,3, Items.get("Pebbles"));
		level.setTile(x, y, Tiles.get("Snow"));
		return true;
	}
}
