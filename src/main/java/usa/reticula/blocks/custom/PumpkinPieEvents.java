package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * Turns the vanilla pumpkin pie item into a placeable-only item: right-clicking a block face places
 * {@link ReticulaBlocks#PUMPKIN_PIE} instead of eating; right-clicking empty air does nothing rather than falling
 * back to eating out of hand.
 *
 * <p>Placement is hand-rolled (mirroring what {@code BlockItem.place} does) rather than routed through a throwaway
 * {@code BlockItem} instance, because this version's item registry demands every constructed {@code Item} end up
 * registered - an unregistered one fails {@code BuiltInRegistries} freeze with "intrusive holders were not
 * registered", which only surfaces at game boot, not at compile time.
 */
public final class PumpkinPieEvents {
	public static void bootstrap() {
		UseBlockCallback.EVENT.register(PumpkinPieEvents::onUseBlock);
		UseItemCallback.EVENT.register(PumpkinPieEvents::onUseItem);
	}

	private static InteractionResult onUseBlock(final Player player, final Level level, final InteractionHand hand, final BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.PUMPKIN_PIE)) {
			return InteractionResult.PASS;
		}

		BlockPlaceContext context = new BlockPlaceContext(player, hand, stack, hit);
		BlockPos pos = context.getClickedPos();
		BlockState state = ReticulaBlocks.PUMPKIN_PIE.getStateForPlacement(context);
		if (!context.canPlace() || state == null || !state.canSurvive(level, pos)
				|| !level.isUnobstructed(state, pos, CollisionContext.of(player))
				|| !level.setBlock(pos, state, 11)) {
			return InteractionResult.FAIL;
		}

		state.getBlock().setPlacedBy(level, pos, state, player, stack);
		final BlockSoundSet soundSet = state.getSounds(level);
		soundSet.placeSound().ifPresent(sound -> level.playSound(player, pos, sound, SoundSource.BLOCKS, (soundSet.volume() + 1.0F) / 2.0F, soundSet.pitch() * 0.8F));
		level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
		stack.consume(1, player);
		return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}

	private static InteractionResult onUseItem(final Player player, final Level level, final InteractionHand hand) {
		return player.getItemInHand(hand).is(Items.PUMPKIN_PIE) ? InteractionResult.FAIL : InteractionResult.PASS;
	}

	private PumpkinPieEvents() {
	}
}
