package com.countrymod.trade;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

public final class TradeCommands {
	private TradeCommands() {}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("trade")
				.executes(ctx -> {
					ServerPlayer player = ctx.getSource().getPlayerOrException();
					TradePlayersMenu.open(player);
					return 1;
				})
				.then(Commands.literal("request")
						.then(Commands.argument("target", EntityArgument.player())
								.executes(ctx -> {
									ServerPlayer sender = ctx.getSource().getPlayerOrException();
									ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
									TradeManager.sendRequest(sender, target);
									return 1;
								})))
				.then(Commands.literal("accept")
						.then(Commands.argument("sender", StringArgumentType.word())
								.executes(ctx -> {
									ServerPlayer target = ctx.getSource().getPlayerOrException();
									String senderName = StringArgumentType.getString(ctx, "sender");
									TradeManager.acceptRequest(target, senderName);
									return 1;
								})))
				.then(Commands.literal("decline")
						.then(Commands.argument("sender", StringArgumentType.word())
								.executes(ctx -> {
									ServerPlayer target = ctx.getSource().getPlayerOrException();
									String senderName = StringArgumentType.getString(ctx, "sender");
									TradeManager.declineRequest(target, senderName);
									return 1;
								})))
				.then(Commands.argument("target", EntityArgument.player())
						.executes(ctx -> {
							ServerPlayer sender = ctx.getSource().getPlayerOrException();
							ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
							TradeManager.sendRequest(sender, target);
							return 1;
						}))
		);
	}
}
