package usa.reticula.blocks.custom.blast_furnace;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

/** Where items enter or leave a multiblock. Input and output hatches are the same block apart from which way hoppers may move items. */
public class FurnaceHatchBlock extends BaseEntityBlock {
	private final boolean output;

	public FurnaceHatchBlock(final boolean output, final BlockBehaviour.Properties properties) {
		super(properties);
		this.output = output;
	}

	public boolean isOutput() {
		return this.output;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final FurnaceHatchBlockEntity hatch) {
			player.openMenu(hatch);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new FurnaceHatchBlockEntity(pos, state);
	}
}
