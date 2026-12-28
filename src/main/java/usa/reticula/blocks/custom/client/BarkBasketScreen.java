package usa.reticula.blocks.custom.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.BarkBasketMenu;

/** Copy of vanilla's HopperScreen with the basket's three-slot background. */
public class BarkBasketScreen extends AbstractContainerScreen<BarkBasketMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/bark_basket.png");

	public BarkBasketScreen(final BarkBasketMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, 176, 133);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		final int xo = (this.width - this.imageWidth) / 2;
		final int yo = (this.height - this.imageHeight) / 2;
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}
}
