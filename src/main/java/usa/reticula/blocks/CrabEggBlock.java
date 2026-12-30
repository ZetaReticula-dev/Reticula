package usa.reticula.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.entities.ReticulaEntities;
import usa.reticula.entities.custom.Crab;

/**
 * Vanilla's turtle egg (same stacking, cracking and trampling) that hatches baby crabs, on any ground crabs live on and
 * at any time of day. Crabs don't trample them.
 */
public class CrabEggBlock extends TurtleEggBlock {
	/** One random tick in this many cracks them further, so hatching takes around ten minutes. */
	private static final int HATCH_CHANCE = 3;

	public CrabEggBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public void stepOn(final Level level, final BlockPos pos, final BlockState onState, final Entity entity) {
		if (!(entity instanceof Crab)) {
			super.stepOn(level, pos, onState, entity);
		}
	}

	@Override
	public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
		if (!(entity instanceof Crab)) {
			super.fallOn(level, state, pos, entity, fallDistance);
		}
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		final BlockState ground = level.getBlockState(pos.below());
		if (!(ground.is(BlockTags.SAND) || ground.is(Blocks.GRAVEL) || ground.is(Blocks.MUD)) || random.nextInt(HATCH_CHANCE) != 0) {
			return;
		}
		final int hatch = state.getValue(HATCH);
		if (hatch < MAX_HATCH_LEVEL) {
			level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 1.3F);
			level.setBlock(pos, state.setValue(HATCH, hatch + 1), 2);
			return;
		}
		level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 1.3F);
		level.removeBlock(pos, false);
		for (int i = 0; i < state.getValue(EGGS); i++) {
			level.levelEvent(2001, pos, getId(state));
			final Crab baby = ReticulaEntities.CRAB.create(level, EntitySpawnReason.BREEDING);
			if (baby != null) {
				baby.setAge(-24000);
				baby.snapTo(pos.getX() + 0.3 + i * 0.2, pos.getY(), pos.getZ() + 0.3, random.nextFloat() * 360.0F, 0.0F);
				level.addFreshEntity(baby);
			}
		}
	}
}
