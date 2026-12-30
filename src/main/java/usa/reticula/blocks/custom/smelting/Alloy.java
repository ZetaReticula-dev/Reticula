package usa.reticula.blocks.custom.smelting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Molten metals that turn into another as soon as all of them are in one smelter's tank ({@code SmelterControlBlockEntity.alloy}).
 * The amounts are what one tick mixes, always whole nuggets, so mixing never leaves metal that can't be poured. Netherite keeps
 * vanilla's 4 scrap + 4 gold per ingot and needs tier 3. Other mods add theirs with {@link #register}; if two want the same metal,
 * the one registered first gets it.
 */
public final class Alloy {
	private static final List<Alloy> ALLOYS = new ArrayList<>();

	public static final Alloy NETHERITE = register(3, new Part(MoltenMetal.NETHERITE, 10), new Part(MoltenMetal.DEBRIS, 40), new Part(MoltenMetal.GOLD, 40));
	public static final Alloy BRONZE = register(1, new Part(MoltenMetal.BRONZE, 40), new Part(MoltenMetal.COPPER, 30), new Part(MoltenMetal.TIN, 10));
	public static final Alloy BRASS = register(1, new Part(MoltenMetal.BRASS, 30), new Part(MoltenMetal.COPPER, 20), new Part(MoltenMetal.ZINC, 10));
	public static final Alloy CUPRONICKEL = register(1, new Part(MoltenMetal.CUPRONICKEL, 20), new Part(MoltenMetal.COPPER, 10), new Part(MoltenMetal.NICKEL, 10));

	private final int minTierLevel;
	private final Part result;
	private final List<Part> inputs;

	private Alloy(final int minTierLevel, final Part result, final Part... inputs) {
		this.minTierLevel = minTierLevel;
		this.result = result;
		this.inputs = List.of(inputs);
	}

	/** Has to be called while mods start up. @param minTierLevel 1 for bloomeries, 2 for fireclay, 3 for cinder smelters */
	public static Alloy register(final int minTierLevel, final Part result, final Part... inputs) {
		final Alloy alloy = new Alloy(minTierLevel, result, inputs);
		if (result.amount() % MoltenMetal.NUGGET != 0 || alloy.inputs.stream().anyMatch(part -> part.amount() % MoltenMetal.NUGGET != 0)) {
			throw new IllegalArgumentException("Alloy amounts are whole nuggets: " + result.metal());
		}
		ALLOYS.add(alloy);
		return alloy;
	}

	/** In the order they mix. */
	public static List<Alloy> all() {
		return Collections.unmodifiableList(ALLOYS);
	}

	public Part result() {
		return this.result;
	}

	public List<Part> inputs() {
		return this.inputs;
	}

	public boolean mixesIn(final SmelterTier tier) {
		return tier.level() >= this.minTierLevel;
	}

	/** Mixes one tick's worth in {@code tank}. Returns whether there was enough of every metal. */
	boolean mix(final MoltenTank tank) {
		for (final Part input : this.inputs) {
			if (tank.amountOf(input.metal()) < input.amount()) {
				return false;
			}
		}
		for (final Part input : this.inputs) {
			tank.remove(input.metal(), input.amount());
		}
		tank.add(this.result.metal(), this.result.amount());
		return true;
	}

	/** In millibuckets, like every molten amount. */
	public record Part(MoltenMetal metal, int amount) {
	}
}
