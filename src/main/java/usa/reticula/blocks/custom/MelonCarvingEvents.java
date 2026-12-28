package usa.reticula.blocks.custom;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * Lets shears carve a vanilla melon into {@link ReticulaBlocks#CARVED_MELON}, and lets a dispenser finish a golem with
 * a carved melon - both copied from vanilla's pumpkin equivalents ({@code PumpkinBlock.useItemOn} and
 * {@code dispense_behavior/carved_pumpkin.json}, whose golem step is {@link SpawnGolemFromCarvedMelonDispenseBehavior}).
 *
 * <p>Carving is an event rather than a mixin because {@code Blocks.MELON} is a plain {@code Block} with no
 * melon-specific {@code useItemOn} to hook; a mixin on {@code Block} itself would run for every block in the game.
 * Seeds come from a {@code block_interact} loot table, matching vanilla's {@code carve/pumpkin}, so datapacks can
 * change the drop.
 */
public final class MelonCarvingEvents {
	public static final ResourceKey<LootTable> CARVE_MELON = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("carve/melon"));
	public static final ResourceKey<List<DispenseBehavior>> CARVED_MELON_DISPENSE_BEHAVIOR = ResourceKey.create(Registries.DISPENSE_BEHAVIOR,
			Reticula.id("carved_melon"));

	public static void bootstrap() {
		UseBlockCallback.EVENT.register(MelonCarvingEvents::onUseBlock);
		Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, Reticula.id("spawn_golem_from_carved_melon"),
				SpawnGolemFromCarvedMelonDispenseBehavior.MAP_CODEC);
	}

	private static InteractionResult onUseBlock(final Player player, final Level level, final InteractionHand hand, final BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (player.isSpectator() || player.isSecondaryUseActive() || !stack.is(Items.SHEARS) || !state.is(Blocks.MELON)) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel serverLevel) {
			Direction clickedDirection = hit.getDirection();
			Direction direction = clickedDirection.getAxis() == Direction.Axis.Y ? player.getDirection().getOpposite() : clickedDirection;
			Block.dropFromBlockInteractLootTable(serverLevel, CARVE_MELON, pos, state, level.getBlockEntity(pos), stack, player,
					(ignored, melonSeeds) -> {
						ItemEntity entity = new ItemEntity(
								level, pos.getX() + 0.5 + direction.getStepX() * 0.65, pos.getY() + 0.1, pos.getZ() + 0.5 + direction.getStepZ() * 0.65, melonSeeds);
						RandomSource random = level.getRandom();
						entity.setDeltaMovement(0.05 * direction.getStepX() + random.nextDouble() * 0.02, 0.05, 0.05 * direction.getStepZ() + random.nextDouble() * 0.02);
						level.addFreshEntity(entity);
					});
			level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.setBlock(pos, ReticulaBlocks.CARVED_MELON.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, direction), 11);
			stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			level.gameEvent(player, GameEvent.SHEAR, pos);
			player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
		}

		return InteractionResult.SUCCESS;
	}

	private MelonCarvingEvents() {
	}
}
