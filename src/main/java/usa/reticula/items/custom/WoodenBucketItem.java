package usa.reticula.items.custom;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import usa.reticula.items.ReticulaItems;

/**
 * A bucket made of wood that only handles water. Vanilla {@code BucketItem.use} hands back {@code Items.BUCKET} through a
 * static helper and {@code BucketPickup} returns vanilla's water bucket, so both directions are redone here to swap
 * between the wooden pair. The filled one also turns dirt into mud, like a water bottle does.
 */
public class WoodenBucketItem extends BucketItem {
	private final boolean filled;

	public WoodenBucketItem(final boolean filled, final Item.Properties properties) {
		super(filled ? Fluids.WATER : Fluids.EMPTY, properties);
		this.filled = filled;
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		if (!this.filled) {
			return InteractionResult.PASS;
		}
		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		final BlockState state = level.getBlockState(pos);
		if (!state.is(Blocks.DIRT) && !state.is(Blocks.COARSE_DIRT) && !state.is(Blocks.ROOTED_DIRT)) {
			return InteractionResult.PASS;
		}
		final Player player = context.getPlayer();
		level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.setBlockAndUpdate(pos, Blocks.MUD.defaultBlockState());
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		if (player != null) {
			player.awardStat(Stats.ITEM_USED.get(this));
			player.setItemInHand(context.getHand(), emptyResult(context.getItemInHand(), player));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		final ItemStack stack = player.getItemInHand(hand);
		final BlockHitResult hit = getPlayerPOVHitResult(level, player, this.getFluidContext());
		if (hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResult.PASS;
		}
		final BlockPos pos = hit.getBlockPos();
		final Direction direction = hit.getDirection();
		final BlockPos offsetPos = pos.relative(direction);
		if (!level.mayInteract(player, pos) || !player.mayUseItemAt(offsetPos, direction, stack)) {
			return InteractionResult.FAIL;
		}

		if (this.filled) {
			final BlockState clicked = level.getBlockState(pos);
			final BlockPos placePos = clicked.getBlock() instanceof LiquidBlockContainer ? pos : offsetPos;
			if (!this.emptyContents(player, level, placePos, hit)) {
				return InteractionResult.FAIL;
			}
			if (player instanceof ServerPlayer serverPlayer) {
				CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, placePos, stack);
			}
			player.awardStat(Stats.ITEM_USED.get(this));
			return InteractionResult.SUCCESS.heldItemTransformedTo(ItemUtils.createFilledResult(stack, player, emptyResult(stack, player)));
		}

		final BlockState state = level.getBlockState(pos);
		final Block block = state.getBlock();
		if (state.getFluidState().getType() == Fluids.WATER && block instanceof BucketPickup pickup) {
			final ItemStack taken = pickup.pickupBlock(player, level, pos, state);
			if (!taken.isEmpty()) {
				player.awardStat(Stats.ITEM_USED.get(this));
				pickup.getPickupSound().ifPresent(player::playSound);
				level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
				final ItemStack filledStack = new ItemStack(ReticulaItems.WOODEN_WATER_BUCKET);
				if (player instanceof ServerPlayer serverPlayer) {
					CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, filledStack);
				}
				return InteractionResult.SUCCESS.heldItemTransformedTo(ItemUtils.createFilledResult(stack, player, filledStack));
			}
		}
		return InteractionResult.FAIL;
	}

	private static ItemStack emptyResult(final ItemStack stack, final Player player) {
		return player.hasInfiniteMaterials() ? stack : new ItemStack(ReticulaItems.WOODEN_BUCKET);
	}
}
