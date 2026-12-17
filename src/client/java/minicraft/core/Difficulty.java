package minicraft.core;

// The following is a static class for variables pertaining to how the game should function in terms of difficulty
// so that magic numbers are not used. Difficulty is not intended to go from easy to hard, it is set by developer.
// Most will be 2 to mimic the hard mode value but can change later.

// Grep "Difficulty removed" for values that will not be handled by this class.
/* TODO: Health appears inconsistent. Tools don't use enough stamina. Sometimes a skeleton is an easy two shot with a wooden sword,
    then other times they're not. It's really weird and needs to be addressed. I might have to gut the tool and gear system entirely
    so that I can implement something more custom, focusing on specific weapons with attributes and qualities rather than tool tiers
    Tools and weapons should be more Don't Starve-y.
*/

public class Difficulty {
	public static final int damageMultiplier = 3;
	public static final int passiveMobHealthMultiplier = 2;
	public static final int enemyMobHealthMultiplier = 2;
	public static final int mobCapMultiplier = 2;

	public static final int creeperBaseHealth = 20;
	public static final int skeletonBaseHealth = 20;
	public static final int zombieBaseHealth = 20;
	public static final int slimeBaseHealth = 10;
}
