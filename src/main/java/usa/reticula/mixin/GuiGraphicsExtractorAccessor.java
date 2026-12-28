package usa.reticula.mixin;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Lets the inventory pop-ups clear the tooltip slot widgets under them already queued this frame. Since 26.4 each
 * {@code SlotWidget} queues its own tooltip and the first one wins, so there's no screen-level {@code extractTooltip}
 * left to cancel the way the pop-ups did before; {@code setTooltipForNextFrame} can replace a queued tooltip but has
 * no way to clear one.
 */
@Mixin(GuiGraphicsExtractor.class)
public interface  GuiGraphicsExtractorAccessor {
	@Accessor("deferredTooltip")
	void reticula$setDeferredTooltip(@Nullable Runnable deferredTooltip);
}
