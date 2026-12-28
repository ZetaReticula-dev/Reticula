package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mirrors vanilla {@link net.minecraft.world.level.block.WeatheringCopperSlabBlock} on top of {@link VerticalSlabBlock}.
 * The stage-to-stage and waxing links live in {@code ReticulaBlocks.COPPER_NEXT_STAGES}/{@code COPPER_WAXABLES} and are
 * merged into vanilla's hardcoded maps by {@code WeatheringCopperNextStageMixin}/{@code HoneycombItemWaxablesMixin}.
 *
 * <p>{@code isRandomlyTicking} checks the stage directly instead of vanilla's {@code WeatheringCopper.getNext} lookup:
 * Fabric caches it per state at registration time, which would build {@code NEXT_BY_BLOCK} before the later stages exist.
 */
public class WeatheringCopperVerticalSlabBlock extends VerticalSlabBlock implements WeatheringCopper {
	private final WeatheringCopper.WeatherState weatherState;

	public WeatheringCopperVerticalSlabBlock(final WeatheringCopper.WeatherState weatherState, final BlockBehaviour.Properties properties) {
		super(properties);
		this.weatherState = weatherState;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		this.changeOverTime(state, level, pos, random);
	}

	// Checks the stage directly: the block's random-tick flag is cached at registration, before the later stages are linked.
	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return this.weatherState != WeatheringCopper.WeatherState.OXIDIZED;
	}

	@Override
	public WeatheringCopper.WeatherState getAge() {
		return this.weatherState;
	}
}
