package usa.reticula.items.custom.forging;

import java.util.Optional;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;

import usa.reticula.Reticula;

/**
 * A material a forged part can be made of. Each one wraps the vanilla {@link ToolMaterial} of the same tier, so its
 * stats (durability, speed, damage, mining tier) come straight from vanilla once parts are assembled into tools. Stone
 * is the one material the tool bench cuts parts from: its {@code repairItems} tag (cobblestone / blackstone / cobbled
 * deepslate) is what the bench's material slot takes. Metal parts only come from pouring molten metal into a cast (see
 * {@code CastingTableRecipe}). Every part is one item per material and shape, named like vanilla's tools
 * ({@code stone_}, {@code copper_}, {@code iron_}, {@code golden_}, ...), which is how {@link #ofPart} reads it back.
 * Steel is the one material vanilla has no {@link ToolMaterial} for: its own sits between iron and diamond (iron's
 * mining tier, so obsidian still needs diamond), and its tools are our {@code steel_*} items, which read it back from here.
 */
public enum ForgeMaterial implements StringRepresentable {
	STONE("stone", ToolMaterial.STONE),
	COPPER("copper", ToolMaterial.COPPER),
	IRON("iron", ToolMaterial.IRON),
	GOLD("gold", ToolMaterial.GOLD),
	NETHERITE("netherite", ToolMaterial.NETHERITE),
	STEEL("steel", new ToolMaterial(TagKey.create(Registries.BLOCK, Reticula.id("incorrect_for_steel_tool")), 750, 7.0F, 2.5F, 12,
			TagKey.create(Registries.ITEM, Reticula.id("steel_tool_materials"))));

	private final String name;
	private final ToolMaterial toolMaterial;

	ForgeMaterial(final String name, final ToolMaterial toolMaterial) {
		this.name = name;
		this.toolMaterial = toolMaterial;
	}

	public ToolMaterial toolMaterial() {
		return this.toolMaterial;
	}

	public Component displayName() {
		return Component.translatable("forge_material.reticula." + this.name);
	}

	public boolean matches(final ItemStack stack) {
		return stack.is(this.toolMaterial.repairItems());
	}

	/** Whether the tool bench takes this stack as material: stone's repair items. */
	public static boolean isBenchMaterial(final ItemStack stack) {
		return STONE.matches(stack);
	}

	/**
	 * The material a {@link ForgePartItem} is made of, read from its item id: parts are one item per material and shape,
	 * named like vanilla's tools ({@code stone_}, {@code copper_}, {@code iron_}, {@code golden_}, {@code netherite_},
	 * {@code steel_}).
	 */
	public static Optional<ForgeMaterial> ofPart(final ItemStack stack) {
		final String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
		for (final ForgeMaterial material : values()) {
			if (path.startsWith((material == GOLD ? "golden" : material.name) + "_")) {
				return Optional.of(material);
			}
		}
		return Optional.empty();
	}

	@Override
	public String getSerializedName() {
		return this.name;
	}
}
