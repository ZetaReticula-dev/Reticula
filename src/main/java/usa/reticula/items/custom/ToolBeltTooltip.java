package usa.reticula.items.custom;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.component.ItemContainerContents;

/** {@link ToolBeltItem}'s hover preview, the counterpart of vanilla's {@code BundleTooltip}; drawn by {@code ClientToolBeltTooltip}. */
public record ToolBeltTooltip(ItemContainerContents contents) implements TooltipComponent {
}
