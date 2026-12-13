package minicraft.level.tile;

import minicraft.core.io.Sound;
import minicraft.entity.Direction;
import minicraft.entity.Entity;
import minicraft.entity.mob.Player;
import minicraft.gfx.Screen;
import minicraft.gfx.SpriteAnimation;
import minicraft.gfx.SpriteLinker;
import minicraft.item.Item;
import minicraft.item.Items;
import minicraft.item.ToolItem;
import minicraft.item.ToolType;
import minicraft.level.Level;
import minicraft.gfx.SpriteLinker.SpriteType;
import minicraft.util.AdvancementElement;

public class IceTile extends Tile {
	private static final SpriteAnimation sprite = new SpriteAnimation(SpriteType.Tile, "ice")
		.setConnectionChecker((level, x, y, tile, side) -> tile.connectsToIce(level, x, y))
		.setSingletonWithConnective(true);

	protected IceTile(String name) {
		super(name, sprite);
		maySpawn = true;
	}

	@Override
	public boolean connectsToIce(Level level, int x, int y) {
		return true;
	}

	@Override
	public boolean connectsToFluid(Level level, int x, int y) {
		return true;
	}

	@Override
	public void render(Screen screen, Level level, int x, int y) {
		Tiles.get("water").render(screen, level, x, y);
		sprite.render(screen, level, x, y);
	}

	/* TODO: When stepped on run a random tick that turns the ice into cracked ice and then the cracked ice should break into water
	public void steppedOn(Level level, int xt, int yt, Entity entity) {

	}
	 */

	public boolean interact(Level level, int xt, int yt, Player player, Item item, Direction attackDir) {
		if (item instanceof ToolItem) {
			ToolItem tool = (ToolItem) item;

			if (tool.type == ToolType.Pickaxe) {
				if (player.payStamina(4 - tool.level) && tool.payDurability()) {
					level.setTile(xt, yt, Tiles.get("Water"));
					Sound.play("monsterhurt");
				}
			}

		}
		return false;
	}
}
