package usa.reticula.blocks.custom.power;

import usa.reticula.blocks.ReticulaBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there to be ticked. It has nothing to remember. */
public final class InstrumentBlockEntity extends BlockEntity {
	private static final int TICKS_BETWEEN_LOOKS = 5;
	private static final int TICKS_BETWEEN_SOUNDS = 20;

	private int ticks;

	public InstrumentBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.INSTRUMENT, pos, state);
	}

	void tick(final Level level, final BlockPos pos, final BlockState state) {
		this.ticks++;
		if (this.ticks % TICKS_BETWEEN_LOOKS != 0 || !(level instanceof ServerLevel serverLevel) || !(state.getBlock() instanceof InstrumentBlock instrument)) {
			return;
		}
		final BlockState now = instrument.show(state, serverLevel, pos);
		if (now != state) {
			level.setBlock(pos, now, Block.UPDATE_ALL);
		}
		if (this.ticks % TICKS_BETWEEN_SOUNDS == 0) {
			instrument.sound(now, serverLevel, pos);
		}
	}
}
