package usa.reticula.items.custom.forging;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.items.ReticulaItems;

/**
 * The shapes metal is cast in. Clay at the tool bench takes the
 * eight tool part shapes, {@link #INGOT}, {@link #NUGGET} and {@link #BOTTLE} (for molten glass) - those three exist only as molds and have no part item - and the
 * four armor shapes, whose clay molds can also be pressed from a worn armor piece into clay on a casting table.
 * {@link #HAMMER_HEAD} and {@link #DOLABRA_HEAD} have no clay mold ({@link #noClayMold}): the first head of each is put
 * together from two heads at the tool bench (see {@code AssemblyTool}), then copied in a fireclay or netherite scrap mold.
 * Their cost (6 ingots) is the two heads they replace.
 * The four armor shapes are metal only, one item per metal like the metal tool heads ({@code iron_helm},
 * {@code iron_chest_plating}, {@code iron_greaves}, {@code iron_sabatons}): no stone version, since there is no stone armor. {@code materialCost} mirrors how many units the matching vanilla recipe uses (pickaxe head = 3,
 * chestplate = 8, ...); the sword is split into a blade and a guard (guard and pommel) at 1 each, vanilla's 2 in all; the spear head is vanilla's 1, and so is our knife blade. Item lookups are methods rather than constructor fields because the enum is loaded before
 * {@link ReticulaItems} finishes registering. Enum order is the order of the bench's mold buttons.
 */
public enum ForgePartShape {
	PICKAXE_HEAD(0, "pickaxe_head", 3),
	AXE_HEAD(1, "axe_head", 3),
	SHOVEL_HEAD(2, "shovel_head", 1),
	HOE_HEAD(3, "hoe_head", 2),
	SWORD_BLADE(4, "sword_blade", 1),
	SWORD_GUARD(5, "sword_guard", 1),
	SPEAR_HEAD(6, "spear_head", 1),
	HELMET_PLATE(7, "helmet_plate", 5),
	CHESTPLATE_PLATE(8, "chestplate_plate", 8),
	LEGGINGS_PLATE(9, "leggings_plate", 7),
	BOOTS_PLATE(10, "boots_plate", 4),
	INGOT(11, "ingot", 1),
	NUGGET(12, "nugget", 0),
	HAMMER_HEAD(13, "hammer_head", 6),
	DOLABRA_HEAD(14, "dolabra_head", 6),
	KNIFE_BLADE(15, "knife_blade", 1),
	BOTTLE(16, "bottle", 1);

	private final int id;
	private final String name;
	private final int materialCost;

	ForgePartShape(final int id, final String name, final int materialCost) {
		this.id = id;
		this.name = name;
		this.materialCost = materialCost;
	}

	public int id() {
		return this.id;
	}

	/** The start of this shape's mold ids ({@code pickaxe_head_clay_mold}). */
	public String serializedName() {
		return this.name;
	}

	public int materialCost() {
		return this.materialCost;
	}

	public Component displayName() {
		return Component.translatable("forge_shape.reticula." + this.name);
	}

	/** Millibuckets of molten metal a mold of this shape takes. */
	public int castAmount() {
		return this == NUGGET ? MoltenMetal.NUGGET : this.materialCost * MoltenMetal.INGOT;
	}

	/** Whether clay can't take this shape: its mold starts at fireclay, which needs a real head to copy. */
	public boolean noClayMold() {
		return this == HAMMER_HEAD || this == DOLABRA_HEAD;
	}

	public boolean isArmorPlate() {
		return this == HELMET_PLATE || this == CHESTPLATE_PLATE || this == LEGGINGS_PLATE || this == BOOTS_PLATE;
	}

