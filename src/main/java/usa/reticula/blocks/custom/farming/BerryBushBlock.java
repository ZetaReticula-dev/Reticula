package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import usa.reticula.Reticula;

import java.util.function.Supplier;

/** Vanilla's sweet berry bush (growth, bonemeal) with our own fruit as what you pick and plant. Thornless ones neither slow nor prick. */
public class BerryBushBlock extends SweetBerryBushBlock {
	private final Supplier<Item> fruit;
	private final ResourceKey<LootTable> harvest;
	private final boolean thorny;

	public BerryBushBlock(final Supplier<Item> fruit, final String harvest, final boolean thorny, final Properties properties) {
		super(properties);
		this.fruit = fruit;
		this.harvest = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("harvest/" + harvest));
		this.thorny = thorny;
	}

	@Override
	protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean intersects) {
		if (this.thorny) {
			super.entityInside(state, level, pos, entity, effectApplier, intersects);
		}
	}

	@Override
	protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
		return new ItemStack(this.fruit.get());
	}

	// Copied from SweetBerryBushBlock.useWithoutItem, which hardcodes its own harvest table.
	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (state.getValue(AGE) <= 1) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			Block.dropFromBlockInteractLootTable(serverLevel, this.harvest, pos, state, level.getBlockEntity(pos), null, player,
					(dropLevel, stack) -> Block.popResource(dropLevel, pos, stack));
			serverLevel.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F,
					0.8F + serverLevel.getRandom().nextFloat() * 0.4F);
			final BlockState picked = state.setValue(AGE, 1);
			serverLevel.setBlock(pos, picked, 2);
			serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, picked));
		}
		return InteractionResult.SUCCESS;
	}
}
