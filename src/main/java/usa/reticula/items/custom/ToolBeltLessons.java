package usa.reticula.items.custom;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;

/**
 * Tells a player how to swap a worn tool belt, above the hotbar, each time they put one on. The first swap earns an
 * advancement, and until then a swap into an empty belt also says how to get the hotbar back.
 */
public final class ToolBeltLessons {
	private static final Identifier ADVANCEMENT = Reticula.id("story/tool_belt_swap");
	private static final String CRITERION = "swap";
	/** Set while wearing a belt they've already been told about. Saved, or rejoining would count as putting it on again. */
	private static final AttachmentType<Boolean> TOLD = AttachmentRegistry.create(Reticula.id("told_about_tool_belt"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());

	private ToolBeltLessons() {}

	public static void bootstrap() {
	}

	/** Whatever the reader has the swap bound to: {@code KeyMappingNameMixin} fills it in on their client. */
	static Component swapKey() {
		return Component.keybind("keybind.reticula.tool_belt_swap");
	}

	/** A belt was just put on by hand, which counts even if it was traded for the one already worn. */
	static void equipped(final ServerPlayer player) {
		player.removeAttached(TOLD);
		remind(player);
	}

	/**
	 * Called when a belt may have just been put on. When that was in the inventory, only once it has closed, since it covers
	 * the message.
	 */
	public static void remind(final ServerPlayer player) {
		if (!PlayerWornItems.of(player).getItem(PlayerWornItems.BELT).is(ReticulaItems.TOOL_BELT)) {
			player.removeAttached(TOLD);
		} else if (player.setAttached(TOLD, true) == null) {
			player.sendOverlayMessage(Component.translatable("item.reticula.tool_belt.swap", swapKey()));
		}
	}

	/** @param intoEmpty whether the hotbar went into an empty belt, which can look like losing it */
	static void onSwap(final ServerPlayer player, final boolean intoEmpty) {
		if (hasSwapped(player)) {
			return;
		}
		if (intoEmpty) {
			player.sendOverlayMessage(Component.translatable("item.reticula.tool_belt.swap_back", swapKey()));
		}
		player.getAdvancements().award(advancement(player), CRITERION);
	}

	/** Also true if a data pack has taken the advancement out, rather than telling them forever. */
	private static boolean hasSwapped(final ServerPlayer player) {
		final AdvancementHolder advancement = advancement(player);
		return advancement == null || player.getAdvancements().getOrStartProgress(advancement).isDone();
	}

	private static AdvancementHolder advancement(final ServerPlayer player) {
		return player.level().getServer().getAdvancements().get(ADVANCEMENT);
	}
}
