package usa.reticula.blocks.custom.smelting;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;

import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.CopperCanItem;

/**
 * A smelter drain with a small outlet on its {@link #FACING} side (the outside, where the faucet hangs) and a large
 * inlet on the opposite side (toward the smelter). Placed like a furnace, outlet toward the player. The bloomery
 * drains show brick on their other faces; the fireclay and cinder drains show the outlet on all five. The facing is cosmetic:
 * {@link SmelterStructure} and the faucet only care that the block is the tier's drain.
 */
public class SmelterDrainBlock extends Block {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

	public SmelterDrainBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	/** A copper can fills from the bottom metal, or a can of molten metal pours back in. */
	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hitResult) {
		if (!stack.is(ReticulaItems.COPPER_CAN)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		final SmelterControlBlockEntity controlBlock = FaucetBlockEntity.findControlBlock(level, pos);
		if (controlBlock == null) {
			player.sendOverlayMessage(Component.translatable("block.reticula.faucet.no_smelter"));
			return InteractionResult.FAIL;
		}
		final FluidVariant held = CopperCanItem.fluid(stack);
		final FluidVariant result;
		if (held.isBlank()) {
			final MoltenMetal metal = controlBlock.tank().bottom();
			if (metal == null || controlBlock.tank().amountOf(metal) < CopperCanItem.MB) {
				return InteractionResult.FAIL;
			}
			result = CopperCanItem.fluidOf(metal);
			if (result.isBlank()) {
				return InteractionResult.FAIL;
			}
			controlBlock.drain(metal, CopperCanItem.MB);
		} else {
			final MoltenMetal metal = CopperCanItem.metal(stack);
			if (metal == null || !controlBlock.pourIn(metal, CopperCanItem.MB)) {
				return InteractionResult.FAIL;
			}
			result = FluidVariant.blank();
		}
		level.playSound(null, pos, held.isBlank() ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
		player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, CopperCanItem.with(stack, result)));
		return InteractionResult.SUCCESS;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
}
