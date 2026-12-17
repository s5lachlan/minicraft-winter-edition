package minicraft.level.tile;

import minicraft.entity.Direction;
import minicraft.entity.mob.Mob;
import minicraft.gfx.Screen;
import minicraft.gfx.SpriteAnimation;
import minicraft.gfx.SpriteLinker;
import minicraft.item.Items;
import minicraft.level.Level;

public class GrassTuftTile extends Tile {
	public enum GrassTuftVariant {
		NORMAL("Grass Tuft", new SpriteAnimation(SpriteLinker.SpriteType.Tile, "fern")),
		CUT("Cut Grass Tuft", new SpriteAnimation(SpriteLinker.SpriteType.Tile, "sapling"));

		private final String name;
		private final SpriteAnimation sprite;

		GrassTuftVariant(String name, SpriteAnimation sprite) {
			this.name = name;
			this.sprite = sprite;
		}

		public String getName() {
			return name;
		}
	}

	protected GrassTuftTile(String name) {
		super(name, null);
		maySpawn = false;
	}

	@Override
	public boolean connectsToSnow(Level level, int x, int y) {
		return true;
	}

	public boolean tick(Level level, int xt, int yt) {
		// 1 in 300 chance to grow back
		if (level.getData(xt, yt) == 1 && random.nextInt(500) == 0) {
			level.setTile(xt, yt, Tiles.get("Grass Tuft"),0);
		}
		return false;
	}

	@Override
	public void render(Screen screen, Level level, int x, int y) {
		Tiles.get("snow").render(screen, level, x, y);
		GrassTuftVariant.values()[level.getData(x, y)].sprite.render(screen, level, x, y);
	}

	public boolean hurt(Level level, int x, int y, Mob source, int dmg, Direction attackDir) {
		if (level.getData(x, y) == 0) {
			level.dropItem((x << 4) + 8, (y << 4) + 8, Items.get("Grass Tufts"));
			level.setTile(x, y, Tiles.get("Grass Tuft"),1);
		}
		return true;
	}
}
