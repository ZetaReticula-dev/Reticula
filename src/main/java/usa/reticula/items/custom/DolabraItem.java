package usa.reticula.items.custom;

import java.util.Map;

import com.google.common.collect.ImmutableMap;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * A dolabra: a pickaxe/axe hybrid. Its {@code Tool} component (see {@link
 * usa.reticula.items.ReticulaItemProperties#dolabra}) is efficient on both {@code
 * #minecraft:mineable/pickaxe} and {@code #minecraft:mineable/axe} blocks, with drop-tier gating
 * identical to a normal tool of its material. The only other special behavior is stripping logs on
 * right-click, reusing the exact block mapping and interaction {@link
 * net.minecraft.world.item.AxeItem} uses (that map is {@code protected}, so it can't be reused
 * directly without extending AxeItem, which would have forced an axe-only Tool component).
 */
public class DolabraItem extends Item {
	private static final Map<Block, Block> STRIPPABLES = new ImmutableMap.Builder<Block, Block>()
			.put(Blocks.OAK_WOOD, Blocks.STRIPPED_OAK_WOOD)
			.put(Blocks.OAK_LOG, Blocks.STRIPPED_OAK_LOG)
			.put(Blocks.DARK_OAK_WOOD, Blocks.STRIPPED_DARK_OAK_WOOD)
			.put(Blocks.DARK_OAK_LOG, Blocks.STRIPPED_DARK_OAK_LOG)
			.put(Blocks.PALE_OAK_WOOD, Blocks.STRIPPED_PALE_OAK_WOOD)
			.put(Blocks.PALE_OAK_LOG, Blocks.STRIPPED_PALE_OAK_LOG)
			.put(Blocks.ACACIA_WOOD, Blocks.STRIPPED_ACACIA_WOOD)
			.put(Blocks.ACACIA_LOG, Blocks.STRIPPED_ACACIA_LOG)
			.put(Blocks.CHERRY_WOOD, Blocks.STRIPPED_CHERRY_WOOD)
			.put(Blocks.CHERRY_LOG, Blocks.STRIPPED_CHERRY_LOG)
			.put(Blocks.BIRCH_WOOD, Blocks.STRIPPED_BIRCH_WOOD)
			.put(Blocks.BIRCH_LOG, Blocks.STRIPPED_BIRCH_LOG)
			.put(Blocks.JUNGLE_WOOD, Blocks.STRIPPED_JUNGLE_WOOD)
			.put(Blocks.JUNGLE_LOG, Blocks.STRIPPED_JUNGLE_LOG)
			.put(Blocks.SPRUCE_WOOD, Blocks.STRIPPED_SPRUCE_WOOD)
			.put(Blocks.SPRUCE_LOG, Blocks.STRIPPED_SPRUCE_LOG)
			.put(Blocks.WARPED_STEM, Blocks.STRIPPED_WARPED_STEM)
			.put(Blocks.WARPED_HYPHAE, Blocks.STRIPPED_WARPED_HYPHAE)
			.put(Blocks.CRIMSON_STEM, Blocks.STRIPPED_CRIMSON_STEM)
			.put(Blocks.CRIMSON_HYPHAE, Blocks.STRIPPED_CRIMSON_HYPHAE)
			.put(Blocks.MANGROVE_WOOD, Blocks.STRIPPED_MANGROVE_WOOD)
			.put(Blocks.MANGROVE_LOG, Blocks.STRIPPED_MANGROVE_LOG)
			.put(Blocks.BAMBOO_BLOCK, Blocks.STRIPPED_BAMBOO_BLOCK)
			.put(ReticulaBlocks.HARDWOOD_LOG, ReticulaBlocks.STRIPPED_HARDWOOD_LOG)
			.put(ReticulaBlocks.SOFTWOOD_LOG, ReticulaBlocks.STRIPPED_SOFTWOOD_LOG)
			.put(ReticulaBlocks.QUELL_STEM, ReticulaBlocks.STRIPPED_QUELL_STEM)
			.put(ReticulaBlocks.QUELL_WOOD, ReticulaBlocks.STRIPPED_QUELL_WOOD)
			.put(ReticulaBlocks.THREN_STALK, ReticulaBlocks.STRIPPED_THREN_STALK)
			.put(ReticulaBlocks.THREN_WOOD, ReticulaBlocks.STRIPPED_THREN_WOOD)
			.put(ReticulaBlocks.VESH_STEM, ReticulaBlocks.STRIPPED_VESH_STEM)
			.put(ReticulaBlocks.VESH_WOOD, ReticulaBlocks.STRIPPED_VESH_WOOD)
			.put(ReticulaBlocks.MAPLE_WOOD, ReticulaBlocks.STRIPPED_MAPLE_WOOD)
			.put(ReticulaBlocks.MAPLE_LOG, ReticulaBlocks.STRIPPED_MAPLE_LOG)
			.put(ReticulaBlocks.JELLYPALM_WOOD, ReticulaBlocks.STRIPPED_JELLYPALM_WOOD)
			.put(ReticulaBlocks.JELLYPALM_LOG, ReticulaBlocks.STRIPPED_JELLYPALM_LOG)
			.build();

	public DolabraItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		Player player = context.getPlayer();
		if (context.getHand() == InteractionHand.MAIN_HAND && player != null
				&& player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && !player.isSecondaryUseActive()) {
			return InteractionResult.PASS;
		}

		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = level.getBlockState(pos);
		Block stripped = STRIPPABLES.get(state.getBlock());
		if (stripped == null) {
			return InteractionResult.PASS;
		}

		ItemStack stack = context.getItemInHand();
		if (player instanceof ServerPlayer serverPlayer) {
			CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
		}

		Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
		BlockState newState = stripped.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
		level.playSound(player, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.setBlock(pos, newState, 11);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newState));
		if (player != null) {
			stack.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
		}

		return InteractionResult.SUCCESS;
	}
}
