package com.countrymod.menu;

import com.countrymod.item.CustomItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class CountryToolMenu {
	private static final int STACK_2 = 128; // 2 stacks
	private static final int STACK_3 = 192; // 3 stacks

	private CountryToolMenu() {}

	public static void open(ServerPlayer player) {
		player.openMenu(new SimpleMenuProvider(
				(containerId, playerInventory, p) -> buildMenu(containerId, playerInventory, player),
				Component.literal("Country Tool - Builder")
		));
	}

	private static ServerGuiMenu buildMenu(int containerId, Inventory playerInventory, ServerPlayer player) {
		SimpleContainer container = new SimpleContainer(27);
		ServerGuiMenu menu = ServerGuiMenu.threeRows(containerId, playerInventory, container);
		populate(menu, player);
		return menu;
	}

	private static void populate(ServerGuiMenu menu, ServerPlayer player) {
		ItemStack filler = new ItemStack(Items.GLASS_PANE);
		filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
		for (int i = 0; i < 27; i++) {
			menu.setButton(i, filler.copy(), null);
		}

		Inventory inv = player.getInventory();
		int ironCount = CustomItems.countItem(inv, Items.IRON_INGOT);
		int oakCount = CustomItems.countItem(inv, Items.OAK_LOG);
		int cobbleCount = CustomItems.countItem(inv, Items.COBBLESTONE);

		// Side Info Icon (Slot 13)
		ItemStack info = new ItemStack(Items.COMPASS);
		info.set(DataComponents.CUSTOM_NAME,
				Component.literal("Country Tool").withStyle(s -> s.withColor(ChatFormatting.GOLD).withBold(true).withItalic(false)));
		info.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Craft structures & village spawners").withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)),
				Component.literal("using resources in your inventory.").withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))
		)));
		menu.setButton(13, info, null);

		// Villager Spawn Thing (Slot 11)
		boolean canCraftVillage = ironCount >= STACK_2 && oakCount >= STACK_2 && cobbleCount >= STACK_2;
		ItemStack villageIcon = CustomItems.createVillagerSpawnThing();
		villageIcon.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Spawns a Village of your choice!").withStyle(s -> s.withColor(ChatFormatting.AQUA).withItalic(false)),
				Component.literal("Cost:").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withItalic(false)),
				reqLine("Iron Ingots", ironCount, STACK_2),
				reqLine("Oak Logs", oakCount, STACK_2),
				reqLine("Cobblestone", cobbleCount, STACK_2),
				canCraftVillage
						? Component.literal("Click to craft!").withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true).withItalic(false))
						: Component.literal("Missing materials!").withStyle(s -> s.withColor(ChatFormatting.RED).withItalic(false))
		)));

		menu.setButton(11, villageIcon, (p, click) -> {
			Inventory pInv = p.getInventory();
			if (CustomItems.countItem(pInv, Items.IRON_INGOT) >= STACK_2
					&& CustomItems.countItem(pInv, Items.OAK_LOG) >= STACK_2
					&& CustomItems.countItem(pInv, Items.COBBLESTONE) >= STACK_2) {
				CustomItems.consumeItems(pInv, Items.IRON_INGOT, STACK_2);
				CustomItems.consumeItems(pInv, Items.OAK_LOG, STACK_2);
				CustomItems.consumeItems(pInv, Items.COBBLESTONE, STACK_2);

				ItemStack reward = CustomItems.createVillagerSpawnThing();
				if (!pInv.add(reward)) {
					p.spawnAtLocation(p.level(), reward);
				}
				p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.8f, 1.2f);
				p.sendSystemMessage(Component.literal("Crafted Villager Spawn Thing!").withStyle(ChatFormatting.GREEN));
				populate(menu, p);
			} else {
				p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.8f, 1.0f);
				p.sendSystemMessage(Component.literal("You need 2 stacks of Iron, 2 stacks of Oak Logs, and 2 stacks of Cobblestone!").withStyle(ChatFormatting.RED));
			}
		});

		// Watchtower (Slot 15)
		boolean canCraftTower = cobbleCount >= STACK_3;
		ItemStack towerIcon = CustomItems.createWatchtower();
		towerIcon.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Builds a Cobblestone Watchtower!").withStyle(s -> s.withColor(ChatFormatting.AQUA).withItalic(false)),
				Component.literal("Cost:").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withItalic(false)),
				reqLine("Cobblestone", cobbleCount, STACK_3),
				canCraftTower
						? Component.literal("Click to craft!").withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true).withItalic(false))
						: Component.literal("Missing Cobblestone!").withStyle(s -> s.withColor(ChatFormatting.RED).withItalic(false))
		)));

		menu.setButton(15, towerIcon, (p, click) -> {
			Inventory pInv = p.getInventory();
			if (CustomItems.consumeItems(pInv, Items.COBBLESTONE, STACK_3)) {
				ItemStack reward = CustomItems.createWatchtower();
				if (!pInv.add(reward)) {
					p.spawnAtLocation(p.level(), reward);
				}
				p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.8f, 1.0f);
				p.sendSystemMessage(Component.literal("Crafted Watchtower!").withStyle(ChatFormatting.AQUA));
				populate(menu, p);
			} else {
				p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.8f, 1.0f);
				p.sendSystemMessage(Component.literal("You need 3 stacks of Cobblestone (192) to craft a Watchtower!").withStyle(ChatFormatting.RED));
			}
		});
	}

	private static Component reqLine(String name, int have, int need) {
		ChatFormatting color = have >= need ? ChatFormatting.GREEN : ChatFormatting.RED;
		return Component.literal("- " + name + ": " + have + "/" + need)
				.withStyle(s -> s.withColor(color).withItalic(false));
	}
}
