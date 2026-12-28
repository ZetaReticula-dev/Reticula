package usa.reticula.items.custom;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DebugStickState;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * The Builder's Wrench: a survival-obtainable version of the vanilla debug stick. Cycles a
 * targeted block's placement properties without requiring creative mode or operator permission
 * (vanilla's stick gates on {@code Player.canUseGameMasterBlocks()}, this only checks
 * {@code Player.mayBuild()}), but the waterlogged property is filtered out of every block's
 * property list so it can never be used to flood or drain a block.
 */
public class BuilderWrenchItem extends Item {
	public BuilderWrenchItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display,
			final Consumer<Component> builder, final TooltipFlag tooltip) {
		builder.accept(Component.translatable(this.getDescriptionId() + ".tooltip.right_click"));
		builder.accept(Component.translatable(this.getDescriptionId() + ".tooltip.shift_right_click"));
		super.appendHoverText(stack, context, display, builder, tooltip);
	}

	@Override
	public boolean canDestroyBlock(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos, final LivingEntity user) {
		// Prevents this item from insta-mining blocks like a normal item would in creative mode.
		// All of the wrench's actual behavior lives in useOn - it never uses left-click/attack,
		// because that path only reliably fires once a block finishes breaking, which in survival
		// depends on mining speed and would make property selection unusable outside creative.
		return false;
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		Player player = context.getPlayer();
		Level level = context.getLevel();
		if (player != null && !level.isClientSide()) {
			BlockPos pos = context.getClickedPos();
			boolean cycleValue = !player.isShiftKeyDown();
			if (!this.handleInteraction(player, level.getBlockState(pos), level, pos, cycleValue, context.getItemInHand())) {
				return InteractionResult.FAIL;
			}
		}
		return InteractionResult.SUCCESS;
	}

	private boolean handleInteraction(final Player player, final BlockState clickedState, final LevelAccessor level, final BlockPos pos,
			final boolean cycleValue, final ItemStack stack) {
		if (!player.mayBuild()) {
			return false;
		}

		Holder<Block> block = clickedState.typeHolder();
		StateDefinition<Block, BlockState> definition = block.value().getStateDefinition();
		Collection<Property<?>> properties = editableProperties(definition);
		if (properties.isEmpty()) {
			message(player, Component.translatable(this.getDescriptionId() + ".empty", block.getRegisteredName()));
			return false;
		}

		DebugStickState wrenchState = stack.get(DataComponents.DEBUG_STICK_STATE);
		if (wrenchState == null) {
			return false;
		}

		Property<?> property = wrenchState.properties().get(block);
		if (property != null && !properties.contains(property)) {
			property = null;
		}

		if (cycleValue) {
			if (property == null) {
				property = properties.iterator().next();
			}
			BlockState newState = cycleState(clickedState, property);
			level.setBlock(pos, newState, 18);
			message(player, Component.translatable(this.getDescriptionId() + ".update", property.getName(), getNameHelper(newState, property)));
		} else {
			property = getRelative(properties, property);
			stack.set(DataComponents.DEBUG_STICK_STATE, wrenchState.withProperty(block, property));
			message(player, Component.translatable(this.getDescriptionId() + ".select", property.getName(), getNameHelper(clickedState, property)));
		}

		return true;
	}

	/** Every state property on the block except waterlogged, which this wrench must never touch. */
	private static Collection<Property<?>> editableProperties(final StateDefinition<Block, BlockState> definition) {
		List<Property<?>> properties = new ArrayList<>(definition.getProperties());
		properties.removeIf(property -> property == BlockStateProperties.WATERLOGGED || property.getName().equals("waterlogged"));
		return properties;
	}

	private static <T extends Comparable<T>> BlockState cycleState(final BlockState state, final Property<T> property) {
		return state.setValue(property, getRelative(property.getPossibleValues(), state.getValue(property)));
	}

	private static <T> T getRelative(final Iterable<T> values, final T current) {
		return Util.findNextInIterable(values, current);
	}

	private static void message(final Player player, final Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}

	private static <T extends Comparable<T>> String getNameHelper(final BlockState state, final Property<T> property) {
		return property.getName(state.getValue(property));
	}
}
