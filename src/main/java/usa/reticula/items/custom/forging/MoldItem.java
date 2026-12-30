package usa.reticula.items.custom.forging;

import net.minecraft.world.item.Item;

/**
 * A mold, one item per shape and tier. Clay molds (a clay ball, at the tool bench or with a part pressed into it on a
 * casting table) crumble after one pour. Fireclay molds (a fireclay brick and a part to copy, at the tool bench) take
 * {@link #FIRECLAY_USES}, counted by their durability. Netherite scrap molds (a netherite scrap poured over a part) last
 * forever. What each can be filled with is up to the pour recipes.
 */
public class MoldItem extends Item {
	public static final int FIRECLAY_USES = 2;
	private final ForgePartShape shape;

	public MoldItem(final ForgePartShape shape, final Item.Properties properties) {
		super(properties);
		this.shape = shape;
	}

	public ForgePartShape shape() {
		return this.shape;
	}
}
