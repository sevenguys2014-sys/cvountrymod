package com.countrymod;

import com.countrymod.item.CustomItems;
import com.countrymod.menu.CountryToolMenu;
import com.countrymod.menu.HorseSpeedMenu;
import com.countrymod.menu.VillageSelectMenu;
import com.countrymod.structure.WatchtowerBuilder;
import com.countrymod.trade.TradeCommands;
import com.countrymod.trade.TradeManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CountryMod implements ModInitializer {
	public static final String MOD_ID = "countrymod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing CountryMod (Server-Side Fabric 26.3)");

		// Register /trade commands
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				TradeCommands.register(dispatcher));

		// Send clickable "Trading" button on server join & clean up on disconnect
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.getPlayer();
			Component tradeButton = Component.literal(" [Trading] ")
					.withStyle(style -> style
							.withColor(ChatFormatting.GREEN)
							.withBold(true)
							.withClickEvent(new ClickEvent.RunCommand("/trade"))
							.withHoverEvent(new HoverEvent.ShowText(
									Component.literal("Click to open Trading and send trade requests!"))));

			player.sendSystemMessage(
					Component.literal("Welcome! Click ")
							.withStyle(ChatFormatting.GOLD)
							.append(tradeButton)
							.append(Component.literal("to trade with other players.").withStyle(ChatFormatting.YELLOW)));
		});

		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				TradeManager.handleDisconnect(handler.getPlayer()));

		// Handle right-clicking custom items
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
				return InteractionResult.PASS;
			}

			String customId = CustomItems.getCustomId(stack);
			if (customId.isEmpty()) {
				return InteractionResult.PASS;
			}

			switch (customId) {
				case CustomItems.ID_COUNTRY_TOOL -> {
					CountryToolMenu.open(serverPlayer);
					return InteractionResult.SUCCESS;
				}
				case CustomItems.ID_VILLAGER_SPAWN_THING -> {
					VillageSelectMenu.open(serverPlayer, hand);
					return InteractionResult.SUCCESS;
				}
				case CustomItems.ID_WATCHTOWER -> {
					WatchtowerBuilder.build(serverPlayer, hand);
					return InteractionResult.SUCCESS;
				}
				case CustomItems.ID_HORSE_SPAWNER -> {
					HorseSpeedMenu.open(serverPlayer, hand, CustomItems.hasJumpBoost(stack));
					return InteractionResult.SUCCESS;
				}
				default -> {
					return InteractionResult.PASS;
				}
			}
		});
	}
}