	/** What the tool bench's mold list shows: the thing the mold makes, in iron. */
	public ItemStack icon() {
		return switch (this) {
			case INGOT -> new ItemStack(Items.IRON_INGOT);
			case NUGGET -> new ItemStack(Items.IRON_NUGGET);
			case BOTTLE -> new ItemStack(Items.GLASS_BOTTLE);
			case HAMMER_HEAD -> new ItemStack(ReticulaItems.IRON_HAMMER_HEAD);
			case DOLABRA_HEAD -> new ItemStack(ReticulaItems.IRON_DOLABRA_HEAD);
			case HELMET_PLATE -> new ItemStack(ReticulaItems.IRON_HELM);
			case CHESTPLATE_PLATE -> new ItemStack(ReticulaItems.IRON_CHEST_PLATING);
			case LEGGINGS_PLATE -> new ItemStack(ReticulaItems.IRON_GREAVES);
			case BOOTS_PLATE -> new ItemStack(ReticulaItems.IRON_SABATONS);
			case PICKAXE_HEAD -> new ItemStack(ReticulaItems.IRON_PICKAXE_HEAD);
			case AXE_HEAD -> new ItemStack(ReticulaItems.IRON_AXE_HEAD);
			case SHOVEL_HEAD -> new ItemStack(ReticulaItems.IRON_SHOVEL_HEAD);
			case HOE_HEAD -> new ItemStack(ReticulaItems.IRON_HOE_HEAD);
			case SWORD_BLADE -> new ItemStack(ReticulaItems.IRON_SWORD_BLADE);
			case SWORD_GUARD -> new ItemStack(ReticulaItems.IRON_SWORD_GUARD);
			case SPEAR_HEAD -> new ItemStack(ReticulaItems.IRON_SPEAR_HEAD);
			case KNIFE_BLADE -> new ItemStack(ReticulaItems.IRON_KNIFE_BLADE);
		};
	}

	/** Null for the {@link #noClayMold} shapes. */
	public @Nullable Item clayMold() {
		return switch (this) {
			case PICKAXE_HEAD -> ReticulaItems.PICKAXE_HEAD_CLAY_MOLD;
			case AXE_HEAD -> ReticulaItems.AXE_HEAD_CLAY_MOLD;
			case SHOVEL_HEAD -> ReticulaItems.SHOVEL_HEAD_CLAY_MOLD;
			case HOE_HEAD -> ReticulaItems.HOE_HEAD_CLAY_MOLD;
			case SWORD_BLADE -> ReticulaItems.SWORD_BLADE_CLAY_MOLD;
			case SWORD_GUARD -> ReticulaItems.SWORD_GUARD_CLAY_MOLD;
			case SPEAR_HEAD -> ReticulaItems.SPEAR_HEAD_CLAY_MOLD;
			case KNIFE_BLADE -> ReticulaItems.KNIFE_BLADE_CLAY_MOLD;
			case HELMET_PLATE -> ReticulaItems.HELMET_PLATE_CLAY_MOLD;
			case CHESTPLATE_PLATE -> ReticulaItems.CHESTPLATE_PLATE_CLAY_MOLD;
			case LEGGINGS_PLATE -> ReticulaItems.LEGGINGS_PLATE_CLAY_MOLD;
			case BOOTS_PLATE -> ReticulaItems.BOOTS_PLATE_CLAY_MOLD;
			case INGOT -> ReticulaItems.INGOT_CLAY_MOLD;
			case NUGGET -> ReticulaItems.NUGGET_CLAY_MOLD;
			case BOTTLE -> ReticulaItems.BOTTLE_CLAY_MOLD;
			case HAMMER_HEAD, DOLABRA_HEAD -> null;
		};
	}

