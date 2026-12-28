package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Holds the lava a smelter burns. Filled and emptied by bucket in {@link SmelterTankBlock}. The amount is synced to
 * clients (like {@link CastingBlockEntity}) so {@code SmelterTankRenderer} can draw the level behind the tank's window.
 */
public class SmelterTankBlockEntity extends BlockEntity {
	public static final int CAPACITY = 4000;
	public static final int BUCKET = 1000;

	private int lava;

	public SmelterTankBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.SMELTER_TANK, pos, state);
	}

	public int lava() {
		return this.lava;
	}

	public boolean fill(final int amount) {
		if (this.lava + amount > CAPACITY) {
			return false;
		}
		this.lava += amount;
		this.markUpdated();
		return true;
	}

	public boolean drainLava(final int amount) {
		if (this.lava < amount) {
			return false;
		}
		this.lava -= amount;
		this.markUpdated();
		return true;
	}

	public float fillFraction() {
		return (float) this.lava / CAPACITY;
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
		this.lava = input.getIntOr("Lava", 0);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("Lava", this.lava);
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
