package usa.reticula.items.custom;

import java.util.function.Consumer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * A guide book item (Forging For Dummies, the forge handbook): opens the data-driven book with the item's own id - see
 * {@link usa.reticula.items.custom.client.guide.GuideBookLoader}. Its pages are static content, so unlike a written book it
 * keeps no state on the stack.
 */
public class GuideBookItem extends Item {
	/** Screens are client-only, so the client entrypoint installs this; a no-op on a dedicated server. */
	private static Consumer<Identifier> screenOpener = book -> {};

	public GuideBookItem(final Item.Properties properties) {
		super(properties);
	}

	public static void setScreenOpener(final Consumer<Identifier> opener) {
		screenOpener = opener;
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		if (level.isClientSide()) {
			screenOpener.accept(BuiltInRegistries.ITEM.getKey(this));
		}
		return InteractionResult.SUCCESS;
	}
}
