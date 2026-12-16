package com.countrymod.menu;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public class ServerGuiMenu extends ChestMenu {
	private final Map<Integer, BiConsumer<ServerPlayer, ClickType>> clickHandlers = new HashMap<>();

	public ServerGuiMenu(MenuType<?> menuType, int containerId, Inventory playerInventory, SimpleContainer container, int rows) {
		super(menuType, containerId, playerInventory, container, rows);
	}

	public static ServerGuiMenu threeRows(int containerId, Inventory playerInventory, SimpleContainer container) {
		return new ServerGuiMenu(MenuType.GENERIC_9x3, containerId, playerInventory, container, 3);
	}

	public static ServerGuiMenu sixRows(int containerId, Inventory playerInventory, SimpleContainer container) {
		return new ServerGuiMenu(MenuType.GENERIC_9x6, containerId, playerInventory, container, 6);
	}

	public void setButton(int slot, ItemStack icon, BiConsumer<ServerPlayer, ClickType> onClick) {
		getContainer().setItem(slot, icon);
		if (onClick != null) {
			clickHandlers.put(slot, onClick);
		} else {
			clickHandlers.remove(slot);
		}
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player player) {
		if (slotId >= 0 && slotId < getContainer().getContainerSize()) {
			if (player instanceof ServerPlayer serverPlayer) {
				BiConsumer<ServerPlayer, ClickType> handler = clickHandlers.get(slotId);
				if (handler != null) {
					handler.accept(serverPlayer, clickType);
				}
			}
			// Always prevent taking/moving GUI items
			broadcastChanges();
			return;
		}
		// Prevent shift-clicking items from player inventory into the GUI
		if (clickType == ClickType.QUICK_MOVE) {
			broadcastChanges();
			return;
		}
		super.clicked(slotId, button, clickType, player);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}
}
