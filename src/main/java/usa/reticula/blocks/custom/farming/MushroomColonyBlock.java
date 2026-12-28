package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;

/** A mushroom patch that fruits on loam: picked once full, it drops back a stage and starts over. */
public class MushroomColonyBlock extends BushBlock {
	public static final int MAX_AGE = 3;
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 8.0);
	private final Item mushroom;

	public MushroomColonyBlock(final Item mushroom, final BlockBehaviour.Properties properties) {
		super(properties);
		this.mushroom = mushroom;
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return state.is(ReticulaBlocks.LOAM) || state.is(ReticulaBlocks.LOAM_FARMLAND) || state.isSolidRender();
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return state.getValue(AGE) < MAX_AGE;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		final boolean onLoam = level.getBlockState(pos.below()).is(ReticulaBlocks.LOAM);
		if (level.getRawBrightness(pos, 0) <= 12 && random.nextInt(onLoam ? 3 : 8) == 0) {
			level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
		}
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (state.getValue(AGE) < MAX_AGE) {
			return InteractionResult.PASS;
		}
		popResource(level, pos, new ItemStack(this.mushroom, 1 + level.getRandom().nextInt(3)));
		level.playSound(player, pos, SoundEvents.MOOSHROOM_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.setBlock(pos, state.setValue(AGE, 1), 2);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}
}
