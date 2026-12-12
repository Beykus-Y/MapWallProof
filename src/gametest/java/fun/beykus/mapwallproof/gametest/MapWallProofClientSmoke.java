package fun.beykus.mapwallproof.gametest;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

/**
 * Real integrated Minecraft 26.4 client gametest (Fabric client gametest API,
 * isolated single-player world created by the test framework; no session or
 * authentication bypass is involved).
 *
 * <p>Bounded fixture: one EAST-facing vanilla item-frame wall, 2 cells wide
 * (along Z) and 2 cells high, on a stone support west of the player. Three
 * cells hold a tracked empty item frame; the fourth cell (bottom, viewer's
 * left) deliberately has no frame, so the actual client adapter must report
 * it as unknown ({@code ?}), distinct from an observed empty frame ({@code .}).
 *
 * <p>NORTH, SOUTH, and WEST fixtures exercise real map ID and rotation
 * metadata, direction-specific viewer order, and duplicate warnings. Each
 * fixture uses two copies of a distinct server-allocated map.
 *
 * <p>The audit key is pressed through native client input
 * ({@link net.fabricmc.fabric.api.client.gametest.v1.TestInput}). If that
 * press produces no chat feedback, the test falls back to explicit native
 * {@link KeyMapping} set/click events for the same bound key and says so in
 * the log, rather than calling the mod's tick handler directly.
 *
 * <p>World-owner phase: after the EAST audit above, a new first corner is left
 * pending in the first integrated world, that world is closed (disconnect,
 * level becomes {@code null}) and the same save is reopened as a second
 * successive integrated session — a new {@code ClientLevel} instance via the
 * proven {@link TestWorldSave#open()} successive-context pattern. The first
 * audit-key press in the reopened world (aiming at a same-facing EAST frame)
 * must mark a new corner 1 and must not emit a new audit completing the old
 * world's corner; a second press in that same reopened level then audits
 * normally. Chat assertions in the reopened world compare message counts, so
 * they hold whether or not chat history is carried across the disconnect.
 */
