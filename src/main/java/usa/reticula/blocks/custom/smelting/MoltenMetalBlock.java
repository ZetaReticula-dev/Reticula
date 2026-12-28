package usa.reticula.blocks.custom.smelting;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.redstone.Orientation;

import org.jspecify.annotations.Nullable;

/**
 * The world block of a molten metal, placed by emptying a molten metal bucket. It can't be scooped back up: buckets
 * only fill on a casting table. Vanilla {@code LiquidBlock.shouldSpreadLiquid} only hardens a liquid next to water
 * when it is {@code Fluids.LAVA} itself (an identity check, not a tag), so without this water would just wash the
 * metal away. This repeats lava's branch of that method - obsidian from a source, cobblestone from a flow, basalt
 * over soul soil beside blue ice - before handing back to vanilla.
 */
public class MoltenMetalBlock extends LiquidBlock {
	public MoltenMetalBlock(final FlowingFluid fluid, final Properties properties) {
		super(fluid, properties);
	}

	@Override
	protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
		if (!this.harden(level, pos)) {
			super.onPlace(state, level, pos, oldState, movedByPiston);
		}
	}

	@Override
	protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final @Nullable Orientation orientation,
			final boolean movedByPiston) {
		if (!this.harden(level, pos)) {
			super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
		}
	}

	@Override
	public ItemStack pickupBlock(final @Nullable LivingEntity user, final LevelAccessor level, final BlockPos pos, final BlockState state) {
		return ItemStack.EMPTY;
	}

	@Override
	public Optional<SoundEvent> getPickupSound() {
		return Optional.empty();
	}

	// Copied from the Fluids.LAVA branch of LiquidBlock.shouldSpreadLiquid.
	private boolean harden(final Level level, final BlockPos pos) {
		final boolean isOverSoulSoil = level.getBlockState(pos.below()).is(Blocks.SOUL_SOIL);
		for (final Direction direction : POSSIBLE_FLOW_DIRECTIONS) {
			final BlockPos neighbourPos = pos.relative(direction.getOpposite());
			if (level.getFluidState(neighbourPos).is(FluidTags.WATER)) {
				final Block convertToBlock = level.getFluidState(pos).isSource() ? Blocks.OBSIDIAN : Blocks.COBBLESTONE;
				level.setBlockAndUpdate(pos, convertToBlock.defaultBlockState());
				level.levelEvent(1501, pos, 0);
				return true;
			}
			if (isOverSoulSoil && level.getBlockState(neighbourPos).is(Blocks.BLUE_ICE)) {
				level.setBlockAndUpdate(pos, Blocks.BASALT.defaultBlockState());
				level.levelEvent(1501, pos, 0);
				return true;
			}
		}
		return false;
	}
}
