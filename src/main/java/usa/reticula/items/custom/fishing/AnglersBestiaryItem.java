package usa.reticula.items.custom.fishing;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Opens the reader's own page of every fish they've caught ({@link FishBestiary}); the book itself stores nothing. */
public class AnglersBestiaryItem extends Item {
	/** Screens are client-only, so the client entrypoint installs this; a no-op on a dedicated server. */
	private static Runnable screenOpener = () -> {};

	public AnglersBestiaryItem(final Item.Properties properties) {
		super(properties);
	}

	public static void setScreenOpener(final Runnable opener) {
		screenOpener = opener;
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		if (level.isClientSide()) {
			screenOpener.run();
		}
		return InteractionResult.SUCCESS;
	}
}
