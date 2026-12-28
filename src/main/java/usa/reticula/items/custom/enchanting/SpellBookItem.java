package usa.reticula.items.custom.enchanting;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import usa.reticula.blocks.custom.enchanting.InfuserOptions;

/**
 * A blank spell book. Right-click to open {@link SpellBookMenu}: pick an enchantment learned from a tablet, pay the
 * experience and take a trial; do well enough and this book becomes an enchanted book of that enchantment. The learned list
 * goes to the client as opening data, since infusing recipes have no recipe-book display and so aren't in the client's
 * recipe book.
 */
public class SpellBookItem extends Item {
	public SpellBookItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		if (!(player instanceof final ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		final ItemEnchantments learned = InfuserOptions.learnedLevels(serverPlayer);
		if (learned.isEmpty()) {
			serverPlayer.sendOverlayMessage(Component.translatable("item.reticula.spell_book.nothing_learned").withStyle(ChatFormatting.GRAY));
			return InteractionResult.FAIL;
		}
		final ItemStack stack = player.getItemInHand(hand);
		serverPlayer.openMenu(new ExtendedMenuProvider<ItemEnchantments>() {
			@Override
			public ItemEnchantments getScreenOpeningData(final ServerPlayer opener) {
				return learned;
			}

			@Override
			public Component getDisplayName() {
				return stack.getHoverName();
			}

			@Override
			public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Player opener) {
				return new SpellBookMenu(containerId, inventory, learned, hand);
			}
		});
		return InteractionResult.SUCCESS;
	}
}
