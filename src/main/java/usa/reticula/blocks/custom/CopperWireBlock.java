package usa.reticula.blocks.custom;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.items.custom.BuilderWrenchItem;

/**
 * A redstone wire that runs in all six directions, including straight up and down through 1-wide holes. Shape and
 * connection properties come from vanilla's {@link PipeBlock} (the chorus plant's six-way pipe); the signal behavior
 * is in {@link CopperWireNetwork}.
 *
 * <p>Faces connect automatically to other copper wire and to anything vanilla dust would connect to
 * ({@code shouldRedstoneWireConnectTo}: dust, repeaters, observers, levers, torches...). Signal only enters and leaves
 * through connected faces, so a wire run inside a wall never powers the blocks around it. To output into a block dust
 * wouldn't connect to (a lamp, a door, a solid block), or to cut a connection (two parallel wires that should stay
 * separate networks), right-click that face with the Builder's Wrench. Cuts are remembered in
 * {@link CopperWireBlockEntity} so later neighbor updates don't reconnect them; a face opened into a non-source block
 * stays open until that block is removed.
 *
 * <p>Oxidation is cosmetic: every stage carries signal identically. {@link #shouldChangedStateKeepBlockEntity} keeps
 * the block entity (strength and cut faces) across weathering, waxing and scraping, the same hook vanilla's copper
 * chests use.
 */
public class CopperWireBlock extends PipeBlock implements EntityBlock, SimpleWaterloggedBlock {
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	public CopperWireBlock(final BlockBehaviour.Properties properties) {
		super(6.0F, properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(NORTH, false)
				.setValue(EAST, false)
				.setValue(SOUTH, false)
				.setValue(WEST, false)
				.setValue(UP, false)
				.setValue(DOWN, false)
				.setValue(POWERED, false)
				.setValue(WATERLOGGED, false));
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		return new CopperWireBlockEntity(worldPosition, blockState);
	}

