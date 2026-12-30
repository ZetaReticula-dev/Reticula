package usa.reticula.items.custom.forging;

import net.minecraft.world.item.Item;

/**
 * A tool head, sword part or armor plate: stone ones are cut at the tool bench, metal ones are poured into a mold. One
 * item per material and shape ({@code stone_pickaxe_head}, {@code iron_pickaxe_head}, {@code iron_helm}); the material
 * is read back from the item id ({@link ForgeMaterial#ofPart}).
 */
public class ForgePartItem extends Item {
	private final ForgePartShape shape;

	public ForgePartItem(final ForgePartShape shape, final Item.Properties properties) {
		super(properties);
		this.shape = shape;
	}

	public ForgePartShape shape() {
		return this.shape;
	}
}
