package usa.reticula.blocks.custom.farming;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import usa.reticula.Reticula;

/**
 * Vanilla cake's shape, seven slices and comparator output, but each slice is worth the slice item's own food values and
 * a knife carves one off to carry. Candles are left out: vanilla would swap the block for a plain candle cake.
 */
public class CheesecakeBlock extends CakeBlock {
	private static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, Reticula.id("knives"));
	private final Supplier<Item> slice;

	public CheesecakeBlock(final Supplier<Item> slice, final BlockBehaviour.Properties properties) {
		super(properties);
		this.slice = slice;
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (!stack.is(KNIVES)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			popResource(level, pos, new ItemStack(this.slice.get()));
			level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8F, 1.0F);
			stack.hurtAndBreak(1, player, hand);
			this.removeSlice(level, pos, state, player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		final FoodProperties food = this.slice.get().components().get(DataComponents.FOOD);
		if (food == null || !player.canEat(false)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			player.awardStat(Stats.EAT_CAKE_SLICE);
			player.getFoodData().eat(food);
			level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
			level.gameEvent(player, GameEvent.EAT, pos);
			this.removeSlice(level, pos, state, player);
		}
		return InteractionResult.SUCCESS;
	}

	private void removeSlice(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		final int bites = state.getValue(BITES);
		if (bites < MAX_BITES) {
			level.setBlockAndUpdate(pos, state.setValue(BITES, bites + 1));
		} else {
			level.removeBlock(pos, false);
			level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
		}
	}
}
