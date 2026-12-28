package usa.reticula.blocks.custom.cooking;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * The tea pot's slots (two ingredients, empty bottles, the tea still in the pot, bottled tea), its water and its steeping
 * clock. It heats and steeps like {@link CookingPotBlockEntity}, but every brew uses one of the {@link #MAX_WATER} servings of
 * water, and the tea stays in the pot until it's poured: by hand with a bottle, or through the bottle slot.
 */
public class TeaPotBlockEntity extends BaseContainerBlockEntity {
	public static final int INPUT_SLOTS = 2;
	public static final int CONTAINER_SLOT = 2;
	public static final int TEA_SLOT = 3;
	public static final int OUTPUT_SLOT = 4;
	public static final int SLOT_COUNT = 5;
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
	private final RecipeManager.CachedCheck<PotInput, TeaPotRecipe> quickCheck = RecipeManager.createCheck(ReticulaRecipes.STEEPING);
	private final ContainerData data = new ContainerData() {
		@Override
		public int get(final int index) {
			return switch (index) {
				case DATA_COOK_TIME -> TeaPotBlockEntity.this.cookTime;
				case DATA_COOK_TIME_TOTAL -> TeaPotBlockEntity.this.cookTimeTotal;
				case DATA_HOT -> TeaPotBlockEntity.this.hot ? 1 : 0;
				case DATA_WATER -> TeaPotBlockEntity.this.water;
				default -> 0;
			};
		}

		@Override
		public void set(final int index, final int value) {
			switch (index) {
				case DATA_COOK_TIME -> TeaPotBlockEntity.this.cookTime = value;
				case DATA_COOK_TIME_TOTAL -> TeaPotBlockEntity.this.cookTimeTotal = value;
				case DATA_HOT -> TeaPotBlockEntity.this.hot = value != 0;
				case DATA_WATER -> TeaPotBlockEntity.this.water = value;
				default -> {
				}
			}
		}

		@Override
		public int getCount() {
			return DATA_COUNT;
		}
	};

	public TeaPotBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.COPPER_TEA_POT, worldPosition, blockState);
	}

	public static void serverTick(final ServerLevel level, final BlockPos pos, final BlockState state, final TeaPotBlockEntity pot) {
		pot.hot = HeatSources.isHot(level, pos.below());
		boolean changed = false;
		final Optional<RecipeHolder<TeaPotRecipe>> holder = pot.findRecipe(level);
		if (pot.hot && holder.isPresent() && pot.canCook(holder.get().value())) {
			final TeaPotRecipe recipe = holder.get().value();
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
		if (pot.fillBottle()) {
			changed = true;
		}
		final TeaPotBlock.Contents contents = pot.contents();
		final BlockState shown = state.setValue(TeaPotBlock.CONTENTS, contents).setValue(TeaPotBlock.LIT, pot.hot && contents != TeaPotBlock.Contents.EMPTY);
		if (shown != state) {
			level.setBlock(pos, shown, Block.UPDATE_ALL);
			changed = true;
		}
		if (changed) {
			setChanged(level, pos, shown);
		}
	}

	private PotInput input() {
		final List<ItemStack> stacks = new ArrayList<>(INPUT_SLOTS);
		for (int slot = 0; slot < INPUT_SLOTS; slot++) {
			stacks.add(this.items.get(slot));
		}
		return new PotInput(stacks);
	}

	private Optional<RecipeHolder<TeaPotRecipe>> findRecipe(final ServerLevel level) {
		return this.quickCheck.getRecipeFor(this.input(), level);
	}

	private boolean canCook(final TeaPotRecipe recipe) {
		return this.water > 0 && fits(this.items.get(TEA_SLOT), recipe.assemble(this.input()));
	}

	private static boolean fits(final ItemStack held, final ItemStack added) {
		return held.isEmpty() || ItemStack.isSameItemSameComponents(held, added) && held.getCount() + added.getCount() <= held.getMaxStackSize();
	}

	private void add(final int slot, final ItemStack added) {
		if (this.items.get(slot).isEmpty()) {
			this.items.set(slot, added);
		} else {
			this.items.get(slot).grow(added.getCount());
		}
	}

	/** Pours one serving into the bottle slot's next bottle; false if there's no tea, no bottle or no room. */
	private boolean fillBottle() {
		final ItemStack tea = this.items.get(TEA_SLOT);
		if (tea.isEmpty() || !this.items.get(CONTAINER_SLOT).is(Items.GLASS_BOTTLE) || !fits(this.items.get(OUTPUT_SLOT), tea.copyWithCount(1))) {
			return false;
		}
		this.items.get(CONTAINER_SLOT).shrink(1);
		this.add(OUTPUT_SLOT, tea.split(1));
		return true;
	}

	/** One bottle's worth of the tea in the pot, or an empty stack. */
	public ItemStack pour() {
		final ItemStack poured = this.items.get(TEA_SLOT).split(1);
		if (!poured.isEmpty()) {
			this.setChanged();
		}
		return poured;
	}

	private TeaPotBlock.Contents contents() {
		if (!this.items.get(TEA_SLOT).isEmpty()) {
			return TeaPotBlock.Contents.TEA;
		}
		return this.water > 0 ? TeaPotBlock.Contents.WATER : TeaPotBlock.Contents.EMPTY;
	}

	private void cook(final ServerLevel level, final TeaPotRecipe recipe) {
		this.add(TEA_SLOT, recipe.assemble(this.input()));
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
		if (recipe.experience() > 0.0F) {
			net.minecraft.world.entity.ExperienceOrb.award(level, net.minecraft.world.phys.Vec3.atCenterOf(this.worldPosition), (int) Math.ceil(recipe.experience()));
		}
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

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.reticula.copper_tea_pot");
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
		return slot < TEA_SLOT && (slot == CONTAINER_SLOT) == stack.is(Items.GLASS_BOTTLE);
	}

	/** Hoppers take bottled tea only, never the leaves or the tea still in the pot. */
	@Override
	public boolean canTakeItem(final Container into, final int slot, final ItemStack stack) {
		return slot == OUTPUT_SLOT;
	}

	/** The tea stays in the broken pot (see {@link #collectImplicitComponents}); everything else spills. */
	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		if (this.level == null) {
			return;
		}
		for (int slot = 0; slot < SLOT_COUNT; slot++) {
			if (slot != TEA_SLOT) {
				Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), this.items.get(slot));
			}
		}
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		final NonNullList<ItemStack> kept = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
		kept.set(TEA_SLOT, this.items.get(TEA_SLOT));
		components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(kept));
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new TeaPotMenu(containerId, inventory, this, this.data);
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
}
