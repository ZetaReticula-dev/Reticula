package usa.reticula.blocks.custom;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * Copy of vanilla's {@code SpawnGolemFromCarvedPumpkinDispenseBehavior} with {@link ReticulaBlocks#CARVED_MELON} in place
 * of the hardcoded {@code Blocks.CARVED_PUMPKIN}. Referenced by type from
 * {@code data/reticula/dispense_behavior/carved_melon.json}.
 */
public final class SpawnGolemFromCarvedMelonDispenseBehavior implements DispenseBehavior {
	public static final SpawnGolemFromCarvedMelonDispenseBehavior INSTANCE = new SpawnGolemFromCarvedMelonDispenseBehavior();
	public static final MapCodec<SpawnGolemFromCarvedMelonDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	private SpawnGolemFromCarvedMelonDispenseBehavior() {
	}

	@Override
	public DispenseBehavior.DispenseResult execute(final BlockSource source, final ItemStack dispensed) {
		final ServerLevel level = source.level();
		final BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		final CarvedPumpkinBlock melonBlock = (CarvedPumpkinBlock) ReticulaBlocks.CARVED_MELON;
		if (level.isEmptyBlock(target) && melonBlock.canSpawnGolem(level, target)) {
			level.setBlockAndUpdate(target, melonBlock.defaultBlockState());
			level.gameEvent(null, GameEvent.BLOCK_PLACE, target);
			dispensed.shrink(1);
			return DispenseBehavior.DispenseResult.success(dispensed);
		}

		return DispenseBehavior.DispenseResult.failure();
	}

	@Override
	public MapCodec<SpawnGolemFromCarvedMelonDispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
