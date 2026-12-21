package com.dustclient.seed;

import net.minecraft.block.Blocks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class SeedScanner {
	private static final int HORIZONTAL_RADIUS = 48;
	private static final int MIN_Y = -64;
	private static final int MAX_Y = 16;
	private static final int CHAT_RESULT_LIMIT = 8;

	private volatile List<BlockPos> diamondPositions = List.of();

	public void scan(ClientWorld world, BlockPos center, Vec3d playerPosition) {
		List<BlockPos> results = new ArrayList<>();
		int radiusSquared = HORIZONTAL_RADIUS * HORIZONTAL_RADIUS;
		BlockPos.Mutable mutablePosition = new BlockPos.Mutable();

		SeedChat.send("Scanning loaded blocks within 48 blocks...");
		for (int x = center.getX() - HORIZONTAL_RADIUS; x <= center.getX() + HORIZONTAL_RADIUS; x++) {
			int offsetX = x - center.getX();
			for (int z = center.getZ() - HORIZONTAL_RADIUS; z <= center.getZ() + HORIZONTAL_RADIUS; z++) {
				int offsetZ = z - center.getZ();
				if (offsetX * offsetX + offsetZ * offsetZ > radiusSquared
						|| !world.isChunkLoaded(x >> 4, z >> 4)) {
					continue;
				}

				for (int y = MIN_Y; y <= MAX_Y; y++) {
					mutablePosition.set(x, y, z);
					var state = world.getBlockState(mutablePosition);
					if (state.isOf(Blocks.DIAMOND_ORE) || state.isOf(Blocks.DEEPSLATE_DIAMOND_ORE)) {
						results.add(mutablePosition.toImmutable());
					}
				}
			}
		}

		results.sort(Comparator.comparingDouble(position -> playerPosition.squaredDistanceTo(
				position.getX() + 0.5,
				position.getY() + 0.5,
				position.getZ() + 0.5
		)));
		diamondPositions = List.copyOf(results);
		reportResults(playerPosition, diamondPositions);
	}

	public BlockPos getClosestDiamond() {
		List<BlockPos> positions = diamondPositions;
		return positions.isEmpty() ? null : positions.get(0);
	}

	private static void reportResults(Vec3d playerPosition, List<BlockPos> positions) {
		SeedChat.send("Scan complete: " + positions.size() + " loaded diamond ore blocks found.");
		for (int i = 0; i < Math.min(CHAT_RESULT_LIMIT, positions.size()); i++) {
			BlockPos position = positions.get(i);
			double distance = Math.sqrt(playerPosition.squaredDistanceTo(
					position.getX() + 0.5,
					position.getY() + 0.5,
					position.getZ() + 0.5
			));
			SeedChat.send(String.format(
					Locale.ROOT,
					"%d. %d, %d, %d (%.1f blocks)",
					i + 1,
					position.getX(),
					position.getY(),
					position.getZ(),
					distance
			));
		}
	}
}
