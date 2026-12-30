package usa.reticula.blocks.custom.smelting;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.CopperCanItem;
import usa.reticula.items.custom.forging.CastItem;
import usa.reticula.items.custom.forging.ForgePartItem;
import usa.reticula.items.custom.forging.ForgePartShape;

/**
 * The casting rules that aren't pour recipes (those are data: {@link CastingTableRecipe}, {@link CastingBasinRecipe}).
 * <ul>
 *   <li>What a table takes: casts, blank casts, buckets, empty copper cans, parts, ingots, nuggets and bottles to pour a metal cast around,
 *       and everything in {@link #POURED_OVER}: iron gear to pour steel over, food to dip in gold, dyes and iron bars to
 *       pour glass over.</li>
 *   <li>What a pour does to the item on the table ({@link #afterPour}): anything outside {@link #SURVIVES_POURING} is
 *       used up (sand casts, buckets, the part a metal cast was poured around); anything in it stays, losing one
 *       durability if it has any (iron casts and netherite parts never wear out).</li>
 *   <li>Pressing: click a part, ingot or nugget onto a blank cast on the table, then take it back with an empty hand
 *       to leave the matching sand cast.</li>
 * </ul>
 */
public final class Casts {
	public static final TagKey<Item> SURVIVES_POURING = TagKey.create(Registries.ITEM, Reticula.id("survives_pouring"));
	public static final TagKey<Item> POURED_OVER = TagKey.create(Registries.ITEM, Reticula.id("poured_over"));

	/** The shape a part, ingot, nugget or bottle presses into a blank cast, or a metal cast poured around it takes. */
	public static @Nullable ForgePartShape shapeOf(final ItemStack stack) {
		if (stack.getItem() instanceof final ForgePartItem part) {
			return part.shape();
		}
		if (stack.is(ConventionalItemTags.INGOTS)) {
			return ForgePartShape.INGOT;
		}
		if (stack.is(ConventionalItemTags.NUGGETS)) {
			return ForgePartShape.NUGGET;
		}
		if (stack.is(Items.GLASS_BOTTLE)) {
			return ForgePartShape.BOTTLE;
		}
		return null;
	}

	/**
	 * What pressing this into a blank cast shapes it into: any part, ingot or nugget, or a worn armor piece for its plate.
	 * Never an {@link ForgePartShape#ironCastOnly} head: those have no sand cast.
	 */
	public static @Nullable ForgePartShape pressShape(final ItemStack stack) {
		if (stack.is(ItemTags.HEAD_ARMOR)) {
			return ForgePartShape.HELMET_PLATE;
		}
		if (stack.is(ItemTags.CHEST_ARMOR)) {
			return ForgePartShape.CHESTPLATE_PLATE;
		}
		if (stack.is(ItemTags.LEG_ARMOR)) {
			return ForgePartShape.LEGGINGS_PLATE;
		}
		if (stack.is(ItemTags.FOOT_ARMOR)) {
			return ForgePartShape.BOOTS_PLATE;
		}
		final ForgePartShape shape = shapeOf(stack);
		return shape == null || shape.ironCastOnly() ? null : shape;
	}

	public static boolean isBlankCast(final ItemStack stack) {
		return stack.is(ReticulaItems.BLANK_SAND_CAST);
	}

	/** The cast a blank one becomes once {@code shape} has been pressed into it. */
	public static ItemStack imprint(final ItemStack blank, final ForgePartShape shape) {
		return new ItemStack(shape.sandCast());
	}

	/** Whether a casting table will take this item onto its surface. */
	public static boolean fitsTable(final ItemStack stack) {
		return stack.getItem() instanceof CastItem || isBlankCast(stack) || stack.is(Items.BUCKET) || isEmptyCan(stack) || stack.is(POURED_OVER) || shapeOf(stack) != null;
	}

	public static boolean isEmptyCan(final ItemStack stack) {
		return stack.is(ReticulaItems.COPPER_CAN) && CopperCanItem.fluid(stack).isBlank();
	}

	/** What is left on the table once a pour has cooled; empty if it was used up or wore out. */
	public static ItemStack afterPour(final ItemStack onTable) {
		if (!onTable.is(SURVIVES_POURING)) {
			return ItemStack.EMPTY;
		}
		if (onTable.isDamageableItem()) {
			final int damage = onTable.getDamageValue() + 1;
			if (damage >= onTable.getMaxDamage()) {
				return ItemStack.EMPTY;
			}
			onTable.setDamageValue(damage);
		}
		return onTable;
	}

	private Casts() {
	}
}
