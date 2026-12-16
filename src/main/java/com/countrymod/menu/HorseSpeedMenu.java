package com.countrymod.menu;

import com.countrymod.item.CustomItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class HorseSpeedMenu {
	private HorseSpeedMenu() {}

	public static void open(ServerPlayer player, InteractionHand hand, boolean hasJumpBoost) {
		player.openMenu(new SimpleMenuProvider(
				(containerId, playerInventory, p) -> {
					SimpleContainer container = new SimpleContainer(27);
					ServerGuiMenu menu = ServerGuiMenu.threeRows(containerId, playerInventory, container);

					ItemStack filler = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
					filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
					for (int i = 0; i < 27; i++) {
						menu.setButton(i, filler.copy(), null);
					}

					// Jump status indicator (Slot 4)
					ItemStack jumpStatus = new ItemStack(hasJumpBoost ? Items.RABBIT_FOOT : Items.BARRIER);
					jumpStatus.set(DataComponents.CUSTOM_NAME,
							Component.literal(hasJumpBoost ? "Jump Height: HIGH" : "Jump Height: LOW")
									.withStyle(s -> s.withColor(hasJumpBoost ? ChatFormatting.GREEN : ChatFormatting.RED).withBold(true).withItalic(false)));
					jumpStatus.set(DataComponents.LORE, new ItemLore(List.of(
							Component.literal(hasJumpBoost
											? "Jump Boost Potion detected! Horse will jump high."
											: "No Jump Boost Potion added. Horse won't jump high.")
									.withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))
					)));
					menu.setButton(4, jumpStatus, null);

					addSpeedOption(menu, 10, Items.LEATHER_BOOTS, "Cruiser Speed (0.20)", 0.20, hand, hasJumpBoost);
					addSpeedOption(menu, 11, Items.IRON_BOOTS, "Swift Speed (0.26)", 0.26, hand, hasJumpBoost);
					addSpeedOption(menu, 13, Items.GOLDEN_BOOTS, "Racing Speed (0.32)", 0.32, hand, hasJumpBoost);
					addSpeedOption(menu, 15, Items.DIAMOND_BOOTS, "Blazing Speed (0.38)", 0.38, hand, hasJumpBoost);
					addSpeedOption(menu, 16, Items.NETHERITE_BOOTS, "Turbo Speed (0.45)", 0.45, hand, hasJumpBoost);

					return menu;
				},
				Component.literal("Choose Horse Speed")
		));
	}

	private static void addSpeedOption(ServerGuiMenu menu, int slot, Item iconItem, String label, double speed, InteractionHand hand, boolean hasJumpBoost) {
		ItemStack icon = new ItemStack(iconItem);
		icon.set(DataComponents.CUSTOM_NAME,
				Component.literal(label).withStyle(s -> s.withColor(ChatFormatting.LIGHT_PURPLE).withBold(true).withItalic(false)));
		icon.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Movement Speed: " + speed).withStyle(s -> s.withColor(ChatFormatting.AQUA).withItalic(false)),
				Component.literal("Jump Strength: " + (hasJumpBoost ? "High (0.95)" : "Low (0.35)"))
						.withStyle(s -> s.withColor(hasJumpBoost ? ChatFormatting.GREEN : ChatFormatting.RED).withItalic(false)),
				Component.literal("Click to spawn this Horse!").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withItalic(false))
		)));

		menu.setButton(slot, icon, (player, clickType) -> {
			ItemStack held = player.getItemInHand(hand);
			if (!CustomItems.isCustomItem(held, CustomItems.ID_HORSE_SPAWNER)) {
				player.closeContainer();
				player.sendSystemMessage(Component.literal("You must hold the Custom Horse Spawner!").withStyle(ChatFormatting.RED));
				return;
			}

			if (!player.isCreative()) {
				held.shrink(1);
			}
			player.closeContainer();

			ServerLevel level = player.level();
			Horse horse = EntityType.HORSE.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
			if (horse != null) {
				horse.snapTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0f);
				horse.tameWithName(player);
				horse.setItemSlot(EquipmentSlot.SADDLE, new ItemStack(Items.SADDLE));

				AttributeInstance speedAttr = horse.getAttribute(Attributes.MOVEMENT_SPEED);
				if (speedAttr != null) {
					speedAttr.setBaseValue(speed);
				}

				AttributeInstance jumpAttr = horse.getAttribute(Attributes.JUMP_STRENGTH);
				if (jumpAttr != null) {
					jumpAttr.setBaseValue(hasJumpBoost ? 0.95 : 0.35);
				}

				level.addFreshEntity(horse);
				level.playSound(null, player.blockPosition(), SoundEvents.HORSE_AMBIENT, SoundSource.NEUTRAL, 1.0f, 1.0f);
				player.sendSystemMessage(Component.literal("Spawned Horse with speed " + speed + (hasJumpBoost ? " and High Jump!" : " and Low Jump!"))
						.withStyle(ChatFormatting.GREEN));
			}
		});
	}
}
