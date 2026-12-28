package usa.reticula.items.custom;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.fluid_tank.FluidTankBlockEntity;

/**
 * Placing a tank on the top or bottom of a wide one lays the whole layer if the stack has enough, like Create's
 * {@code FluidTankItem}. Sneaking places just the one.
 */
public class FluidTankItem extends BlockItem {
	public FluidTankItem(final Block block, final Item.Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult place(final BlockPlaceContext context) {
		final InteractionResult result = super.place(context);
		if (result.consumesAction()) {
			this.fillLayer(context);
		}
		return result;
	}

	private void fillLayer(final BlockPlaceContext context) {
		final Player player = context.getPlayer();
		final Direction face = context.getClickedFace();
		if (player == null || player.isShiftKeyDown() || face.getAxis().isHorizontal()) {
			return;
		}
		final Level level = context.getLevel();
		final BlockPos placed = context.getClickedPos();
		if (!(level.getBlockEntity(placed.relative(face.getOpposite())) instanceof final FluidTankBlockEntity part)) {
			return;
		}
		final FluidTankBlockEntity tank = part.controller();
		final BlockPos corner = tank.getBlockPos().above(face == Direction.UP ? tank.height() : -1);
		if (tank.width() == 1 || corner.getY() != placed.getY()) {
			return;
		}

		final List<BlockPos> missing = new ArrayList<>();
		for (int x = 0; x < tank.width(); x++) {
			for (int z = 0; z < tank.width(); z++) {
				final BlockPos pos = corner.offset(x, 0, z);
				final BlockState state = level.getBlockState(pos);
				if (state.is(this.getBlock())) {
					continue;
				}
				if (!state.canBeReplaced()) {
					return;
				}
				missing.add(pos);
			}
		}
		final ItemStack stack = context.getItemInHand();
		if (!player.hasInfiniteMaterials() && stack.getCount() < missing.size()) {
			return;
		}
		// Set directly rather than through place(), which would play the placing sound up to nine times at once.
		final List<FluidTankBlockEntity> added = new ArrayList<>();
		for (final BlockPos pos : missing) {
			final BlockPlaceContext spot = BlockPlaceContext.at(context, pos, face);
			final BlockState state = level.mayInteract(player, pos) ? this.getPlacementState(spot) : null;
			if (state != null && this.placeBlock(spot, state)) {
				if (level.getBlockEntity(pos) instanceof final FluidTankBlockEntity block) {
					block.applyComponentsFromItemStack(stack);
					added.add(block);
				}
				stack.consume(1, player);
			}
		}
		FluidTankBlockEntity.connect(added);
	}
}
