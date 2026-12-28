package usa.reticula.blocks.custom;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import usa.reticula.Reticula;

/**
 * Opens {@link FletchingTableMenu} on any fletching table ({@link #FLETCHING_TABLES}). In this version {@code Blocks.FLETCHING_TABLE} is
 * a plain {@code Block} with no use behavior to extend, so an event is enough - no mixin or block replacement needed.
 * Mirrors {@code CraftingTableBlock.useWithoutItem}, including vanilla's rule that sneaking with an item in either
 * hand skips the block's menu.
 */
public final class FletchingTableEvents {
	/** The vanilla fletching table plus our per-wood ones; they're plain blocks too, so this tag is what opens the menu. */
	public static final TagKey<Block> FLETCHING_TABLES = TagKey.create(Registries.BLOCK, Reticula.id("fletching_tables"));
	private static final Component CONTAINER_TITLE = Component.translatable("container.reticula.fletching_table");

	public static void bootstrap() {
		UseBlockCallback.EVENT.register(FletchingTableEvents::onUseBlock);
	}

	private static InteractionResult onUseBlock(final Player player, final Level level, final InteractionHand hand, final BlockHitResult hit) {
		if (player.isSpectator() || !level.getBlockState(hit.getBlockPos()).is(FLETCHING_TABLES)) {
			return InteractionResult.PASS;
		}
		if (player.isSecondaryUseActive() && (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty())) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			player.openMenu(new SimpleMenuProvider(
					(containerId, inventory, menuPlayer) -> new FletchingTableMenu(containerId, inventory, ContainerLevelAccess.create(level, hit.getBlockPos())),
					CONTAINER_TITLE));
		}
		return InteractionResult.SUCCESS;
	}

	private FletchingTableEvents() {
	}
}
