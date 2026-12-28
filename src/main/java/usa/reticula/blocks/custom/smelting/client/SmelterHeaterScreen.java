package usa.reticula.blocks.custom.smelting.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.SmelterHeaterMenu;

/**
 * The bloomery heater: the brick furnace screen cut down to its fuel slot and flame (see
 * {@code blockbench/smelter_heater_gui.py}). The flame burns down exactly as in {@code AbstractFurnaceScreen}.
 */
public class SmelterHeaterScreen extends AbstractContainerScreen<SmelterHeaterMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/smelter_heater.png");
	private static final Identifier LIT_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
	private static final int FLAME_X = 80;
	private static final int FLAME_Y = 36;

	public SmelterHeaterScreen(final SmelterHeaterMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, 176, 166);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		if (this.menu.isLit()) {
			final int height = Mth.ceil(this.menu.litProgress() * 13.0F) + 1;
			graphics.blitSprite(GuiPipeline.TEXTURED, LIT_SPRITE, 14, 14, 0, 14 - height, this.leftPos + FLAME_X, this.topPos + FLAME_Y + 14 - height, 14,
					height);
		}
	}
}
