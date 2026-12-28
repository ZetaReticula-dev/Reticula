package usa.reticula.blocks.custom.termites;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import usa.reticula.Reticula;

public final class TermiteTags {
	/** What colonies may eat out of player builds while the {@code termites_eat_builds} game rule is on. */
	public static final TagKey<Block> BUILD_FOOD = TagKey.create(Registries.BLOCK, Reticula.id("termite_build_food"));

	private TermiteTags() {
	}
}