	public Item fireclayMold() {
		return switch (this) {
			case PICKAXE_HEAD -> ReticulaItems.PICKAXE_HEAD_FIRECLAY_MOLD;
			case AXE_HEAD -> ReticulaItems.AXE_HEAD_FIRECLAY_MOLD;
			case SHOVEL_HEAD -> ReticulaItems.SHOVEL_HEAD_FIRECLAY_MOLD;
			case HOE_HEAD -> ReticulaItems.HOE_HEAD_FIRECLAY_MOLD;
			case SWORD_BLADE -> ReticulaItems.SWORD_BLADE_FIRECLAY_MOLD;
			case SWORD_GUARD -> ReticulaItems.SWORD_GUARD_FIRECLAY_MOLD;
			case SPEAR_HEAD -> ReticulaItems.SPEAR_HEAD_FIRECLAY_MOLD;
			case KNIFE_BLADE -> ReticulaItems.KNIFE_BLADE_FIRECLAY_MOLD;
			case HELMET_PLATE -> ReticulaItems.HELMET_PLATE_FIRECLAY_MOLD;
			case CHESTPLATE_PLATE -> ReticulaItems.CHESTPLATE_PLATE_FIRECLAY_MOLD;
			case LEGGINGS_PLATE -> ReticulaItems.LEGGINGS_PLATE_FIRECLAY_MOLD;
			case BOOTS_PLATE -> ReticulaItems.BOOTS_PLATE_FIRECLAY_MOLD;
			case INGOT -> ReticulaItems.INGOT_FIRECLAY_MOLD;
			case NUGGET -> ReticulaItems.NUGGET_FIRECLAY_MOLD;
			case BOTTLE -> ReticulaItems.BOTTLE_FIRECLAY_MOLD;
			case HAMMER_HEAD -> ReticulaItems.HAMMER_HEAD_FIRECLAY_MOLD;
			case DOLABRA_HEAD -> ReticulaItems.DOLABRA_HEAD_FIRECLAY_MOLD;
		};
	}

	public Item netheriteScrapMold() {
		return switch (this) {
			case PICKAXE_HEAD -> ReticulaItems.PICKAXE_HEAD_NETHERITE_SCRAP_MOLD;
			case AXE_HEAD -> ReticulaItems.AXE_HEAD_NETHERITE_SCRAP_MOLD;
			case SHOVEL_HEAD -> ReticulaItems.SHOVEL_HEAD_NETHERITE_SCRAP_MOLD;
			case HOE_HEAD -> ReticulaItems.HOE_HEAD_NETHERITE_SCRAP_MOLD;
			case SWORD_BLADE -> ReticulaItems.SWORD_BLADE_NETHERITE_SCRAP_MOLD;
			case SWORD_GUARD -> ReticulaItems.SWORD_GUARD_NETHERITE_SCRAP_MOLD;
			case SPEAR_HEAD -> ReticulaItems.SPEAR_HEAD_NETHERITE_SCRAP_MOLD;
			case KNIFE_BLADE -> ReticulaItems.KNIFE_BLADE_NETHERITE_SCRAP_MOLD;
			case HELMET_PLATE -> ReticulaItems.HELMET_PLATE_NETHERITE_SCRAP_MOLD;
			case CHESTPLATE_PLATE -> ReticulaItems.CHESTPLATE_PLATE_NETHERITE_SCRAP_MOLD;
			case LEGGINGS_PLATE -> ReticulaItems.LEGGINGS_PLATE_NETHERITE_SCRAP_MOLD;
			case BOOTS_PLATE -> ReticulaItems.BOOTS_PLATE_NETHERITE_SCRAP_MOLD;
			case INGOT -> ReticulaItems.INGOT_NETHERITE_SCRAP_MOLD;
			case NUGGET -> ReticulaItems.NUGGET_NETHERITE_SCRAP_MOLD;
			case BOTTLE -> ReticulaItems.BOTTLE_NETHERITE_SCRAP_MOLD;
			case HAMMER_HEAD -> ReticulaItems.HAMMER_HEAD_NETHERITE_SCRAP_MOLD;
			case DOLABRA_HEAD -> ReticulaItems.DOLABRA_HEAD_NETHERITE_SCRAP_MOLD;
		};
	}

	public static @Nullable ForgePartShape byId(final int id) {
		final ForgePartShape[] values = values();
		return id >= 0 && id < values.length ? values[id] : null;
	}
}
