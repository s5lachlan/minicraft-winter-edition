package minicraft.entity.particle;

import minicraft.gfx.SpriteLinker.LinkedSprite;
import minicraft.gfx.SpriteLinker.SpriteType;

import java.util.Random;

public class SnowParticle extends Particle {
	public static final LinkedSprite sprite = new LinkedSprite(SpriteType.Entity, "snow_footsteps");

	/**
	 * Creating a sand particle.
	 * @param x X map position
	 * @param y Y map position
	 */
	public SnowParticle(int x, int y) {
		super(x, y, 180 + new Random().nextInt(81) - 40, sprite);
	}
}
