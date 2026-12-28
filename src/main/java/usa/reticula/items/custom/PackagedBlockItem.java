package usa.reticula.items.custom;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.PackagedBlockEntity;

/** The packaged block's item: names the boxed block in its tooltip, read from the {@code BLOCK_ENTITY_DATA} it carries. */
public class PackagedBlockItem extends BlockItem {
	public PackagedBlockItem(final Block block, final Properties properties) {
		super(block, properties);
	}

	@Override
	public void appendHoverText(final ItemStack itemStack, final TooltipContext context, final TooltipDisplay display,
			final Consumer<Component> builder, final TooltipFlag tooltipFlag) {
		final TypedEntityData<BlockEntityType<?>> data = itemStack.get(DataComponents.BLOCK_ENTITY_DATA);
		final BlockState packed = data == null ? null : data.copyTagWithoutId().read(PackagedBlockEntity.STATE_KEY, BlockState.CODEC).orElse(null);
		if (packed == null) {
			builder.accept(Component.translatable("block.reticula.packaged_block.empty").withStyle(ChatFormatting.GRAY));
		} else {
			builder.accept(Component.translatable("block.reticula.packaged_block.contains", packed.getBlock().getName()).withStyle(ChatFormatting.GRAY));
		}
	}
}
