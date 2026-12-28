package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mirrors vanilla {@link net.minecraft.world.level.block.WeatheringLightningRodBlock} on top of {@link CopperWireBlock}.
 * Purely cosmetic: every stage carries signal the same. The stage and waxing links live in
 * {@code OxidizableBlocksRegistry} calls in {@code ReticulaBlocks}, same as {@link WeatheringCopperVerticalSlabBlock}.
 *
 * <p>{@code isRandomlyTicking} checks the stage directly for the same reason as {@link WeatheringCopperVerticalSlabBlock}:
 * the random-tick flag is cached at registration, before the later stages are linked.
 */
public class WeatheringCopperWireBlock extends CopperWireBlock implements WeatheringCopper {
	private final WeatheringCopper.WeatherState weatherState;

	public WeatheringCopperWireBlock(final WeatheringCopper.WeatherState weatherState, final BlockBehaviour.Properties properties) {
		super(properties);
		this.weatherState = weatherState;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		this.changeOverTime(state, level, pos, random);
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return this.weatherState != WeatheringCopper.WeatherState.OXIDIZED;
	}

	@Override
	public WeatheringCopper.WeatherState getAge() {
		return this.weatherState;
	}
}