	@Override
	protected boolean shouldChangedStateKeepBlockEntity(final BlockState oldState) {
		return oldState.getBlock() instanceof CopperWireBlock;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		BlockState state = this.defaultBlockState().setValue(WATERLOGGED, context.getClickedFluidState().isSourceOfType(Fluids.WATER));
		for (final Direction direction : Direction.values()) {
			final boolean connect = shouldConnect(level, pos, direction, level.getBlockState(pos.relative(direction)), false);
			state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), connect);
		}
		return state;
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		if (state.getValue(WATERLOGGED)) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		final BooleanProperty property = PROPERTY_BY_DIRECTION.get(directionToNeighbour);
		return state.setValue(property, shouldConnect(level, pos, directionToNeighbour, neighbourState, state.getValue(property)));
	}

	/**
	 * {@code current} is the face's existing connection: a face the wrench opened into a block that isn't a signal source
	 * has nothing else marking it as wanted, so it stays connected for as long as that block is there.
	 */
	private static boolean shouldConnect(final BlockGetter level, final BlockPos pos, final Direction face, final BlockState neighbor,
			final boolean current) {
		if (isBlocked(level, pos, face)) {
			return false;
		}
		final BlockPos neighborPos = pos.relative(face);
		if (neighbor.getBlock() instanceof CopperWireBlock) {
			return !isBlocked(level, neighborPos, face.getOpposite());
		}
		if (neighbor.isAir() || neighbor.canBeReplaced()) {
			return false;
		}
		return current || neighbor.shouldRedstoneWireConnectTo(level, neighborPos, face);
	}

	private static boolean isBlocked(final BlockGetter level, final BlockPos pos, final Direction face) {
		return level.getBlockEntity(pos) instanceof CopperWireBlockEntity wire && wire.isBlocked(face);
	}

	@Override
	protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		if (!(oldState.getBlock() instanceof CopperWireBlock)) {
			CopperWireNetwork.update(serverLevel, pos);
			finishInterruptedPlacement(serverLevel, pos, state);
			return;
		}
		if (sameConnections(state, oldState)) {
			return;
		}
		CopperWireNetwork.update(serverLevel, pos);
		for (final Direction face : Direction.values()) {
			final BooleanProperty property = PROPERTY_BY_DIRECTION.get(face);
			if (state.getValue(property) != oldState.getValue(property)
					&& !(level.getBlockState(pos.relative(face)).getBlock() instanceof CopperWireBlock)) {
				CopperWireNetwork.notifyFace(serverLevel, pos, face, this);
			}
		}
		finishInterruptedPlacement(serverLevel, pos, state);
	}

	/**
	 * {@code Level.setBlock} only sends its neighbor and shape updates if the state it placed is still there after
	 * {@code onPlace}; when the network update above flips this wire's POWERED, those are skipped (vanilla dust hits the
	 * same thing and re-sends them from its own {@code onPlace}). Without the shape updates the wires next to a newly
	 * placed, immediately powered wire would never connect to it.
	 */
	private void finishInterruptedPlacement(final ServerLevel level, final BlockPos pos, final BlockState placed) {
		final BlockState current = level.getBlockState(pos);
		if (current != placed && current.getBlock() instanceof CopperWireBlock) {
			level.updateNeighborsAt(pos, current.getBlock());
			current.updateNeighbourShapes(level, pos, Block.UPDATE_CLIENTS);
		}
	}

	private static boolean sameConnections(final BlockState state, final BlockState other) {
		for (final BooleanProperty property : PROPERTY_BY_DIRECTION.values()) {
			if (state.getValue(property) != other.getValue(property)) {
				return false;
			}
		}
		return true;
	}

	@Override
	protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
		if (level.getBlockState(pos).getBlock() instanceof CopperWireBlock) {
			return;
		}
		final LongSet updated = new LongOpenHashSet();
		for (final Direction face : Direction.values()) {
			if (!state.getValue(PROPERTY_BY_DIRECTION.get(face))) {
				continue;
			}
			final BlockPos neighborPos = pos.relative(face);
			if (level.getBlockState(neighborPos).getBlock() instanceof CopperWireBlock) {
				if (!updated.contains(neighborPos.asLong())) {
					updated.addAll(CopperWireNetwork.update(level, neighborPos));
				}
			} else {
				CopperWireNetwork.notifyFace(level, pos, face, this);
			}
		}
	}

	/**
	 * Wire-to-wire links and power changes inside a network are handled by {@link CopperWireNetwork} itself, so updates
	 * sent by copper wire are ignored here - otherwise every wire a network update pings through a block would walk its
	 * whole network again.
	 */
	@Override
	protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block,
			final @Nullable Orientation orientation, final boolean movedByPiston) {
		if (level instanceof ServerLevel serverLevel && !(block instanceof CopperWireBlock)) {
			CopperWireNetwork.update(serverLevel, pos);
		}
	}

	@Override
	protected boolean isSignalSource(final BlockState state) {
		return true;
	}

	@Override
	protected boolean shouldRedstoneWireConnectTo(final BlockState state, final BlockGetter level, final BlockPos pos,
			final @Nullable Direction direction) {
		return direction != null && !isBlocked(level, pos, direction.getOpposite());
	}

	@Override
	protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
		if (!state.getValue(PROPERTY_BY_DIRECTION.get(direction.getOpposite()))) {
			return 0;
		}
		return level.getBlockEntity(pos) instanceof CopperWireBlockEntity wire ? wire.getPower() : 0;
	}

	/** Same as dust: whatever a connected face outputs also strongly powers the block on that face. */
	@Override
	protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
		return this.getSignal(state, level, pos, direction);
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos,
			final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
		if (!(itemStack.getItem() instanceof BuilderWrenchItem)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!player.mayBuild()) {
			return InteractionResult.PASS;
		}
		// The face nearest to where the wire was hit, so clicking an arm toggles that arm even when its side was hit.
		final Direction face = Direction.getApproximateNearest(hitResult.getLocation().subtract(Vec3.atCenterOf(pos)));
		if (level instanceof ServerLevel serverLevel) {
			toggleFace(serverLevel, pos, state, face, player);
		}
		return InteractionResult.SUCCESS;
	}

	private void toggleFace(final ServerLevel level, final BlockPos pos, final BlockState state, final Direction face, final Player player) {
		if (!(level.getBlockEntity(pos) instanceof CopperWireBlockEntity wire)) {
			return;
		}
		final BlockPos neighborPos = pos.relative(face);
		final BlockState neighbor = level.getBlockState(neighborPos);
		final boolean connect = !state.getValue(PROPERTY_BY_DIRECTION.get(face));
		final boolean neighborIsWire = neighbor.getBlock() instanceof CopperWireBlock;
		if (connect && !neighborIsWire && (neighbor.isAir() || neighbor.canBeReplaced())) {
			message(player, Component.translatable("block.reticula.copper_wire.nothing_to_connect", face.getSerializedName()));
			return;
		}

		// Both ends of a wire-to-wire link are cut or restored together, before either state changes, so the
		// updateShape each setBlock triggers on the other end already agrees with the new connection.
		wire.setBlocked(face, !connect);
		if (neighborIsWire && level.getBlockEntity(neighborPos) instanceof CopperWireBlockEntity neighborWire) {
			neighborWire.setBlocked(face.getOpposite(), !connect);
		}
		level.setBlock(pos, state.setValue(PROPERTY_BY_DIRECTION.get(face), connect), Block.UPDATE_CLIENTS);
		if (neighborIsWire) {
			final BlockState currentNeighbor = level.getBlockState(neighborPos);
			if (currentNeighbor.getBlock() instanceof CopperWireBlock) {
				level.setBlock(neighborPos, currentNeighbor.setValue(PROPERTY_BY_DIRECTION.get(face.getOpposite()), connect), Block.UPDATE_CLIENTS);
			}
		}
		message(player, Component.translatable(connect ? "block.reticula.copper_wire.connected" : "block.reticula.copper_wire.disconnected",
				face.getSerializedName()));
	}

	private static void message(final Player player, final Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}

	@Override
	protected boolean propagatesSkylightDown(final BlockState state) {
		return !state.getValue(WATERLOGGED);
	}

	@Override
	protected FluidState getFluidState(final BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return false;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, POWERED, WATERLOGGED);
	}
}
