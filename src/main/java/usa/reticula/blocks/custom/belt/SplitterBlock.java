package usa.reticula.blocks.custom.belt;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Goes at the end of a belt and sends one kind of item to the side. It looks the same from everywhere: ahead is wherever things were going. */
public final class SplitterBlock extends Block implements EntityBlock {
	private static final String MESSAGE = "message.reticula.splitter.";

	public SplitterBlock(final Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (stack.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		return choose(level, pos, player, stack);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		return choose(level, pos, player, ItemStack.EMPTY);
	}

	private static InteractionResult choose(final Level level, final BlockPos pos, final Player player, final ItemStack stack) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof SplitterBlockEntity splitter) {
			splitter.choose(stack);
			player.sendOverlayMessage(stack.isEmpty() ? Component.translatable(MESSAGE + "even") : Component.translatable(MESSAGE + "chosen", stack.getHoverName()));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new SplitterBlockEntity(pos, state);
	}
}
