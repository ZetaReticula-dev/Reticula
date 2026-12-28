package usa.reticula.blocks.custom.electric;

import usa.reticula.blocks.ReticulaBlockEntities;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.machine.WorkingBlock;
import usa.reticula.blocks.custom.power.PowerPart;

/** Any of the electric machines. Its window is in the front, and cables go on every other side. */
public final class ElectricBlock extends WorkingBlock implements EntityBlock, PowerPart {
	private final MachineKind kind;

	public ElectricBlock(final MachineKind kind, final Properties properties) {
		super(properties);
		this.kind = kind;
	}

	public MachineKind kind() {
		return this.kind;
	}

	@Override
	public boolean passesPower() {
		return false;
	}

	@Override
	public boolean joinsCable(final BlockState state, final Direction side) {
		return side != state.getValue(FACING);
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new ElectricBlockEntity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level.isClientSide() || type != ReticulaBlockEntities.ELECTRIC ? null
				: (BlockEntityTicker<T>) (BlockEntityTicker<ElectricBlockEntity>) (in, pos, now, machine) -> machine.tick((ServerLevel) in, pos, now);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ElectricBlockEntity machine) {
			player.openMenu(machine);
		}
		return InteractionResult.SUCCESS;
	}
}
