package com.countrymod.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

public final class CustomItems {
	public static final String TAG_ITEM_ID = "countrymod_item";
	public static final String TAG_JUMP_BOOST = "has_jump_boost";

	public static final String ID_COUNTRY_TOOL = "country_tool";
	public static final String ID_VILLAGER_SPAWN_THING = "villager_spawn_thing";
	public static final String ID_WATCHTOWER = "watchtower";
	public static final String ID_HORSE_SPAWNER = "horse_spawner";

	private CustomItems() {}

	public static String getCustomId(ItemStack stack) {
		if (stack.isEmpty()) return "";
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) return "";
		return data.copyTag().getString(TAG_ITEM_ID).orElse("");
	}

	public static boolean isCustomItem(ItemStack stack, String id) {
		return id.equals(getCustomId(stack));
	}

	public static boolean hasJumpBoost(ItemStack stack) {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null) return false;
		return data.copyTag().getBoolean(TAG_JUMP_BOOST).orElse(false);
	}

	public static ItemStack createCountryTool() {
		ItemStack stack = new ItemStack(Items.COMPASS);
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_ITEM_ID, ID_COUNTRY_TOOL);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		stack.set(DataComponents.CUSTOM_NAME,
				Component.literal("Country Tool").withStyle(s -> s.withColor(ChatFormatting.GOLD).withBold(true).withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Right-click to open Country Builder").withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)),
				Component.literal("Craft Villager Spawn Thing & Watchtower").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withItalic(false))
		)));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return stack;
	}

	public static ItemStack createVillagerSpawnThing() {
		ItemStack stack = new ItemStack(Items.EMERALD);
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_ITEM_ID, ID_VILLAGER_SPAWN_THING);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		stack.set(DataComponents.CUSTOM_NAME,
				Component.literal("Villager Spawn Thing").withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true).withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Right-click to choose a Village type!").withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)),
				Component.literal("Spawns Plains, Desert, Taiga, Savanna, or Snowy").withStyle(s -> s.withColor(ChatFormatting.AQUA).withItalic(false))
		)));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return stack;
	}

	public static ItemStack createWatchtower() {
		ItemStack stack = new ItemStack(Items.SPYGLASS);
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_ITEM_ID, ID_WATCHTOWER);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		stack.set(DataComponents.CUSTOM_NAME,
				Component.literal("Watchtower").withStyle(s -> s.withColor(ChatFormatting.AQUA).withBold(true).withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Right-click to build a Cobblestone Watchtower").withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false))
		)));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return stack;
	}

	public static ItemStack createHorseSpawner(boolean jumpBoost) {
		ItemStack stack = new ItemStack(Items.SADDLE);
		CompoundTag tag = new CompoundTag();
		tag.putString(TAG_ITEM_ID, ID_HORSE_SPAWNER);
		tag.putBoolean(TAG_JUMP_BOOST, jumpBoost);
		stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		stack.set(DataComponents.CUSTOM_NAME,
				Component.literal("Custom Horse Spawner").withStyle(s -> s.withColor(ChatFormatting.LIGHT_PURPLE).withBold(true).withItalic(false)));
		stack.set(DataComponents.LORE, new ItemLore(List.of(
				Component.literal("Right-click to choose your horse's speed!").withStyle(s -> s.withColor(ChatFormatting.GRAY).withItalic(false)),
				jumpBoost
						? Component.literal("Jump Height: HIGH (Jump Boost Potion)").withStyle(s -> s.withColor(ChatFormatting.GREEN).withItalic(false))
						: Component.literal("Jump Height: LOW (No Jump Boost Potion)").withStyle(s -> s.withColor(ChatFormatting.RED).withItalic(false))
		)));
		stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		return stack;
	}

	public static int countItem(Inventory inv, Item target) {
		int total = 0;
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty() && s.is(target) && getCustomId(s).isEmpty()) {
				total += s.getCount();
			}
		}
		return total;
	}

	public static boolean consumeItems(Inventory inv, Item target, int amount) {
		if (countItem(inv, target) < amount) return false;
		int remaining = amount;
		for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty() && s.is(target) && getCustomId(s).isEmpty()) {
				int take = Math.min(remaining, s.getCount());
				s.shrink(take);
				if (s.isEmpty()) {
					inv.setItem(i, ItemStack.EMPTY);
				}
				remaining -= take;
			}
		}
		return true;
	}
}
