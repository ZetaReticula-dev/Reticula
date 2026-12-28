package usa.reticula.items.custom.forging;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.items.ReticulaItems;

/**
 * The tool bench's shapes, like the patterns of Tinkers' Construct's part builder. A blank sand cast at the bench takes the
 * eight tool part shapes, {@link #INGOT}, {@link #NUGGET} and {@link #BOTTLE} (for molten glass) - those three exist only as casts and have no part item - and the
 * four armor shapes, whose sand casts can also be pressed from a worn armor piece into a blank cast on a casting table.
 * {@link #HAMMER_HEAD} and {@link #DOLABRA_HEAD} are iron-cast only ({@link #ironCastOnly}): the bench never offers them,
 * there is no sand cast; the first head of each is put
 * together from two heads at the assembly anvil (see {@code AssemblyTool}), then an iron cast is poured around it. This
 * keeps both tools out of reach until the player can pour iron, and their cost (6 ingots) is the two heads they replace.
 * The four armor shapes are metal only, one item per metal like the metal tool heads ({@code iron_helm},
 * {@code iron_chest_plating}, {@code iron_greaves}, {@code iron_sabatons}): no stone version, since there is no stone armor. Enum order is the order of the bench's shape buttons, and {@code id} doubles as the
 * menu button id. {@code materialCost} mirrors how many units the matching vanilla recipe uses (pickaxe head = 3,
 * chestplate = 8, ...); the sword is split into a blade and a guard (guard and pommel) at 1 each, vanilla's 2 in all; the spear head is vanilla's 1, and so is our knife blade. Item lookups are methods rather than constructor fields because the enum is loaded before
 * {@link ReticulaItems} finishes registering.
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

	public int materialCost() {
		return this.materialCost;
	}

	public Component displayName() {
		return Component.translatable("forge_shape.reticula." + this.name);
	}

	/** Millibuckets of molten metal a cast of this shape takes. */
	public int castAmount() {
		return this == NUGGET ? MoltenMetal.NUGGET : this.materialCost * MoltenMetal.INGOT;
	}

	/** Whether only an iron cast takes this shape: no sand cast, and the tool bench never makes it. */
	public boolean ironCastOnly() {
		return this == HAMMER_HEAD || this == DOLABRA_HEAD;
	}

	public boolean isArmorPlate() {
		return this == HELMET_PLATE || this == CHESTPLATE_PLATE || this == LEGGINGS_PLATE || this == BOOTS_PLATE;
	}

	/** What the tool bench's shape button shows. */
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


	/** Null for the {@link #ironCastOnly} shapes. */
	public @Nullable Item sandCast() {
		return switch (this) {
			case PICKAXE_HEAD -> ReticulaItems.PICKAXE_HEAD_SAND_CAST;
			case AXE_HEAD -> ReticulaItems.AXE_HEAD_SAND_CAST;
			case SHOVEL_HEAD -> ReticulaItems.SHOVEL_HEAD_SAND_CAST;
			case HOE_HEAD -> ReticulaItems.HOE_HEAD_SAND_CAST;
			case SWORD_BLADE -> ReticulaItems.SWORD_BLADE_SAND_CAST;
			case SWORD_GUARD -> ReticulaItems.SWORD_GUARD_SAND_CAST;
			case SPEAR_HEAD -> ReticulaItems.SPEAR_HEAD_SAND_CAST;
			case KNIFE_BLADE -> ReticulaItems.KNIFE_BLADE_SAND_CAST;
			case HELMET_PLATE -> ReticulaItems.HELMET_PLATE_SAND_CAST;
			case CHESTPLATE_PLATE -> ReticulaItems.CHESTPLATE_PLATE_SAND_CAST;
			case LEGGINGS_PLATE -> ReticulaItems.LEGGINGS_PLATE_SAND_CAST;
			case BOOTS_PLATE -> ReticulaItems.BOOTS_PLATE_SAND_CAST;
			case INGOT -> ReticulaItems.INGOT_SAND_CAST;
			case NUGGET -> ReticulaItems.NUGGET_SAND_CAST;
			case BOTTLE -> ReticulaItems.BOTTLE_SAND_CAST;
			case HAMMER_HEAD, DOLABRA_HEAD -> null;
		};
	}


	public Item ironCast() {
		return switch (this) {
			case PICKAXE_HEAD -> ReticulaItems.PICKAXE_HEAD_IRON_CAST;
			case AXE_HEAD -> ReticulaItems.AXE_HEAD_IRON_CAST;
			case SHOVEL_HEAD -> ReticulaItems.SHOVEL_HEAD_IRON_CAST;
			case HOE_HEAD -> ReticulaItems.HOE_HEAD_IRON_CAST;
			case SWORD_BLADE -> ReticulaItems.SWORD_BLADE_IRON_CAST;
			case SWORD_GUARD -> ReticulaItems.SWORD_GUARD_IRON_CAST;
			case SPEAR_HEAD -> ReticulaItems.SPEAR_HEAD_IRON_CAST;
			case KNIFE_BLADE -> ReticulaItems.KNIFE_BLADE_IRON_CAST;
			case HELMET_PLATE -> ReticulaItems.HELMET_PLATE_IRON_CAST;
			case CHESTPLATE_PLATE -> ReticulaItems.CHESTPLATE_PLATE_IRON_CAST;
			case LEGGINGS_PLATE -> ReticulaItems.LEGGINGS_PLATE_IRON_CAST;
			case BOOTS_PLATE -> ReticulaItems.BOOTS_PLATE_IRON_CAST;
			case INGOT -> ReticulaItems.INGOT_IRON_CAST;
			case NUGGET -> ReticulaItems.NUGGET_IRON_CAST;
			case BOTTLE -> ReticulaItems.BOTTLE_IRON_CAST;
			case HAMMER_HEAD -> ReticulaItems.HAMMER_HEAD_IRON_CAST;
			case DOLABRA_HEAD -> ReticulaItems.DOLABRA_HEAD_IRON_CAST;
		};
	}

	public static @Nullable ForgePartShape byId(final int id) {
		final ForgePartShape[] values = values();
		return id >= 0 && id < values.length ? values[id] : null;
	}
}
