package usa.reticula.items.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;

import org.jspecify.annotations.Nullable;

/**
 * A bucket of molten metal. Vanilla {@code BucketItem.playEmptySound} picks the lava sound only for {@code Fluids.LAVA}
 * itself, so this copies that method with the lava sound for every molten metal.
 */
public class MoltenMetalBucketItem extends BucketItem {
	public MoltenMetalBucketItem(final FlowingFluid content, final Properties properties) {
		super(content, properties);
	}

	@Override
	protected void playEmptySound(final @Nullable LivingEntity user, final LevelAccessor level, final BlockPos pos) {
		level.playSound(user, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(user, GameEvent.FLUID_PLACE, pos);
	}
}
