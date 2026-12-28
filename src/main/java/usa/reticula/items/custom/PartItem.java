package usa.reticula.items.custom;

import usa.reticula.blocks.custom.power_armor.PowerArmorBlock;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.motion.LargeBlock;
import usa.reticula.blocks.custom.power.BatteryBlockEntity;
import usa.reticula.components.ReticulaDataComponents;

/** The item of a technical block. Says in a line what it's for, because none of them explain themselves. */
public class PartItem extends BlockItem {
	public PartItem(final Block block, final Properties properties) {
		super(block, properties);
	}

	@Override
	public @Nullable BlockPlaceContext updatePlacementContext(final BlockPlaceContext context) {
		if (!(this.getBlock() instanceof LargeBlock large)) {
			return context;
		}
		final BlockPlaceContext room = large.makeRoom(context);
		if (room == null && context.getPlayer() != null && !context.getLevel().isClientSide()) {
			context.getPlayer().sendOverlayMessage(Component.translatable("message.reticula.no_room").withStyle(ChatFormatting.GOLD));
		}
		return room;
	}

	@Override
	public void appendHoverText(final ItemStack stack, final TooltipContext context, final TooltipDisplay display, final Consumer<Component> lines,
			final TooltipFlag flag) {
		super.appendHoverText(stack, context, display, lines, flag);
		lines.accept(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
		final Integer power = stack.get(ReticulaDataComponents.STORED_POWER);
		if (power != null) {
			lines.accept(Component.translatable("message.reticula.battery", power, this.getBlock() instanceof PowerArmorBlock armor ? armor.suit().capacity() : BatteryBlockEntity.CAPACITY).withStyle(ChatFormatting.GOLD));
		}
	}
}
