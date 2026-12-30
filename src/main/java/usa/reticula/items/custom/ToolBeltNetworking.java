package usa.reticula.items.custom;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;
import usa.reticula.sounds.ReticulaSounds;

/**
 * {@link SwapHotbarPayload} is the tool belt keybind: the client only says "swap", and the server re-checks that a
 * tool belt is actually worn in the belt slot before trading its 9 slots with the hotbar slot-for-slot. A hotbar item
 * that couldn't be put in a container (shulker boxes, backpacks, another tool belt) stays put, so the belt never holds
 * anything its bundle-style insertion would have refused. Works with any menu open, since they all show the hotbar.
 */
public final class ToolBeltNetworking {
	private ToolBeltNetworking() {}

	public record SwapHotbarPayload() implements CustomPacketPayload {
		public static final SwapHotbarPayload INSTANCE = new SwapHotbarPayload();
		public static final CustomPacketPayload.Type<SwapHotbarPayload> TYPE = new CustomPacketPayload.Type<>(Reticula.id("swap_tool_belt"));
		public static final StreamCodec<RegistryFriendlyByteBuf, SwapHotbarPayload> CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public CustomPacketPayload.Type<SwapHotbarPayload> type() {
			return TYPE;
		}
	}

	public static void bootstrap() {
		ToolBeltLessons.bootstrap();
		PayloadTypeRegistry.serverboundPlay().register(SwapHotbarPayload.TYPE, SwapHotbarPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SwapHotbarPayload.TYPE, (payload, context) -> swap(context.player()));
	}

	private static void swap(final ServerPlayer player) {
		if (player.isSpectator()) {
			return;
		}
		final SimpleContainer worn = PlayerWornItems.of(player);
		final ItemStack belt = worn.getItem(PlayerWornItems.BELT);
		if (!belt.is(ReticulaItems.TOOL_BELT)) {
			return;
		}

		final Inventory inventory = player.getInventory();
		final NonNullList<ItemStack> stored = NonNullList.withSize(Inventory.getSelectionSize(), ItemStack.EMPTY);
		belt.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(stored);
		final boolean wasEmpty = stored.stream().allMatch(ItemStack::isEmpty);
		boolean moved = !wasEmpty;
		for (int slot = 0; slot < stored.size(); slot++) {
			final ItemStack hotbar = inventory.getItem(slot);
			if (!hotbar.getItem().canFitInsideContainerItems()) {
				continue;
			}
			moved |= !hotbar.isEmpty();
			inventory.setItem(slot, stored.get(slot));
			stored.set(slot, hotbar);
		}
		belt.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(stored));
		worn.setChanged();

		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ReticulaSounds.TOOL_BELT_SWAP,
				SoundSource.PLAYERS, 0.6F, 1.3F);
		if (moved) {
			ToolBeltLessons.onSwap(player, wasEmpty);
		}
	}
}
