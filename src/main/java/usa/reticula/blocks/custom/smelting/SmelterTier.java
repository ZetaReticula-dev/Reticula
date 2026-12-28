package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.menus.ReticulaMenus;

/**
 * Smelter variants, by heat tier. Each one is a control block and drain of its own plus a wall/floor casing tag; tiers
 * 2 and up also have a fuel tank. Tier 1 is the bloomery, in two casings - bricks ({@link #BRICK}) or mud bricks
 * ({@link #MUD_BRICK}) - with no fuel tank: it burns furnace fuel from its own fuel slot. Tier 2 is fireclay bricks,
 * tier 3 cinder bricks. Each tier is as hot as one metal's pouring temperature ({@link #maxTemperature}): it melts
 * nothing hotter, and melts cooler metals faster ({@link #speed}). The bloomery is already as hot as iron, so iron is
 * melted and cast from the first smelter on (iron tools only come from casting); higher tiers add room, speed, steel
 * (carburizing needs a fuel tank) and more out of raw ore. Every smelter beats a furnace's one ingot per raw ore. No smelter's interior is ever wider than {@link #MAX_INTERIOR_WIDTH} blocks either way, so the
 * screen can lay a tank tier's melt slots out as a grid shaped like one interior layer, one column per block. A bloomery always has three melt slots and a fuel slot, and holds at most two blocks of metal
 * ({@link #maxCapacity}). Tiers with fuel tanks work like Tinkers' Construct's smeltery: one melt slot per interior block,
 * so their container is sized for the biggest interior the tier allows ({@link #maxMeltSlots}), followed by a lava bucket
 * slot and the slot its emptied bucket goes to. Block/menu lookups are methods, not fields, because this enum
 * can load before {@link ReticulaBlocks} finishes.
 */
public enum SmelterTier {
	BRICK(1, "brick", 3, 3, MoltenMetal.IRON.pouringTemperature(), 12),
	MUD_BRICK(1, "mud_brick", 3, 3, MoltenMetal.IRON.pouringTemperature(), 12),
	FIRECLAY(2, "fireclay", 5, 6, MoltenMetal.IRON.pouringTemperature(), 15),
	CINDER(3, "cinder", 7, 9, SmelterTier.PLATINUM_POURING_TEMPERATURE, 18);

	/** The hard limit for every tier: an interior is at most 7 x 7 blocks across, so the melt slot grid is at most 7 columns. */
	public static final int MAX_INTERIOR_WIDTH = 7;
	private static final int BLOOMERY_MELT_SLOTS = 3;
	private static final int BLOOMERY_CAPACITY = 2 * MoltenMetal.BLOCK;

	public static final TagKey<Block> WINDOWS = TagKey.create(Registries.BLOCK, Reticula.id("smelter_windows"));
	/** Platinum melts at 1768 °C and pours at about 1850. There is no platinum in the mod; it only sets the cinder smelter's heat. */
	private static final int PLATINUM_POURING_TEMPERATURE = 1850;

	private final int level;
	private final TagKey<Block> casings;
	private final int maxInteriorWidth;
	private final int maxInteriorHeight;
	private final int maxTemperature;
	private final int nuggetsPerOreIngot;

	SmelterTier(final int level, final String name, final int maxInteriorWidth, final int maxInteriorHeight, final int maxTemperature,
			final int nuggetsPerOreIngot) {
		if (maxInteriorWidth > MAX_INTERIOR_WIDTH) {
			throw new IllegalArgumentException("Smelter interiors are at most " + MAX_INTERIOR_WIDTH + " blocks wide: " + name);
		}
		this.level = level;
		this.casings = TagKey.create(Registries.BLOCK, Reticula.id("smelter_casings/" + name));
		this.maxInteriorWidth = maxInteriorWidth;
		this.maxInteriorHeight = maxInteriorHeight;
		this.maxTemperature = maxTemperature;
		this.nuggetsPerOreIngot = nuggetsPerOreIngot;
	}

	public int level() {
		return this.level;
	}

	public TagKey<Block> casings() {
		return this.casings;
	}

	public int maxInteriorWidth() {
		return this.maxInteriorWidth;
	}

	public int maxInteriorHeight() {
		return this.maxInteriorHeight;
	}

