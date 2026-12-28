package usa.reticula.items.custom;

import java.util.Optional;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * Applies a skin chosen in the player mask's screen. A player-inventory slot is addressed by its inventory index
 * rather than a menu slot so it still resolves from the creative inventory, whose slot wrappers don't line up with the
 * server's menu; any other container goes through the open menu, checked by container id.
 */
public final class PlayerMaskNetworking {
	private PlayerMaskNetworking() {}

	public record SetSkinPayload(boolean playerInventory, int containerId, int slot, String input) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<SetSkinPayload> TYPE = new CustomPacketPayload.Type<>(Reticula.id("set_player_mask_skin"));
		public static final StreamCodec<RegistryFriendlyByteBuf, SetSkinPayload> CODEC = StreamCodec.composite(
				ByteBufCodecs.BOOL, SetSkinPayload::playerInventory,
				ByteBufCodecs.VAR_INT, SetSkinPayload::containerId,
				ByteBufCodecs.VAR_INT, SetSkinPayload::slot,
				ByteBufCodecs.stringUtf8(PlayerMaskSkins.MAX_INPUT_LENGTH), SetSkinPayload::input,
				SetSkinPayload::new);

		@Override
		public CustomPacketPayload.Type<SetSkinPayload> type() {
			return TYPE;
		}
	}

	public static void bootstrap() {
		PayloadTypeRegistry.serverboundPlay().register(SetSkinPayload.TYPE, SetSkinPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SetSkinPayload.TYPE, (payload, context) -> apply(context.player(), payload));
	}

	private static void apply(final ServerPlayer player, final SetSkinPayload payload) {
		final Optional<Optional<ResolvableProfile>> parsed = PlayerMaskSkins.parse(payload.input()).result();
		if (parsed.isEmpty()) {
			return;
		}

		final Container container;
		final int index;
		if (payload.playerInventory()) {
			container = player.getInventory();
			index = payload.slot();
		} else {
			final AbstractContainerMenu menu = player.containerMenu;
			if (menu.containerId != payload.containerId() || !menu.isValidSlotIndex(payload.slot())) {
				return;
			}
			final Slot slot = menu.getSlot(payload.slot());
			if (!slot.allowModification(player)) {
				return;
			}
			container = slot.container;
			index = slot.getContainerSlot();
		}
		if (index < 0 || index >= container.getContainerSize()) {
			return;
		}

		final ItemStack stack = container.getItem(index);
		if (!stack.is(ReticulaItems.PLAYER_MASK)) {
			return;
		}
		parsed.get().ifPresentOrElse(
				profile -> stack.set(DataComponents.PROFILE, profile),
				() -> stack.remove(DataComponents.PROFILE));
		container.setChanged();
		player.containerMenu.broadcastChanges();
	}
}
