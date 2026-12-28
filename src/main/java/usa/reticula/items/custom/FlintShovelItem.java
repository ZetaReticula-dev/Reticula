package usa.reticula.items.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * A flint shovel. Right-clicking a placed clay gravel block hollows it into an unfired clay furnace facing the player,
 * at one durability - the only way to make a clay furnace. Anything else falls through to {@link Item#useOn}, which runs
 * the vanilla shovel block transformer (dirt paths, putting out campfires) from the {@code shovel(...)} properties.
 * A class rather than a block transformer entry because the furnace has to face the player, which transformers can't do.
 */
public class FlintShovelItem extends Item {
	public FlintShovelItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();

		if (!level.getBlockState(pos).is(ReticulaBlocks.CLAY_GRAVEL)) {
			return super.useOn(context);
		}

		final Player player = context.getPlayer();
		final BlockState furnace = ReticulaBlocks.CLAY_FURNACE.defaultBlockState()
				.setValue(FurnaceBlock.FACING, context.getHorizontalDirection().getOpposite());

		// Sound and cost copied from the shovel's dirt-path flattening.
		level.playSound(player, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);

		if (!level.isClientSide()) {
			level.setBlock(pos, furnace, 11);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, furnace));
			if (player != null) {
				context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
			}
		}

		return InteractionResult.SUCCESS;
	}
}
