package usa.reticula.blocks.custom.enchanting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Vanilla's enchanting table block entity under its own type. Renderers are registered one per type, so this is what lets the
 * infuser draw its own book ({@code EnchantingInfuserRenderer}) without touching vanilla's table. Vanilla's constructor
 * hard-codes its type, hence the two overrides.
 */
public class EnchantingInfuserBlockEntity extends EnchantingTableBlockEntity {
	public EnchantingInfuserBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(worldPosition, blockState);
	}

	@Override
	public BlockEntityType<?> getType() {
		return ReticulaBlockEntities.ENCHANTING_INFUSER;
	}

	@Override
	public boolean isValidBlockState(final BlockState blockState) {
		return ReticulaBlockEntities.ENCHANTING_INFUSER.isValid(blockState);
	}
}
