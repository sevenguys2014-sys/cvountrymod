package com.countrymod.trade;

import com.countrymod.item.CustomItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.List;

public final class ItemValueCalculator {
	private static final String VALUE_PREFIX = "Trade Value: ";

	private ItemValueCalculator() {}

	public static int getValue(ItemStack stack) {
		if (stack.isEmpty()) return 0;

		String customId = CustomItems.getCustomId(stack);
		int base = switch (customId) {
			case CustomItems.ID_VILLAGER_SPAWN_THING -> 95;
			case CustomItems.ID_WATCHTOWER -> 75;
			case CustomItems.ID_HORSE_SPAWNER -> 70;
			case CustomItems.ID_COUNTRY_TOOL -> 65;
			default -> getBaseItemValue(stack.getItem());
		};

		// Enchantment bonus
		ItemEnchantments enchants = stack.get(DataComponents.ENCHANTMENTS);
		if (enchants != null && !enchants.isEmpty()) {
			int totalLevels = 0;
			for (var entry : enchants.entrySet()) {
				totalLevels += entry.getIntValue();
			}
			base += Math.min(30, totalLevels * 5);
		}

		// Stack size bonus (up to +15 for full stacks of stackable items)
		if (stack.getCount() > 1) {
			base += Math.min(15, (int) Math.round(Math.log(stack.getCount()) / Math.log(2) * 2.5));
		}

		return Math.max(0, Math.min(100, base));
	}

	private static int getBaseItemValue(Item item) {
		// 90 - 100: Endgame / Ultra Rare
		if (item == Items.DRAGON_EGG || item == Items.NETHER_STAR || item == Items.BEACON
				|| item == Items.ELYTRA || item == Items.HEAVY_CORE || item == Items.MACE) {
			return 98;
		}
		if (item == Items.NETHERITE_BLOCK) return 96;
		if (item == Items.ENCHANTED_GOLDEN_APPLE || item == Items.TRIDENT) return 92;
		if (item == Items.NETHERITE_INGOT || item == Items.NETHERITE_SWORD || item == Items.NETHERITE_PICKAXE
				|| item == Items.NETHERITE_AXE || item == Items.NETHERITE_CHESTPLATE
				|| item == Items.NETHERITE_HELMET || item == Items.NETHERITE_LEGGINGS || item == Items.NETHERITE_BOOTS) {
			return 88;
		}

		// 60 - 84: High Tier
		if (item == Items.DIAMOND_BLOCK || item == Items.TOTEM_OF_UNDYING || item == Items.ANCIENT_DEBRIS) return 82;
		if (item == Items.SHULKER_BOX || item == Items.NETHERITE_SCRAP || item == Items.END_CRYSTAL) return 76;
		if (item == Items.DIAMOND || item == Items.DIAMOND_SWORD || item == Items.DIAMOND_PICKAXE
				|| item == Items.DIAMOND_AXE || item == Items.DIAMOND_CHESTPLATE || item == Items.DIAMOND_HELMET
				|| item == Items.DIAMOND_LEGGINGS || item == Items.DIAMOND_BOOTS) {
			return 72;
		}
		if (item == Items.EMERALD_BLOCK || item == Items.GOLDEN_APPLE) return 65;

		// 30 - 59: Mid Tier
		if (item == Items.GOLD_BLOCK || item == Items.IRON_BLOCK || item == Items.BLAZE_ROD) return 52;
		if (item == Items.EMERALD || item == Items.ENDER_PEARL || item == Items.SADDLE
				|| item == Items.NAME_TAG || item == Items.EXPERIENCE_BOTTLE) {
			return 45;
		}
		if (item == Items.GOLD_INGOT || item == Items.IRON_INGOT || item == Items.REDSTONE_BLOCK
				|| item == Items.LAPIS_BLOCK || item == Items.POTION || item == Items.SPLASH_POTION) {
			return 35;
		}

		// 10 - 29: Basic Resources & Food
		if (item == Items.REDSTONE || item == Items.LAPIS_LAZULI || item == Items.COAL_BLOCK
				|| item == Items.OBSIDIAN || item == Items.COOKED_BEEF || item == Items.COOKED_PORKCHOP
				|| item == Items.GOLDEN_CARROT) {
			return 22;
		}
		if (item == Items.COAL || item == Items.COPPER_INGOT || item == Items.BREAD
				|| item == Items.LEATHER || item == Items.OAK_LOG || item == Items.SPRUCE_LOG
				|| item == Items.BIRCH_LOG || item == Items.ARROW) {
			return 14;
		}

		// 1 - 9: Common Blocks & Misc
		if (item == Items.DIRT || item == Items.GRAVEL || item == Items.SAND || item == Items.ROTTEN_FLESH) {
			return 2;
		}
		return 8;
	}

	public static ItemStack withTradeValueLore(ItemStack original) {
		if (original.isEmpty()) return ItemStack.EMPTY;
		ItemStack copy = stripTradeValueLore(original);
		int value = getValue(copy);

		ChatFormatting color = value >= 75 ? ChatFormatting.GOLD
				: value >= 40 ? ChatFormatting.GREEN
				: value >= 15 ? ChatFormatting.AQUA
				: ChatFormatting.GRAY;

		ItemLore existing = copy.get(DataComponents.LORE);
		List<Component> lines = existing != null ? new ArrayList<>(existing.lines()) : new ArrayList<>();
		lines.add(Component.literal(VALUE_PREFIX + value + "/100")
				.withStyle(s -> s.withColor(color).withBold(true).withItalic(false)));
		copy.set(DataComponents.LORE, new ItemLore(lines));
		return copy;
	}

	public static ItemStack stripTradeValueLore(ItemStack stack) {
		if (stack.isEmpty()) return ItemStack.EMPTY;
		ItemStack copy = stack.copy();
		ItemLore existing = copy.get(DataComponents.LORE);
		if (existing != null) {
			List<Component> filtered = new ArrayList<>();
			for (Component line : existing.lines()) {
				if (!line.getString().startsWith(VALUE_PREFIX)) {
					filtered.add(line);
				}
			}
			if (filtered.isEmpty()) {
				copy.remove(DataComponents.LORE);
			} else {
				copy.set(DataComponents.LORE, new ItemLore(filtered));
			}
		}
		return copy;
	}
}
