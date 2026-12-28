package usa.reticula.blocks.custom.xp_tank;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

/**
 * Sneaking moves all of the experience at once. An event, because vanilla skips the block's own use methods when a sneaking
 * player holds anything in either hand: a bottle would never reach the tank, and nor would an empty hand beside a shield.
 */
public final class XpTankEvents {
	public static void bootstrap() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			final BlockPos pos = hit.getBlockPos();
			if (player.isSpectator() || !player.isSecondaryUseActive() || !(level.getBlockState(pos).getBlock() instanceof XpTankBlock)) {
				return InteractionResult.PASS;
			}
			final ItemStack held = player.getItemInHand(hand);
			if (XpTankBlock.isBottle(held)) {
				return XpTankBlock.fillBottle(level, pos, player, hand, true);
			}
			return held.isEmpty() && hand == InteractionHand.MAIN_HAND ? XpTankBlock.deposit(level, pos, player, true) : InteractionResult.PASS;
		});
	}

	private XpTankEvents() {
	}
}
