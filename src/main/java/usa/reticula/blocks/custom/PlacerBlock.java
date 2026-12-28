package usa.reticula.blocks.custom;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.PlaceBlockDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * A {@code DropperBlock}-shaped subclass of vanilla's {@link DispenserBlock}: same FACING/TRIGGERED states, 4-tick
 * redstone delay, random-slot pick, 3x3 menu and comparator output, but every item goes through one fixed behavior
 * instead of the item's {@code dispense_behavior} component. That behavior is vanilla's
 * {@link PlaceBlockDispenseBehavior} (the shulker box behavior), which places <em>any</em> {@code BlockItem} into the
 * block in front via a {@code DirectionalPlaceContext} - so placement rules (replaceable check, facing/rotation, block
 * entity data) match a dispenser placing a shulker box. Non-block items or an obstructed front just fail with the
 * dispenser's click (level event 1001), keeping the item. {@link #getBlockEntityType} is overridden for the same
 * reason {@code DropperBlock} overrides it: the superclass looks up {@code BlockEntityTypes.DISPENSER}.
 */
public class PlacerBlock extends DispenserBlock {
	private static final List<DispenseBehavior> PLACE_BEHAVIOUR = List.of(PlaceBlockDispenseBehavior.INSTANCE);

	public PlacerBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected List<DispenseBehavior> getDispenseMethods(final ServerLevel level, final ItemStack itemStack) {
		return PLACE_BEHAVIOUR;
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		return new PlacerBlockEntity(worldPosition, blockState);
	}

	@Override
	protected BlockEntityType<? extends DispenserBlockEntity> getBlockEntityType() {
		return ReticulaBlockEntities.PLACER;
	}
}
