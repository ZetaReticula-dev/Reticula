package usa.reticula.blocks.custom.workshop;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Repairable;

import usa.reticula.items.ReticulaItems;

/** What the crusher gets out of worn tools and armor: half their metal, and less of it the more worn they are. */
final class Scrap {
	private static final int NUGGETS_PER_INGOT = 9;

	private Scrap() {
	}

	/** Nuggets, or an empty stack if it isn't something made of iron, gold or steel. */
	static ItemStack of(final ItemStack stack) {
		final Item nugget = nugget(stack);
		final int ingots = nugget == null ? 0 : nugget == ReticulaItems.STEEL_NUGGET ? steel(stack) : ingots(stack);
		if (ingots == 0) {
			return ItemStack.EMPTY;
		}
		final double left = stack.isDamageableItem() ? 1.0 - (double) stack.getDamageValue() / stack.getMaxDamage() : 1.0;
		return new ItemStack(nugget, Math.max(1, (int) (ingots * NUGGETS_PER_INGOT / 2.0 * left)));
	}

	/** Goes by what repairs it, because that's what it's made of. */
	private static @Nullable Item nugget(final ItemStack stack) {
		final Repairable repairable = stack.get(DataComponents.REPAIRABLE);
		if (repairable == null) {
			return null;
		}
		if (repairable.isValidRepairItem(new ItemStack(ReticulaItems.STEEL_INGOT))) {
			return ReticulaItems.STEEL_NUGGET;
		}
		if (repairable.isValidRepairItem(new ItemStack(Items.IRON_INGOT))) {
			return Items.IRON_NUGGET;
		}
		return repairable.isValidRepairItem(new ItemStack(Items.GOLD_INGOT)) ? Items.GOLD_NUGGET : null;
	}

	/**
	 * Steel can be poured over an iron tool, which takes far less of it than casting one. Counting any more than that would turn iron into steel.
	 */
	private static int steel(final ItemStack stack) {
		final int ingots = ingots(stack);
		return stack.is(ItemTags.CHEST_ARMOR) ? 4
				: stack.is(ItemTags.LEG_ARMOR) ? 3
				: stack.is(ItemTags.HEAD_ARMOR) || stack.is(ItemTags.FOOT_ARMOR) || ingots == 6 ? 2
				: Math.min(1, ingots);
	}

	/** How many ingots went into it. 0 for anything that isn't a tool or a piece of armor. */
	private static int ingots(final ItemStack stack) {
		// Espresso Flavored's own tools come first, because they're in the tags of the vanilla ones they work like.
		final String name = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		if (name.endsWith("_hammer") || name.endsWith("_dolabra")) {
			return 6;
		}
		if (name.endsWith("_knife")) {
			return 1;
		}
		return stack.is(ItemTags.CHEST_ARMOR) ? 8
				: stack.is(ItemTags.LEG_ARMOR) ? 7
				: stack.is(ItemTags.HEAD_ARMOR) ? 5
				: stack.is(ItemTags.FOOT_ARMOR) ? 4
				: stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES) ? 3
				: stack.is(ItemTags.HOES) || stack.is(ItemTags.SWORDS) ? 2
				: stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.SPEARS) ? 1
				: 0;
	}
}
