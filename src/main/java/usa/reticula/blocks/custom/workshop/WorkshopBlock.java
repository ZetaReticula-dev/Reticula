package usa.reticula.blocks.custom.workshop;

import usa.reticula.blocks.ReticulaBlockEntities;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.motion.MotionMachineBlock;
import usa.reticula.blocks.custom.motion.MotionPart;
import usa.reticula.blocks.custom.pipes.FluidPart;

/** Any of the workshop's machines. A shaft goes in at the back, and everything else is done by hand or with hoppers. */
public final class WorkshopBlock extends MotionMachineBlock implements FluidPart {
	/** The crusher is open at the top, so that things and people fall in. */
	private static final VoxelShape HOPPER = Shapes.join(Shapes.block(), Block.box(1.0, 9.0, 1.0, 15.0, 16.0, 15.0), BooleanOp.ONLY_FIRST);

	private static final VoxelShape LOW = Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0);
	private static final VoxelShape LATHE = Block.box(0.0, 0.0, 0.0, 16.0, 15.0, 16.0);

	private final MachineKind kind;

	public WorkshopBlock(final MachineKind kind, final Properties properties) {
		super(properties);
		this.kind = kind;
		this.registerDefaultState(this.defaultBlockState().setValue(MotionPart.TURNING, false));
	}

	public MachineKind kind() {
		return this.kind;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(MotionPart.TURNING);
	}

	@Override
	public double inertia() {
		return 10.0;
	}

	@Override
	public double drag() {
		return 0.05;
	}

	@Override
	public boolean takesWork() {
		return true;
	}

	@Override
	public boolean passesFluid(final BlockState state) {
		return false;
	}

	/** Only the washer needs any water. */
	@Override
	public boolean joinsPipe(final BlockState state, final Direction side) {
		return this.kind == MachineKind.WASHER && !this.joinsShaft(state, side);
	}

	/** They stand upright, so the shaft only goes in from the side. If there's none to go on, the front looks at the player. */
	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final BlockState state = super.getStateForPlacement(context);
		final Direction back = context.getClickedFace().getOpposite();
		final BlockState there = context.getLevel().getBlockState(context.getClickedPos().relative(back));
		final boolean onShaft = back.getAxis().isHorizontal() && there.getBlock() instanceof MotionPart part && part.joinsShaft(there, context.getClickedFace());
		return onShaft ? state : state.setValue(FACING, context.getHorizontalDirection());
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.kind == MachineKind.CRUSHER ? HOPPER : this.kind == MachineKind.WIRE_MILL ? LOW : this.kind == MachineKind.LATHE ? LATHE : Shapes.block();
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new WorkshopBlockEntity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level.isClientSide() || type != ReticulaBlockEntities.WORKSHOP ? null
				: (BlockEntityTicker<T>) (BlockEntityTicker<WorkshopBlockEntity>) (in, pos, now, machine) -> machine.tick((ServerLevel) in, pos, now);
	}

	/** Puts in what's in the hand, or swaps it for what's inside, if the machine can do anything with it. Anything else is used as usual, so that shafts and pipes can be put against it. */
	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (stack.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (this.kind == MachineKind.WASHER && stack.is(Items.WATER_BUCKET) && level.getBlockEntity(pos) instanceof WorkshopBlockEntity washer) {
			// Even if it's full, so that the bucket isn't poured out over the floor instead.
			if (!level.isClientSide() && washer.fill()) {
				player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
				level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		if (!(level.getBlockEntity(pos) instanceof WorkshopBlockEntity machine) || !machine.accepts(stack)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			machine.takeFrom(player, hand, stack);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!player.isSecondaryUseActive() && player.getMainHandItem().isEmpty() && level.getBlockEntity(pos) instanceof WorkshopBlockEntity machine
				&& (level.isClientSide() || machine.giveTo(player))) {
			return InteractionResult.SUCCESS;
		}
		// Nothing to take, so it says why.
		return super.useWithoutItem(state, level, pos, player, hit);
	}

	@Override
	protected Component read(final BlockState state, final ServerLevel level, final BlockPos pos) {
		return level.getBlockEntity(pos) instanceof WorkshopBlockEntity machine ? machine.status(level) : Component.empty();
	}
}
