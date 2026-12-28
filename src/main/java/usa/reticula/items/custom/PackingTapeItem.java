package usa.reticula.items.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.PackagedBlockEntity;
import usa.reticula.config.ReticulaConfig;
import usa.reticula.sounds.ReticulaSounds;

/**
 * Packing tape: sneak + right-click a block that has a block entity to swap it for a {@code packaged_block} holding its
 * state and data. Sneaking is required because a plain right-click goes to the block first (a chest opens), and sneaking
 * with an item in hand is vanilla's way past that. Which block entities may be packed is {@link ReticulaConfig#canPack};
 * anything only an operator could set up, and two-block blocks (beds), never are.
 */
public class PackingTapeItem extends Item {
	public PackingTapeItem(final Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		final Player player = context.getPlayer();
		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		final BlockState state = level.getBlockState(pos);
		final BlockEntity blockEntity = level.getBlockEntity(pos);
		if (player == null || !player.isSecondaryUseActive() || blockEntity == null || state.is(ReticulaBlocks.PACKAGED_BLOCK)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		final ItemStack stack = context.getItemInHand();
		if (!player.mayUseItemAt(pos, context.getClickedFace(), stack) || !level.mayInteract(player, pos)) {
			return InteractionResult.FAIL;
		}
		if ((state.getDestroySpeed(level, pos) < 0.0F && !player.hasInfiniteMaterials())
				|| (blockEntity.getType().onlyOpCanSetNbt() && !player.canUseGameMasterBlocks())
				|| state.hasProperty(BlockStateProperties.BED_PART)
				|| state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
				|| !ReticulaConfig.canPack(blockEntity.getType())) {
			player.sendOverlayMessage(Component.translatable("item.reticula.packing_tape.cannot_pack", state.getBlock().getName()));
			return InteractionResult.FAIL;
		}

		final CompoundTag data = blockEntity.saveWithoutMetadata(level.registryAccess());
		BlockState packed = state;
		// A boxed half of a double chest comes out single; the other half already turns single when this one leaves.
		if (packed.hasProperty(ChestBlock.TYPE)) {
			packed = packed.setValue(ChestBlock.TYPE, ChestType.SINGLE);
		}
		// Otherwise unboxing a waterlogged block would make a water source anywhere, the Nether included.
		if (packed.hasProperty(BlockStateProperties.WATERLOGGED)) {
			packed = packed.setValue(BlockStateProperties.WATERLOGGED, false);
		}

		// Skipping block entity side effects keeps a container's items from spilling out as it's replaced.
		level.setBlock(pos, ReticulaBlocks.PACKAGED_BLOCK.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS);
		if (level.getBlockEntity(pos) instanceof final PackagedBlockEntity box) {
			box.pack(packed, data);
		}

		level.playSound(null, pos, ReticulaSounds.PACKAGED_BLOCK_PACK, SoundSource.BLOCKS, 1.0F, 1.0F);
		stack.hurtAndBreak(1, player, context.getHand());
		return InteractionResult.SUCCESS;
	}
}
