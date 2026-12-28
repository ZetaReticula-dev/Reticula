package usa.reticula.blocks.custom.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The translucent jelly bell of a quell tree. Built on {@link HalfTransparentBlock} like slime so neighbouring membrane
 * faces merge into one sheet. It soaks up falls the way a hay bale does (copied from {@code HayBlock#fallOn}) rather
 * than bouncing like slime: you sink into it.
 */
public class QuellMembraneBlock extends HalfTransparentBlock {
	public QuellMembraneBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
		entity.causeFallDamage(fallDistance, 0.2F, level.damageSources().fall());
	}
}
