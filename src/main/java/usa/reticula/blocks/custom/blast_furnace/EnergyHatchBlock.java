package usa.reticula.blocks.custom.blast_furnace;

import usa.reticula.blocks.ReticulaBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.power.PowerPart;

/** Where a cable goes into an electric blast furnace, on any side. It has no screen: the furnace's shows what is stored. */
public final class EnergyHatchBlock extends BaseEntityBlock implements PowerPart {
	public EnergyHatchBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public boolean passesPower() {
		return false;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new EnergyHatchBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level instanceof ServerLevel ? createTickerHelper(type, ReticulaBlockEntities.ENERGY_HATCH, EnergyHatchBlockEntity::serverTick) : null;
	}
}
