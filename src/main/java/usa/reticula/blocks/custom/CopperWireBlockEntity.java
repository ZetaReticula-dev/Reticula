package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Holds the two things a copper wire can't keep in its block state without blowing up the state count: the network's
 * signal strength (0-15, the same on every wire of a network) and which faces were cut with the Builder's Wrench.
 * Stored the same way vanilla's {@code ComparatorBlockEntity} stores its output signal. The blocked faces are synced to
 * clients so their {@code updateShape} predictions don't briefly reconnect a cut face.
 */
public class CopperWireBlockEntity extends BlockEntity {
	private int power;
	private int blockedFaces;

	public CopperWireBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.COPPER_WIRE, worldPosition, blockState);
	}

	public int getPower() {
		return this.power;
	}

	public void setPower(final int power) {
		this.power = power;
		this.setChanged();
	}

	public boolean isBlocked(final Direction face) {
		return (this.blockedFaces & (1 << face.get3DDataValue())) != 0;
	}

	public void setBlocked(final Direction face, final boolean blocked) {
		if (blocked) {
			this.blockedFaces |= 1 << face.get3DDataValue();
		} else {
			this.blockedFaces &= ~(1 << face.get3DDataValue());
		}
		this.setChanged();
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("Power", this.power);
		output.putInt("BlockedFaces", this.blockedFaces);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.power = input.getIntOr("Power", 0);
		this.blockedFaces = input.getIntOr("BlockedFaces", 0);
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
