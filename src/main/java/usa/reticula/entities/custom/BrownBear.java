package usa.reticula.entities.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.entities.ReticulaEntities;
import usa.reticula.entities.custom.bear.EatFoodGoal;
import usa.reticula.entities.custom.bear.FishGoal;
import usa.reticula.entities.custom.bear.RaidBerriesGoal;
import usa.reticula.entities.custom.bear.ScratchBackGoal;

/**
 * A nosy forager. Fights like vanilla's {@link PolarBear} (neutral, rears up before it swipes, defends cubs), leaves foxes
 * alone, breeds when fed salmon, and on top of that eats dropped food, follows a player holding some, raids berry bushes, fishes from the bank and
 * scratches its back on trees.
 */
public class BrownBear extends PolarBear {
	public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, Reticula.id("brown_bear_food"));
	private static final EntityDataAccessor<Boolean> DATA_SITTING = SynchedEntityData.defineId(BrownBear.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_SCRATCHING = SynchedEntityData.defineId(BrownBear.class, EntityDataSerializers.BOOLEAN);
	private static final int FOX_HUNT_PRIORITY = 4;
	/** How long a fed bear ignores food. */
	private static final int FULL_TICKS = 1200;

	private int fullTicks;
	private float sitO;
	private float sit;
	private float scratchO;
	private float scratch;

	public BrownBear(final EntityType<? extends BrownBear> type, final Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		// Brown bears share the taiga with foxes, and polar bears hunt every fox they see, which would empty it of them.
		this.targetSelector.getAvailableGoals().removeIf(goal -> goal.getPriority() == FOX_HUNT_PRIORITY);
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(2, new EatFoodGoal(this));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, stack -> stack.is(FOOD), false, 3.0) {
			@Override
			public boolean canUse() {
				return !BrownBear.this.isFull() && BrownBear.this.isCalm() && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return !BrownBear.this.isFull() && BrownBear.this.isCalm() && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(4, new RaidBerriesGoal(this));
		this.goalSelector.addGoal(4, new FishGoal(this));
		this.goalSelector.addGoal(4, new ScratchBackGoal(this));
	}

	/** Not fighting or fleeing, so free to do bear things. */
	public boolean isCalm() {
		return this.getTarget() == null && this.hurtTime == 0 && !this.isOnFire();
	}

	public boolean isFull() {
		return this.fullTicks > 0;
	}

	public void markFull() {
		this.fullTicks = FULL_TICKS;
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_SITTING, false);
		entityData.define(DATA_SCRATCHING, false);
	}

	public boolean isSitting() {
		return this.entityData.get(DATA_SITTING);
	}

	public void setSitting(final boolean sitting) {
		this.entityData.set(DATA_SITTING, sitting);
	}

	public boolean isScratching() {
		return this.entityData.get(DATA_SCRATCHING);
	}

	public void setScratching(final boolean scratching) {
		this.entityData.set(DATA_SCRATCHING, scratching);
		this.setStanding(scratching);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.sitO = this.sit;
			this.scratchO = this.scratch;
			this.sit = Mth.approach(this.sit, this.isSitting() ? 1.0F : 0.0F, 0.12F);
			this.scratch = Mth.approach(this.scratch, this.isScratching() ? 1.0F : 0.0F, 0.15F);
		} else if (this.fullTicks > 0) {
			this.fullTicks--;
		}
	}

	/** 0 on all fours, 1 sat on its rump. */
	public float getSitAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.sitO, this.sit);
	}

	/** 0 to 1: how much of the back-scratching wiggle to show. */
	public float getScratchAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.scratchO, this.scratch);
	}

	/** Thick fur: berry thorns neither hurt nor hold it, as with vanilla's foxes. */
	@Override
	public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
		return !source.is(DamageTypes.SWEET_BERRY_BUSH) && super.hurtServer(level, source, damage);
	}

	@Override
	public void makeStuckInBlock(final BlockState state, final Vec3 speedMultiplier) {
		if (!(state.getBlock() instanceof SweetBerryBushBlock)) {
			super.makeStuckInBlock(state, speedMultiplier);
		}
	}

	/** Unlike polar bears, they breed: feed two adults a raw salmon each. */
	@Override
	public boolean isFood(final ItemStack stack) {
		return stack.is(Items.SALMON);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		return ReticulaEntities.BROWN_BEAR.create(level, EntitySpawnReason.BREEDING);
	}
}
