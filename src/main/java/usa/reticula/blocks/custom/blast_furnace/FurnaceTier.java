package usa.reticula.blocks.custom.blast_furnace;

import usa.reticula.blocks.ReticulaBlocks;
import java.util.List;
import java.util.Collections;
import java.util.ArrayList;
import net.minecraft.world.level.block.Block;

/** Everything an electric blast furnace is built from. Nothing fits a furnace of another tier, and the controller says which one it is. */
public record FurnaceTier(Block controller, Block casing, Block inputHatch, Block outputHatch, Block energyHatch, HeatingCoilBlock coil) {
	private static final List<FurnaceTier> ALL = new ArrayList<>();

	static {
		add(new FurnaceTier(ReticulaBlocks.STEEL_ELECTRIC_BLAST_FURNACE, ReticulaBlocks.STEEL_FURNACE_CASING, ReticulaBlocks.STEEL_INPUT_HATCH,
				ReticulaBlocks.STEEL_OUTPUT_HATCH, ReticulaBlocks.STEEL_ENERGY_HATCH, ReticulaBlocks.CUPRONICKEL_HEATING_COIL));
	}

	/**
	 * Another mod's furnace. Its blocks also have to be added to the block entity types for the controller and the hatches.
	 */
	public static void add(final FurnaceTier tier) {
		ALL.add(tier);
	}

	public static List<FurnaceTier> all() {
		return Collections.unmodifiableList(ALL);
	}

	/** Which furnace that's the controller of. */
	public static FurnaceTier of(final Block controller) {
		return ALL.stream().filter(tier -> tier.controller() == controller).findFirst().orElseThrow();
	}
}
