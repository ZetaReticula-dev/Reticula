package usa.reticula.items.custom.forging;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import usa.reticula.components.ReticulaDataComponents;
import usa.reticula.items.ReticulaItems;

/**
 * A wooden handle sawn from planks: one item for every wood, its wood in {@link ReticulaDataComponents#HANDLE_WOOD}
 * (like a potion's contents), so 16 woods don't mean 16 items. The plain stick from leaves stays the free default
 * handle; this is the cosmetic upgrade. Named like {@link ForgePartItem}: "Oak Handle".
 */
public class ToolHandleItem extends Item {
	public ToolHandleItem(final Item.Properties properties) {
		super(properties);
	}

	public static ItemStack of(final HandleWood wood) {
		final ItemStack stack = new ItemStack(ReticulaItems.TOOL_HANDLE);
		stack.set(ReticulaDataComponents.HANDLE_WOOD, wood);
		return stack;
	}

	@Override
	public Component getName(final ItemStack stack) {
		final HandleWood wood = stack.get(ReticulaDataComponents.HANDLE_WOOD);
		if (wood == null) {
			return super.getName(stack);
		}
		return Component.translatable("item.reticula.tool_handle.named", wood.displayName());
	}
}
