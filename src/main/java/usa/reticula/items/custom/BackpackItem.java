package usa.reticula.items.custom;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * A portable 27-slot chest that can also be set down as a block ({@code BackpackBlock}). Contents live in the stack's
 * vanilla {@code CONTAINER} component, the same one a shulker box item uses, so they survive dropping, placing,
 * breaking, renaming in an anvil, and chunk saves without any custom persistence, and vanilla already renders the
 * contents tooltip for it. {@code BlockItem.onDestroyed} spills them when the item burns or blows up.
 * <p>
 * Right-click on a block places it, like a shulker box; sneak + right-click opens it in hand instead. Right-click in
 * the air (nothing to place against) opens it too.
 */
public class BackpackItem extends BlockItem {
	public BackpackItem(final Block block, final Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		final Player player = context.getPlayer();
		if (player != null && player.isSecondaryUseActive()) {
			// PASS hands the click on to use(), which opens the backpack.
			return InteractionResult.PASS;
		}
		return super.useOn(context);
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		final ItemStack stack = player.getItemInHand(hand);
		if (player instanceof final ServerPlayer serverPlayer) {
			serverPlayer.openMenu(new SimpleMenuProvider(
					(containerId, inventory, p) -> new BackpackMenu(containerId, inventory, stack, holder -> holder.getItemInHand(hand) == stack),
					stack.getHoverName()));
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(),
					SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}
}
