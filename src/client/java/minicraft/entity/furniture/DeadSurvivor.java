package minicraft.entity.furniture;

import minicraft.core.Game;
import minicraft.core.Updater;
import minicraft.core.io.Localization;
import minicraft.entity.Direction;
import minicraft.entity.mob.Player;
import minicraft.gfx.SpriteAnimation;
import minicraft.gfx.SpriteLinker.LinkedSprite;
import minicraft.gfx.SpriteLinker.SpriteType;
import minicraft.item.DyeItem;
import minicraft.item.Item;
import minicraft.level.Level;
import minicraft.screen.BookDisplay;
import minicraft.util.BookData;
import minicraft.util.MyUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public class DeadSurvivor extends Furniture {

	@Override
	public @NotNull Furniture copy() {
		return new DeadSurvivor();
	}

	public DeadSurvivor() {
		super("DeadSurvivor", new LinkedSprite(SpriteType.Entity, "dead_survivor"), new LinkedSprite(SpriteType.Item, "dead_survivor"), 3, 3);
	}

	public boolean use(Player player) {
		Game.setDisplay(new BookDisplay(BookData.deadSurvivor.collect(), false));
		return true;
	}

	@Override
	public boolean interact(Player player, @Nullable Item item, Direction attackDir) {
		return use(player);
	}
}
