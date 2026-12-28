package usa.reticula.blocks.custom.sawmill;

import java.util.List;
import java.util.Optional;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.menus.ReticulaMenus;

/**
 * Copied from {@code StonecutterMenu}, reading {@link SawmillRecipe}s instead of the stonecutter's list
 * ({@link SawmillRecipe#optionsFor}) and playing a wood sound on taking the result.
 */
public class SawmillMenu extends AbstractContainerMenu {
	public static final int INPUT_SLOT = 0;
	public static final int RESULT_SLOT = 1;
	private static final int INV_SLOT_START = 2;
	private static final int INV_SLOT_END = 29;
	private static final int USE_ROW_SLOT_START = 29;
	private static final int USE_ROW_SLOT_END = 38;

	private final ContainerLevelAccess access;
	private final DataSlot selectedRecipeIndex = DataSlot.standalone();
	private final Level level;
	private SelectableRecipe.SingleInputSet<SawmillRecipe> recipesForInput = SelectableRecipe.SingleInputSet.empty();
	private ItemStack input = ItemStack.EMPTY;
	private long lastSoundTime;
	private final Slot inputSlot;
	private final Slot resultSlot;
	private Runnable slotUpdateListener = () -> {};
	public final Container container = new SimpleContainer(1) {
		@Override
		public void setChanged() {
			super.setChanged();
			SawmillMenu.this.slotsChanged(this);
			SawmillMenu.this.slotUpdateListener.run();
		}
	};
	private final ResultContainer resultContainer = new ResultContainer();

	public SawmillMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public SawmillMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
		super(ReticulaMenus.SAWMILL, containerId);
		this.access = access;
		this.level = inventory.player.level();
		this.inputSlot = this.addSlot(new Slot(this.container, 0, 20, 33, Slot.Section.INPUT));
		this.resultSlot = this.addSlot(new Slot(this.resultContainer, 1, 143, 33, Slot.Section.RESULT) {
			@Override
			public boolean mayPlace(final ItemStack itemStack) {
				return false;
			}

			@Override
			public void onTake(final Player player, final ItemStack carried) {
				carried.onCraftedBy(player, carried.getCount());
				SawmillMenu.this.resultContainer.awardUsedRecipes(player, this.getRelevantItems());
				final ItemStack remaining = SawmillMenu.this.inputSlot.remove(1);
				if (!remaining.isEmpty()) {
					SawmillMenu.this.setupResultSlot(SawmillMenu.this.selectedRecipeIndex.get());
				}

				access.execute((level, pos) -> {
					final long gameTime = level.getGameTime();
					if (SawmillMenu.this.lastSoundTime != gameTime) {
						level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS);
						SawmillMenu.this.lastSoundTime = gameTime;
					}
				});
				super.onTake(player, carried);
			}

			private List<ItemStack> getRelevantItems() {
				return List.of(SawmillMenu.this.inputSlot.getItem());
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlot(this.selectedRecipeIndex);
	}

	public int getSelectedRecipeIndex() {
		return this.selectedRecipeIndex.get();
	}

	public SelectableRecipe.SingleInputSet<SawmillRecipe> getVisibleRecipes() {
		return this.recipesForInput;
	}

	public boolean hasInputItem() {
		return this.inputSlot.hasItem() && !this.recipesForInput.isEmpty();
	}

	public ItemStack getInputItem() {
		return this.inputSlot.getItem();
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, ReticulaBlocks.SAWMILL);
	}

	@Override
	public boolean clickMenuButton(final Player player, final int buttonId) {
		if (this.selectedRecipeIndex.get() == buttonId) {
			return false;
		}

		if (this.isValidRecipeIndex(buttonId)) {
			this.selectedRecipeIndex.set(buttonId);
			this.setupResultSlot(buttonId);
		}

		return true;
	}

	private boolean isValidRecipeIndex(final int buttonId) {
		return buttonId >= 0 && buttonId < this.recipesForInput.size();
	}

	@Override
	public void slotsChanged(final Container container) {
		final ItemStack input = this.inputSlot.getItem();
		if (!input.is(this.input.getItem())) {
			this.input = input.copy();
			this.setupRecipeList(input);
		}
	}

	private void setupRecipeList(final ItemStack item) {
		this.selectedRecipeIndex.set(-1);
		this.resultSlot.set(ItemStack.EMPTY);
		this.recipesForInput = SawmillRecipe.optionsFor(this.level, item);
	}

	private void setupResultSlot(final int index) {
		final Optional<RecipeHolder<SawmillRecipe>> usedRecipe;
		if (!this.recipesForInput.isEmpty() && this.isValidRecipeIndex(index)) {
			usedRecipe = this.recipesForInput.entries().get(index).recipe().recipe();
		} else {
			usedRecipe = Optional.empty();
		}

		usedRecipe.ifPresentOrElse(recipe -> {
			this.resultContainer.setRecipeUsed(recipe);
			this.resultSlot.set(recipe.value().assemble(new SingleRecipeInput(this.container.getItem(0))));
		}, () -> {
			this.resultSlot.set(ItemStack.EMPTY);
			this.resultContainer.setRecipeUsed(null);
		});
		this.broadcastChanges();
	}

	@Override
	public MenuType<?> getType() {
		return ReticulaMenus.SAWMILL;
	}

	public void registerUpdateListener(final Runnable slotUpdateListener) {
		this.slotUpdateListener = slotUpdateListener;
	}

	@Override
	public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
		return target.container != this.resultContainer && super.canTakeItemForPickAll(carried, target);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			final Item item = stack.getItem();
			clicked = stack.copy();
			if (slotIndex == RESULT_SLOT) {
				item.onCraftedBy(stack, player);
				if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
					return ItemStack.EMPTY;
				}

				slot.onQuickCraft(stack, clicked);
			} else if (slotIndex == INPUT_SLOT) {
				if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (SawmillRecipe.acceptsInput(this.level, stack)) {
				if (!this.moveItemStackTo(stack, INPUT_SLOT, RESULT_SLOT, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex >= INV_SLOT_START && slotIndex < INV_SLOT_END) {
				if (!this.moveItemStackTo(stack, USE_ROW_SLOT_START, USE_ROW_SLOT_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex >= USE_ROW_SLOT_START && slotIndex < USE_ROW_SLOT_END
					&& !this.moveItemStackTo(stack, INV_SLOT_START, INV_SLOT_END, false)) {
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			}

			slot.setChanged();
			if (stack.getCount() == clicked.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(player, stack);
			if (slotIndex == RESULT_SLOT) {
				player.drop(stack, false, Prediction.PREDICTED);
			}

			this.broadcastChanges();
		}

		return clicked;
	}

	@Override
	public void removed(final Player player) {
		super.removed(player);
		this.resultContainer.removeItemNoUpdate(1);
		this.access.execute((level, pos) -> this.clearContainer(player, this.container));
	}
}
