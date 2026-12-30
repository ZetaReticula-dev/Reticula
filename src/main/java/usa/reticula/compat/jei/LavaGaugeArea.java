package usa.reticula.compat.jei;

import java.util.List;

import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.runtime.IRecipesGui;

import net.minecraft.client.renderer.Rect2i;

/** A smelter's lava gauge: opens melting and alloying. The screen draws the tooltip itself, because the gauge already has one saying how much lava is left. */
final class LavaGaugeArea implements IGuiClickableArea {
	private static final Rect2i AREA = new Rect2i(8, 37, 16, 66);

	@Override
	public Rect2i getArea() {
		return AREA;
	}

	@Override
	public boolean isTooltipEnabled() {
		return false;
	}

	@Override
	public void onClick(final IFocusFactory focusFactory, final IRecipesGui recipesGui) {
		recipesGui.showTypes(List.of(JeiTypes.MELTING, JeiTypes.ALLOYING));
	}
}
