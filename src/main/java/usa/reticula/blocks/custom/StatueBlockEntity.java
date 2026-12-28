package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Holds the {@code minecraft:profile} data component a statue was given with - the exact same component
 * {@code SkullBlockEntity} uses for player heads. {@link #applyImplicitComponents}/{@link #collectImplicitComponents}
 * are what let {@code BlockItem} copy it onto the block automatically when the statue is placed, and back onto
 * the dropped item via this block's loot table - no statue-specific placement code needed.
 */
public class StatueBlockEntity extends BlockEntity {
	private @Nullable ResolvableProfile owner;

	public StatueBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.STATUE, worldPosition, blockState);
	}

	public @Nullable ResolvableProfile getOwnerProfile() {
		return this.owner;
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.storeNullable("profile", ResolvableProfile.CODEC, this.owner);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.owner = input.read("profile", ResolvableProfile.CODEC).orElse(null);
	}

	@Override
	protected void applyImplicitComponents(final DataComponentGetter components) {
		super.applyImplicitComponents(components);
		this.owner = components.get(DataComponents.PROFILE);
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		components.set(DataComponents.PROFILE, this.owner);
	}

	@Override
	public void removeComponentsFromTag(final ValueOutput output) {
		super.removeComponentsFromTag(output);
		output.discard("profile");
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}

	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
