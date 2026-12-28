package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.custom.FlintStrikerItem;

/**
 * A furnace with no menu, loaded by hand: right-click fuel in (up to {@link ClayFurnaceBlockEntity#MAX_FUEL}), light it
 * with a flint striker, flint and steel or fire charge, then right-click in one item at a time and take it back out
 * with an empty hand. Unlit, a held fuel goes into the fuel first; lit, a smeltable item goes into the item slot first -
 * so a log can be either, in the order the player loads them. Extends vanilla's {@code FurnaceBlock} for its
 * facing/lit states and fire particles. See {@link ClayFurnaceBlockEntity} for the burning and cooking.
 * <p>
 * {@link #FIRED} switches the textures from raw clay to the scorched look. It turns on the first time the furnace is lit
 * and never turns back off; the loot table copies it onto the dropped item, so a fired furnace stays fired when moved.
 * Carved from clay gravel with a flint shovel ({@link usa.reticula.items.custom.FlintShovelItem}).
 */
public class ClayFurnaceBlock extends FurnaceBlock {
	public static final BooleanProperty FIRED = BooleanProperty.create("fired");

	public ClayFurnaceBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FIRED, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FIRED);
	}

	@Override
	protected InteractionResult useItemOn(
			final ItemStack itemStack,
			final BlockState state,
			final Level level,
			final BlockPos pos,
			final Player player,
			final InteractionHand hand,
			final BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof final ClayFurnaceBlockEntity furnace)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}

		final boolean lit = state.getValue(LIT);

		// Block.useItemOn runs before Item.useOn, so lighting is handled here (as on the stove), copying each item's
		// own lit branch (sound, game event, cost) - and refusing to light with no fuel loaded, at no cost and with no message.
		if (!lit && (itemStack.getItem() instanceof FlintAndSteelItem || itemStack.getItem() instanceof FireChargeItem)) {
			if (furnace.fuelCount() == 0) {
				// Still no message: a dry click and a puff of smoke hint that it needs fuel first.
				if (level instanceof final ServerLevel serverLevel) {
					serverLevel.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 2.0F);
					serverLevel.sendParticles(ParticleTypes.SMOKE, hitResult.getLocation().x, hitResult.getLocation().y, hitResult.getLocation().z, 4, 0.05, 0.05, 0.05, 0.01);
				}
				return InteractionResult.SUCCESS;
			}
			if (!(level instanceof final ServerLevel serverLevel)) {
				return InteractionResult.SUCCESS;
			}
			if (itemStack.getItem() instanceof FlintStrikerItem && !FlintStrikerItem.catches(level)) {
				FlintStrikerItem.fizzle(serverLevel, hitResult.getLocation(), player, itemStack, hand);
				return InteractionResult.SUCCESS_SERVER;
			}
			if (!furnace.light(serverLevel)) {
				return InteractionResult.SUCCESS_SERVER;
			}

			level.setBlock(pos, state.setValue(LIT, true).setValue(FIRED, true), 11);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

			if (itemStack.getItem() instanceof FireChargeItem) {
				FireChargeItem.playSound(level, pos);
				itemStack.consume(1, player);
			} else {
				FlintAndSteelItem.playSound(level, pos, player.getSoundSource());
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}

			return InteractionResult.SUCCESS_SERVER;
		}

		final boolean fuelFirst = !lit || !furnace.canAddItem(level, itemStack);

		if (fuelFirst && furnace.canAddFuel(itemStack)) {
			if (!level.isClientSide()) {
				furnace.addFuel(player, itemStack);
				level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 0.8F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			}
			return InteractionResult.SUCCESS;
		}

		if (furnace.canAddItem(level, itemStack)) {
			if (!level.isClientSide()) {
				furnace.addItem(player, itemStack);
				level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			}
			return InteractionResult.SUCCESS;
		}

		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof final ClayFurnaceBlockEntity furnace)) {
			return InteractionResult.PASS;
		}
		if (player instanceof final ServerPlayer serverPlayer) {
			final ItemStack taken = furnace.take(serverPlayer);

			if (!taken.isEmpty()) {
				level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

				if (!player.getInventory().add(taken)) {
					player.drop(taken, false, Prediction.PREDICTED);
				}
			}
		}
		return InteractionResult.SUCCESS;
	}

	/** Unused: {@link #useWithoutItem} replaces the menu with take-out. */
	@Override
	protected void openContainer(final Level level, final BlockPos pos, final Player player) {
	}

	/** Vanilla's furnace flames, plus a column of smoke out of the top hole while something is cooking. */
	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		super.animateTick(state, level, pos, random);
		if (state.getValue(LIT) && random.nextInt(3) == 0 && level.getBlockEntity(pos) instanceof final ClayFurnaceBlockEntity furnace && furnace.isCooking()) {
			level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2, pos.getY() + 1.05,
					pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2, 0.0, 0.04, 0.0);
		}
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		return new ClayFurnaceBlockEntity(worldPosition, blockState);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
		if (!(level instanceof final ServerLevel serverLevel)) {
			return null;
		}

		return blockState.getValue(LIT)
				? createTickerHelper(type, ReticulaBlockEntities.CLAY_FURNACE, (innerLevel, pos, state, entity) -> ClayFurnaceBlockEntity.litTick(serverLevel, pos, state, entity))
				: createTickerHelper(type, ReticulaBlockEntities.CLAY_FURNACE, ClayFurnaceBlockEntity::unlitTick);
	}
}
