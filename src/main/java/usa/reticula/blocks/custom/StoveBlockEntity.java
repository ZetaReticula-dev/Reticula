package usa.reticula.blocks.custom;

import java.util.Arrays;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/** Copies vanilla's {@code CampfireBlockEntity} cooking loop, but with 6 slots instead of 4 - see {@link StoveBlock}. */
public class StoveBlockEntity extends BlockEntity implements Clearable {
	private static final int NUM_SLOTS = 6;

	/**
	 * The on-top item grid's layout, shared with {@link usa.reticula.blocks.custom.client.StoveRenderer} (for
	 * where each slot's item renders) and {@link #particleTick} (for where each cooking item's smoke rises from),
	 * so the two stay in sync.
	 */
	public static final int GRID_COLUMNS = 3;
	public static final int GRID_ROWS = 2;
	public static final float COLUMN_SPACING = 0.3F;
	public static final float ROW_SPACING = 0.4F;

	private final NonNullList<ItemStack> items = NonNullList.withSize(NUM_SLOTS, ItemStack.EMPTY);
	private final int[] cookingProgress = new int[NUM_SLOTS];
	private final int[] cookingTime = new int[NUM_SLOTS];

	public StoveBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.STOVE, worldPosition, blockState);
	}

	/** The slot's position on the grid, relative to the block's center, before the grid is rotated to face {@link StoveBlock#FACING}. */
	public static float getSlotLocalX(final int slot) {
		int column = slot % GRID_COLUMNS;
		return (column - (GRID_COLUMNS - 1) / 2.0F) * COLUMN_SPACING;
	}

	/** The slot's position on the grid, relative to the block's center, before the grid is rotated to face {@link StoveBlock#FACING}. */
	public static float getSlotLocalZ(final int slot) {
		int row = slot / GRID_COLUMNS;
		return (row - (GRID_ROWS - 1) / 2.0F) * ROW_SPACING;
	}

	public static void cookTick(
			final ServerLevel level,
			final BlockPos pos,
			final BlockState state,
			final StoveBlockEntity entity,
			final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> recipeCache) {
		boolean changed = false;

		for (int slot = 0; slot < entity.items.size(); slot++) {
			ItemStack itemStack = entity.items.get(slot);
			if (!itemStack.isEmpty()) {
				changed = true;
				entity.cookingProgress[slot]++;
				if (entity.cookingProgress[slot] >= entity.cookingTime[slot]) {
					SingleRecipeInput input = new SingleRecipeInput(itemStack);
					ItemStack result = recipeCache.getRecipeFor(input, level).map(r -> r.value().assemble(input)).orElse(itemStack);
					if (result.isItemEnabled(level.enabledFeatures())) {
						Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), result);
						entity.items.set(slot, ItemStack.EMPTY);
						level.sendBlockUpdated(pos, state, state, 3);
						level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
					}
				}
			}
		}

		if (changed) {
			setChanged(level, pos, state);
		}
	}

	public static void cooldownTick(final Level level, final BlockPos pos, final BlockState state, final StoveBlockEntity entity) {
		boolean changed = false;

		for (int slot = 0; slot < entity.items.size(); slot++) {
			if (entity.cookingProgress[slot] > 0) {
				changed = true;
				entity.cookingProgress[slot] = Math.clamp(entity.cookingProgress[slot] - 2, 0, entity.cookingTime[slot]);
			}
		}

		if (changed) {
			setChanged(level, pos, state);
		}
	}

	/** Only ticks client-side while lit (see {@link StoveBlock#getTicker}) - rises smoke from each slot that's actually cooking. */
	public static void particleTick(final Level level, final BlockPos pos, final BlockState state, final StoveBlockEntity entity) {
		RandomSource random = level.getRandom();
		Direction facing = state.getValue(StoveBlock.FACING);
		float facingAngle = -(float) Math.toRadians(facing.toYRot());

		for (int slot = 0; slot < entity.items.size(); slot++) {
			if (!entity.items.get(slot).isEmpty() && random.nextFloat() < 0.2F) {
				Vec3 offset = new Vec3(getSlotLocalX(slot), 0.0, getSlotLocalZ(slot)).yRot(facingAngle);
				level.addParticle(
						ParticleTypes.SMOKE, pos.getX() + 0.5 + offset.x, pos.getY() + 1.05, pos.getZ() + 0.5 + offset.z, 0.0, 0.005, 0.0);
			}
		}
	}

	public NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items.clear();
		ContainerHelper.loadAllItems(input, this.items);
		input.getIntArray("CookingTimes")
				.ifPresentOrElse(
						cookingTimes -> System.arraycopy(cookingTimes, 0, this.cookingProgress, 0, Math.min(this.cookingTime.length, cookingTimes.length)),
						() -> Arrays.fill(this.cookingProgress, 0));
		input.getIntArray("CookingTotalTimes")
				.ifPresentOrElse(
						cookingTimes -> System.arraycopy(cookingTimes, 0, this.cookingTime, 0, Math.min(this.cookingTime.length, cookingTimes.length)),
						() -> Arrays.fill(this.cookingTime, 0));
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items, true);
		output.putIntArray("CookingTimes", this.cookingProgress);
		output.putIntArray("CookingTotalTimes", this.cookingTime);
	}

	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}

	public boolean placeFood(final ServerLevel serverLevel, final @Nullable LivingEntity sourceEntity, final ItemStack placeItem) {
		for (int slot = 0; slot < this.items.size(); slot++) {
			ItemStack item = this.items.get(slot);
			if (item.isEmpty()) {
				Optional<RecipeHolder<CampfireCookingRecipe>> recipe = serverLevel.recipeAccess()
						.getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(placeItem), serverLevel);
				if (recipe.isEmpty()) {
					return false;
				}

				this.cookingTime[slot] = recipe.get().value().cookingTime();
				this.cookingProgress[slot] = 0;
				this.items.set(slot, placeItem.consumeAndReturn(1, sourceEntity));
				serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(sourceEntity, this.getBlockState()));
				this.markUpdated();
				return true;
			}
		}

		return false;
	}

	private void markUpdated() {
		this.setChanged();
		this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
	}

	@Override
	public void clearContent() {
		this.items.clear();
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		if (this.level != null) {
			Containers.dropContents(this.level, pos, this.getItems());
		}
	}

	@Override
	protected void applyImplicitComponents(final DataComponentGetter components) {
		super.applyImplicitComponents(components);
		components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.getItems());
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
	}

	@Override
	public void removeComponentsFromTag(final ValueOutput output) {
		output.discard("Items");
	}
}
