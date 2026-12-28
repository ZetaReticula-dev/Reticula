package usa.reticula.items.custom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.Block;

/**
 * Places {@code StatueBlock}, reserving the space above the same way vanilla's door/tall-flower items do (see
 * {@link DoubleHighBlockItem}). Reads the {@code minecraft:profile} component the same way {@code PlayerHeadItem}
 * does, so a statue given a skin shows "Statue of &lt;name&gt;" instead of the generic name.
 */
public class StatueItem extends DoubleHighBlockItem {
	public StatueItem(final Block block, final Item.Properties properties) {
		super(block, properties);
	}

	@Override
	public Component getName(final ItemStack itemStack) {
		ResolvableProfile profile = itemStack.get(DataComponents.PROFILE);
		return profile != null && profile.name().isPresent()
				? Component.translatable(this.getDescriptionId() + ".named", profile.name().get())
				: super.getName(itemStack);
	}
}
