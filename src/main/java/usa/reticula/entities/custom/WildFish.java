package usa.reticula.entities.custom;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FollowFlockLeaderGoal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;

/**
 * Every fish of the roster: vanilla's {@code Cod} with a school size, 1 for the loners. The species only differ in numbers and
 * looks, so they share this class and are told apart by entity type.
 */
public class WildFish extends AbstractSchoolingFish {
	private final int schoolSize;
	private final Supplier<Item> bucket;

	public WildFish(final EntityType<? extends WildFish> type, final Level level, final int schoolSize, final Supplier<Item> bucket) {
		super(type, level);
		this.schoolSize = schoolSize;
		this.bucket = bucket;
	}

	public static AttributeSupplier.Builder createAttributes(final double health) {
		return AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, health);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.removeAllGoals(goal -> goal instanceof FollowFlockLeaderGoal);
		this.goalSelector.addGoal(5, new FollowOwnKindGoal(this));
	}

	@Override
	public int getMaxSchoolSize() {
		return this.schoolSize;
	}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(this.bucket.get());
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.COD_AMBIENT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.COD_DEATH;
	}

	@Override
	protected SoundEvent getHurtSound(final DamageSource source) {
		return SoundEvents.COD_HURT;
	}

	@Override
	protected SoundEvent getFlopSound() {
		return SoundEvents.COD_FLOP;
	}

	/** Vanilla's surface rule wants three blocks of water, which leaves swamps and ponds empty. Two are enough here, at any height above it. */
	public static boolean checkFreshwaterSpawnRules(final EntityType<? extends WildFish> type, final LevelAccessor level,
			final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
		return pos.getY() >= level.getSeaLevel() - 13 && isTwoDeep(level, pos);
	}

	public static boolean checkDeepSeaSpawnRules(final EntityType<? extends WildFish> type, final LevelAccessor level,
			final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
		return pos.getY() <= level.getSeaLevel() - 20 && isTwoDeep(level, pos);
	}

	/** Dark like vanilla's {@code GlowSquid} rule, but from just under the surface down: cave pools sit at every height. */
	public static boolean checkCaveSpawnRules(final EntityType<? extends WildFish> type, final LevelAccessor level,
			final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
		return pos.getY() <= level.getSeaLevel() - 13 && level.getRawBrightness(pos, 0) == 0 && level.getBlockState(pos).is(Blocks.WATER);
	}

	private static boolean isTwoDeep(final LevelAccessor level, final BlockPos pos) {
		return level.getBlockState(pos).is(Blocks.WATER) && level.getBlockState(pos.above()).is(Blocks.WATER);
	}

	/** Vanilla's goal looks for a leader by Java class, which would mix all our species into one school. */
	private static class FollowOwnKindGoal extends FollowFlockLeaderGoal {
		private static final double SEARCH_RANGE = 8.0;
		private static final int SEARCH_INTERVAL = 200;

		private final WildFish fish;

		FollowOwnKindGoal(final WildFish fish) {
			super(fish);
			this.fish = fish;
		}

		@Override
		public boolean canUse() {
			if (this.fish.schoolSize <= 1 || this.fish.hasFollowers()) {
				return false;
			}
			if (this.fish.isFollower()) {
				return true;
			}
			if (this.fish.getRandom().nextInt(reducedTickDelay(SEARCH_INTERVAL)) != 0) {
				return false;
			}
			final List<WildFish> free = this.fish.level().getEntitiesOfClass(WildFish.class,
					this.fish.getBoundingBox().inflate(SEARCH_RANGE),
					other -> other.getType() == this.fish.getType() && (other.canBeFollowed() || !other.isFollower()));
			final WildFish leader = free.stream().filter(AbstractSchoolingFish::canBeFollowed).findAny().orElse(this.fish);
			leader.addFollowers(free.stream().filter(other -> !other.isFollower() && !other.hasFollowers()));
			return this.fish.isFollower();
		}
	}
}
