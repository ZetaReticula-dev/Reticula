package usa.reticula.blocks.custom.cooking.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.cooking.TeaPotBlockEntity;
import usa.reticula.blocks.custom.cooking.TeaPotMenu;

/** Background, progress arrow, campfire and water all come from one 256x256 sheet; the fills sit right of the panel. */
public class TeaPotScreen extends AbstractContainerScreen<TeaPotMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/copper_tea_pot.png");
	private static final int WATER_X = 30;
	private static final int WATER_Y = 18;
	private static final int WATER_WIDTH = 10;
	private static final int WATER_HEIGHT = 36;

	public TeaPotScreen(final TeaPotMenu menu, final Inventory inventory, final Component title) {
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
			graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo + 56, yo + 48, 176.0F, 16.0F, 18, 16, 256, 256);
		}
		final int filled = this.menu.water() * WATER_HEIGHT / TeaPotBlockEntity.MAX_WATER;
		if (filled > 0) {
			graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo + WATER_X, yo + WATER_Y + WATER_HEIGHT - filled, 176.0F, 32.0F + WATER_HEIGHT - filled, WATER_WIDTH, filled, 256, 256);
		}
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, xo + 90, yo + 27, 176.0F, 0.0F, this.menu.cookProgress(), 16, 256, 256);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		if (this.isHovering(WATER_X, WATER_Y, WATER_WIDTH, WATER_HEIGHT, graphics.mouseX(), graphics.mouseY())) {
			graphics.setTooltipForNextFrame(this.font, Component.translatable("container.reticula.copper_tea_pot.water", this.menu.water(), TeaPotBlockEntity.MAX_WATER),
					graphics.mouseX(), graphics.mouseY());
		}
	}
}
