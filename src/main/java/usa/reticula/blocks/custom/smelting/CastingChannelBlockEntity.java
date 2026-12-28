package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Which metal is running through a {@link CastingChannelBlock}, for the renderer and so two faucets can't mix metals in one
 * run. The faucet marks every channel it pours through each tick ({@link #flow}); once it stops, the channel empties itself.
 */
public class CastingChannelBlockEntity extends BlockEntity {
	/** Ticks a channel stays full after the last drop, long enough that a restarted pour doesn't blink. */
	private static final int LINGER = 5;

	private @Nullable MoltenMetal flowing;
	private long lastFlow;

	public CastingChannelBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.CASTING_CHANNEL, pos, state);
	}

	public @Nullable MoltenMetal flowing() {
		return this.flowing;
	}

	void flow(final MoltenMetal metal, final long gameTime) {
		this.lastFlow = gameTime;
		if (this.flowing != metal) {
			this.flowing = metal;
			this.markUpdated();
		}
	}

	public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final CastingChannelBlockEntity be) {
		if (be.flowing != null && level.getGameTime() - be.lastFlow > LINGER) {
			be.flowing = null;
			be.markUpdated();
		}
	}

	private void markUpdated() {
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.flowing = MoltenMetal.load(input, "Flowing");
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		MoltenMetal.save(output, "Flowing", this.flowing);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
