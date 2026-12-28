package usa.reticula.items.custom.forging;

import net.minecraft.world.item.Item;

/**
 * A sand or red sand cast with a shape pressed in, made from a blank cast either at the tool bench or by pressing a
 * part into it on a casting table. One item per shape and sand, like {@link ForgePartItem}'s one item per shape.
 * Crumbles after one pour.
 */
public class CastItem extends Item {
	private final ForgePartShape shape;

	public CastItem(final ForgePartShape shape, final Item.Properties properties) {
		super(properties);
		this.shape = shape;
	}

	public ForgePartShape shape() {
		return this.shape;
	}
}
