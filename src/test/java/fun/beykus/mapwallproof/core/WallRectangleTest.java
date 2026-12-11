package fun.beykus.mapwallproof.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WallRectangleTest {
	@Test
	void southWallColumnsIncreaseInXAndRowsDecreaseInY() {
		WallRectangle r = new WallRectangle(new Pos(10, 65, 5), new Pos(12, 63, 5), WallFacing.SOUTH);
		assertEquals(3, r.width());
		assertEquals(3, r.height());
		// Viewer south of the wall looking north: left is west (-X), top is max Y.
		assertEquals(new Pos(10, 65, 5), r.cellPos(0, 0));
		assertEquals(new Pos(12, 65, 5), r.cellPos(2, 0));
		assertEquals(new Pos(10, 63, 5), r.cellPos(0, 2));
		assertEquals(new WallRectangle.CellCoord(2, 2), r.project(new Pos(12, 63, 5)).orElseThrow());
	}

	@Test
	void northWallColumnsDecreaseInX() {
		WallRectangle r = new WallRectangle(new Pos(10, 65, 5), new Pos(12, 64, 5), WallFacing.NORTH);
		// Viewer north of the wall looking south: left is east (+X).
		assertEquals(new Pos(12, 65, 5), r.cellPos(0, 0));
		assertEquals(new Pos(10, 65, 5), r.cellPos(2, 0));
	}

	@Test
	void westWallColumnsIncreaseInZ() {
		WallRectangle r = new WallRectangle(new Pos(7, 65, 20), new Pos(7, 64, 22), WallFacing.WEST);
		// Viewer west of the wall looking east: left is north (low Z).
		assertEquals(new Pos(7, 65, 20), r.cellPos(0, 0));
		assertEquals(new Pos(7, 65, 22), r.cellPos(2, 0));
	}

	@Test
	void eastWallColumnsDecreaseInZ() {
		WallRectangle r = new WallRectangle(new Pos(7, 65, 20), new Pos(7, 64, 22), WallFacing.EAST);
		// Viewer east of the wall looking west: left is south (+Z).
		assertEquals(new Pos(7, 65, 22), r.cellPos(0, 0));
		assertEquals(new Pos(7, 65, 20), r.cellPos(2, 0));
	}

	@Test
	void sixteenBySixteenIsAllowedAndSeventeenIsRejected() {
		WallRectangle max = new WallRectangle(new Pos(0, 80, 0), new Pos(15, 65, 0), WallFacing.SOUTH);
		assertEquals(16, max.width());
		assertEquals(16, max.height());

		assertThrows(IllegalArgumentException.class,
				() -> new WallRectangle(new Pos(0, 80, 0), new Pos(16, 65, 0), WallFacing.SOUTH));
		assertThrows(IllegalArgumentException.class,
				() -> new WallRectangle(new Pos(0, 80, 0), new Pos(15, 64, 0), WallFacing.SOUTH));
	}

	@Test
	void nonCoplanarCornersAndHorizontalFacingsAreRejected() {
		assertThrows(IllegalArgumentException.class,
				() -> new WallRectangle(new Pos(0, 65, 0), new Pos(2, 65, 1), WallFacing.SOUTH));
		assertThrows(IllegalArgumentException.class,
				() -> new WallRectangle(new Pos(0, 65, 0), new Pos(1, 65, 2), WallFacing.EAST));
		assertThrows(IllegalArgumentException.class,
				() -> new WallRectangle(new Pos(0, 65, 0), new Pos(2, 65, 0), WallFacing.UP));
		assertThrows(IllegalArgumentException.class,
				() -> new WallRectangle(new Pos(0, 65, 0), new Pos(2, 65, 0), WallFacing.DOWN));
	}

	@Test
	void singleCellRectangleIsAllowed() {
		WallRectangle r = new WallRectangle(new Pos(3, 64, -2), new Pos(3, 64, -2), WallFacing.WEST);
		assertEquals(1, r.width());
		assertEquals(1, r.height());
		assertTrue(r.project(new Pos(3, 64, -2)).isPresent());
		assertTrue(r.project(new Pos(4, 64, -2)).isEmpty());
	}
}
