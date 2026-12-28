package usa.reticula.blocks.custom.belt;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.components.ReticulaDataComponents;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;


/** Lays a belt from the first shaft it's used on to the second. That's also the way it goes, whichever way the shafts turn. */
public final class BeltItem extends BlockItem {
	private static final String MESSAGE = "message.reticula.belt.";

	public BeltItem(final Block block, final Properties properties) {
		super(block, properties);
	}

	/** @param problem the name of a message, or null if it can be laid */
	private record Plan(@Nullable String problem, BlockState piece, int pieces) {
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		final Player player = context.getPlayer();
		if (player == null || !level.getBlockState(pos).is(ReticulaBlocks.SHAFT)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		final ItemStack stack = context.getItemInHand();
		final GlobalPos from = stack.get(ReticulaDataComponents.BELT_FROM);
		if (from == null || from.dimension() != level.dimension() || !level.isLoaded(from.pos()) || !level.getBlockState(from.pos()).is(ReticulaBlocks.SHAFT)) {
			if (level.getBlockState(pos).getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) {
				return say(player, "upright", false);
			}
			stack.set(ReticulaDataComponents.BELT_FROM, GlobalPos.of(level.dimension(), pos));
			return say(player, "start", true);
		}
		stack.remove(ReticulaDataComponents.BELT_FROM);
		if (from.pos().equals(pos)) {
			return say(player, "cancelled", true);
		}
		final Plan plan = plan(level, from.pos(), pos);
		if (plan.problem != null) {
			return say(player, plan.problem, false, BeltBlock.LONGEST);
		}
		if (stack.getCount() < plan.pieces && !player.hasInfiniteMaterials()) {
			return say(player, "too_few", false, plan.pieces);
		}
		lay(level, from.pos(), plan);
		stack.consume(plan.pieces, player);
		level.playSound(null, pos, SoundEvents.LEAD_TIED, SoundSource.BLOCKS, 1.0F, 0.8F);
		return InteractionResult.SUCCESS;
	}

	private static InteractionResult say(final Player player, final String message, final boolean good, final Object... details) {
		player.sendOverlayMessage(Component.translatable(MESSAGE + message, details).withStyle(good ? ChatFormatting.AQUA : ChatFormatting.GOLD));
		return InteractionResult.SUCCESS;
	}

	/** For tests, and for anything else that has no player. @return whether there was a way */
	public static boolean lay(final Level level, final BlockPos from, final BlockPos to) {
		final Plan plan = plan(level, from, to);
		if (plan.problem == null) {
			lay(level, from, plan);
		}
		return plan.problem == null;
	}

	private static Plan plan(final Level level, final BlockPos from, final BlockPos to) {
		final BlockState piece = ReticulaBlocks.BELT.defaultBlockState();
		final BlockState first = level.getBlockState(from);
		final BlockState last = level.getBlockState(to);
		if (!first.is(ReticulaBlocks.SHAFT) || !last.is(ReticulaBlocks.SHAFT)) {
			return new Plan("no_shaft", piece, 0);
		}
		final Direction.Axis axis = first.getValue(RotatedPillarBlock.AXIS);
		final BlockPos way = to.subtract(from);
		final Direction.Axis along = axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
		final int length = way.get(along);
		if (axis == Direction.Axis.Y || last.getValue(RotatedPillarBlock.AXIS) != axis || way.get(axis) != 0 || length == 0) {
			return new Plan("not_in_line", piece, 0);
		}
		if (way.getY() != 0 && Math.abs(way.getY()) != Math.abs(length)) {
			return new Plan("too_steep", piece, 0);
		}
		final int pieces = Math.abs(length) + 1;
		if (pieces > BeltBlock.LONGEST) {
			return new Plan("too_long", piece, 0);
		}
		final BlockState state = piece
				.setValue(BeltBlock.FACING, Direction.fromAxisAndDirection(along, length > 0 ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE))
				.setValue(BeltBlock.SLOPE, way.getY() == 0 ? BeltBlock.Slope.FLAT : way.getY() > 0 ? BeltBlock.Slope.UP : BeltBlock.Slope.DOWN);
		for (int i = 1; i < pieces - 1; i++) {
			final BlockPos pos = BeltBlock.along(from, state, i);
			final BlockState there = level.getBlockState(pos);
			// Shafts in between go into the belt.
			if (!level.isLoaded(pos) || !there.canBeReplaced() && !(there.is(ReticulaBlocks.SHAFT) && there.getValue(RotatedPillarBlock.AXIS) == axis)) {
				return new Plan("in_the_way", piece, 0);
			}
		}
		return new Plan(null, state, pieces);
	}

	private static void lay(final Level level, final BlockPos from, final Plan plan) {
		for (int i = 0; i < plan.pieces; i++) {
			final BeltBlock.Part part = i == 0 ? BeltBlock.Part.START : i == plan.pieces - 1 ? BeltBlock.Part.END : BeltBlock.Part.MIDDLE;
			level.setBlock(BeltBlock.along(from, plan.piece, i), plan.piece.setValue(BeltBlock.PART, part), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}
	}

	@Override
	public boolean isFoil(final ItemStack stack) {
		return stack.has(ReticulaDataComponents.BELT_FROM) || super.isFoil(stack);
	}

	@Override
	public void appendHoverText(final ItemStack stack, final TooltipContext context, final TooltipDisplay display, final Consumer<Component> lines,
			final TooltipFlag flag) {
		super.appendHoverText(stack, context, display, lines, flag);
		lines.accept(Component.translatable(this.getDescriptionId() + ".tooltip").withStyle(ChatFormatting.GRAY));
	}
}
