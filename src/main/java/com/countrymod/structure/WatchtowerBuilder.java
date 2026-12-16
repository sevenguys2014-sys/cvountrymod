package com.countrymod.structure;

import com.countrymod.item.CustomItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class WatchtowerBuilder {
	private WatchtowerBuilder() {}

	public static void build(ServerPlayer player, InteractionHand hand) {
		ItemStack held = player.getItemInHand(hand);
		if (!CustomItems.isCustomItem(held, CustomItems.ID_WATCHTOWER)) {
			return;
		}
		if (!player.isCreative()) {
			held.shrink(1);
		}

		ServerLevel level = player.level();
		Direction facing = player.getDirection();
		BlockPos center = player.blockPosition().relative(facing, 5);

		int radius = 3; // 7x7 footprint
		int height = 12;

		for (int y = 0; y <= height; y++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					BlockPos pos = center.offset(dx, y, dz);
					boolean isOuter = Math.abs(dx) == radius || Math.abs(dz) == radius;
					boolean isCorner = Math.abs(dx) == radius && Math.abs(dz) == radius;

					if (y == 0) {
						// Foundation & ground floor
						level.setBlockAndUpdate(pos, isOuter ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState());
					} else if (y < height - 1) {
						if (isOuter) {
							// Doorway facing the player
							boolean isDoor = (y == 1 || y == 2) && isDoorPosition(dx, dz, facing.getOpposite(), radius);
							if (isDoor) {
								level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
							} else if (isCorner) {
								level.setBlockAndUpdate(pos, Blocks.STONE_BRICKS.defaultBlockState());
							} else if ((y == 4 || y == 8) && (dx == 0 || dz == 0)) {
								level.setBlockAndUpdate(pos, Blocks.GLASS_PANE.defaultBlockState());
							} else {
								level.setBlockAndUpdate(pos, Blocks.COBBLESTONE.defaultBlockState());
							}
						} else if (y == 5 || y == 10) {
							// Wooden floors
							if (dx == 0 && dz == -radius + 1) {
								level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()); // ladder opening
							} else {
								level.setBlockAndUpdate(pos, Blocks.OAK_PLANKS.defaultBlockState());
							}
						} else {
							level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
						}
					} else if (y == height - 1) {
						// Battlement parapet
						if (isOuter) {
							level.setBlockAndUpdate(pos, Blocks.COBBLESTONE.defaultBlockState());
						} else {
							level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
						}
					} else {
						// Top crenellations & corner torches
						if (isCorner) {
							level.setBlockAndUpdate(pos, Blocks.COBBLESTONE_WALL.defaultBlockState());
							level.setBlockAndUpdate(pos.above(), Blocks.TORCH.defaultBlockState());
						} else if (isOuter && ((dx + dz) % 2 == 0)) {
							level.setBlockAndUpdate(pos, Blocks.COBBLESTONE_SLAB.defaultBlockState());
						} else {
							level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
						}
					}
				}
			}
		}

		// Place interior ladder on north wall (dz = -radius + 1, dx = 0)
		BlockState ladderState = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
		for (int y = 1; y <= height - 2; y++) {
			level.setBlockAndUpdate(center.offset(0, y, -radius + 1), ladderState);
		}

		level.playSound(null, center, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.0f, 0.8f);
		player.sendSystemMessage(Component.literal("Built Cobblestone Watchtower!").withStyle(ChatFormatting.AQUA));
	}

	private static boolean isDoorPosition(int dx, int dz, Direction doorSide, int radius) {
		return switch (doorSide) {
			case NORTH -> dz == -radius && dx == 0;
			case SOUTH -> dz == radius && dx == 0;
			case WEST -> dx == -radius && dz == 0;
			case EAST -> dx == radius && dz == 0;
			default -> false;
		};
	}
}
