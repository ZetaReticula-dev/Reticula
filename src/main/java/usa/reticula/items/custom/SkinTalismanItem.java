package usa.reticula.items.custom;

import java.util.Objects;
import java.util.function.Consumer;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;

/**
 * Sneak + use opens a screen to pick a skin (same input as the player mask, see {@link PlayerMaskSkins}), stored on
 * the stack as the {@code minecraft:profile} component a player head would carry. Plain use copies that profile onto
 * the player as {@link SkinTalismanNetworking#DISGUISE}, which every client then renders in place of the player's own
 * skin; using it again while already wearing the same skin takes it off. The illusioner's mirror sounds, since it's
 * the one vanilla mob that disguises itself.
 */
public class SkinTalismanItem extends Item {
	private static final int COOLDOWN_TICKS = 20;

	/** Screens are client-only, so the client entrypoint installs this; a no-op on a dedicated server. */
	private static Consumer<InteractionHand> skinEditorOpener = hand -> {};

	public SkinTalismanItem(final Item.Properties properties) {
		super(properties);
	}

	public static void setSkinEditorOpener(final Consumer<InteractionHand> opener) {
		skinEditorOpener = opener;
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		if (player.isShiftKeyDown()) {
			if (level.isClientSide()) {
				skinEditorOpener.accept(hand);
			}
			return InteractionResult.SUCCESS;
		}

		final ItemStack stack = player.getItemInHand(hand);
		final ResolvableProfile selected = stack.get(DataComponents.PROFILE);
		final ResolvableProfile current = player.getAttached(SkinTalismanNetworking.DISGUISE);
		if (selected == null && current == null) {
			if (!level.isClientSide()) {
				player.sendOverlayMessage(Component.translatable("item.reticula.skin_talisman.empty"));
			}
			return InteractionResult.FAIL;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		if (selected == null || Objects.equals(selected, current)) {
			player.removeAttached(SkinTalismanNetworking.DISGUISE);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ILLUSIONER_PREPARE_MIRROR, SoundSource.PLAYERS, 1.0F, 1.0F);
		} else {
			player.setAttached(SkinTalismanNetworking.DISGUISE, selected);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
		return InteractionResult.SUCCESS_SERVER;
	}

	/** Same naming as {@link PlayerMaskItem#getName}. */
	@Override
	public Component getName(final ItemStack itemStack) {
		final ResolvableProfile profile = itemStack.get(DataComponents.PROFILE);
		return profile != null && profile.name().isPresent()
				? Component.translatable(this.getDescriptionId() + ".named", profile.name().get())
				: super.getName(itemStack);
	}
}
