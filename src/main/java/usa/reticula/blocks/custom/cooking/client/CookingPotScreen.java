package usa.reticula.blocks.custom.cooking.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.cooking.CookingPotBlockEntity;
import usa.reticula.blocks.custom.cooking.CookingPotMenu;

/** Background, progress arrow, campfire and water droplets all come from one 256x256 sheet; the fills sit right of the panel. */
public class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/cooking_pot.png");
	private static final int DROPS_X = 8;
	private static final int DROPS_Y = 37;
	private static final int DROP_WIDTH = 5;
	private static final int DROP_HEIGHT = 7;
	private static final int DROP_SPACING = 6;

	public CookingPotScreen(final CookingPotMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, 176, 166);
		this.inventoryLabelY = this.imageHeight - 94;
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		final int xo = (this.width - this.imageWidth) / 2;
		final int yo = (this.height - this.imageHeight) / 2;
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo, yo, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		if (this.menu.isHot()) {
			graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo + 47, yo + 54, 176.0F, 16.0F, 18, 16, 256, 256);
		}
		for (int drop = 0; drop < this.menu.water(); drop++) {
			graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo + DROPS_X + drop * DROP_SPACING, yo + DROPS_Y, 176.0F, 32.0F, DROP_WIDTH, DROP_HEIGHT, 256, 256);
		}
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo + 90, yo + 27, 176.0F, 0.0F, this.menu.cookProgress(), 16, 256, 256);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		final int dropsWidth = (CookingPotBlockEntity.MAX_WATER - 1) * DROP_SPACING + DROP_WIDTH;
		if (this.isHovering(DROPS_X, DROPS_Y, dropsWidth, DROP_HEIGHT, graphics.mouseX(), graphics.mouseY())) {
			graphics.setTooltipForNextFrame(this.font, Component.translatable("container.reticula.cooking_pot.water", this.menu.water(), CookingPotBlockEntity.MAX_WATER),
					graphics.mouseX(), graphics.mouseY());
		}
	}
}
