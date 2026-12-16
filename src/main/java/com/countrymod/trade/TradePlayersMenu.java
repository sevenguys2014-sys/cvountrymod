package com.countrymod.trade;

import com.countrymod.menu.ServerGuiMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class TradePlayersMenu {
	private TradePlayersMenu() {}

	public static void open(ServerPlayer viewer) {
		MinecraftServer server = viewer.level().getServer();
		if (server == null) return;

		viewer.openMenu(new SimpleMenuProvider(
				(containerId, playerInventory, p) -> {
					SimpleContainer container = new SimpleContainer(27);
					ServerGuiMenu menu = ServerGuiMenu.threeRows(containerId, playerInventory, container);

					ItemStack filler = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
					filler.set(DataComponents.CUSTOM_NAME, Component.literal(" "));
					for (int i = 0; i < 27; i++) {
						menu.setButton(i, filler.copy(), null);
					}

					int slot = 0;
					for (ServerPlayer other : server.getPlayerList().getPlayers()) {
						if (other.getUUID().equals(viewer.getUUID())) continue;
						if (slot >= 27) break;

						ItemStack icon = new ItemStack(Items.EMERALD);
						icon.set(DataComponents.CUSTOM_NAME,
								Component.literal(other.getName().getString())
										.withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true).withItalic(false)));
						icon.set(DataComponents.LORE, new ItemLore(List.of(
								Component.literal("Click to send a Trade Request!")
										.withStyle(s -> s.withColor(ChatFormatting.YELLOW).withItalic(false))
						)));

						final ServerPlayer targetRef = other;
						menu.setButton(slot, icon, (clicker, clickType) -> {
							clicker.closeContainer();
							TradeManager.sendRequest(clicker, targetRef);
						});
						slot++;
					}

					if (slot == 0) {
						ItemStack nobody = new ItemStack(Items.BARRIER);
						nobody.set(DataComponents.CUSTOM_NAME,
								Component.literal("No other players online")
										.withStyle(s -> s.withColor(ChatFormatting.RED).withItalic(false)));
						menu.setButton(13, nobody, null);
					}

					return menu;
				},
				Component.literal("Trading - Select a Player")
		));
	}
}
