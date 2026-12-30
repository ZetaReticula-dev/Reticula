package usa.reticula.blocks.custom.smelting;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.CopperCanItem;

/**
 * A smelter's fuel tank: part of the wall, holds up to 4 buckets of lava. Lava bucket in, empty bucket out (and the
 * reverse), like filling a cauldron; a copper can moves 90 mB at a time; an empty hand shows how full it is.
 */
public class SmelterTankBlock extends BaseEntityBlock {
	public SmelterTankBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof final SmelterTankBlockEntity tank)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (stack.is(Items.LAVA_BUCKET)) {
			if (!level.isClientSide()) {
				if (!tank.fill(SmelterTankBlockEntity.BUCKET)) {
					return InteractionResult.FAIL;
				}
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(Items.BUCKET)) {
			if (!level.isClientSide()) {
				if (!tank.drainLava(SmelterTankBlockEntity.BUCKET)) {
					return InteractionResult.FAIL;
				}
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.LAVA_BUCKET)));
				level.playSound(null, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(ReticulaItems.COPPER_CAN)) {
			final FluidVariant held = CopperCanItem.fluid(stack);
			if (!held.isBlank() && !held.isOf(Fluids.LAVA)) {
				return InteractionResult.FAIL;
			}
			if (!level.isClientSide()) {
				if (held.isBlank() ? !tank.drainLava(CopperCanItem.MB) : !tank.fill(CopperCanItem.MB)) {
					return InteractionResult.FAIL;
				}
				final FluidVariant result = held.isBlank() ? FluidVariant.of(Fluids.LAVA) : FluidVariant.blank();
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, CopperCanItem.with(stack, result)));
				level.playSound(null, pos, held.isBlank() ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final SmelterTankBlockEntity tank) {
			player.sendOverlayMessage(Component.translatable("block.reticula.smelter_fuel_tank.contents", tank.lava(), SmelterTankBlockEntity.CAPACITY));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new SmelterTankBlockEntity(pos, state);
	}
}
