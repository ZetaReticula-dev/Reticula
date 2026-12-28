package usa.reticula.blocks.custom.cooking;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.ReticulaItems;

/**
 * A copper tea pot that steeps leaves over a heat source under it, like {@link CookingPotBlock}, modeled on the kettle from
 * Farmer's Respite. A water bucket fills it, a water bottle adds one serving, and a glass bottle pours the tea; sneaking with
 * an empty hand opens or closes the lid. It stands on wire legs over open flames ({@link #STANDS_OVER}) and hangs when placed
 * under a block. {@link TeaPotBlockEntity} keeps {@link #CONTENTS} and {@link #LIT} up to date; they only drive looks.
 */
public class TeaPotBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	public static final BooleanProperty LID = BooleanProperty.create("lid");
	public static final EnumProperty<Contents> CONTENTS = EnumProperty.create("contents", Contents.class);
	public static final EnumProperty<Support> SUPPORT = EnumProperty.create("support", Support.class);
	public static final TagKey<Block> STANDS_OVER = TagKey.create(Registries.BLOCK, Reticula.id("tea_pot_stands_over"));
	private static final VoxelShape SHAPE = Block.box(3.0, 0.0, 3.0, 13.0, 8.0, 13.0);

	public TeaPotBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(LID, true)
				.setValue(CONTENTS, Contents.EMPTY).setValue(SUPPORT, Support.NONE));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final Support support = context.getClickedFace() == Direction.DOWN ? Support.HANGING : standingSupport(context.getLevel(), context.getClickedPos());
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(SUPPORT, support);
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
		if (direction == Direction.DOWN && state.getValue(SUPPORT) != Support.HANGING) {
			return state.setValue(SUPPORT, standingSupport(level, pos));
		}
		return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
	}

	private static Support standingSupport(final BlockGetter level, final BlockPos pos) {
		return level.getBlockState(pos.below()).is(STANDS_OVER) ? Support.STAND : Support.NONE;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (player.isShiftKeyDown()) {
			if (!level.isClientSide()) {
				level.setBlockAndUpdate(pos, state.cycle(LID));
				state.getSounds(level).placeSound().ifPresent(sound -> level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.7F, 1.2F));
			}
			return InteractionResult.SUCCESS;
		}
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final TeaPotBlockEntity pot) {
			player.openMenu(pot);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hitResult) {
		if (stack.is(Items.GLASS_BOTTLE) && state.getValue(CONTENTS) == Contents.TEA) {
			if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final TeaPotBlockEntity pot) {
				final ItemStack poured = pot.pour();
				if (!poured.isEmpty()) {
					player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, poured));
					level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
				}
			}
			return InteractionResult.SUCCESS;
		}
		final boolean wooden = stack.is(ReticulaItems.WOODEN_WATER_BUCKET);
		final boolean bucket = wooden || stack.is(Items.WATER_BUCKET);
		final PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
		final boolean bottle = stack.is(Items.POTION) && potion != null && potion.is(Potions.WATER);
		if (!bucket && !bottle || !(level.getBlockEntity(pos) instanceof final TeaPotBlockEntity pot)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		// The client doesn't know the water level, so a full pot opens here instead of letting the bucket pour onto the floor.
		if (!pot.addWater(bucket ? TeaPotBlockEntity.MAX_WATER : 1)) {
			player.openMenu(pot);
			return InteractionResult.SUCCESS;
		}
		final ItemStack emptied = new ItemStack(wooden ? ReticulaItems.WOODEN_BUCKET : bucket ? Items.BUCKET : Items.GLASS_BOTTLE);
		player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, emptied));
		if (bucket) {
			level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
		} else {
			level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	/** With the lid off, steam drifts out of the opening; with it on, finished tea forces a harder, hissing jet out of the spout. */
	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		final boolean ready = state.getValue(CONTENTS) == Contents.TEA;
		if (!state.getValue(LID)) {
			if (random.nextInt(3) == 0) {
				level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + random.nextGaussian() * 0.08, pos.getY() + 0.5, pos.getZ() + 0.5 + random.nextGaussian() * 0.08, 0.0, 0.03, 0.0);
			}
			return;
		}
		if (ready || random.nextInt(3) == 0) {
			final Direction spout = state.getValue(FACING);
			final double push = ready ? 0.05 : 0.01;
			level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + spout.getStepX() * 0.45, pos.getY() + 0.6, pos.getZ() + 0.5 + spout.getStepZ() * 0.45,
					spout.getStepX() * push, 0.04, spout.getStepZ() * push);
		}
		if (ready && random.nextInt(12) == 0) {
			level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.08F, 2.0F, false);
		}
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
		builder.add(FACING, LIT, LID, CONTENTS, SUPPORT);
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new TeaPotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		if (level instanceof final ServerLevel serverLevel) {
			return createTickerHelper(type, ReticulaBlockEntities.COPPER_TEA_POT, (innerLevel, pos, innerState, entity) -> TeaPotBlockEntity.serverTick(serverLevel, pos, innerState, entity));
		}
		return null;
	}

	public enum Contents implements StringRepresentable {
		EMPTY("empty"),
		WATER("water"),
		TEA("tea");

		private final String name;

		Contents(final String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	public enum Support implements StringRepresentable {
		NONE("none"),
		STAND("stand"),
		HANGING("hanging");

		private final String name;

		Support(final String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}
}
