package fun.beykus.mapwallproof.core;

/**
 * Audit status of one projected grid cell.
 *
 * <ul>
 *   <li>{@link #MAP} - an observed frame holding a map (its id is known).</li>
 *   <li>{@link #EMPTY_FRAME} - an observed frame with no item in it.</li>
 *   <li>{@link #OTHER_ITEM} - an observed frame holding a non-map item.</li>
 *   <li>{@link #UNKNOWN} - no frame was observed/tracked for this cell in loaded
 *       client data. This does <b>not</b> prove the cell is absent or empty.</li>
 * </ul>
 */
public enum CellStatus {
	MAP,
	EMPTY_FRAME,
	OTHER_ITEM,
	UNKNOWN
}
