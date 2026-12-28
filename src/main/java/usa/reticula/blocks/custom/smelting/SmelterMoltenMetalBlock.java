package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The physical side of a smelter's molten contents: an invisible block filling the interior up to the metal's surface,
 * in 16 one-pixel layers, that burns like lava and drags like it. It holds no metal - the control block's
 * {@link MoltenTank} is the only record and {@code SmelterRenderer} still draws the per-metal layers - and only the
 * control block places or removes it ({@link SmelterControlBlockEntity}), so it can't be bucketed, pushed, picked,
 * replaced, broken or dropped. Outline and collision are empty so clicks and movement pass through to the floor.
 */
public class SmelterMoltenMetalBlock extends Block {
	public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, 16);
	private static final VoxelShape[] SHAPES = new VoxelShape[17];
	// Lava's drag: vanilla halves an entity's motion each tick it is in lava.
	private static final Vec3 DRAG = new Vec3(0.5, 0.8, 0.5);

	static {
		for (int layers = 1; layers <= 16; layers++) {
			SHAPES[layers] = Block.box(0.0, 0.0, 0.0, 16.0, layers, 16.0);
		}
	}

	public SmelterMoltenMetalBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 16));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LAYERS);
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
		return SHAPES[state.getValue(LAYERS)];
	}

	/** Copied from {@code LavaFluid.entityInside}, plus a cobweb-style slowdown in place of lava's fluid drag. */
	@Override
	protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier,
			final boolean isPrecise) {
		entity.makeStuckInBlock(state, DRAG);
		effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
		effectApplier.apply(InsideBlockEffectType.LAVA_IGNITE);
		effectApplier.runAfter(InsideBlockEffectType.LAVA_IGNITE, Entity::lavaHurt);
	}

	@Override
	protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
		return false;
	}

	@Override
	protected boolean canBeReplaced(final BlockState state, final Fluid fluid) {
		return false;
	}

	@Override
	protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
		return ItemStack.EMPTY;
	}
}
