package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.custom.FlintStrikerItem;
import usa.reticula.sounds.ReticulaSounds;

/**
 * Copies vanilla's {@code CampfireBlock} interaction/cooking loop, but with no dowsing-then-waterlogging, since a
 * stove doesn't need to become waterlogged to be put out. Unlike a campfire this is a full, fully-solid cube (no
 * custom shape override, so it uses {@code Block}'s default full box) - which is also why its fire damage ({@link
 * #stepOn}) copies {@code MagmaBlock} instead of {@code CampfireBlock}: campfire damages entities overlapping its
 * own short (7/16-block-tall) shape, but nothing can ever overlap a full cube's own space under normal play, so
 * standing on top (i.e. resting in the block above) needs the "stepped on top of this block" hook instead. It
 * starts lit by default. Only a shovel ({@link #useItemOn}) or a water bucket ({@link #placeLiquid}, via {@link
 * LiquidBlockContainer}) puts it out, and only flint and steel or a fire charge ({@link #useItemOn}) relights it -
 * deliberately not in {@code #minecraft:campfires}, so water potions, burning projectiles and beehive smoke-calming
 * (all keyed off that tag) leave it alone. See {@link StoveBlockEntity} for the 6-slot cooking (vanilla's is
 * 4, and ours only progresses while lit - see {@link #getTicker}), which reuses the same vanilla campfire cooking
 * recipes and {@code RecipePropertySet.CAMPFIRE_INPUT} check, and {@link
 * usa.reticula.blocks.custom.client.StoveRenderer} for the grid the 6 items render in on top.
 */
public class StoveBlock extends BaseEntityBlock implements LiquidBlockContainer {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	public StoveBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, true));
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
		if (state.getValue(LIT) && itemStack.is(ItemTags.DOUSES_CAMPFIRES)) {
			if (!level.isClientSide()) {
				level.levelEvent(null, 1009, pos, 0);
				extinguish(level, pos, state);
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}

			return InteractionResult.SUCCESS_SERVER;
		}

		// FlintAndSteelItem.useOn / FireChargeItem.useOn only relight blocks that pass CampfireBlock.canLight, which
		// also demands a WATERLOGGED property the stove doesn't have - and Block.useItemOn runs before Item.useOn, so
		// relighting is handled here instead, copying each item's own lit branch (sound, state, game event, cost).
		if (!state.getValue(LIT) && itemStack.getItem() instanceof FlintAndSteelItem) {
			if (itemStack.getItem() instanceof FlintStrikerItem) {
				if (!(level instanceof final ServerLevel serverLevel)) {
					return InteractionResult.SUCCESS;
				}
				if (!FlintStrikerItem.catches(level)) {
					FlintStrikerItem.fizzle(serverLevel, hitResult.getLocation(), player, itemStack, hand);
					return InteractionResult.SUCCESS_SERVER;
				}
			}

			if (!level.isClientSide()) {
				FlintAndSteelItem.playSound(level, pos, player.getSoundSource());
			}

			level.setBlock(pos, state.setValue(LIT, true), 11);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			return InteractionResult.SUCCESS;
		}

		if (!state.getValue(LIT) && itemStack.getItem() instanceof FireChargeItem) {
			FireChargeItem.playSound(level, pos);
			level.setBlockAndUpdate(pos, state.setValue(LIT, true));
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			itemStack.shrink(1);
			return InteractionResult.SUCCESS;
		}

		if (level.getBlockEntity(pos) instanceof StoveBlockEntity stove) {
			ItemStack itemInHand = player.getItemInHand(hand);
			// Pots and skillets sit on the stove's top face, where the six food slots render, so the grid is closed while one is there.
			if (!level.getBlockState(pos.above()).isAir()) {
				return InteractionResult.TRY_WITH_EMPTY_HAND;
			}
			if (level.recipeAccess().propertySet(RecipePropertySet.CAMPFIRE_INPUT).test(itemInHand)) {
				if (level instanceof ServerLevel serverLevel && stove.placeFood(serverLevel, player, itemInHand)) {
					player.awardStat(Stats.INTERACT_WITH_CAMPFIRE);
					// Same audio as the campfire-extinguish sound (see sounds.json), but under its own subtitle key
					// instead of "Fire extinguished" - a "ReticulaSounds.STOVE_PLACE_ITEM" is used since nothing was
					// actually extinguished here.
					level.playSound(null, pos, ReticulaSounds.STOVE_PLACE_ITEM, SoundSource.BLOCKS, 0.5F, 1.0F);
					return InteractionResult.SUCCESS_SERVER;
				}

				return InteractionResult.CONSUME;
			}
		}

		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	public void stepOn(final Level level, final BlockPos pos, final BlockState state, final Entity entity) {
		// Copies MagmaBlock.stepOn (damage-on-standing-on-top), not CampfireBlock.entityInside (damage-on-overlapping-
		// the-block's-own-space) - the latter can't fire for a full solid cube like this one, since standing on top
		// means resting in the block ABOVE, never overlapping the stove's own volume the way you can with a
		// campfire's short (7/16-block-tall) shape.
		if (state.getValue(LIT) && !entity.isSteppingCarefully() && entity instanceof LivingEntity) {
			entity.hurt(level.damageSources().campfire(), 1.0F);
		}

		super.stepOn(level, pos, state, entity);
	}

	@Override
	public boolean canPlaceLiquid(final @Nullable LivingEntity user, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
		return fluidState.isSourceOfType(Fluids.WATER) && state.getValue(LIT);
	}

	@Override
	public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
		if (!level.isClientSide()) {
			level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
		}

		extinguish(level, pos, state);
		return true;
	}

	/** Puts the fire out - no waterlogging, so a water bucket used this way is simply consumed and handed back empty. */
	private static void extinguish(final LevelAccessor level, final BlockPos pos, final BlockState state) {
		level.setBlock(pos, state.setValue(LIT, false), 11);
		level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		// getOpposite() so the front faces the player, matching vanilla's AbstractFurnaceBlock.getStateForPlacement -
		// context.getHorizontalDirection() alone is the direction the player is facing (away from them), not toward them.
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(LIT, true);
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}

		if (random.nextDouble() < 0.1) {
			level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
		}

		Direction facing = state.getValue(FACING);
		Direction.Axis axis = facing.getAxis();
		double sideJitter = random.nextDouble() * 0.6 - 0.3;
		double dx = axis == Direction.Axis.X ? facing.getStepX() * 0.52 : sideJitter;
		double dy = random.nextDouble() * 6.0 / 16.0;
		double dz = axis == Direction.Axis.Z ? facing.getStepZ() * 0.52 : sideJitter;
		level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + dx, pos.getY() + dy, pos.getZ() + 0.5 + dz, 0.0, 0.0, 0.0);
		level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5 + dx, pos.getY() + dy, pos.getZ() + 0.5 + dz, 0.0, 0.0, 0.0);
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
		builder.add(FACING, LIT);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new StoveBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		if (level instanceof ServerLevel serverLevel) {
			if (state.getValue(LIT)) {
				RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> quickCheck = RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);
				return createTickerHelper(
						type, ReticulaBlockEntities.STOVE, (innerLevel, innerPos, innerState, entity) -> StoveBlockEntity.cookTick(serverLevel, innerPos, innerState, entity, quickCheck));
			} else {
				return createTickerHelper(type, ReticulaBlockEntities.STOVE, StoveBlockEntity::cooldownTick);
			}
		} else {
			return state.getValue(LIT) ? createTickerHelper(type, ReticulaBlockEntities.STOVE, StoveBlockEntity::particleTick) : null;
		}
	}
}
