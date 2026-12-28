package usa.reticula.items.custom;

import java.util.Map;
import java.util.Optional;

import com.google.common.collect.ImmutableMap;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * A halberd: an axe with 3 extra blocks of reach (see {@link
 * usa.reticula.items.ReticulaItemProperties#halberd}). Its block interaction (stripping logs,
 * scraping oxidized copper, removing wax) is identical to {@link
 * net.minecraft.world.item.AxeItem}'s - that logic is duplicated here rather than reused because
 * {@code AxeItem}'s constructor always calls {@code Item.Properties.axe(...)}, which would
 * overwrite the halberd's reach attribute modifier.
 */
public class HalberdItem extends Item {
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

	public HalberdItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		Player player = context.getPlayer();
		if (playerHasBlockingItemUseIntent(context)) {
			return InteractionResult.PASS;
		}

		Optional<BlockState> newBlock = this.evaluateNewBlockState(level, pos, player, level.getBlockState(pos));
		if (newBlock.isEmpty()) {
			return InteractionResult.PASS;
		}

		ItemStack itemInHand = context.getItemInHand();
		if (player instanceof ServerPlayer serverPlayer) {
			CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, itemInHand);
		}

		level.setBlock(pos, newBlock.get(), 11);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, newBlock.get()));
		if (player != null) {
			itemInHand.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
		}

		return InteractionResult.SUCCESS;
	}

	private static boolean playerHasBlockingItemUseIntent(final UseOnContext context) {
		Player player = context.getPlayer();
		return context.getHand().equals(InteractionHand.MAIN_HAND) && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS) && !player.isSecondaryUseActive();
	}

	private Optional<BlockState> evaluateNewBlockState(final Level level, final BlockPos pos, final @Nullable Player player, final BlockState oldState) {
		Optional<BlockState> strippedBlock = this.getStripped(oldState);
		if (strippedBlock.isPresent()) {
			level.playSound(player, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
			return strippedBlock;
		} else {
			Optional<BlockState> scrapedBlock = WeatheringCopper.getPrevious(oldState);
			if (scrapedBlock.isPresent()) {
				spawnSoundAndParticle(level, pos, player, oldState, SoundEvents.AXE_SCRAPE.value(), 3005);
				return scrapedBlock;
			} else {
				Optional<BlockState> waxoffBlock = Optional.ofNullable(HoneycombItem.WAX_OFF_BY_BLOCK.get().get(oldState.getBlock()))
						.map(b -> b.withPropertiesOf(oldState));
				if (waxoffBlock.isPresent()) {
					spawnSoundAndParticle(level, pos, player, oldState, SoundEvents.AXE_WAX_OFF.value(), 3004);
					return waxoffBlock;
				} else {
					return Optional.empty();
				}
			}
		}
	}

	private static void spawnSoundAndParticle(
			final Level level, final BlockPos pos, final @Nullable Player player, final BlockState oldState, final SoundEvent soundEvent, final int particle
	) {
		level.playSound(player, pos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.levelEvent(player, particle, pos, 0);
		if (oldState.getBlock() instanceof ChestBlock && oldState.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
			BlockPos neighborPos = ChestBlock.getConnectedBlockPos(pos, oldState);
			level.gameEvent(GameEvent.BLOCK_CHANGE, neighborPos, GameEvent.Context.of(player, level.getBlockState(neighborPos)));
			level.levelEvent(player, particle, neighborPos, 0);
		}
	}

	private Optional<BlockState> getStripped(final BlockState state) {
		return Optional.ofNullable(STRIPPABLES.get(state.getBlock()))
				.map(block -> block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)));
	}
}
