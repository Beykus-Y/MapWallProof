package fun.beykus.mapwallproof.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

/**
 * Deterministic ownership lifecycle for the pending first corner. Owner tokens are
 * plain identity objects standing in for successive {@code ClientLevel} instances
 * (A, then {@code null} while disconnected, then B); the client passes its exact
 * level instance. This is the unit seam for the A-&gt;null-&gt;B and direct A-&gt;B
 * transitions; the hosted client gametest additionally exercises a reopened world.
 */
class CornerSelectionTest {
	private static final Pos CORNER_A = new Pos(0, 65, 0);
	private static final Pos CORNER_B = new Pos(0, 64, -1);

	@Test
	void sameOwnerRetainsSelectionAndTakeReturnsIt() {
		Object levelA = new Object();
		CornerSelection<Object> selection = new CornerSelection<>();
		selection.markFirst(levelA, CORNER_A, WallFacing.EAST);

		assertFalse(selection.syncOwner(levelA));
		assertTrue(selection.hasSelection());
		assertTrue(selection.isOwnedBy(levelA));
		assertSame(levelA, selection.owner());
		assertEquals(CORNER_A, selection.firstCorner());
		assertEquals(WallFacing.EAST, selection.firstFacing());

		Optional<CornerSelection.MarkedCorner<Object>> taken = selection.takeIfOwnedBy(levelA);
		assertTrue(taken.isPresent());
		assertSame(levelA, taken.get().owner());
		assertEquals(CORNER_A, taken.get().pos());
		assertEquals(WallFacing.EAST, taken.get().facing());
		assertFalse(selection.hasSelection());
	}

	@Test
	void directSwitchAToBClearsSelectionSoFirstPressInBMarksNewCorner() {
		Object levelA = new Object();
		Object levelB = new Object();
		CornerSelection<Object> selection = new CornerSelection<>();
		selection.markFirst(levelA, CORNER_A, WallFacing.EAST);

		// Direct instance switch A -> B (e.g. dimension/world change) with no null gap:
		// the same-facing B press must not complete A's pending corner.
		assertTrue(selection.syncOwner(levelB));
		assertFalse(selection.hasSelection());
		assertFalse(selection.isOwnedBy(levelA));
		assertFalse(selection.isOwnedBy(levelB));
		assertTrue(selection.takeIfOwnedBy(levelB).isEmpty());

		selection.markFirst(levelB, CORNER_B, WallFacing.EAST);
		assertTrue(selection.isOwnedBy(levelB));
		assertEquals(CORNER_B, selection.firstCorner());
	}

	@Test
	void switchAToNullToBClearsSelectionSoFirstPressInBMarksNewCorner() {
		Object levelA = new Object();
		Object levelB = new Object();
		CornerSelection<Object> selection = new CornerSelection<>();
		selection.markFirst(levelA, CORNER_A, WallFacing.EAST);

		// Disconnect/unload: current level becomes null.
		assertTrue(selection.syncOwner(null));
		assertFalse(selection.hasSelection());
		assertSame(null, selection.owner());

		// New world instance B: nothing pending to complete.
		assertFalse(selection.syncOwner(levelB));
		assertFalse(selection.hasSelection());
		assertTrue(selection.takeIfOwnedBy(levelB).isEmpty());

		selection.markFirst(levelB, CORNER_B, WallFacing.EAST);
		assertTrue(selection.isOwnedBy(levelB));
		assertEquals(CORNER_B, selection.firstCorner());
		assertEquals(WallFacing.EAST, selection.firstFacing());
	}

	@Test
	void takeWithWrongOwnerClearsInsteadOfCompletingStaleCorner() {
		Object levelA = new Object();
		Object levelB = new Object();
		CornerSelection<Object> selection = new CornerSelection<>();
		selection.markFirst(levelA, CORNER_A, WallFacing.EAST);

		assertTrue(selection.takeIfOwnedBy(levelB).isEmpty());
		assertFalse(selection.hasSelection());
		assertFalse(selection.isOwnedBy(levelA));
	}

	@Test
	void nullOwnerCannotMarkFirstCorner() {
		CornerSelection<Object> selection = new CornerSelection<>();
		assertThrows(NullPointerException.class,
				() -> selection.markFirst(null, CORNER_A, WallFacing.EAST));
		assertFalse(selection.hasSelection());
	}
}
