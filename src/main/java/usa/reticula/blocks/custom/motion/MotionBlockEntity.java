package usa.reticula.blocks.custom.motion;

import usa.reticula.blocks.ReticulaBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;


/** Tells players how a part turns, and lets those that push look around now and then. Nothing in it is worth saving. */
public final class MotionBlockEntity extends BlockEntity implements ShownTurning {
	static final int TICKS_BETWEEN_LOOKS = 20;
	private static final String SPEED = "speed";
	private static final String ANGLE = "angle";
	private static final String TIME = "time";
	private static final double DEGREES_PER_TICK = 360.0 / 60.0 / 20.0;

	private int ticks;
	/** In turns a minute, below zero if it goes the other way round. */
	private double speed;
	/** In degrees, at the game time {@code time}. */
	private double angle;
	private long time;

	public MotionBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.MOTION, pos, state);
	}

	/** Only for blocks that are {@link Active}. */
	static void tick(final Level level, final BlockPos pos, final BlockState state, final MotionBlockEntity part) {
		if (part.ticks++ % TICKS_BETWEEN_LOOKS == 0 && level instanceof ServerLevel serverLevel && state.getBlock() instanceof Active active) {
			active.look(state, serverLevel, pos);
		}
	}

	/** A part that has to do something every second, or everything it's joined to would be forgotten. */
	interface Active {
		void look(BlockState state, ServerLevel level, BlockPos pos);
	}

	@Override
	public void show(final double speed, final double angle, final long time) {
		if (this.speed == 0.0 && speed == 0.0 || this.level == null) {
			return;
		}
		this.speed = speed;
		this.angle = angle;
		this.time = time;
		this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
	}

	/** How far round it is, in degrees. */
	public float angle(final float partialTicks) {
		if (this.level == null) {
			return 0.0F;
		}
		final double since = this.level.getGameTime() - this.time + partialTicks;
		return (float) ((this.angle + (this.speed == 0.0 ? 0.0 : this.speed * DEGREES_PER_TICK * since)) % 360.0);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		final CompoundTag tag = super.getUpdateTag(registries);
		tag.putDouble(SPEED, this.speed);
		tag.putDouble(ANGLE, this.angle);
		tag.putLong(TIME, this.time);
		return tag;
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.speed = input.getDoubleOr(SPEED, 0.0);
		this.angle = input.getDoubleOr(ANGLE, 0.0);
		this.time = input.getLongOr(TIME, 0L);
	}
}
