package fun.beykus.mapwallproof.core;

import java.util.Objects;
import java.util.Optional;

/**
 * A pending first corner bound, by reference identity, to a single owner instance.
 *
 * <p>In the client the owner is the exact {@code ClientLevel} instance in which the
 * first corner was marked. Calling {@link #syncOwner(Object)} with {@code null}
 * (disconnected / no world) or with a different instance (dimension change, unload
 * or a new world) clears the pending corner, so a key press in the new world can
 * never complete a selection started in the previous one. The owner type is generic
 * so this lifecycle is deterministically testable with plain identity tokens,
 * without a Minecraft runtime; the client passes its {@code ClientLevel}.
 */
public final class CornerSelection<O> {
	/** A first corner together with the owner instance it was marked in. */
	public record MarkedCorner<O>(O owner, Pos pos, WallFacing facing) {
	}

	private O owner;
	private Pos firstCorner;
	private WallFacing firstFacing;

	/**
	 * Rebinds this selection to {@code currentOwner}, clearing any pending corner
	 * owned by a different instance or by a previous non-null owner when
	 * {@code currentOwner} is {@code null}.
	 *
	 * @return {@code true} if a pending corner was cleared by the rebind
	 */
	public boolean syncOwner(O currentOwner) {
		if (currentOwner == null) {
			boolean cleared = firstCorner != null;
			clear();
			return cleared;
		}
		boolean cleared = firstCorner != null && owner != currentOwner;
		if (cleared) {
			firstCorner = null;
			firstFacing = null;
		}
		owner = currentOwner;
		return cleared;
	}

	public boolean hasSelection() {
		return firstCorner != null;
	}

	/** Whether a pending corner exists and belongs exactly to {@code currentOwner}. */
	public boolean isOwnedBy(O currentOwner) {
		return currentOwner != null && firstCorner != null && owner == currentOwner;
	}

	public O owner() {
		return owner;
	}

	public Pos firstCorner() {
		return firstCorner;
	}

	public WallFacing firstFacing() {
		return firstFacing;
	}

	/** Marks {@code corner} as the first corner, owned by {@code newOwner} (non-null). */
	public void markFirst(O newOwner, Pos corner, WallFacing facing) {
		Objects.requireNonNull(newOwner, "owner");
		Objects.requireNonNull(corner, "corner");
		Objects.requireNonNull(facing, "facing");
		owner = newOwner;
		firstCorner = corner;
		firstFacing = facing;
	}

	/**
	 * Takes the pending corner only if it is still owned by {@code currentOwner}
	 * after syncing to that owner (a stale corner from another instance is cleared
	 * and yields {@link Optional#empty()}). A successful take clears the selection.
	 */
	public Optional<MarkedCorner<O>> takeIfOwnedBy(O currentOwner) {
		syncOwner(currentOwner);
		if (!isOwnedBy(currentOwner)) {
			return Optional.empty();
		}
		MarkedCorner<O> marked = new MarkedCorner<>(owner, firstCorner, firstFacing);
		firstCorner = null;
		firstFacing = null;
		return Optional.of(marked);
	}

	public void clear() {
		owner = null;
		firstCorner = null;
		firstFacing = null;
	}
}
