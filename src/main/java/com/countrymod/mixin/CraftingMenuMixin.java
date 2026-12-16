package com.countrymod.mixin;

import com.countrymod.item.CustomItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CraftingMenu.class)
public class CraftingMenuMixin {
	@Inject(method = "slotChangedCraftingGrid", at = @At("TAIL"))
	private static void countrymod$validateHorsePotions(
			AbstractContainerMenu menu,
			ServerLevel level,
			Player player,
			CraftingContainer craftSlots,
			ResultContainer resultSlots,
			RecipeHolder<CraftingRecipe> recipeHolder,
			CallbackInfo ci
	) {
		ItemStack result = resultSlots.getItem(0);
		if (!CustomItems.isCustomItem(result, CustomItems.ID_HORSE_SPAWNER)) {
			return;
		}

		boolean hasSpeedPotion = false;
		boolean hasJumpPotion = false;
		boolean hasInvalidPotion = false;

		for (int i = 0; i < craftSlots.getContainerSize(); i++) {
			ItemStack slot = craftSlots.getItem(i);
			if (slot.is(Items.POTION)) {
				PotionContents contents = slot.get(DataComponents.POTION_CONTENTS);
				if (contents != null) {
					if (contents.is(Potions.SWIFTNESS) || contents.is(Potions.LONG_SWIFTNESS) || contents.is(Potions.STRONG_SWIFTNESS)) {
						hasSpeedPotion = true;
					} else if (contents.is(Potions.LEAPING) || contents.is(Potions.LONG_LEAPING) || contents.is(Potions.STRONG_LEAPING)) {
						hasJumpPotion = true;
					} else {
						hasInvalidPotion = true;
					}
				} else {
					hasInvalidPotion = true;
				}
			}
		}

		if (!hasSpeedPotion || hasInvalidPotion) {
			resultSlots.setItem(0, ItemStack.EMPTY);
		} else {
			resultSlots.setItem(0, CustomItems.createHorseSpawner(hasJumpPotion));
		}
	}
}
