package com.countrymod.trade;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TradeManager {
	// target UUID -> sender UUID
	private static final Map<UUID, UUID> PENDING_REQUESTS = new HashMap<>();
	// player UUID -> active TradeSession
	private static final Map<UUID, TradeSession> ACTIVE_SESSIONS = new HashMap<>();

	private TradeManager() {}

	public static void sendRequest(ServerPlayer sender, ServerPlayer target) {
		if (sender.getUUID().equals(target.getUUID())) {
			sender.sendSystemMessage(Component.literal("You cannot trade with yourself!").withStyle(ChatFormatting.RED));
			return;
		}
		if (ACTIVE_SESSIONS.containsKey(sender.getUUID())) {
			sender.sendSystemMessage(Component.literal("You are already in an active trade!").withStyle(ChatFormatting.RED));
			return;
		}
		if (ACTIVE_SESSIONS.containsKey(target.getUUID())) {
			sender.sendSystemMessage(Component.literal(target.getName().getString() + " is currently in another trade.").withStyle(ChatFormatting.RED));
			return;
		}

		PENDING_REQUESTS.put(target.getUUID(), sender.getUUID());
		sender.sendSystemMessage(Component.literal("Trade request sent to " + target.getName().getString() + "!")
				.withStyle(ChatFormatting.GREEN));

		String senderName = sender.getName().getString();
		Component acceptBtn = Component.literal(" [Accept] ")
				.withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true)
						.withClickEvent(new ClickEvent.RunCommand("/trade accept " + senderName))
						.withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to accept trade with " + senderName))));
		Component declineBtn = Component.literal(" [Decline] ")
				.withStyle(s -> s.withColor(ChatFormatting.RED).withBold(true)
						.withClickEvent(new ClickEvent.RunCommand("/trade decline " + senderName))
						.withHoverEvent(new HoverEvent.ShowText(Component.literal("Click to decline trade"))));

		target.sendSystemMessage(
				Component.literal(senderName + " wants to trade with you! ")
						.withStyle(ChatFormatting.GOLD)
						.append(acceptBtn)
						.append(declineBtn));
	}

	public static void acceptRequest(ServerPlayer target, String senderName) {
		UUID expectedSenderId = PENDING_REQUESTS.get(target.getUUID());
		if (expectedSenderId == null) {
			target.sendSystemMessage(Component.literal("You have no pending trade request.").withStyle(ChatFormatting.RED));
			return;
		}

		MinecraftServer server = target.level().getServer();
		if (server == null) return;
		ServerPlayer sender = server.getPlayerList().getPlayer(senderName);
		if (sender == null || !sender.getUUID().equals(expectedSenderId)) {
			target.sendSystemMessage(Component.literal("That player is no longer available or did not send the request.").withStyle(ChatFormatting.RED));
			return;
		}

		if (ACTIVE_SESSIONS.containsKey(sender.getUUID()) || ACTIVE_SESSIONS.containsKey(target.getUUID())) {
			target.sendSystemMessage(Component.literal("One of you is already in a trade!").withStyle(ChatFormatting.RED));
			return;
		}

		PENDING_REQUESTS.remove(target.getUUID());
		TradeSession session = new TradeSession(sender, target);
		ACTIVE_SESSIONS.put(sender.getUUID(), session);
		ACTIVE_SESSIONS.put(target.getUUID(), session);
		session.open();
	}

	public static void declineRequest(ServerPlayer target, String senderName) {
		UUID senderId = PENDING_REQUESTS.remove(target.getUUID());
		if (senderId == null) {
			target.sendSystemMessage(Component.literal("You have no pending trade request.").withStyle(ChatFormatting.RED));
			return;
		}

		target.sendSystemMessage(Component.literal("Declined trade request.").withStyle(ChatFormatting.YELLOW));
		MinecraftServer server = target.level().getServer();
		if (server != null) {
			ServerPlayer sender = server.getPlayerList().getPlayer(senderId);
			if (sender != null) {
				sender.sendSystemMessage(Component.literal(target.getName().getString() + " declined your trade request.")
						.withStyle(ChatFormatting.RED));
			}
		}
	}

	public static void endSession(TradeSession session) {
		ACTIVE_SESSIONS.remove(session.getPlayer1().getUUID());
		ACTIVE_SESSIONS.remove(session.getPlayer2().getUUID());
	}

	public static void handleDisconnect(ServerPlayer player) {
		PENDING_REQUESTS.remove(player.getUUID());
		TradeSession session = ACTIVE_SESSIONS.remove(player.getUUID());
		if (session != null) {
			session.cancel("Trade cancelled because " + player.getName().getString() + " disconnected.");
		}
	}
}
