package com.countrymod.trade;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public class TradeSession {
	private static final int[] P1_SLOTS = {
			0, 1, 2, 3,
			9, 10, 11, 12,
			18, 19, 20, 21,
			27, 28, 29, 30
	};
	private static final int[] P2_SLOTS = {
			5, 6, 7, 8,
			14, 15, 16, 17,
			23, 24, 25, 26,
			32, 33, 34, 35
	};

	private final ServerPlayer player1;
	private final ServerPlayer player2;
	private final SimpleContainer sharedContainer = new SimpleContainer(54);

	private boolean p1Ready = false;
	private boolean p2Ready = false;
	private boolean closed = false;

	public TradeSession(ServerPlayer player1, ServerPlayer player2) {
		this.player1 = player1;
		this.player2 = player2;
		refreshControls();
	}

	public ServerPlayer getPlayer1() {
		return player1;
	}

	public ServerPlayer getPlayer2() {
		return player2;
	}

	public void open() {
		String title = "Trade: " + player1.getName().getString() + " <-> " + player2.getName().getString();
		player1.openMenu(new SimpleMenuProvider(
				(id, inv, p) -> new TradeMenu(id, inv, this, true),
				Component.literal(title)
		));
		player2.openMenu(new SimpleMenuProvider(
				(id, inv, p) -> new TradeMenu(id, inv, this, false),
				Component.literal(title)
		));
	}

	private void refreshControls() {
		ItemStack divider = new ItemStack(Items.GRAY_STAINED_GLASS_PANE);
		divider.set(DataComponents.CUSTOM_NAME, Component.literal(" "));

		for (int row = 0; row < 6; row++) {
			sharedContainer.setItem(row * 9 + 4, divider.copy());
		}
		for (int col = 0; col < 9; col++) {
			if (col != 4) {
				sharedContainer.setItem(36 + col, divider.copy());
				sharedContainer.setItem(45 + col, divider.copy());
			}
		}

		// Value Summary in center (Slot 22)
		int p1Total = computeTotalValue(P1_SLOTS);
		int p2Total = computeTotalValue(P2_SLOTS);
		ItemStack summary = new ItemStack(Items.GOLD_INGOT);
		summary.set(DataComponents.CUSTOM_NAME,
				Component.literal("Trade Value (0-100/item)")
						.withStyle(s -> s.withColor(ChatFormatting.GOLD).withBold(true).withItalic(false)));
		summary.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal(player1.getName().getString() + " Total: " + p1Total)
						.withStyle(s -> s.withColor(ChatFormatting.AQUA).withItalic(false)),
				Component.literal(player2.getName().getString() + " Total: " + p2Total)
						.withStyle(s -> s.withColor(ChatFormatting.LIGHT_PURPLE).withItalic(false)),
				Component.literal("Hover items to see 0-100 value!")
						.withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))
		)));
		sharedContainer.setItem(22, summary);

		// Player 1 Ready button (Slot 45)
		ItemStack p1Btn = new ItemStack(p1Ready ? Items.LIME_WOOL : Items.RED_WOOL);
		p1Btn.set(DataComponents.CUSTOM_NAME,
				Component.literal(player1.getName().getString() + ": " + (p1Ready ? "READY" : "Not Ready"))
						.withStyle(s -> s.withColor(p1Ready ? ChatFormatting.GREEN : ChatFormatting.RED).withBold(true).withItalic(false)));
		sharedContainer.setItem(45, p1Btn);

		// Cancel button (Slot 49)
		ItemStack cancelBtn = new ItemStack(Items.BARRIER);
		cancelBtn.set(DataComponents.CUSTOM_NAME,
				Component.literal("Cancel Trade").withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true).withItalic(false)));
		sharedContainer.setItem(49, cancelBtn);

		// Player 2 Ready button (Slot 53)
		ItemStack p2Btn = new ItemStack(p2Ready ? Items.LIME_WOOL : Items.RED_WOOL);
		p2Btn.set(DataComponents.CUSTOM_NAME,
				Component.literal(player2.getName().getString() + ": " + (p2Ready ? "READY" : "Not Ready"))
						.withStyle(s -> s.withColor(p2Ready ? ChatFormatting.GREEN : ChatFormatting.RED).withBold(true).withItalic(false)));
		sharedContainer.setItem(53, p2Btn);

		player1.containerMenu.broadcastChanges();
		player2.containerMenu.broadcastChanges();
	}

	private int computeTotalValue(int[] slots) {
		int sum = 0;
		for (int s : slots) {
			ItemStack stack = sharedContainer.getItem(s);
			if (!stack.isEmpty()) {
				sum += ItemValueCalculator.getValue(stack);
			}
		}
		return sum;
	}

	private boolean isPlayerSlot(int slotId, boolean isP1) {
		int[] slots = isP1 ? P1_SLOTS : P2_SLOTS;
		for (int s : slots) {
			if (s == slotId) return true;
		}
		return false;
	}

	private int findEmptyOfferSlot(boolean isP1) {
		int[] slots = isP1 ? P1_SLOTS : P2_SLOTS;
		for (int s : slots) {
			if (sharedContainer.getItem(s).isEmpty()) return s;
		}
		return -1;
	}

	void handleMenuClick(ServerPlayer clicker, boolean isP1, int slotId, ClickType clickType, ChestMenu menu) {
		if (closed) return;

		if (slotId == 49) {
			cancel("Trade cancelled.");
			return;
		}

		if ((isP1 && slotId == 45) || (!isP1 && slotId == 53)) {
			if (isP1) p1Ready = !p1Ready;
			else p2Ready = !p2Ready;
			refreshControls();

			if (p1Ready && p2Ready) {
				completeTrade();
			}
			return;
		}

		// Clicking in own offer slots -> return item to own inventory
		if (slotId >= 0 && slotId < 54) {
			if (isPlayerSlot(slotId, isP1)) {
				ItemStack offered = sharedContainer.getItem(slotId);
				if (!offered.isEmpty()) {
					ItemStack clean = ItemValueCalculator.stripTradeValueLore(offered);
					sharedContainer.setItem(slotId, ItemStack.EMPTY);
					if (!clicker.getInventory().add(clean)) {
						clicker.drop(clean, false);
					}
					p1Ready = false;
					p2Ready = false;
					refreshControls();
				}
			}
			return;
		}

		// Clicking in player's own inventory (slots 54..89) -> add to own offer slots
		if (slotId >= 54) {
			var slotObj = menu.getSlot(slotId);
			ItemStack inInv = slotObj.getItem();
			if (!inInv.isEmpty()) {
				int targetOfferSlot = findEmptyOfferSlot(isP1);
				if (targetOfferSlot == -1) {
					clicker.sendSystemMessage(Component.literal("Your trade slots are full!").withStyle(ChatFormatting.RED));
					return;
				}
				ItemStack moved = inInv.copy();
				slotObj.setByPlayer(ItemStack.EMPTY);
				sharedContainer.setItem(targetOfferSlot, ItemValueCalculator.withTradeValueLore(moved));
				p1Ready = false;
				p2Ready = false;
				refreshControls();
			}
		}
	}

	private void completeTrade() {
		if (closed) return;
		closed = true;
		TradeManager.endSession(this);

		// Give P1's items to P2
		for (int s : P1_SLOTS) {
			ItemStack stack = sharedContainer.getItem(s);
			if (!stack.isEmpty()) {
				ItemStack clean = ItemValueCalculator.stripTradeValueLore(stack);
				if (!player2.getInventory().add(clean)) {
					player2.drop(clean, false);
				}
				sharedContainer.setItem(s, ItemStack.EMPTY);
			}
		}

		// Give P2's items to P1
		for (int s : P2_SLOTS) {
			ItemStack stack = sharedContainer.getItem(s);
			if (!stack.isEmpty()) {
				ItemStack clean = ItemValueCalculator.stripTradeValueLore(stack);
				if (!player1.getInventory().add(clean)) {
					player1.drop(clean, false);
				}
				sharedContainer.setItem(s, ItemStack.EMPTY);
			}
		}

		player1.closeContainer();
		player2.closeContainer();

		player1.level().playSound(null, player1.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.2f);
		player2.level().playSound(null, player2.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.2f);
		player1.sendSystemMessage(Component.literal("Trade completed!").withStyle(ChatFormatting.GREEN));
		player2.sendSystemMessage(Component.literal("Trade completed!").withStyle(ChatFormatting.GREEN));
	}

	public void cancel(String reason) {
		if (closed) return;
		closed = true;
		TradeManager.endSession(this);

		// Return P1's items
		for (int s : P1_SLOTS) {
			ItemStack stack = sharedContainer.getItem(s);
			if (!stack.isEmpty()) {
				ItemStack clean = ItemValueCalculator.stripTradeValueLore(stack);
				if (!player1.getInventory().add(clean)) {
					player1.drop(clean, false);
				}
				sharedContainer.setItem(s, ItemStack.EMPTY);
			}
		}

		// Return P2's items
		for (int s : P2_SLOTS) {
			ItemStack stack = sharedContainer.getItem(s);
			if (!stack.isEmpty()) {
				ItemStack clean = ItemValueCalculator.stripTradeValueLore(stack);
				if (!player2.getInventory().add(clean)) {
					player2.drop(clean, false);
				}
				sharedContainer.setItem(s, ItemStack.EMPTY);
			}
		}

		player1.closeContainer();
		player2.closeContainer();
		player1.sendSystemMessage(Component.literal(reason).withStyle(ChatFormatting.YELLOW));
		player2.sendSystemMessage(Component.literal(reason).withStyle(ChatFormatting.YELLOW));
	}

	private static class TradeMenu extends ChestMenu {
		private final TradeSession session;
		private final boolean isP1;

		public TradeMenu(int containerId, Inventory playerInv, TradeSession session, boolean isP1) {
			super(MenuType.GENERIC_9x6, containerId, playerInv, session.sharedContainer, 6);
			this.session = session;
			this.isP1 = isP1;
		}

		@Override
		public void clicked(int slotId, int button, ClickType clickType, Player player) {
			if (player instanceof ServerPlayer serverPlayer) {
				session.handleMenuClick(serverPlayer, isP1, slotId, clickType, this);
			}
			broadcastChanges();
		}

		@Override
		public ItemStack quickMoveStack(Player player, int index) {
			return ItemStack.EMPTY;
		}

		@Override
		public void removed(Player player) {
			super.removed(player);
			if (!session.closed) {
				session.cancel("Trade cancelled because a player closed the menu.");
			}
		}
	}
}
