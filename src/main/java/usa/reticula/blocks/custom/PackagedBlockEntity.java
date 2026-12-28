package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * A box made by packing tape: holds the boxed block's state and its block entity's full save data. The item carries the
 * same two values in vanilla's {@code BLOCK_ENTITY_DATA}, which {@code BlockItem} loads back into this block entity on
 * placement, so the loot table only has to copy that one component. {@code facing} is the direction picked when the box
 * was placed (none if the player was sneaking) and stays with the placed box only.
 */
public class PackagedBlockEntity extends BlockEntity {
	public static final String STATE_KEY = "packed_state";
	public static final String DATA_KEY = "packed_data";
	private static final String FACING_KEY = "facing";

	private @Nullable BlockState packedState;
	private CompoundTag packedData = new CompoundTag();
	private @Nullable Direction facing;

	public PackagedBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.PACKAGED_BLOCK, worldPosition, blockState);
	}

	public @Nullable BlockState getPackedState() {
		return this.packedState;
	}

	public CompoundTag getPackedData() {
		return this.packedData;
	}

	public @Nullable Direction getFacing() {
		return this.facing;
	}

	public void pack(final BlockState state, final CompoundTag data) {
		this.packedState = state;
		this.packedData = data;
		this.setChanged();
	}

	public void setFacing(final @Nullable Direction facing) {
		this.facing = facing;
		this.setChanged();
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.packedState = input.read(STATE_KEY, BlockState.CODEC).orElse(null);
		this.packedData = input.read(DATA_KEY, CompoundTag.CODEC).orElseGet(CompoundTag::new);
		this.facing = input.read(FACING_KEY, Direction.CODEC).orElse(null);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.storeNullable(STATE_KEY, BlockState.CODEC, this.packedState);
		output.store(DATA_KEY, CompoundTag.CODEC, this.packedData);
		output.storeNullable(FACING_KEY, Direction.CODEC, this.facing);
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (this.packedState != null) {
			final CompoundTag tag = new CompoundTag();
			tag.store(STATE_KEY, BlockState.CODEC, this.packedState);
			tag.put(DATA_KEY, this.packedData.copy());
			components.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(this.getType(), tag));
		}
	}
}
