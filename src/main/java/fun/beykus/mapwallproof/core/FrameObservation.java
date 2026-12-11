package fun.beykus.mapwallproof.core;

import java.util.Objects;

/**
 * One item frame as observed through already loaded/tracked client data.
 *
 * <p>{@code mapId} is non-null only for a framed map. {@code hasItem} distinguishes an
 * observed empty frame ({@code hasItem == false}) from an observed frame holding some
 * other item ({@code hasItem == true && mapId == null}). A cell with no observation at
 * all is reported as unknown by the audit; it is never treated as an empty frame.
 *
 * <p>{@code rotation} is the vanilla in-frame rotation, normalized to 0..7.
 */
public record FrameObservation(Pos pos, WallFacing facing, int rotation, Integer mapId, boolean hasItem) {
	public FrameObservation {
		Objects.requireNonNull(pos, "pos");
		Objects.requireNonNull(facing, "facing");
		rotation = Math.floorMod(rotation, 8);
		if (mapId != null) {
			hasItem = true;
		}
	}

	public static FrameObservation map(Pos pos, WallFacing facing, int rotation, int mapId) {
		return new FrameObservation(pos, facing, rotation, mapId, true);
	}

	public static FrameObservation empty(Pos pos, WallFacing facing) {
		return new FrameObservation(pos, facing, 0, null, false);
	}

	public static FrameObservation otherItem(Pos pos, WallFacing facing, int rotation) {
		return new FrameObservation(pos, facing, rotation, null, true);
	}

	public boolean isEmptyFrame() {
		return !hasItem;
	}

	public boolean isMap() {
		return mapId != null;
	}
}
