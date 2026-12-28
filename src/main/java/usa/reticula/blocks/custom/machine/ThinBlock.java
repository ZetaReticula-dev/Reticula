package usa.reticula.blocks.custom.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A part that only fills the middle of its block, all the way along: a rod, a drum, a rotor. */
public final class ThinBlock extends RotatedPillarBlock {
	private final VoxelShape alongX;
	private final VoxelShape alongY;
	private final VoxelShape alongZ;

	/** @param width in pixels */
	public ThinBlock(final double width, final Properties properties) {
		super(properties);
		final double from = 8.0 - width / 2.0;
		final double to = 8.0 + width / 2.0;
		this.alongX = Block.box(0.0, from, from, 16.0, to, to);
		this.alongY = Block.box(from, 0.0, from, to, 16.0, to);
		this.alongZ = Block.box(from, from, 0.0, to, to, 16.0);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		final Direction.Axis axis = state.getValue(AXIS);
		return axis == Direction.Axis.X ? this.alongX : axis == Direction.Axis.Y ? this.alongY : this.alongZ;
	}
}
