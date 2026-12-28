package usa.reticula.items.custom;

import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PlayerHeadItem;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/**
 * A wear-only player head. It's a {@link BlockItem} for {@code Blocks.PLAYER_HEAD} purely because
 * {@code LivingEntityRenderer.extractRenderState} only draws the skinned skull model on an entity's head when the
 * head-slot item is a {@code BlockItem} of an {@code AbstractSkullBlock} - anything else falls back to the flat
 * item-on-head render. Being one gets that render (and the {@code minecraft:profile} skin lookup) for free with no
 * mixin; {@link #useOn} and {@link #registerBlocks} are overridden so it can never place the block or replace
 * {@code Items.PLAYER_HEAD} as the block's item. Skin it the same way as a player head:
 * {@code /give @s reticula:player_mask[profile="<player name or uuid>"]}, or right-click it in any inventory
 * to open a screen that takes a player name or skin link (see {@link PlayerMaskSkins}).
 */
public class PlayerMaskItem extends BlockItem {
	/**
	 * Opens the skin screen for the clicked slot. Screens are client-only, so the client entrypoint installs this
	 * instead of this common class referencing one; it's a no-op on a dedicated server.
	 */
	private static Consumer<Slot> skinEditorOpener = slot -> {};

	public PlayerMaskItem(final Block block, final Item.Properties properties) {
		super(block, properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		return InteractionResult.PASS;
	}

	public static void setSkinEditorOpener(final Consumer<Slot> opener) {
		skinEditorOpener = opener;
	}

	/**
	 * Right-click with an empty cursor opens the skin screen instead of picking up half the stack - the same hook
	 * {@code BundleItem} uses to take its own right-click. Returning true on both sides keeps the server from
	 * picking the stack up either.
	 */
	@Override
	public boolean overrideOtherStackedOnMe(final ItemStack self, final ItemStack other, final Slot slot, final ClickAction clickAction,
			final Player player, final SlotAccess carriedItem) {
		if (clickAction != ClickAction.SECONDARY || !other.isEmpty()) {
			return false;
		}
		if (player.level().isClientSide()) {
			skinEditorOpener.accept(slot);
		}
		return true;
	}

	@Override
	public void registerBlocks(final Map<Block, Item> map, final Item item) {
	}

	/** Copied from {@link PlayerHeadItem#getName}. */
	@Override
	public Component getName(final ItemStack itemStack) {
		ResolvableProfile profile = itemStack.get(DataComponents.PROFILE);
		return profile != null && profile.name().isPresent()
				? Component.translatable(this.getDescriptionId() + ".named", profile.name().get())
				: super.getName(itemStack);
	}
}
