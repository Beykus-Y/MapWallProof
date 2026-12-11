package fun.beykus.mapwallproof.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.phys.AABB;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import fun.beykus.mapwallproof.core.AuditEngine;
import fun.beykus.mapwallproof.core.AuditReport;
import fun.beykus.mapwallproof.core.CornerSelection;
import fun.beykus.mapwallproof.core.FrameObservation;
import fun.beykus.mapwallproof.core.Pos;
import fun.beykus.mapwallproof.core.WallFacing;
import fun.beykus.mapwallproof.core.WallRectangle;

/**
 * Client-only entrypoint.
 *
 * <p>Workflow (player-initiated, no interaction hijacking and no packets):
 * aim at an item frame and press the audit key to mark the first corner, aim at
 * the opposite corner frame and press the key again to audit the bounded
 * rectangle (at most 16x16). A further press starts a new selection. The pending
 * first corner is bound to the exact {@link ClientLevel} instance in which it was
 * marked: disconnecting, unloading or switching to another level instance clears
 * it before any further click is read, so it can never complete in a new world.
 * The audit reads only item frames already loaded/tracked by this client, querying
 * exactly the marked rectangle's block volume. Nothing is persisted or exported.
 */
public final class MapWallProofClient implements ClientModInitializer {
	private static KeyMapping auditKey;

	private final CornerSelection<ClientLevel> selection = new CornerSelection<>();

	@Override
	public void onInitializeClient() {
		auditKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.mapwallproof.audit",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_P,
				KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			// Bind to the current level instance BEFORE reading or consuming clicks:
			// null (disconnected) or a different instance clears a stale first corner.
			selection.syncOwner(client.level);
			while (auditKey.consumeClick()) {
				handleAuditKey(client);
			}
		});
	}

	private void handleAuditKey(Minecraft client) {
		// Re-sync before reading the crosshair target or the pending corner.
		selection.syncOwner(client.level);
		if (client.player == null || client.level == null) {
			return;
		}
		Entity targeted = client.crosshairPickEntity;
		// Only a tracked frame that belongs to the current level and is not removed counts.
		if (!(targeted instanceof ItemFrame frame) || frame.isRemoved() || frame.level() != client.level) {
			send(client, Component.translatable("message.mapwallproof.aim_at_frame"));
			return;
		}
		WallFacing facing = toFacing(frame.getDirection());
		if (!facing.isHorizontal()) {
			send(client, Component.translatable("message.mapwallproof.vertical_only"));
			return;
		}
		BlockPos blockPos = frame.blockPosition();
		Pos pos = new Pos(blockPos.getX(), blockPos.getY(), blockPos.getZ());

		Optional<CornerSelection.MarkedCorner<ClientLevel>> pending = selection.takeIfOwnedBy(client.level);
		if (pending.isEmpty()) {
			// No pending corner in this exact level (never marked, already audited, or
			// cleared by a null/instance switch): this press marks a new first corner.
			selection.markFirst(client.level, pos, facing);
			send(client, Component.translatable(
					"message.mapwallproof.corner_marked", 1, pos.x(), pos.y(), pos.z()));
			return;
		}

		Pos cornerA = pending.get().pos();
		WallFacing cornerFacing = pending.get().facing();

		if (cornerFacing != facing) {
			send(client, Component.translatable("message.mapwallproof.facing_mismatch_pair"));
			return;
		}

		WallRectangle rectangle;
		try {
			rectangle = new WallRectangle(cornerA, pos, facing);
		} catch (IllegalArgumentException e) {
			send(client, Component.translatable("message.mapwallproof.invalid_pair", e.getMessage()));
			return;
		}

		// Bounded query: exactly the marked rectangle's block volume, nothing beyond it.
		AABB box = new AABB(
				rectangle.minX(), rectangle.minY(), rectangle.minZ(),
				rectangle.maxX() + 1.0, rectangle.maxY() + 1.0, rectangle.maxZ() + 1.0);
		List<FrameObservation> observations = new ArrayList<>();
		for (Entity entity : client.level.getEntities((Entity) null, box, e -> e instanceof ItemFrame)) {
			observations.add(toObservation((ItemFrame) entity));
		}

		AuditReport report = AuditEngine.audit(rectangle, observations);
		sendReport(client, report);
	}

	private void sendReport(Minecraft client, AuditReport report) {
		WallRectangle rectangle = report.rectangle();
		send(client, Component.translatable(
				"message.mapwallproof.audit_header",
				rectangle.width(), rectangle.height(), rectangle.facing().name()));
		List<String> rows = report.rowTokenStrings();
		for (int i = 0; i < rows.size(); i++) {
			send(client, Component.translatable("message.mapwallproof.audit_row", i + 1, rows.get(i)));
		}
		send(client, Component.translatable("message.mapwallproof.legend"));
		send(client, Component.translatable(
				"message.mapwallproof.audit_summary",
				report.mapCount(),
				report.emptyFrameCount(),
				report.otherItemCount(),
				report.unknownCount(),
				report.rotatedMapCount(),
				report.facingMismatchCount()));
		if (!report.duplicateMapIds().isEmpty()) {
			StringJoiner joiner = new StringJoiner(", ");
			report.duplicateMapIds().forEach((id, count) -> joiner.add(id + " (x" + count + ")"));
			send(client, Component.translatable("message.mapwallproof.duplicate_warning", joiner.toString()));
		}
		send(client, Component.translatable("message.mapwallproof.not_proved"));
	}

	private static FrameObservation toObservation(ItemFrame frame) {
		BlockPos blockPos = frame.blockPosition();
		Pos pos = new Pos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
		WallFacing facing = toFacing(frame.getDirection());
		ItemStack item = frame.getItem();
		if (item.isEmpty()) {
			return FrameObservation.empty(pos, facing);
		}
		MapId mapId = item.get(DataComponents.MAP_ID);
		if (mapId != null) {
			return FrameObservation.map(pos, facing, frame.getRotation(), mapId.id());
		}
		return FrameObservation.otherItem(pos, facing, frame.getRotation());
	}

	private static WallFacing toFacing(Direction direction) {
		return switch (direction) {
			case NORTH -> WallFacing.NORTH;
			case SOUTH -> WallFacing.SOUTH;
			case EAST -> WallFacing.EAST;
			case WEST -> WallFacing.WEST;
			case UP -> WallFacing.UP;
			case DOWN -> WallFacing.DOWN;
		};
	}

	private static void send(Minecraft client, Component message) {
		if (client.player != null) {
			client.player.sendSystemMessage(message);
		}
	}
}
