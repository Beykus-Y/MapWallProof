package fun.beykus.mapwallproof.core;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Result of auditing one {@link WallRectangle} against observed frames.
 *
 * <p>Plain-text row tokens (language-neutral, used in chat and in tests):
 * <ul>
 *   <li>{@code <id>} - observed map, upright for this wall;</li>
 *   <li>{@code <id>~<deviation>} - observed map rotated by that many eighth-turns
 *       relative to the expected upright orientation (0);</li>
 *   <li>{@code .} - observed empty frame;</li>
 *   <li>{@code x} - observed frame holding a non-map item;</li>
 *   <li>{@code ?} - unknown: no frame tracked for this cell in loaded client data.
 *       This is not proof that the cell is absent;</li>
 *   <li>suffix {@code !} - the (primary) observed frame faces a different direction
 *       than the wall;</li>
 *   <li>suffix {@code *} - more than one frame was observed in this cell.</li>
 * </ul>
 */
public final class AuditReport {
	/** Expected in-frame rotation for an upright map on a vertical wall. */
	public static final int EXPECTED_ROTATION = 0;

	public record AuditCell(
			int column,
			int row,
			Pos pos,
			CellStatus status,
			Integer mapId,
			int rotation,
			int rotationDeviation,
			boolean facingMismatch,
			boolean multipleFrames) {
		public String token() {
			String base = switch (status) {
				case MAP -> {
					String id = String.valueOf(mapId);
					yield rotationDeviation != 0 ? id + "~" + rotationDeviation : id;
				}
				case EMPTY_FRAME -> ".";
				case OTHER_ITEM -> "x";
				case UNKNOWN -> "?";
			};
			if (facingMismatch) {
				base += "!";
			}
			if (multipleFrames) {
				base += "*";
			}
			return base;
		}
	}

	private final WallRectangle rectangle;
	private final List<AuditCell> cells;
	private final Map<Integer, Integer> duplicateMapIds;
	private final long mapCount;
	private final long emptyFrameCount;
	private final long otherItemCount;
	private final long unknownCount;
	private final long rotatedMapCount;
	private final long facingMismatchCount;

	AuditReport(WallRectangle rectangle, List<AuditCell> cells, Map<Integer, Integer> duplicateMapIds) {
		this.rectangle = Objects.requireNonNull(rectangle, "rectangle");
		this.cells = List.copyOf(cells);
		this.duplicateMapIds = Map.copyOf(duplicateMapIds);
		this.mapCount = this.cells.stream().filter(c -> c.status() == CellStatus.MAP).count();
		this.emptyFrameCount = this.cells.stream().filter(c -> c.status() == CellStatus.EMPTY_FRAME).count();
		this.otherItemCount = this.cells.stream().filter(c -> c.status() == CellStatus.OTHER_ITEM).count();
		this.unknownCount = this.cells.stream().filter(c -> c.status() == CellStatus.UNKNOWN).count();
		this.rotatedMapCount = this.cells.stream()
				.filter(c -> c.status() == CellStatus.MAP && c.rotationDeviation() != 0)
				.count();
		this.facingMismatchCount = this.cells.stream().filter(AuditCell::facingMismatch).count();
	}

	public WallRectangle rectangle() {
		return rectangle;
	}

	/** Cells in row-major order (top row first, viewer's left to right within a row). */
	public List<AuditCell> cells() {
		return cells;
	}

	public AuditCell cellAt(int column, int row) {
		return cells.get(row * rectangle.width() + column);
	}

	/**
	 * Map ids (with counts) that appear more than once among observed map cells.
	 * A duplicate id is a warning only: legitimate copies of the same map exist,
	 * so a duplicate is not by itself an error.
	 */
	public Map<Integer, Integer> duplicateMapIds() {
		return duplicateMapIds;
	}

	public long mapCount() {
		return mapCount;
	}

	public long emptyFrameCount() {
		return emptyFrameCount;
	}

	public long otherItemCount() {
		return otherItemCount;
	}

	public long unknownCount() {
		return unknownCount;
	}

	public long rotatedMapCount() {
		return rotatedMapCount;
	}

	public long facingMismatchCount() {
		return facingMismatchCount;
	}

	/** One plain-text token row per grid row, top row first. */
	public List<String> rowTokenStrings() {
		java.util.ArrayList<String> rows = new java.util.ArrayList<>(rectangle.height());
		for (int row = 0; row < rectangle.height(); row++) {
			StringBuilder sb = new StringBuilder();
			for (int column = 0; column < rectangle.width(); column++) {
				if (column > 0) {
					sb.append(' ');
				}
				sb.append(cellAt(column, row).token());
			}
			rows.add(sb.toString());
		}
		return List.copyOf(rows);
	}
}
