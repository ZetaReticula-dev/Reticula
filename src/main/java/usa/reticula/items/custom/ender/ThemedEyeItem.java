package usa.reticula.items.custom.ender;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.ender.ThemedEndPortalFrameBlock;

/**
 * One of the twelve eyes a stronghold portal needs. Placing it is vanilla's {@code EnderEyeItem.useOn}, except the frame
 * becomes a {@code ThemedEndPortalFrameBlock} that remembers this eye, a portal takes each eye only once, and an eye
 * the stronghold spawned with pops out to make room. It can't be thrown: the plain Eye of Ender still finds the way.
 */
public class ThemedEyeItem extends Item {
	private final ThemedEye eye;

	public ThemedEyeItem(final ThemedEye eye, final Item.Properties properties) {
		super(properties);
		this.eye = eye;
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		final BlockState targetState = level.getBlockState(pos);
		if (!targetState.is(Blocks.END_PORTAL_FRAME) || ThemedEndPortalFrameBlock.ringHolds(level, pos, this.eye)) {
			return InteractionResult.PASS;
		}

		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (targetState.getValue(EndPortalFrameBlock.HAS_EYE)) {
			Block.popResourceFromFace(level, pos, Direction.UP, new ItemStack(Items.ENDER_EYE));
		}
		final BlockState newState = ReticulaBlocks.THEMED_END_PORTAL_FRAME.defaultBlockState()
				.setValue(ThemedEndPortalFrameBlock.FACING, targetState.getValue(EndPortalFrameBlock.FACING))
				.setValue(ThemedEndPortalFrameBlock.EYE, this.eye);
		Block.pushEntitiesUp(targetState, newState, level, pos);
		level.setBlock(pos, newState, 2);
		level.updateNeighbourForOutputSignal(pos, ReticulaBlocks.THEMED_END_PORTAL_FRAME);
		context.getItemInHand().shrink(1);
		level.levelEvent(1503, pos, 0);
		ThemedEndPortalFrameBlock.tryOpenPortal(level, pos);
		return InteractionResult.SUCCESS;
	}
}
