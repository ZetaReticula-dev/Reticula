package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.sounds.ReticulaSounds;

/**
 * A block boxed up with packing tape ({@link usa.reticula.items.custom.PackingTapeItem}). Breaking it drops the
 * box with its contents; right-clicking it puts the boxed block back, block entity data and all. If the box was placed
 * without sneaking, the unboxed block is turned to face the player who placed the box, like placing it fresh would.
 */
public class PackagedBlock extends BaseEntityBlock {
	public PackagedBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new PackagedBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack itemStack) {
		super.setPlacedBy(level, pos, state, by, itemStack);
		if (by != null && !by.isShiftKeyDown() && level.getBlockEntity(pos) instanceof final PackagedBlockEntity box) {
			// The way a furnace or chest placed right now would face: toward the player.
			box.setFacing(by.getDirection().getOpposite());
		}
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		// The client never gets the box's contents, so it can't tell an empty box apart: it always swings and lets the
		// server decide.
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (!(level.getBlockEntity(pos) instanceof final PackagedBlockEntity box) || box.getPackedState() == null) {
			return InteractionResult.PASS;
		}
		if (!player.mayBuild() || !level.mayInteract(player, pos)) {
			return InteractionResult.FAIL;
		}

		BlockState inner = box.getPackedState();
		// Same rule as BlockItem.updateCustomBlockEntityTag: a box can be made in creative with any data in it.
		if (inner.getBlock() instanceof final EntityBlock entityBlock) {
			final BlockEntity probe = entityBlock.newBlockEntity(pos, inner);
			if (probe != null && probe.getType().onlyOpCanSetNbt() && !player.canUseGameMasterBlocks()) {
				return InteractionResult.FAIL;
			}
		}

		inner = rotateToward(inner, box.getFacing());
		inner = Block.updateFromNeighbourShapes(inner, level, pos);
		level.setBlock(pos, inner, Block.UPDATE_ALL);

		final BlockEntity unpacked = level.getBlockEntity(pos);
		if (unpacked != null) {
			try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(unpacked.problemPath(), Reticula.LOGGER)) {
				unpacked.loadWithComponents(TagValueInput.create(reporter, level.registryAccess(), box.getPackedData()));
			}
			unpacked.setChanged();
			level.sendBlockUpdated(pos, inner, inner, Block.UPDATE_ALL);
		}

		level.playSound(null, pos, ReticulaSounds.PACKAGED_BLOCK_UNPACK, SoundSource.BLOCKS, 1.0F, 1.0F);
		// Then the unboxed block landing, as if it had just been placed.
		final Holder<SoundEvent> sound = inner.getSounds(level).placeSound().orElse(null);
		if (sound != null) {
			level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 0.8F);
		}
		return InteractionResult.SUCCESS;
	}

	/** Turns the state (with {@link BlockState#rotate}, so every property follows) until its horizontal facing is {@code target}. */
	private static BlockState rotateToward(final BlockState state, final @Nullable Direction target) {
		if (target == null) {
			return state;
		}
		final Direction current;
		if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
			current = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
		} else if (state.hasProperty(BlockStateProperties.FACING) && state.getValue(BlockStateProperties.FACING).getAxis().isHorizontal()) {
			current = state.getValue(BlockStateProperties.FACING);
		} else {
			return state;
		}
		for (final Rotation rotation : Rotation.values()) {
			if (rotation.rotate(current) == target) {
				return state.rotate(rotation);
			}
		}
		return state;
	}
}
