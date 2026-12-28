package usa.reticula.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import usa.reticula.recipes.RecipeLocks;

/**
 * Extends {@code CraftingMenu.slotChangedCraftingGrid}, the one method both the crafting table and the 2x2 inventory
 * grid use to turn a matched recipe into a result, so a locked recipe (see {@link RecipeLocks}) yields no result until
 * the player has unlocked it. Vanilla only has a global {@code limited_crafting} rule at this exact spot; this wraps the
 * same {@code setRecipeUsed} call and applies the lock per recipe. A mixin is needed because nothing in the data
 * layer can refuse a recipe for one player: {@code Recipe.matches} never sees who is crafting.
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingMenuLockedRecipesMixin {
	@WrapOperation(
			method = "slotChangedCraftingGrid",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)Z"))
	private static boolean reticula$refuseLockedRecipes(final ResultContainer resultSlots, final ServerPlayer player,
			final RecipeHolder<?> recipe, final Operation<Boolean> original, @Local final CraftingInput input) {
		return !RecipeLocks.isLockedFor(player, recipe, input) && original.call(resultSlots, player, recipe);
	}
}
