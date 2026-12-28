package usa.reticula.items.custom.forging;

import java.util.List;
import java.util.function.Consumer;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import usa.reticula.Reticula;

/**
 * The wood a {@link ToolHandleItem} was sawn from, carried onto the tool the assembly anvil builds with it. Stored as a
 * bare id ({@code minecraft:oak}, {@code reticula:maple}) rather than an enum so every look is data: the item
 * model picks the texture with a {@code minecraft:select} on this component, the name comes from the lang key
 * {@code handle_wood.<namespace>.<path>}, and the sawmill recipe that makes it sets the id. A new wood needs no code
 * beyond {@link #WOODS} (only used to list handles in the creative tabs).
 */
public record HandleWood(Identifier wood) implements TooltipProvider {
	public static final Codec<HandleWood> CODEC = Identifier.CODEC.xmap(HandleWood::new, HandleWood::wood);
	public static final StreamCodec<ByteBuf, HandleWood> STREAM_CODEC = Identifier.STREAM_CODEC.map(HandleWood::new, HandleWood::wood);

	/** Creative tab order, matching the wood variants tab's wood order. */
	public static final List<HandleWood> WOODS = List.of(
			vanilla("oak"), vanilla("spruce"), vanilla("birch"), vanilla("jungle"), vanilla("acacia"), vanilla("dark_oak"),
			vanilla("cherry"), vanilla("pale_oak"), vanilla("mangrove"), vanilla("poplar"), reticula("hardwood"),
			reticula("softwood"), reticula("maple"), vanilla("bamboo"), vanilla("crimson"), vanilla("warped"));

	public static HandleWood vanilla(final String name) {
		return new HandleWood(Identifier.withDefaultNamespace(name));
	}

	public static HandleWood reticula(final String name) {
		return new HandleWood(Reticula.id(name));
	}

	public Component displayName() {
		return Component.translatable(this.wood.toLanguageKey("handle_wood"));
	}

	/**
	 * Shown on finished tools only: the handle item already says its wood in its name. Tools are told apart by the
	 * {@code TOOL} component, which every vanilla tool and sword has and the handle doesn't.
	 */
	@Override
	public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> consumer, final TooltipFlag flag, final DataComponentGetter components) {
		if (components.get(DataComponents.TOOL) != null) {
			consumer.accept(Component.translatable("item.reticula.tool_handle.named", this.displayName()).withStyle(ChatFormatting.GRAY));
		}
	}
}