public final class MapWallProofClientSmoke implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		TestWorldSave worldSave = null;
		BlockPos reopenCornerA = null;
		BlockPos reopenCornerB = null;
		AABB reopenFixtureBox = null;
		try (TestSingleplayerContext world = context.worldBuilder()
				.adjustSettings(settings -> settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE))
				.create()) {
			worldSave = world.getWorldSave();
			world.getConnection().waitForChunksRender();

			BlockPos playerPos = context.computeOnClient(client -> new BlockPos(
					client.player.blockPosition().getX(),
					client.player.blockPosition().getY(),
					client.player.blockPosition().getZ()));

			// EAST-facing wall west of the player: constant frame-block X,
			// width along Z, viewer (the player) stands east of the frames.
			int supportX = playerPos.getX() - 4;
			int frameX = playerPos.getX() - 3;
			int lowerY = playerPos.getY() + 1;
			int upperY = playerPos.getY() + 2;
			int zLow = playerPos.getZ() - 1;
			int zHigh = playerPos.getZ();

			// Stone support behind the frames (west of each frame block).
			for (int y = lowerY; y <= upperY; y++) {
				for (int z = zLow - 1; z <= zHigh + 1; z++) {
					world.getServer().runCommand(
							"setblock " + supportX + " " + y + " " + z + " minecraft:stone");
				}
			}
			context.waitFor(client -> client.level.getBlockState(new BlockPos(supportX, upperY, zHigh))
					.is(Blocks.STONE));

			BlockPos cornerA = new BlockPos(frameX, upperY, zHigh);
			BlockPos cornerB = new BlockPos(frameX, lowerY, zLow);
			BlockPos extraFrame = new BlockPos(frameX, upperY, zLow);
			reopenCornerA = cornerA;
			reopenCornerB = cornerB;
			// Deliberately no frame at (frameX, lowerY, zHigh): unknown cell.

			world.getServer().runOnServer(server -> {
				ServerLevel level = world.getConnection().getServerLevel();
				for (BlockPos framePos : List.of(cornerA, cornerB, extraFrame)) {
					ItemFrame frame = new ItemFrame(level, framePos, Direction.EAST);
					level.addFreshEntity(frame);
				}
			});
			world.getConnection().waitForChunksRender();

			// Limit the count to the actual EAST rectangle. The SOUTH fixture
			// also survives reopening and overlaps a padded neighborhood.
			AABB fixtureBox = new AABB(
					frameX, lowerY, zLow,
					frameX + 1.0, upperY + 1.0, zHigh + 1.0);
			reopenFixtureBox = fixtureBox;
			context.waitFor(client -> client.level.getEntitiesOfClass(ItemFrame.class, fixtureBox).size() == 3);

			// Preconditions observable through the actual client adapter inputs:
			// tracked frames, expected positions and EAST facing.
			context.runOnClient(client -> {
				List<ItemFrame> frames = client.level.getEntitiesOfClass(ItemFrame.class, fixtureBox);
				List<BlockPos> positions = new ArrayList<>();
				for (ItemFrame frame : frames) {
					if (frame.getDirection() != Direction.EAST) {
						throw new AssertionError("Expected EAST-facing frame but got " + frame.getDirection()
								+ " at " + frame.blockPosition());
					}
					positions.add(new BlockPos(
							frame.blockPosition().getX(),
							frame.blockPosition().getY(),
							frame.blockPosition().getZ()));
				}
				for (BlockPos expected : List.of(cornerA, cornerB, extraFrame)) {
					if (!positions.contains(expected)) {
						throw new AssertionError("Client does not track expected frame at " + expected
								+ "; tracked positions: " + positions);
					}
				}
				if (positions.contains(new BlockPos(frameX, lowerY, zHigh))) {
					throw new AssertionError("The deliberately missing frame cell must stay missing");
				}
			});

			// Mark corner 1 through native input while aiming at corner A.
			aimAt(context, cornerA);
			context.takeScreenshot(TestScreenshotOptions.of("mapwallproof_east_wall").disableCounterPrefix());
			pressAuditKey(context, "corner 1 marked at");
			context.waitFor(client -> chatTexts(client).stream()
					.anyMatch(message -> message.contains("corner 1 marked at")), 400);

			// Audit through native input while aiming at the opposite corner.
			aimAt(context, cornerB);
			pressAuditKey(context, "MapWallProof audit:");
			context.waitFor(client -> chatTexts(client).stream()
					.anyMatch(message -> message.contains("MapWallProof audit:")), 400);
			context.takeScreenshot(TestScreenshotOptions.of("mapwallproof_east_audit").disableCounterPrefix());

			List<String> chat = context.computeOnClient(MapWallProofClientSmoke::chatTexts);
			System.out.println("MAPWALLPROOF_CHAT: " + String.join(" | ", chat));
			assertChatContains(chat, "MapWallProof audit: 2\u00D72 facing EAST");
			assertChatContains(chat, "Row 1 (top first): . .");
			assertChatContains(chat, "Row 2 (top first): ? .");
			assertChatContains(chat,
					"Maps: 0, empty frames: 3, other items: 0, unknown: 1, rotated: 0, facing mismatches: 0.");
			assertChatContains(chat, "corner 1 marked at");

			auditMapWall(context, world, playerPos.offset(0, 2, 4), Direction.NORTH, 1, 0, 0, 1, false);
			// Opposite normals flip the viewer's left along X and Z respectively.
			// Select bottom-right first to also cover reversed corner selection.
			auditMapWall(context, world, playerPos.offset(0, 2, -3), Direction.SOUTH, -1, 0, 0, -1, true);
			auditMapWall(context, world, playerPos.offset(3, 2, 0), Direction.WEST, 0, -1, 1, 0, true);

			// Leave a pending first corner in this (first) world. Closing the world
			// below disconnects (level null); reopening joins a new ClientLevel
			// instance in which this corner must not be completable.
			aimAt(context, cornerA);
			long cornerMarksInFirstWorld = chatCount(context, "corner 1 marked at");
			pressAuditKey(context, "corner 1 marked at");
			context.waitFor(client -> chatTexts(client).stream()
					.filter(message -> message.contains("corner 1 marked at"))
					.count() > cornerMarksInFirstWorld, 400);
			System.out.println("MAPWALLPROOF_FIRST_WORLD_PENDING_CORNER_MARKED");
		}

		// Second successive integrated session: new ClientLevel instance, same EAST
		// frames persisted. First press here must mark corner 1 (not audit A's corner).
		try (TestSingleplayerContext reopened = worldSave.open()) {
			reopened.getConnection().waitForChunksRender();
			final AABB reopenedFixtureBox = reopenFixtureBox;
			context.waitFor(client -> client.level.getEntitiesOfClass(ItemFrame.class, reopenedFixtureBox).size() == 3);

			long auditsBeforeFirstPress = chatCount(context, "MapWallProof audit:");
			long cornerMarksBeforeFirstPress = chatCount(context, "corner 1 marked at");

			aimAt(context, reopenCornerB);
			pressAuditKey(context, "corner 1 marked at");
			context.waitFor(client -> chatTexts(client).stream()
					.filter(message -> message.contains("corner 1 marked at"))
					.count() > cornerMarksBeforeFirstPress, 400);

			List<String> chatAfterFirstPress = context.computeOnClient(MapWallProofClientSmoke::chatTexts);
			System.out.println("MAPWALLPROOF_CHAT_REOPENED_FIRST_PRESS: " + String.join(" | ", chatAfterFirstPress));
			long auditsAfterFirstPress = chatAfterFirstPress.stream()
					.filter(message -> message.contains("MapWallProof audit:"))
					.count();
			if (auditsAfterFirstPress != auditsBeforeFirstPress) {
				throw new AssertionError("First audit-key press in the reopened world must not audit the previous "
						+ "world's pending corner; audits before=" + auditsBeforeFirstPress
						+ " after=" + auditsAfterFirstPress + " chat=" + chatAfterFirstPress);
			}
			assertChatContains(chatAfterFirstPress, "corner 1 marked at");

			// Identical-level behaviour is preserved in the reopened world: the next
			// press on the opposite corner audits the same 2x2 EAST rectangle.
			aimAt(context, reopenCornerA);
			pressAuditKey(context, "MapWallProof audit:");
			context.waitFor(client -> chatTexts(client).stream()
					.filter(message -> message.contains("MapWallProof audit:"))
					.count() > auditsBeforeFirstPress, 400);

			List<String> chatReopened = context.computeOnClient(MapWallProofClientSmoke::chatTexts);
			System.out.println("MAPWALLPROOF_CHAT_REOPENED: " + String.join(" | ", chatReopened));
			assertChatContains(chatReopened, "MapWallProof audit: 2\u00D72 facing EAST");
			assertChatContains(chatReopened, "Row 1 (top first): . .");
			assertChatContains(chatReopened, "Row 2 (top first): ? .");
		}
		System.out.println("MAPWALLPROOF_CLIENT_SMOKE_PASSED");
	}

	private static void auditMapWall(ClientGameTestContext context, TestSingleplayerContext world,
			BlockPos topRight, Direction facing, int leftX, int leftZ, int backX, int backZ,
			boolean reverseCorners) {
		BlockPos topLeft = topRight.offset(leftX, 0, leftZ);
		BlockPos bottomRight = topRight.below();
		BlockPos unknown = topLeft.below();
		for (BlockPos pos : List.of(topLeft, topRight, bottomRight, unknown)) {
			BlockPos support = pos.offset(backX, 0, backZ);
			world.getServer().runCommand("setblock " + support.getX() + " " + support.getY()
					+ " " + support.getZ() + " minecraft:stone");
		}
		AtomicInteger mapId = new AtomicInteger(-1);
		world.getServer().runOnServer(server -> {
			ServerLevel level = world.getConnection().getServerLevel();
			ItemStack map = MapItem.create(level, topRight.getX(), topRight.getZ(), (byte) 0, true, false);
			mapId.set(java.util.Objects.requireNonNull(map.get(DataComponents.MAP_ID)).id());
			addFrame(level, topLeft, map.copy(), 2, facing);
			addFrame(level, topRight, new ItemStack(Items.STICK), 0, facing);
			addFrame(level, bottomRight, map.copy(), 0, facing);
		});
		world.getConnection().waitForChunksRender();

		// Wait for tracked server metadata, not just for the entity spawn.
		int expectedId = mapId.get();
		AABB box = new AABB(
				Math.min(topLeft.getX(), topRight.getX()), bottomRight.getY(),
				Math.min(topLeft.getZ(), topRight.getZ()),
				Math.max(topLeft.getX(), topRight.getX()) + 1.0, topLeft.getY() + 1.0,
				Math.max(topLeft.getZ(), topRight.getZ()) + 1.0);
		context.waitFor(client -> {
			var frames = client.level.getEntitiesOfClass(ItemFrame.class, box);
			return frames.size() == 3 && frames.stream().allMatch(frame -> frame.getDirection() == facing)
					&& frames.stream().noneMatch(frame -> frame.blockPosition().equals(unknown))
					&& frames.stream().anyMatch(frame -> hasMap(frame, topLeft, expectedId, 2))
					&& frames.stream().anyMatch(frame -> hasMap(frame, bottomRight, expectedId, 0))
					&& frames.stream().anyMatch(frame -> frame.blockPosition().equals(topRight)
							&& frame.getItem().is(Items.STICK));
		}, 400);

		BlockPos first = reverseCorners ? bottomRight : topLeft;
		BlockPos second = reverseCorners ? topLeft : bottomRight;
		aimAt(context, first);
		String newCorner = "corner 1 marked at " + first.getX() + ", " + first.getY() + ", " + first.getZ();
		pressAuditKey(context, newCorner);
		context.waitFor(client -> chatTexts(client).stream().anyMatch(message -> message.contains(newCorner)), 400);

		String audit = "MapWallProof audit: 2×2 facing " + facing.name();
		aimAt(context, second);
		List<String> before = context.computeOnClient(MapWallProofClientSmoke::chatTexts);
		pressAuditKey(context, audit);
		context.waitFor(client -> chatTexts(client).stream().anyMatch(message -> message.contains(audit)), 400);
		List<String> after = context.computeOnClient(MapWallProofClientSmoke::chatTexts);
		// ChatComponent puts new messages at the front. Verify that contract here
		// before checking just the new prefix, never an earlier fixture's report.
		int newCount = after.size() - before.size();
		if (newCount <= 0 || !after.subList(newCount, after.size()).equals(before)) {
			throw new AssertionError("Expected new chat messages before unchanged history for " + facing);
		}
		List<String> chat = after.subList(0, newCount);
		assertChatContains(chat, audit);
		assertChatLine(chat, "Row 1 (top first): " + expectedId + "~2 x");
		assertChatLine(chat, "Row 2 (top first): ? " + expectedId);
		assertChatLine(chat,
				"Maps: 2, empty frames: 0, other items: 1, unknown: 1, rotated: 1, facing mismatches: 0.");
		assertChatContains(chat, "Warning: duplicate map id(s): " + expectedId + " (x2)");
		assertChatContains(chat, "? means not tracked in loaded client data, not absent");
		String image = "mapwallproof_" + facing.name().toLowerCase(java.util.Locale.ROOT) + "_audit";
		context.takeScreenshot(TestScreenshotOptions.of(image).disableCounterPrefix());
		System.out.println("MAPWALLPROOF_" + facing.name() + "_MAP_METADATA_PASSED: " + String.join(" | ", chat));
	}

	private static boolean hasMap(ItemFrame frame, BlockPos pos, int id, int rotation) {
		var mapId = frame.getItem().get(DataComponents.MAP_ID);
		return frame.blockPosition().equals(pos) && mapId != null && mapId.id() == id && frame.getRotation() == rotation;
	}

	private static void addFrame(ServerLevel level, BlockPos pos, ItemStack item, int rotation, Direction facing) {
		ItemFrame frame = new ItemFrame(level, pos, facing);
		frame.setItem(item, false);
		frame.setRotation(rotation);
		level.addFreshEntity(frame);
	}

	private static void aimAt(ClientGameTestContext context, BlockPos target) {
		context.getInput().lookAt(target);
		context.waitFor(client -> client.crosshairPickEntity instanceof ItemFrame frame
				&& frame.blockPosition().equals(target), 400);
	}

	/**
	 * Presses the audit key with native {@code TestInput} first. Only if no
	 * expected chat feedback appears promptly does it dispatch explicit native
	 * {@link KeyMapping} events for the bound key (set down, click, release),
	 * which is the same mechanism a real key press goes through.
	 */
	private static void pressAuditKey(ClientGameTestContext context, String expectedChatSubstring) {
		KeyMapping auditKey = context.computeOnClient(client -> {
			KeyMapping key = KeyMapping.get("key.mapwallproof.audit");
			if (key == null) {
				throw new AssertionError("Audit key mapping 'key.mapwallproof.audit' is not registered");
			}
			return key;
		});
		context.getInput().pressKey(auditKey);
		if (awaitChat(context, expectedChatSubstring, 20)) {
			System.out.println("MAPWALLPROOF_TESTINPUT_PRESS_OK: " + expectedChatSubstring);
			return;
		}
		System.out.println("MAPWALLPROOF_TESTINPUT_PRESS_NO_FEEDBACK: falling back to explicit KeyMapping events for "
				+ expectedChatSubstring);
		context.runOnClient(client -> {
			InputConstants.Key bound = KeyMappingHelper.getBoundKeyOf(auditKey);
			KeyMapping.set(bound, true);
			KeyMapping.click(bound);
			KeyMapping.set(bound, false);
		});
	}

	private static boolean awaitChat(ClientGameTestContext context, String substring, int maxTicks) {
		for (int i = 0; i < maxTicks; i++) {
			boolean found = context.computeOnClient(client -> chatTexts(client).stream()
					.anyMatch(message -> message.contains(substring)));
			if (found) {
				return true;
			}
			context.waitTick();
		}
		return context.computeOnClient(client -> chatTexts(client).stream()
				.anyMatch(message -> message.contains(substring)));
	}

	private static long chatCount(ClientGameTestContext context, String substring) {
		Long count = context.computeOnClient(client -> chatTexts(client).stream()
				.filter(message -> message.contains(substring))
				.count());
		return count;
	}

	private static void assertChatLine(List<String> chat, String expected) {
		if (!chat.contains(expected)) {
			throw new AssertionError("Expected new chat line <" + expected + "> but new chat was: " + chat);
		}
	}

	private static void assertChatContains(List<String> chat, String expected) {
		if (chat.stream().noneMatch(message -> message.contains(expected))) {
			throw new AssertionError("Expected chat to contain <" + expected + "> but chat was: " + chat);
		}
	}

	/**
	 * Reads the client's chat history. {@link ChatComponent} exposes no public
	 * getter for its message list in 26.x, so this test-only source set reads
	 * the {@code allMessages} field reflectively; production code is untouched.
	 */
	private static List<String> chatTexts(Minecraft client) {
		try {
			Field field = ChatComponent.class.getDeclaredField("allMessages");
			field.setAccessible(true);
			List<?> messages = (List<?>) field.get(client.gui.hud.getChat());
			List<String> texts = new ArrayList<>();
			for (Object message : messages) {
				if (message instanceof GuiMessage guiMessage) {
					texts.add(guiMessage.content().getString());
				}
			}
			return texts;
		} catch (ReflectiveOperationException e) {
			throw new AssertionError("Cannot read client chat history (ChatComponent.allMessages) on this client", e);
		}
	}
}
