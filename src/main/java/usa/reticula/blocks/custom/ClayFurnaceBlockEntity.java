package usa.reticula.blocks.custom;

import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * The clay furnace's contents: one item being smelted and up to {@link #MAX_FUEL} fuel, both loaded by hand (see
 * {@link ClayFurnaceBlock}). Burning and cooking follow vanilla's {@code AbstractFurnaceBlockEntity.serverTick} (same
 * smelting recipes, burn times, fuel speed multipliers and experience), with two differences: fuel only starts
 * burning when the furnace is lit by a player, and once lit it keeps burning through its fuel whether or not anything
 * is cooking, going out when the last piece is spent. A finished item waits in the slot to be taken by hand (paying its
 * experience then). {@link ClaySmeltingRecipe}s are checked before vanilla smelting, so the clay furnace can give less
 * than a real furnace (raw copper → nuggets).
 * <p>
 * Extends {@code BaseContainerBlockEntity} only because fuel burn times resolve through its container loot context;
 * no menu is ever opened, and as a {@link WorldlyContainer} with no slots on any face hoppers can't feed it.
 */
public class ClayFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	public static final int MAX_FUEL = 4;
	/** Besides food, the only things a clay furnace takes (clay, raw copper, raw cob, fat); food is checked by component. */
	public static final TagKey<Item> SMELTABLES = TagKey.create(Registries.ITEM, Reticula.id("clay_furnace_smeltables"));
	private static final int SLOT_ITEM = 0;
	private static final int SLOT_FUEL = 1;
	private static final int[] NO_SLOTS = new int[0];

	private NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
	private int litTimeRemaining;
	private int cookingTimer;
	private int cookingTotalTime;
	private float speedMultiplier = 1.0F;
	private @Nullable ResourceKey<Recipe<?>> cookedRecipe;
	private final RecipeManager.CachedCheck<SingleRecipeInput, ClaySmeltingRecipe> clayCheck = RecipeManager.createCheck(ReticulaRecipes.CLAY_SMELTING);
	private final RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> quickCheck = RecipeManager.createCheck(RecipeType.SMELTING);

	public ClayFurnaceBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.CLAY_FURNACE, worldPosition, blockState);
	}

	public ItemStack item() {
		return this.items.get(SLOT_ITEM);
	}

	public int fuelCount() {
		return this.items.get(SLOT_FUEL).getCount();
	}

	public boolean canAddFuel(final ItemStack stack) {
		final ItemStack fuel = this.items.get(SLOT_FUEL);
		return stack.has(DataComponents.COOKING_FUEL)
				&& fuel.getCount() < MAX_FUEL
				&& (fuel.isEmpty() || ItemStack.isSameItemSameComponents(fuel, stack));
	}

	public boolean canAddItem(final Level level, final ItemStack stack) {
		return this.item().isEmpty()
				&& (stack.has(DataComponents.FOOD) || stack.is(SMELTABLES))
				&& level.recipeAccess().propertySet(RecipePropertySet.FURNACE_INPUT).test(stack);
	}

	public void addFuel(final @Nullable LivingEntity user, final ItemStack stack) {
		final ItemStack added = stack.consumeAndReturn(1, user);
		final ItemStack fuel = this.items.get(SLOT_FUEL);

		if (fuel.isEmpty()) {
			this.items.set(SLOT_FUEL, added);
		} else {
			fuel.grow(1);
		}

		this.markUpdated();
	}

	public void addItem(final @Nullable LivingEntity user, final ItemStack stack) {
		this.items.set(SLOT_ITEM, stack.consumeAndReturn(1, user));
		this.cookingTimer = 0;
		this.cookingTotalTime = 0;
		this.cookedRecipe = null;
		this.markUpdated();
	}

	/** Starts the first piece of fuel burning; the caller sets the block's {@code LIT} state when this succeeds. */
	public boolean light(final ServerLevel level) {
		return this.burnNextFuel(level);
	}

	/**
	 * Empty-hand take-out: the item (finished or not), else, while unlit, one unburned fuel back. Taking a finished
	 * item pays its smelting experience and unlocks its recipe, as taking it from a vanilla furnace's result slot does.
	 */
	public ItemStack take(final ServerPlayer player) {
		if (!this.item().isEmpty()) {
			final ItemStack taken = this.items.set(SLOT_ITEM, ItemStack.EMPTY);
			this.cookingTimer = 0;
			this.cookingTotalTime = 0;

			if (this.cookedRecipe != null) {
				final Optional<RecipeHolder<?>> recipe = player.level().recipeAccess().byKey(this.cookedRecipe);
				recipe.ifPresent(holder -> {
					player.awardRecipes(List.of(holder));
					player.triggerRecipeCrafted(holder, List.of(taken));
				});
				this.popExperience(player.level(), player.position());
			}

			this.markUpdated();
			return taken;
		}

		if (!this.getBlockState().getValue(AbstractFurnaceBlock.LIT) && this.fuelCount() > 0) {
			final ItemStack taken = this.items.get(SLOT_FUEL).split(1);
			this.markUpdated();
			return taken;
		}

		return ItemStack.EMPTY;
	}

	/** Only ticks while lit (see {@link ClayFurnaceBlock#getTicker}). */
	public static void litTick(final ServerLevel level, final BlockPos pos, final BlockState state, final ClayFurnaceBlockEntity entity) {
		entity.litTimeRemaining--;

		if (entity.litTimeRemaining <= 0 && !entity.burnNextFuel(level)) {
			level.setBlockAndUpdate(pos, state.setValue(AbstractFurnaceBlock.LIT, false));
			setChanged(level, pos, state);
			return;
		}

		final ItemStack ingredient = entity.item();

		if (!ingredient.isEmpty() && entity.cookedRecipe == null) {
			final SingleRecipeInput input = new SingleRecipeInput(ingredient);
			final RecipeHolder<? extends AbstractCookingRecipe> recipe = entity.findRecipe(input, level);

			if (recipe != null) {
				final ItemStack result = recipe.value().assemble(input);

				if (!result.isEmpty()) {
					entity.cookingTotalTime = entity.totalCookTime(recipe);
					entity.cookingTimer++;

					if (entity.cookingTimer >= entity.cookingTotalTime) {
						entity.items.set(SLOT_ITEM, result.copy());
						entity.cookedRecipe = recipe.id();
						entity.cookingTimer = 0;
						entity.markUpdated();
						// No on-screen message by design; the crackle and hiss tell the player it's done.
						level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.6F);
					}
				}
			}
		}

		setChanged(level, pos, state);
	}

	private @Nullable RecipeHolder<? extends AbstractCookingRecipe> findRecipe(final SingleRecipeInput input, final ServerLevel level) {
		final RecipeHolder<ClaySmeltingRecipe> clayRecipe = this.clayCheck.getRecipeFor(input, level).orElse(null);
		return clayRecipe != null ? clayRecipe : this.quickCheck.getRecipeFor(input, level).orElse(null);
	}

	/** Whether the item in the slot is still cooking (loaded, not finished), for the client's smoke particles. */
	public boolean isCooking() {
		return !this.item().isEmpty() && this.cookedRecipe == null;
	}

	/** Copies the cool-down branch of vanilla's furnace tick: unfinished progress drains at 2 per tick while unlit. */
	public static void unlitTick(final Level level, final BlockPos pos, final BlockState state, final ClayFurnaceBlockEntity entity) {
		if (entity.cookingTimer > 0) {
			entity.cookingTimer = Math.clamp(entity.cookingTimer - 2, 0, Math.max(0, entity.cookingTotalTime));
			setChanged(level, pos, state);
		}
	}

	/**
	 * Copies vanilla's {@code consumeFuel}, except a crafting remainder (a lava bucket's bucket) is dropped out the
	 * front instead of taking the fuel slot, since nothing here would ever take it back out.
	 */
	private boolean burnNextFuel(final ServerLevel level) {
		final ItemStack fuel = this.items.get(SLOT_FUEL);

		if (fuel.isEmpty()) {
			return false;
		}

		final int burnTime = ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, this.getLootContext(level), 0);

		if (burnTime <= 0) {
			return false;
		}

		this.litTimeRemaining = burnTime;
		this.speedMultiplier = ResolvableFloat.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::speedMultiplier, this.getLootContext(level), 1.0F);

		final ItemStackTemplate remainder = fuel.getItem().getCraftingRemainder();
		fuel.shrink(1);

		if (remainder != null) {
			final Vec3 front = this.frontPosition();
			Containers.dropItemStack(level, front.x, front.y, front.z, remainder.create());
		}

		this.markUpdated();
		return true;
	}

	private Vec3 frontPosition() {
		final Direction facing = this.getBlockState().getValue(AbstractFurnaceBlock.FACING);
		return Vec3.atCenterOf(this.worldPosition).relative(facing, 0.6);
	}

	private int totalCookTime(final RecipeHolder<? extends AbstractCookingRecipe> recipe) {
		final int cookingTime = recipe.value().cookingTime();
		return this.speedMultiplier > 0.0F ? (int) Math.ceil(cookingTime / this.speedMultiplier) : cookingTime;
	}

	/** Copies vanilla's {@code AbstractFurnaceBlockEntity.createExperience} for a single finished item. */
	private void popExperience(final ServerLevel level, final Vec3 position) {
		if (this.cookedRecipe == null) {
			return;
		}

		level.recipeAccess().byKey(this.cookedRecipe).ifPresent(recipe -> {
			if (recipe.value() instanceof final AbstractCookingRecipe cookingRecipe) {
				final float value = cookingRecipe.experience();
				int xpReward = Mth.floor(value);
				final float xpFraction = Mth.frac(value);

				if (xpFraction != 0.0F && level.getRandom().nextFloat() < xpFraction) {
					xpReward++;
				}

				ExperienceOrb.award(level, position, xpReward);
			}
		});
		this.cookedRecipe = null;
	}

	private void markUpdated() {
		this.setChanged();

		if (this.level != null) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
		this.litTimeRemaining = input.getIntOr("lit_time_remaining", 0);
		this.cookingTimer = input.getIntOr("cooking_time_spent", 0);
		this.cookingTotalTime = input.getIntOr("cooking_total_time", 0);
		this.speedMultiplier = input.getFloatOr("speed_multiplier", 1.0F);
		this.cookedRecipe = input.read("cooked_recipe", Recipe.KEY_CODEC).orElse(null);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putInt("lit_time_remaining", this.litTimeRemaining);
		output.putInt("cooking_time_spent", this.cookingTimer);
		output.putInt("cooking_total_time", this.cookingTotalTime);
		output.putFloat("speed_multiplier", this.speedMultiplier);
		output.storeNullable("cooked_recipe", Recipe.KEY_CODEC, this.cookedRecipe);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		super.preRemoveSideEffects(pos, state);

		if (this.level instanceof final ServerLevel serverLevel) {
			this.popExperience(serverLevel, Vec3.atCenterOf(pos));
		}
	}

	@Override
	protected Component getDefaultName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(final NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	public int getMaxStackSize() {
		return MAX_FUEL;
	}

	/** Never opened: {@link ClayFurnaceBlock} handles every interaction in-world. */
	@Override
	protected @Nullable AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return null;
	}

	@Override
	public int[] getSlotsForFace(final Direction direction) {
		return NO_SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(final int slot, final ItemStack itemStack, final @Nullable Direction direction) {
		return false;
	}

	@Override
	public boolean canTakeItemThroughFace(final int slot, final ItemStack itemStack, final Direction direction) {
		return false;
	}
}