	/**
	 * A bloomery's three slots; for tiers with fuel tanks, one per block of the biggest interior this tier allows (a smaller
	 * smelter only uses as many as it has interior blocks).
	 */
	public int maxMeltSlots() {
		return this.usesFuelTanks() ? this.maxInteriorWidth * this.maxInteriorWidth * this.maxInteriorHeight : BLOOMERY_MELT_SLOTS;
	}

	/** The whole container: every melt slot, then a bloomery's fuel slot or a tank tier's lava bucket slot and empty bucket slot. */
	public int containerSize() {
		return this.usesFuelTanks() ? this.maxMeltSlots() + 2 : this.maxMeltSlots() + 1;
	}

	/** A bloomery's fuel slot, right after its melt slots; -1 for tiers with fuel tanks. */
	public int fuelSlot() {
		return this.usesFuelTanks() ? -1 : this.maxMeltSlots();
	}

	/** A tank tier's lava bucket slot, right after its melt slots; -1 for a bloomery. */
	public int bucketInputSlot() {
		return this.usesFuelTanks() ? this.maxMeltSlots() : -1;
	}

	/** Where a tank tier puts the bucket it emptied; -1 for a bloomery. */
	public int bucketOutputSlot() {
		return this.usesFuelTanks() ? this.maxMeltSlots() + 1 : -1;
	}

	public boolean isMeltSlot(final int slot) {
		return slot >= 0 && slot < this.maxMeltSlots();
	}

	/** In mB: a bloomery holds at most two blocks of metal, however big it is; other tiers are limited only by their interior. */
	public int maxCapacity() {
		return this.usesFuelTanks() ? Integer.MAX_VALUE : BLOOMERY_CAPACITY;
	}

	public boolean isFuelSlot(final int slot) {
		return slot == this.fuelSlot();
	}

	/** In °C: the pouring temperature of the hottest metal it can melt (bloomery and fireclay iron, cinder platinum). */
	public int maxTemperature() {
		return this.maxTemperature;
	}

	/**
	 * How much faster than its recipe time a metal melts here: this tier's maximum over the metal's pouring temperature.
	 * A metal right at the tier's limit melts at 1x; a cooler one, or the same one in a hotter tier, melts faster.
	 */
	public float speed(final MoltenMetal metal) {
		return (float) this.maxTemperature / metal.pouringTemperature();
	}

	/**
	 * Nuggets of metal out of every ingot's worth (9 nuggets) of raw ore. Counted in nuggets, not percent, because a nugget is
	 * the smallest thing that can be poured: 150% of an ingot is 13.5 nuggets, and the half would be stuck in the tank.
	 */
	public int nuggetsPerOreIngot() {
		return this.nuggetsPerOreIngot;
	}

	public boolean canMelt(final MoltenMetal metal) {
		return metal.pouringTemperature() <= this.maxTemperature;
	}

	public Block drain() {
		return switch (this) {
			case BRICK -> ReticulaBlocks.BRICK_DRAIN;
			case MUD_BRICK -> ReticulaBlocks.MUD_BRICK_DRAIN;
			case FIRECLAY -> ReticulaBlocks.FIRECLAY_DRAIN;
			case CINDER -> ReticulaBlocks.CINDER_DRAIN;
		};
	}

	/** False for the bloomery, which burns furnace fuel from a fuel slot and gets a furnace-shaped screen. */
	public boolean usesFuelTanks() {
		return this.level > 1;
	}

	/** The bloomery's firebox, required under its control block; tiers with fuel tanks have none. */
	public @Nullable Block heater() {
		return switch (this) {
			case BRICK -> ReticulaBlocks.BRICK_HEATER;
			case MUD_BRICK -> ReticulaBlocks.MUD_BRICK_HEATER;
			case FIRECLAY, CINDER -> null;
		};
	}

	public @Nullable Block tank() {
		return switch (this) {
			case BRICK, MUD_BRICK -> null;
			case FIRECLAY -> ReticulaBlocks.FIRECLAY_FUEL_TANK;
			case CINDER -> ReticulaBlocks.CINDER_FUEL_TANK;
		};
	}

	public MenuType<SmelterMenu> menuType() {
		return switch (this) {
			case BRICK -> ReticulaMenus.BRICK_FURNACE;
			case MUD_BRICK -> ReticulaMenus.MUD_BRICK_FURNACE;
			case FIRECLAY -> ReticulaMenus.FIRECLAY_SMELTER;
			case CINDER -> ReticulaMenus.CINDER_SMELTER;
		};
	}
}
