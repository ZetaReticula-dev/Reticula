package usa.reticula.blocks.custom.xp_tank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.items.ReticulaItems;

/**
 * Stores experience. An empty hand puts levels in; glass bottles and XP bottles take them out. Sneaking moves everything at
 * once ({@link XpTankEvents}). The client can't see the amount, so it only swings and the server does the work.
 */
public class XpTankBlock extends BaseEntityBlock {
	public static final int MAX_FILL = 4;
	public static final IntegerProperty FILL = IntegerProperty.create("fill", 0, MAX_FILL);
	private static final int LEVELS_PER_FILL = 10;
	private static final int LEVELS_PER_SIGNAL = 2;

	public XpTankBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FILL, 0));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FILL);
	}

	/** Any experience at all shows as 1; it looks full from level 30, the most vanilla enchanting asks for. */
	public static int fillFor(final int points) {
		return points <= 0 ? 0 : Math.min(MAX_FILL, 1 + ExperienceMath.levelForPoints(points) / LEVELS_PER_FILL);
	}

	public static int lightFor(final BlockState state) {
		return state.getValue(FILL) * 3;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final StoredExperience stored = context.getItemInHand().get(ReticulaDataComponents.STORED_EXPERIENCE);
		return this.defaultBlockState().setValue(FILL, fillFor(stored == null ? 0 : stored.points()));
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	// This and propagatesSkylightDown are glass's: a full cube counts as solid for corner shading, which would darken the inside.
	@Override
	protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return 1.0F;
	}

	@Override
	protected boolean propagatesSkylightDown(final BlockState state) {
		return true;
	}

	static boolean isBottle(final ItemStack stack) {
		return stack.is(Items.GLASS_BOTTLE) || stack.is(ReticulaItems.XP_BOTTLE);
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
		if (stack.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		return isBottle(stack) ? fillBottle(level, pos, player, hand, false) : InteractionResult.PASS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		return deposit(level, pos, player, false);
	}

	/** One level at a time brings the player down to the next whole level, so a part-filled bar goes in with the first one. */
	static InteractionResult deposit(final Level level, final BlockPos pos, final Player player, final boolean everything) {
		if (player instanceof final ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof final XpTankBlockEntity tank) {
			final long owned = ExperienceMath.pointsOf(serverPlayer);
			final long kept = everything ? 0L : ExperienceMath.pointsForLevel(Math.max(0, serverPlayer.experienceLevel - 1));
			final int moved = tank.insert(owned - kept);
			if (moved > 0) {
				ExperienceMath.addPoints(serverPlayer, -moved);
				playSound(level, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.3F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			}
			showContents(serverPlayer, tank);
		}
		return InteractionResult.SUCCESS;
	}

	/** A glass bottle takes one level's worth, counted from nothing; an XP bottle is topped up to its next level. */
	static InteractionResult fillBottle(final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final boolean everything) {
		if (player instanceof final ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof final XpTankBlockEntity tank) {
			final ItemStack held = player.getItemInHand(hand);
			final StoredExperience stored = held.is(ReticulaItems.XP_BOTTLE) ? held.get(ReticulaDataComponents.STORED_EXPERIENCE) : null;
			final int before = stored == null ? 0 : stored.points();
			final long target = everything ? Integer.MAX_VALUE : Math.min(Integer.MAX_VALUE, ExperienceMath.pointsForLevel(ExperienceMath.levelForPoints(before) + 1));
			final int moved = tank.extract(target - before);
			if (moved > 0) {
				final ItemStack filled = new ItemStack(ReticulaItems.XP_BOTTLE);
				filled.set(ReticulaDataComponents.STORED_EXPERIENCE, new StoredExperience(before + moved));
				player.awardStat(Stats.ITEM_USED.get(held.getItem()));
				giveFilled(serverPlayer, hand, held, filled);
				playSound(level, pos, SoundEvents.BOTTLE_FILL, 1.0F);
				level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
			}
			showContents(serverPlayer, tank);
		}
		return InteractionResult.SUCCESS;
	}

	// Not ItemUtils.createFilledResult: in creative it either keeps the old bottle in hand or drops the new one if a like one is carried.
	private static void giveFilled(final ServerPlayer player, final InteractionHand hand, final ItemStack held, final ItemStack filled) {
		if (held.getCount() == 1) {
			player.setItemInHand(hand, filled);
			return;
		}
		held.shrink(1);
		if (!player.getInventory().add(filled)) {
			player.drop(filled, false, Prediction.SERVER_ONLY);
		}
	}

	private static void playSound(final Level level, final BlockPos pos, final SoundEvent sound, final float volume) {
		level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, 0.9F + level.getRandom().nextFloat() * 0.2F);
	}

	private static void showContents(final ServerPlayer player, final XpTankBlockEntity tank) {
		player.sendOverlayMessage(StoredExperience.text(tank.points()));
	}

	// Copied from ShulkerBoxBlock: in creative (no block drops) a tank with experience in it still drops itself.
	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (level.getBlockEntity(pos) instanceof final XpTankBlockEntity tank
				&& !level.isClientSide() && player.preventsBlockDrops() && tank.points() > 0) {
			final ItemStack stack = new ItemStack(state.getBlock());
			stack.applyComponents(tank.collectComponents());
			final ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			entity.setDefaultPickUpDelay();
			level.addFreshEntity(entity);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
		Containers.updateNeighboursAfterDestroy(state, level, pos);
	}

	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		if (!(level.getBlockEntity(pos) instanceof final XpTankBlockEntity tank) || tank.points() <= 0) {
			return 0;
		}
		return Math.clamp(ExperienceMath.levelForPoints(tank.points()) / LEVELS_PER_SIGNAL, 1, 15);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new XpTankBlockEntity(pos, state);
	}
}
