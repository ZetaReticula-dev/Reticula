package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.items.ReticulaItems;

/**
 * The grown tea plant. Its leaves darken as it ages, and shearing it gives green, yellow or black tea
 * leaves (plus sticks) to match, cutting it back to a {@link SmallTeaBushBlock}. An axe stops it ageing, so it can be
 * kept at one colour. Modeled on Farmer's Respite's tea bush.
 */
public class TeaBushBlock extends VegetationBlock {
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	public static final BooleanProperty STUNTED = BooleanProperty.create("stunted");
	private static final int AGE_CHANCE = 12;
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

	public TeaBushBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(AGE, 0).setValue(STUNTED, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, STUNTED);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return state.getValue(AGE) < 3 && !state.getValue(STUNTED);
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (random.nextInt(AGE_CHANCE) == 0) {
			level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
		}
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		final boolean shears = stack.is(Items.SHEARS);
		if (!shears && (!stack.is(ItemTags.AXES) || state.getValue(STUNTED))) {
			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		}
		if (!level.isClientSide()) {
			if (shears) {
				harvest(level, pos, state.getValue(AGE));
				level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
			} else {
				level.setBlock(pos, state.setValue(STUNTED, true), Block.UPDATE_CLIENTS);
				level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			level.gameEvent(player, shears ? GameEvent.SHEAR : GameEvent.BLOCK_CHANGE, pos);
			stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
		}
		return InteractionResult.SUCCESS;
	}

	private void harvest(final Level level, final BlockPos pos, final int age) {
		final RandomSource random = level.getRandom();
		Block.popResource(level, pos, new ItemStack(Items.STICK, 2 + random.nextInt(2)));
		switch (age) {
			case 0 -> dropLeaves(level, pos, ReticulaItems.GREEN_TEA_LEAVES, 2 + random.nextInt(2));
			case 1 -> dropLeaves(level, pos, ReticulaItems.YELLOW_TEA_LEAVES, 2 + random.nextInt(2));
			case 2 -> {
				dropLeaves(level, pos, ReticulaItems.YELLOW_TEA_LEAVES, 1 + random.nextInt(2));
				dropLeaves(level, pos, ReticulaItems.BLACK_TEA_LEAVES, 1 + random.nextInt(2));
			}
			default -> dropLeaves(level, pos, ReticulaItems.BLACK_TEA_LEAVES, 2 + random.nextInt(2));
		}
		level.setBlockAndUpdate(pos, ReticulaBlocks.SMALL_TEA_BUSH.defaultBlockState());
	}

	private static void dropLeaves(final Level level, final BlockPos pos, final Item leaves, final int count) {
		Block.popResource(level, pos, new ItemStack(leaves, count));
	}

	@Override
	protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
		return new ItemStack(ReticulaItems.TEA_SEEDS);
	}
}
