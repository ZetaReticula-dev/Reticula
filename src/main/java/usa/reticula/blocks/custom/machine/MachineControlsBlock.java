package usa.reticula.blocks.custom.machine;

import usa.reticula.blocks.ReticulaBlockEntities;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Runs whatever large machine it's built into. There's only one kind: it finds out by itself what the blocks around it are. */
public final class MachineControlsBlock extends WorkingBlock implements EntityBlock {
	public MachineControlsBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new MachineBlockEntity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level.isClientSide() || type != ReticulaBlockEntities.MACHINE_CONTROLS ? null
				: (BlockEntityTicker<T>) (BlockEntityTicker<MachineBlockEntity>) (in, pos, now, machine) -> machine.tick((ServerLevel) in, pos, now);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof MachineBlockEntity machine) {
			player.sendOverlayMessage(machine.status(serverLevel, pos, state));
		}
		return InteractionResult.SUCCESS;
	}
}
