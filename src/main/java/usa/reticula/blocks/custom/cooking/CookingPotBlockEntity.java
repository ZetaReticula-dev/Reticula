package usa.reticula.blocks.custom.cooking;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.ReticulaItems;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * The pot's nine slots (six ingredients, the container, the finished dish, the water slot), its water and its simmer
 * clock. Each tick it sits over a hot block ({@link HeatSources}) with water, a matching {@link CookingPotRecipe} and
 * room for the result, the clock climbs; off the heat it winds back down at twice the speed, like a vanilla furnace
 * going cold. Every dish uses one of the {@link #MAX_WATER} servings of water. A bucket or bottle in the water slot is
 * poured in by itself and leaves its empty container there.
 */
public class CookingPotBlockEntity extends BaseContainerBlockEntity {
	public static final int INPUT_SLOTS = 6;
	public static final int CONTAINER_SLOT = 6;
	public static final int OUTPUT_SLOT = 7;
	public static final int WATER_SLOT = 8;
	public static final int SLOT_COUNT = 9;
	public static final int DATA_COOK_TIME = 0;
	public static final int DATA_COOK_TIME_TOTAL = 1;
	public static final int DATA_HOT = 2;
	public static final int DATA_WATER = 3;
	public static final int DATA_COUNT = 4;
	public static final int MAX_WATER = 3;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private int cookTime;
	private int cookTimeTotal;
	private boolean hot;
	private int water;
	private final RecipeManager.CachedCheck<PotInput, CookingPotRecipe> quickCheck = RecipeManager.createCheck(ReticulaRecipes.COOKING);
	private final ContainerData data = new ContainerData() {
		@Override
		public int get(final int index) {
			return switch (index) {
				case DATA_COOK_TIME -> CookingPotBlockEntity.this.cookTime;
				case DATA_COOK_TIME_TOTAL -> CookingPotBlockEntity.this.cookTimeTotal;
				case DATA_HOT -> CookingPotBlockEntity.this.hot ? 1 : 0;
				case DATA_WATER -> CookingPotBlockEntity.this.water;
				default -> 0;
			};
		}

		@Override
		public void set(final int index, final int value) {
			switch (index) {
				case DATA_COOK_TIME -> CookingPotBlockEntity.this.cookTime = value;
				case DATA_COOK_TIME_TOTAL -> CookingPotBlockEntity.this.cookTimeTotal = value;
				case DATA_HOT -> CookingPotBlockEntity.this.hot = value != 0;
				case DATA_WATER -> CookingPotBlockEntity.this.water = value;
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return DATA_COUNT;
		}
	};

	public CookingPotBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.COOKING_POT, worldPosition, blockState);
	}

	public static void serverTick(final ServerLevel level, final BlockPos pos, final BlockState state, final CookingPotBlockEntity pot) {
		pot.hot = HeatSources.isHot(level, pos.below());
		boolean changed = pot.pourWater(level);
		final Optional<RecipeHolder<CookingPotRecipe>> holder = pot.findRecipe(level);
		if (pot.hot && holder.isPresent() && pot.canCook(holder.get().value())) {
			final CookingPotRecipe recipe = holder.get().value();
			pot.cookTimeTotal = recipe.cookingTime();
			pot.cookTime++;
			changed = true;
			if (pot.cookTime >= pot.cookTimeTotal) {
				pot.cook(level, recipe);
				pot.cookTime = 0;
				level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6F, 1.0F);
			}
		} else if (pot.cookTime > 0) {
			pot.cookTime = Math.max(pot.cookTime - 2, 0);
			changed = true;
		}
		final BlockState shown = state.setValue(CookingPotBlock.CONTENTS, pot.contents()).setValue(CookingPotBlock.LIT, pot.hot);
		if (shown != state) {
			level.setBlock(pos, shown, Block.UPDATE_ALL);
			changed = true;
		}
		if (changed) {
			setChanged(level, pos, shown);
		}
	}

	/** A finished meal wins over ingredients, so the pot shows from outside that something is ready to take. */
	private CookingPotBlock.Contents contents() {
		if (!this.items.get(OUTPUT_SLOT).isEmpty()) {
			return CookingPotBlock.Contents.BROTH;
		}
		return this.water > 0 ? CookingPotBlock.Contents.WATER : CookingPotBlock.Contents.EMPTY;
	}

	/** Servings of water in the item: a full pot for a bucket, one for a bottle, 0 for anything else. */
	public static int waterServings(final ItemStack stack) {
		if (stack.is(Items.WATER_BUCKET) || stack.is(ReticulaItems.WOODEN_WATER_BUCKET)) {
			return MAX_WATER;
		}
		final PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
		return stack.is(Items.POTION) && potion != null && potion.is(Potions.WATER) ? 1 : 0;
	}

	/** Empties the water slot's bucket or bottle into the pot; false if it holds no water or the pot is full. */
	private boolean pourWater(final ServerLevel level) {
		final ItemStack stack = this.items.get(WATER_SLOT);
		final int servings = waterServings(stack);
		if (servings == 0 || !this.addWater(servings)) {
			return false;
		}
		this.items.set(WATER_SLOT, emptied(stack));
		playPourSound(level, this.worldPosition, stack);
		return true;
	}

	/** Pours in up to {@code servings}; false if the pot was already full. */
	public boolean addWater(final int servings) {
		if (this.water >= MAX_WATER) {
			return false;
		}
		this.water = Math.min(this.water + servings, MAX_WATER);
		this.setChanged();
		return true;
	}

	/** The empty container left by an item that has {@link #waterServings}. */
	public static ItemStack emptied(final ItemStack stack) {
		return new ItemStack(stack.is(Items.POTION) ? Items.GLASS_BOTTLE : stack.is(ReticulaItems.WOODEN_WATER_BUCKET) ? ReticulaItems.WOODEN_BUCKET : Items.BUCKET);
	}

	public static void playPourSound(final Level level, final BlockPos pos, final ItemStack stack) {
		if (stack.is(Items.POTION)) {
			level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
		} else {
			level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
	}

	private PotInput input() {
		final List<ItemStack> stacks = new ArrayList<>(INPUT_SLOTS);
		for (int slot = 0; slot < INPUT_SLOTS; slot++) {
			stacks.add(this.items.get(slot));
		}
		return new PotInput(stacks);
	}

	private Optional<RecipeHolder<CookingPotRecipe>> findRecipe(final ServerLevel level) {
		return this.quickCheck.getRecipeFor(this.input(), level);
	}

	private boolean canCook(final CookingPotRecipe recipe) {
		if (this.water <= 0) {
			return false;
		}
		if (!recipe.acceptsContainer(this.items.get(CONTAINER_SLOT)) || recipe.container().isPresent() && this.items.get(CONTAINER_SLOT).isEmpty()) {
			return false;
		}
		final ItemStack result = recipe.assemble(this.input());
		final ItemStack output = this.items.get(OUTPUT_SLOT);
		return output.isEmpty() || ItemStack.isSameItemSameComponents(output, result) && output.getCount() + result.getCount() <= output.getMaxStackSize();
	}

	private void cook(final ServerLevel level, final CookingPotRecipe recipe) {
		final ItemStack result = recipe.assemble(this.input());
		final ItemStack output = this.items.get(OUTPUT_SLOT);
		if (output.isEmpty()) {
			this.items.set(OUTPUT_SLOT, result);
		} else {
			output.grow(result.getCount());
		}
		for (int slot = 0; slot < INPUT_SLOTS; slot++) {
			final ItemStack stack = this.items.get(slot);
			if (stack.isEmpty()) {
				continue;
			}
			final net.minecraft.world.item.ItemStackTemplate remainderTemplate = stack.getCraftingRemainder();
			final ItemStack remainder = remainderTemplate == null ? ItemStack.EMPTY : remainderTemplate.create();
			stack.shrink(1);
			if (!remainder.isEmpty()) {
				Containers.dropItemStack(level, this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 1.0, this.worldPosition.getZ() + 0.5, remainder);
			}
		}
		this.water--;
		if (recipe.container().isPresent()) {
			this.items.get(CONTAINER_SLOT).shrink(1);
		}
		if (recipe.experience() > 0.0F) {
			net.minecraft.world.entity.ExperienceOrb.award(level, net.minecraft.world.phys.Vec3.atCenterOf(this.worldPosition), (int) Math.ceil(recipe.experience()));
		}
	}

	public boolean isHot() {
		return this.hot;
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.reticula.cooking_pot");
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
		return SLOT_COUNT;
	}

	@Override
	public boolean canPlaceItem(final int slot, final ItemStack stack) {
		return slot != OUTPUT_SLOT && (slot != WATER_SLOT || waterServings(stack) > 0);
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new CookingPotMenu(containerId, inventory, this, this.data);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
		this.cookTime = input.getIntOr("CookTime", 0);
		this.cookTimeTotal = input.getIntOr("CookTimeTotal", 0);
		this.water = Math.clamp(input.getIntOr("Water", 0), 0, MAX_WATER);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putInt("CookTime", this.cookTime);
		output.putInt("CookTimeTotal", this.cookTimeTotal);
		output.putInt("Water", this.water);
	}

	public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final CookingPotBlockEntity pot) {
	}
}
