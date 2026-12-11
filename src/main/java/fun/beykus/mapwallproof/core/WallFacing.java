package fun.beykus.mapwallproof.core;

/**
 * Facing direction of an item frame (the outward normal of the wall it hangs on),
 * expressed independently of Minecraft classes so the audit core stays pure and testable.
 *
 * <p>NORTH is -Z, SOUTH is +Z, EAST is +X and WEST is -X, matching vanilla directions.
 */
public enum WallFacing {
	NORTH,
	SOUTH,
	EAST,
	WEST,
	UP,
	DOWN;

	public boolean isHorizontal() {
		return this != UP && this != DOWN;
	}

	/** Walls facing NORTH or SOUTH lie in the X/Y plane (constant Z). */
	public boolean isNorthSouth() {
		return this == NORTH || this == SOUTH;
	}
}
