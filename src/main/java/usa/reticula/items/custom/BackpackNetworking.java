package usa.reticula.items.custom;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;

import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;

/**
 * {@link OpenWornPayload} is the open-backpack keybind: the client only says "open", and the server re-checks that a
 * backpack is actually worn in the back slot before opening the same {@link BackpackMenu} a held backpack uses, tied
 * to the back slot instead of a hand. The worn-slot container is the live attachment object, so the menu closes if
 * the backpack leaves the slot (death, a command) the same way the held menu closes when it leaves the hand.
 */
public final class BackpackNetworking {
	private BackpackNetworking() {}

	public record OpenWornPayload() implements CustomPacketPayload {
		public static final OpenWornPayload INSTANCE = new OpenWornPayload();
		public static final CustomPacketPayload.Type<OpenWornPayload> TYPE = new CustomPacketPayload.Type<>(Reticula.id("open_worn_backpack"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenWornPayload> CODEC = StreamCodec.unit(INSTANCE);

		@Override
		public CustomPacketPayload.Type<OpenWornPayload> type() {
			return TYPE;
		}
	}

	public static void bootstrap() {
		PayloadTypeRegistry.serverboundPlay().register(OpenWornPayload.TYPE, OpenWornPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(OpenWornPayload.TYPE, (payload, context) -> open(context.player()));
	}

	private static void open(final ServerPlayer player) {
		if (player.isSpectator() || player.containerMenu != player.inventoryMenu) {
			return;
		}
		final ItemStack backpack = PlayerWornItems.of(player).getItem(PlayerWornItems.BACK);
		if (!backpack.is(ReticulaItems.BACKPACK)) {
			return;
		}
		player.openMenu(new SimpleMenuProvider(
				(containerId, inventory, p) -> new BackpackMenu(containerId, inventory, backpack,
						holder -> PlayerWornItems.of(holder).getItem(PlayerWornItems.BACK) == backpack),
				backpack.getHoverName()));
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(),
				SoundSource.PLAYERS, 1.0F, 1.0F);
	}
}
