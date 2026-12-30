package usa.reticula.items.custom;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import usa.reticula.Reticula;

/** A ring of one kind of flower, worn on the head. No armor; see {@link FlowerCrownEvents} for what it does. */
public class FlowerCrownItem extends Item {
	private final Block flower;
	private final Identifier wornTexture;

	public FlowerCrownItem(final Block flower, final Properties properties) {
		super(properties);
		this.flower = flower;
		this.wornTexture = Reticula.id("textures/entity/flower_crown/" + BuiltInRegistries.BLOCK.getKey(flower).getPath() + ".png");
	}

	public Block flower() {
		return this.flower;
	}

	public Identifier wornTexture() {
		return this.wornTexture;
	}
}
