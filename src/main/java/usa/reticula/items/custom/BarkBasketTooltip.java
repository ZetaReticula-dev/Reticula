package usa.reticula.items.custom;

import java.util.List;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/** {@link BarkBasketItem}'s hover preview; drawn by {@code ClientBarkBasketTooltip}. */
public record BarkBasketTooltip(List<ItemStack> stacks, int selected) implements TooltipComponent {
}
