package com.countrymod.menu;

import com.countrymod.item.CustomItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class VillageSelectMenu {
	private VillageSelectMenu() {}

	public static void open(ServerPlayer player, InteractionHand hand) {
		player.openMenu(new SimpleMenuProvider(
				(containerId, playerInventory, p) -> {
					SimpleContainer container = new SimpleContainer(27);
					ServerGuiMenu menu = ServerGuiMenu.threeRows(containerId, playerInventory, container);

					ItemStack filler = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
					filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
					for (int i = 0; i < 27; i++) {
						menu.setButton(i, filler.copy(), null);
					}

					addVillageOption(menu, 10, Items.GRASS_BLOCK, "Plains Village", "minecraft:village_plains", hand);
					addVillageOption(menu, 11, Items.SANDSTONE, "Desert Village", "minecraft:village_desert", hand);
					addVillageOption(menu, 12, Items.SPRUCE_LOG, "Taiga Village", "minecraft:village_taiga", hand);
					addVillageOption(menu, 14, Items.ACACIA_LOG, "Savanna Village", "minecraft:village_savanna", hand);
					addVillageOption(menu, 15, Items.SNOW_BLOCK, "Snowy Village", "minecraft:village_snowy", hand);

					return menu;
				},
				Component.literal("Select Village Type")
		));
	}

	private static void addVillageOption(ServerGuiMenu menu, int slot, Item iconItem, String label, String structureId, InteractionHand hand) {
		ItemStack icon = new ItemStack(iconItem);
		icon.set(DataComponents.CUSTOM_NAME,
				Component.literal(label).withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true).withItalic(false)));
		icon.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Structure: " + structureId).withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)),
				Component.literal("Click to spawn at your location!").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withItalic(false))
		)));

		menu.setButton(slot, icon, (player, clickType) -> {
			ItemStack held = player.getItemInHand(hand);
			if (!CustomItems.isCustomItem(held, CustomItems.ID_VILLAGER_SPAWN_THING)) {
				player.closeContainer();
				player.sendSystemMessage(Component.literal("You must hold the Villager Spawn Thing!").withStyle(ChatFormatting.RED));
				return;
			}

			if (!player.isCreative()) {
				held.shrink(1);
			}
			player.closeContainer();

			BlockPos pos = player.blockPosition();
			MinecraftServer server = player.level().getServer();
			if (server != null) {
				String command = String.format("place structure %s %d %d %d", structureId, pos.getX(), pos.getY(), pos.getZ());
				server.getCommands().performPrefixedCommand(
						server.createCommandSourceStack()
								.withPosition(player.position())
								.withLevel(player.level()),
						command
				);
				player.sendSystemMessage(Component.literal("Spawning " + label + " at " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "!")
						.withStyle(ChatFormatting.GREEN));
			}
		});
	}
}
