package usa.reticula.items.custom;

import java.util.Optional;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * {@link #DISGUISE} is the skin a player is wearing via the skin talisman: a Fabric attachment rather than a
 * {@code GameProfile} swap, because vanilla clients only trust Mojang-signed {@code textures} on a player's own
 * profile, and re-sending player info would also rename them in chat/tab. Persisted and kept on death so it only
 * comes off when the talisman takes it off; synced to every client, which resolves it the same way a player head
 * does (see {@code AbstractClientPlayerSkinTalismanMixin}).
 * <p>
 * {@link SetSkinPayload} is the talisman's skin screen, addressed by hand since the talisman is always held when
 * the screen opens.
 */
public final class SkinTalismanNetworking {
	public static final AttachmentType<ResolvableProfile> DISGUISE = AttachmentRegistry.create(Reticula.id("skin_talisman_disguise"),
			builder -> builder
					.persistent(ResolvableProfile.CODEC)
					.copyOnDeath()
					.syncWith(ResolvableProfile.STREAM_CODEC, AttachmentSyncPredicate.all()));

	private SkinTalismanNetworking() {}

	public record SetSkinPayload(InteractionHand hand, String input) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<SetSkinPayload> TYPE = new CustomPacketPayload.Type<>(Reticula.id("set_skin_talisman_skin"));
		public static final StreamCodec<RegistryFriendlyByteBuf, SetSkinPayload> CODEC = StreamCodec.composite(
				InteractionHand.STREAM_CODEC, SetSkinPayload::hand,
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
		final ItemStack stack = player.getItemInHand(payload.hand());
		if (!stack.is(ReticulaItems.SKIN_TALISMAN)) {
			return;
		}
		parsed.get().ifPresentOrElse(
				profile -> stack.set(DataComponents.PROFILE, profile),
				() -> stack.remove(DataComponents.PROFILE));
	}
}
