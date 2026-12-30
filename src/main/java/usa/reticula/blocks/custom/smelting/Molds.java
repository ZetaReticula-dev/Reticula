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
import usa.reticula.items.custom.forging.MoldItem;
import usa.reticula.items.custom.forging.ForgePartItem;
import usa.reticula.items.custom.forging.ForgePartShape;

/**
 * The casting rules that aren't pour recipes (those are data: {@link CastingTableRecipe}, {@link CastingBasinRecipe}).
 * <ul>
 *   <li>What a table takes: molds, clay, buckets, empty copper cans, parts, ingots, nuggets and bottles to pour a netherite scrap mold around,
 *       and everything in {@link #POURED_OVER}: iron gear to pour steel over, food to dip in gold, dyes and iron bars to
 *       pour glass over.</li>
 *   <li>What a pour does to the item on the table ({@link #afterPour}): anything outside {@link #SURVIVES_POURING} is
 *       used up (clay molds, buckets, the part a netherite scrap mold was poured around); anything in it stays, losing one
 *       durability if it has any (fireclay molds; netherite scrap molds and netherite parts never wear out).</li>
 *   <li>Pressing: click a part, ingot or nugget onto clay on the table, then take it back with an empty hand
 *       to leave the matching clay mold.</li>
 * </ul>
 */
public final class Molds {
	public static final TagKey<Item> SURVIVES_POURING = TagKey.create(Registries.ITEM, Reticula.id("survives_pouring"));
	public static final TagKey<Item> POURED_OVER = TagKey.create(Registries.ITEM, Reticula.id("poured_over"));

	/** The shape a part, ingot, nugget or bottle presses into clay, or a netherite scrap mold poured around it takes. */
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

	/** What a mold copied from this makes: any part, ingot, nugget or bottle, or a worn armor piece for its plate. */
	public static @Nullable ForgePartShape patternShape(final ItemStack stack) {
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
		return shapeOf(stack);
	}

	/** What pressing this into clay shapes it into: its {@link #patternShape}, unless clay can't take it ({@link ForgePartShape#noClayMold}). */
	public static @Nullable ForgePartShape pressShape(final ItemStack stack) {
		final ForgePartShape shape = patternShape(stack);
		return shape == null || shape.noClayMold() ? null : shape;
	}

	/** Clay is the blank every clay mold is made from, here and at the tool bench. */
	public static boolean isClay(final ItemStack stack) {
		return stack.is(Items.CLAY_BALL);
	}

	/** The mold clay becomes once it has {@code shape}. */
	public static ItemStack imprint(final ForgePartShape shape) {
		return new ItemStack(shape.clayMold());
	}

	/** The tool bench's other blank: makes the two-use mold, but only with a part to copy. */
	public static boolean isFireclay(final ItemStack stack) {
		return stack.is(ReticulaItems.FIRECLAY_BRICK);
	}

	/** The mold of {@code shape} the tool bench makes: clay takes any shape on its own, fireclay copies {@code pattern}. */
	public static ItemStack shaped(final ItemStack blank, final ItemStack pattern, final ForgePartShape shape) {
		if (isClay(blank) && !shape.noClayMold()) {
			return imprint(shape);
		}
		return isFireclay(blank) && patternShape(pattern) == shape ? new ItemStack(shape.fireclayMold()) : ItemStack.EMPTY;
	}

	/** Whether a casting table will take this item onto its surface. */
	public static boolean fitsTable(final ItemStack stack) {
		return stack.getItem() instanceof MoldItem || isClay(stack) || stack.is(Items.BUCKET) || isEmptyCan(stack) || stack.is(POURED_OVER) || shapeOf(stack) != null;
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

	private Molds() {
	}
}
