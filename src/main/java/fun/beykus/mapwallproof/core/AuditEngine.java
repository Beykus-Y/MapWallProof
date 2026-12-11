package fun.beykus.mapwallproof.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Deterministic, pure audit of a {@link WallRectangle} against observed frames.
 * No Minecraft classes are touched here; the client adapter supplies observations.
 */
public final class AuditEngine {
	private AuditEngine() {
	}

	/**
	 * Primary-frame choice when several frames are observed in one cell: prefer a
	 * frame facing the wall direction, then map over other item over empty, then the
	 * smallest rotation, then the smallest map id. The choice is fully deterministic.
	 */
	private static Comparator<FrameObservation> primaryOrder(WallRectangle rectangle) {
		return Comparator
				.comparingInt((FrameObservation o) -> o.facing() == rectangle.facing() ? 0 : 1)
				.thenComparingInt(o -> o.isMap() ? 0 : o.hasItem() ? 1 : 2)
				.thenComparingInt(FrameObservation::rotation)
				.thenComparing(FrameObservation::mapId, Comparator.nullsLast(Comparator.naturalOrder()));
	}

	public static AuditReport audit(WallRectangle rectangle, List<FrameObservation> observations) {
		Objects.requireNonNull(rectangle, "rectangle");
		Objects.requireNonNull(observations, "observations");

		Map<Pos, List<FrameObservation>> byPos = new HashMap<>();
		for (FrameObservation observation : observations) {
			if (rectangle.contains(observation.pos())) {
				byPos.computeIfAbsent(observation.pos(), p -> new ArrayList<>()).add(observation);
			}
		}

		Comparator<FrameObservation> order = primaryOrder(rectangle);
		List<AuditReport.AuditCell> cells = new ArrayList<>(rectangle.width() * rectangle.height());
		Map<Integer, Integer> mapIdCounts = new TreeMap<>();

		for (int row = 0; row < rectangle.height(); row++) {
			for (int column = 0; column < rectangle.width(); column++) {
				Pos pos = rectangle.cellPos(column, row);
				List<FrameObservation> inCell = byPos.get(pos);
				if (inCell == null || inCell.isEmpty()) {
					// No tracked frame observed for this cell. UNKNOWN is deliberately
					// distinct from an observed empty frame: absence is not proved.
					cells.add(new AuditReport.AuditCell(
							column, row, pos, CellStatus.UNKNOWN, null, AuditReport.EXPECTED_ROTATION, 0, false, false));
					continue;
				}
				FrameObservation primary = inCell.stream().min(order).orElseThrow();
				CellStatus status = primary.isMap()
						? CellStatus.MAP
						: primary.isEmptyFrame() ? CellStatus.EMPTY_FRAME : CellStatus.OTHER_ITEM;
				int deviation = Math.floorMod(primary.rotation() - AuditReport.EXPECTED_ROTATION, 8);
				if (status == CellStatus.MAP) {
					mapIdCounts.merge(primary.mapId(), 1, Integer::sum);
				}
				cells.add(new AuditReport.AuditCell(
						column,
						row,
						pos,
						status,
						primary.mapId(),
						primary.rotation(),
						deviation,
						primary.facing() != rectangle.facing(),
						inCell.size() > 1));
			}
		}

		Map<Integer, Integer> duplicates = new TreeMap<>();
		mapIdCounts.forEach((id, count) -> {
			if (count > 1) {
				duplicates.put(id, count);
			}
		});
		return new AuditReport(rectangle, cells, duplicates);
	}
}
