package fun.beykus.mapwallproof.core;

import java.util.Objects;
import java.util.Optional;

/**
 * A bounded vertical rectangle projected from two marked corner frames.
 *
 * <p>Rows are top-to-bottom. Columns are left-to-right as seen by a viewer standing
 * in front of the wall (on the side the frames face) and looking at it:
 * <ul>
 *   <li>facing SOUTH: viewer looks north, columns increase in +X (west to east);</li>
 *   <li>facing NORTH: viewer looks south, columns decrease in X (east to west);</li>
 *   <li>facing WEST: viewer looks east, columns increase in +Z (north to south);</li>
 *   <li>facing EAST: viewer looks west, columns decrease in Z (south to north).</li>
 * </ul>
 *
 * <p>Both dimensions are capped at {@value #MAX_DIMENSION} cells (16x16 maximum).
 */
public final class WallRectangle {
	public static final int MAX_DIMENSION = 16;

	/** Grid coordinate: column 0 is the viewer's leftmost cell, row 0 is the top row. */
	public record CellCoord(int column, int row) {
	}

	private final WallFacing facing;
	private final int width;
	private final int height;
	private final int minX;
	private final int maxX;
	private final int minY;
	private final int maxY;
	private final int minZ;
	private final int maxZ;

	public WallRectangle(Pos cornerA, Pos cornerB, WallFacing facing) {
		Objects.requireNonNull(cornerA, "cornerA");
		Objects.requireNonNull(cornerB, "cornerB");
		Objects.requireNonNull(facing, "facing");
		if (!facing.isHorizontal()) {
			throw new IllegalArgumentException("only vertical walls are supported (facing must be horizontal)");
		}
		if (facing.isNorthSouth() && cornerA.z() != cornerB.z()) {
			throw new IllegalArgumentException("corners are not coplanar: a north/south wall needs a constant Z");
		}
		if (!facing.isNorthSouth() && cornerA.x() != cornerB.x()) {
			throw new IllegalArgumentException("corners are not coplanar: an east/west wall needs a constant X");
		}

		this.facing = facing;
		this.minX = Math.min(cornerA.x(), cornerB.x());
		this.maxX = Math.max(cornerA.x(), cornerB.x());
		this.minY = Math.min(cornerA.y(), cornerB.y());
		this.maxY = Math.max(cornerA.y(), cornerB.y());
		this.minZ = Math.min(cornerA.z(), cornerB.z());
		this.maxZ = Math.max(cornerA.z(), cornerB.z());
		// Width is the extent along the wall's horizontal axis: X for N/S walls, Z for E/W walls.
		this.width = facing.isNorthSouth() ? this.maxX - this.minX + 1 : this.maxZ - this.minZ + 1;
		this.height = this.maxY - this.minY + 1;
		if (this.width > MAX_DIMENSION || this.height > MAX_DIMENSION) {
			throw new IllegalArgumentException(
					"rectangle " + this.width + "x" + this.height + " exceeds the " + MAX_DIMENSION + "x" + MAX_DIMENSION + " cap");
		}
	}

	public WallFacing facing() {
		return facing;
	}

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public int minX() {
		return minX;
	}

	public int maxX() {
		return maxX;
	}

	public int minY() {
		return minY;
	}

	public int maxY() {
		return maxY;
	}

	public int minZ() {
		return minZ;
	}

	public int maxZ() {
		return maxZ;
	}

	public boolean contains(Pos pos) {
		return pos.x() >= minX && pos.x() <= maxX && pos.y() >= minY && pos.y() <= maxY && pos.z() >= minZ && pos.z() <= maxZ;
	}

	/** Block position of a grid cell. Column 0 is viewer's left, row 0 is the top row. */
	public Pos cellPos(int column, int row) {
		if (column < 0 || column >= width || row < 0 || row >= height) {
			throw new IndexOutOfBoundsException("cell " + column + "," + row + " outside " + width + "x" + height);
		}
		int y = maxY - row;
		if (facing.isNorthSouth()) {
			int x = facing == WallFacing.SOUTH ? minX + column : maxX - column;
			return new Pos(x, y, minZ);
		}
		int z = facing == WallFacing.WEST ? minZ + column : maxZ - column;
		return new Pos(minX, y, z);
	}

	public Optional<CellCoord> project(Pos pos) {
		if (!contains(pos)) {
			return Optional.empty();
		}
		int row = maxY - pos.y();
		int column;
		if (facing.isNorthSouth()) {
			column = facing == WallFacing.SOUTH ? pos.x() - minX : maxX - pos.x();
		} else {
			column = facing == WallFacing.WEST ? pos.z() - minZ : maxZ - pos.z();
		}
		return Optional.of(new CellCoord(column, row));
	}
}
