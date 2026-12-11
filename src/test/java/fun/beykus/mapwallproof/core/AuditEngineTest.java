package fun.beykus.mapwallproof.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class AuditEngineTest {
	private static WallRectangle southRect() {
		// 3 wide (x 10..12), 2 high (y 64..65), constant z=5, facing SOUTH.
		return new WallRectangle(new Pos(10, 65, 5), new Pos(12, 64, 5), WallFacing.SOUTH);
	}

	@Test
	void unknownIsDistinctFromObservedEmptyFrame() {
		AuditReport report = AuditEngine.audit(southRect(), List.of(
				FrameObservation.map(new Pos(10, 65, 5), WallFacing.SOUTH, 0, 41),
				FrameObservation.empty(new Pos(11, 65, 5), WallFacing.SOUTH),
				FrameObservation.otherItem(new Pos(12, 65, 5), WallFacing.SOUTH, 0)));
		// Bottom row has no observations at all: unknown, never "absent"/empty.
		assertEquals(CellStatus.MAP, report.cellAt(0, 0).status());
		assertEquals(CellStatus.EMPTY_FRAME, report.cellAt(1, 0).status());
		assertEquals(CellStatus.OTHER_ITEM, report.cellAt(2, 0).status());
		assertEquals(CellStatus.UNKNOWN, report.cellAt(0, 1).status());
		assertEquals(1, report.mapCount());
		assertEquals(1, report.emptyFrameCount());
		assertEquals(1, report.otherItemCount());
		assertEquals(3, report.unknownCount());
		assertEquals(List.of("41 . x", "? ? ?"), report.rowTokenStrings());
	}

	@Test
	void duplicateMapIdsAreReportedAsWarningDataNotErrors() {
		AuditReport report = AuditEngine.audit(southRect(), List.of(
				FrameObservation.map(new Pos(10, 65, 5), WallFacing.SOUTH, 0, 7),
				FrameObservation.map(new Pos(11, 65, 5), WallFacing.SOUTH, 0, 7),
				FrameObservation.map(new Pos(12, 65, 5), WallFacing.SOUTH, 0, 9)));
		assertEquals(Map.of(7, 2), report.duplicateMapIds());
		assertEquals(3, report.mapCount());
	}

	@Test
	void rotationDeviationIsRelativeToUprightAndNormalized() {
		AuditReport report = AuditEngine.audit(southRect(), List.of(
				FrameObservation.map(new Pos(10, 65, 5), WallFacing.SOUTH, 0, 1),
				FrameObservation.map(new Pos(11, 65, 5), WallFacing.SOUTH, 2, 2),
				FrameObservation.map(new Pos(12, 65, 5), WallFacing.SOUTH, 8, 3)));
		assertEquals(0, report.cellAt(0, 0).rotationDeviation());
		assertEquals(2, report.cellAt(1, 0).rotationDeviation());
		// Rotation 8 normalizes to 0 (upright) in the observation itself.
		assertEquals(0, report.cellAt(2, 0).rotation());
		assertEquals(0, report.cellAt(2, 0).rotationDeviation());
		assertEquals(1, report.rotatedMapCount());
		assertEquals("1 2~2 3", report.rowTokenStrings().get(0));

		AuditReport negative = AuditEngine.audit(southRect(), List.of(
				FrameObservation.map(new Pos(10, 65, 5), WallFacing.SOUTH, -1, 5)));
		assertEquals(7, negative.cellAt(0, 0).rotationDeviation());
		assertEquals("5~7", negative.cellAt(0, 0).token());
	}

	@Test
	void facingMismatchIsFlaggedIncludingNonHorizontalFrames() {
		AuditReport report = AuditEngine.audit(southRect(), List.of(
				FrameObservation.map(new Pos(10, 65, 5), WallFacing.NORTH, 0, 3),
				FrameObservation.empty(new Pos(11, 65, 5), WallFacing.UP)));
		assertTrue(report.cellAt(0, 0).facingMismatch());
		assertTrue(report.cellAt(1, 0).facingMismatch());
		assertEquals(2, report.facingMismatchCount());
		assertEquals("3! .! ?", report.rowTokenStrings().get(0));
		assertEquals("3!", report.cellAt(0, 0).token());
	}

	@Test
	void observationsOutsideTheRectangleAreIgnored() {
		AuditReport report = AuditEngine.audit(southRect(), List.of(
				FrameObservation.map(new Pos(99, 65, 5), WallFacing.SOUTH, 0, 100),
				FrameObservation.map(new Pos(10, 65, 6), WallFacing.SOUTH, 0, 101)));
		assertEquals(6, report.unknownCount());
		assertTrue(report.duplicateMapIds().isEmpty());
		assertFalse(report.rowTokenStrings().toString().contains("100"));
	}

	@Test
	void multipleFramesInOneCellChooseMapDeterministicallyAndFlagCell() {
		Pos pos = new Pos(10, 65, 5);
		AuditReport report = AuditEngine.audit(southRect(), List.of(
				FrameObservation.empty(pos, WallFacing.SOUTH),
				FrameObservation.map(pos, WallFacing.SOUTH, 0, 55)));
		assertEquals(CellStatus.MAP, report.cellAt(0, 0).status());
		assertTrue(report.cellAt(0, 0).multipleFrames());
		assertEquals("55*", report.cellAt(0, 0).token());
	}
}
