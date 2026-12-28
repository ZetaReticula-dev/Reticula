package usa.reticula.blocks.custom.enchanting;

import java.util.List;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.menus.ReticulaMenus;

/**
 * The enchanting infuser's menu. Slots: the item (one, like the vanilla table), lapis, and bottles o' enchanting. The option list
 * ({@link InfuserOptions#optionsFor}) is rebuilt on both sides whenever the slots change, from the enchantments on the
 * surrounding chiseled bookshelves, read once at opening and passed in as opening data; button ids {@code 0..n-1} select an
 * option (at its highest level), {@link #LEVEL_BUTTON} plus a level picks a lower or higher one, and {@link #INFUSE_BUTTON}
 * applies the selection. Applying is
 * {@code EnchantmentMenu.clickMenuButton}'s order of steps (book becomes an enchanted book, enchant, pay, stat, advancement
 * trigger, sound), except that the chosen enchantment's whole experience cost is spent, in bottles when the bottle slot holds
 * enough of them and in levels otherwise.
 */
public class EnchantingInfuserMenu extends AbstractContainerMenu {
	public static final int ITEM_SLOT = 0;
	public static final int LAPIS_SLOT = 1;
	public static final int BOTTLE_SLOT = 2;
	private static final int INV_SLOT_START = 3;
	private static final int INV_SLOT_END = 30;
	private static final int USE_ROW_SLOT_END = 39;
	public static final int INFUSE_BUTTON = 1000;
	public static final int LEVEL_BUTTON = 2000;

	private final ContainerLevelAccess access;
	private final Level level;
	private final Player player;
	private final ItemEnchantments shelves;
	private final DataSlot selected = DataSlot.standalone();
	private final DataSlot selectedLevel = DataSlot.standalone();
	private final DataSlot bookshelves = DataSlot.standalone();
	private List<InfuserOptions.Option> options = List.of();
	private Runnable updateListener = () -> {};
	private final Container inputs = new SimpleContainer(3) {
		@Override
		public void setChanged() {
			super.setChanged();
			EnchantingInfuserMenu.this.slotsChanged(this);
		}
	};

	public EnchantingInfuserMenu(final int containerId, final Inventory inventory, final ItemEnchantments shelves) {
		this(containerId, inventory, shelves, ContainerLevelAccess.NULL);
	}

	public EnchantingInfuserMenu(final int containerId, final Inventory inventory, final ItemEnchantments shelves, final ContainerLevelAccess access) {
		super(ReticulaMenus.ENCHANTING_INFUSER, containerId);
		this.access = access;
		this.player = inventory.player;
		this.level = inventory.player.level();
		this.shelves = shelves;
		this.addSlot(new Slot(this.inputs, ITEM_SLOT, 24, 20, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(final ItemStack itemStack) {
				return InfuserOptions.accepts(itemStack);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}
		});
		this.addSlot(new Slot(this.inputs, LAPIS_SLOT, 12, 46, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(final ItemStack itemStack) {
				return itemStack.is(Items.LAPIS_LAZULI);
			}

			@Override
			public @Nullable Identifier getNoItemIcon() {
				return Identifier.withDefaultNamespace("container/slot/lapis_lazuli");
			}
		});
		this.addSlot(new Slot(this.inputs, BOTTLE_SLOT, 36, 46, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(final ItemStack itemStack) {
				return itemStack.is(Items.EXPERIENCE_BOTTLE);
			}
		});
		this.addStandardInventorySlots(inventory, 8, 128);
		this.addDataSlot(this.selected);
		this.addDataSlot(this.selectedLevel);
		this.addDataSlot(this.bookshelves);
		this.selected.set(-1);
		access.execute((level, pos) -> this.bookshelves.set(InfuserOptions.countBookshelves(level, pos)));
	}

	public List<InfuserOptions.Option> getOptions() {
		return this.options;
	}

	public int getSelected() {
		return this.selected.get();
	}

	public InfuserOptions.@Nullable Option getSelectedOption() {
		final int index = this.selected.get();
		return index >= 0 && index < this.options.size() ? this.options.get(index) : null;
	}

	public int getSelectedLevel() {
		return this.selectedLevel.get();
	}

	public int getBookshelves() {
		return this.bookshelves.get();
	}

	public boolean hasItem() {
		return !this.inputs.getItem(ITEM_SLOT).isEmpty();
	}

	public boolean hasShelfBooks() {
		return !this.shelves.isEmpty();
	}

	public ItemStack getSlotItem(final int slot) {
		return this.inputs.getItem(slot);
	}

	public void registerUpdateListener(final Runnable listener) {
		this.updateListener = listener;
	}

	/** Whether the bottle slot covers this recipe's experience on its own; if not, the player's levels pay and no bottle is used. */
	public boolean paysWithBottles(final InfusingRecipe recipe) {
		return this.inputs.getItem(BOTTLE_SLOT).getCount() >= recipe.experienceBottles();
	}

	/** What still stands between the player and infusing this option at this level, or {@code null} if nothing does. */
	public EnchantingInfuserMenu.@Nullable Missing missingFor(final InfuserOptions.Option option, final int enchantmentLevel) {
		final InfusingRecipe recipe = option.at(enchantmentLevel);
		if (recipe == null || !option.canInfuse(enchantmentLevel)) {
			return Missing.NOT_APPLICABLE;
		}
		if (this.bookshelves.get() < recipe.bookshelves()) {
			return Missing.BOOKSHELVES;
		}
		if (this.player.hasInfiniteMaterials()) {
			return null;
		}
		if (this.inputs.getItem(LAPIS_SLOT).getCount() < recipe.lapis()) {
			return Missing.LAPIS;
		}
		if (!this.paysWithBottles(recipe) && this.player.experienceLevel < recipe.experience()) {
			return Missing.EXPERIENCE;
		}
		return null;
	}

	public enum Missing {
		NOT_APPLICABLE,
		BOOKSHELVES,
		LAPIS,
		EXPERIENCE
	}

	@Override
	public void slotsChanged(final Container container) {
		super.slotsChanged(container);
		final InfuserOptions.Option previous = this.getSelectedOption();
		this.options = InfuserOptions.optionsFor(this.level, this.inputs.getItem(ITEM_SLOT), this.shelves);
		// Dropped once it's been applied, so a second click on Infuse can't spend on the next level up.
		int keep = -1;
		if (previous != null) {
			for (int i = 0; i < this.options.size(); i++) {
				if (this.options.get(i).enchantment().equals(previous.enchantment()) && this.options.get(i).canInfuse(this.selectedLevel.get())) {
					keep = i;
				}
			}
		}
		this.selected.set(keep);
		this.access.execute((level, pos) -> this.bookshelves.set(InfuserOptions.countBookshelves(level, pos)));
		this.updateListener.run();
	}

	@Override
	public boolean clickMenuButton(final Player player, final int buttonId) {
		if (buttonId == INFUSE_BUTTON) {
			return this.infuse(player);
		}
		if (buttonId > LEVEL_BUTTON) {
			final InfuserOptions.Option option = this.getSelectedOption();
			if (option == null || !option.canInfuse(buttonId - LEVEL_BUTTON)) {
				return false;
			}
			this.selectedLevel.set(buttonId - LEVEL_BUTTON);
			return true;
		}
		if (buttonId >= 0 && buttonId < this.options.size() && this.options.get(buttonId).state() == InfuserOptions.State.AVAILABLE) {
			if (buttonId != this.selected.get()) {
				this.selected.set(buttonId);
				this.selectedLevel.set(this.options.get(buttonId).highestLevel());
			}
			this.updateListener.run();
			return true;
		}
		return false;
	}

	private boolean infuse(final Player player) {
		final InfuserOptions.Option option = this.getSelectedOption();
		if (option == null || this.missingFor(option, this.selectedLevel.get()) != null) {
			return false;
		}
		final InfusingRecipe recipe = option.at(this.selectedLevel.get());
		this.access.execute((level, pos) -> {
			final ItemStack item = this.inputs.getItem(ITEM_SLOT);
			final boolean bottles = this.paysWithBottles(recipe);
			player.onEnchantmentPerformed(item, bottles ? 0 : recipe.experience());
			item.enchant(recipe.enchantment(), recipe.level());
			this.inputs.getItem(LAPIS_SLOT).consume(recipe.lapis(), player);
			if (bottles) {
				this.inputs.getItem(BOTTLE_SLOT).consume(recipe.experienceBottles(), player);
			}
			player.awardStat(Stats.ENCHANT_ITEM);
			if (player instanceof final ServerPlayer serverPlayer) {
				CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, item, recipe.experience());
			}
			this.inputs.setChanged();
			level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
		});
		return true;
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, ReticulaBlocks.ENCHANTING_INFUSER);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			if (slotIndex < INV_SLOT_START) {
				if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
					return ItemStack.EMPTY;
				}
			} else if (stack.is(Items.LAPIS_LAZULI)) {
				if (!this.moveItemStackTo(stack, LAPIS_SLOT, LAPIS_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (stack.is(Items.EXPERIENCE_BOTTLE)) {
				if (!this.moveItemStackTo(stack, BOTTLE_SLOT, BOTTLE_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.slots.get(ITEM_SLOT).hasItem() && this.slots.get(ITEM_SLOT).mayPlace(stack)) {
				final ItemStack one = stack.copyWithCount(1);
				stack.shrink(1);
				this.slots.get(ITEM_SLOT).setByPlayer(one);
			} else if (slotIndex < INV_SLOT_END) {
				if (!this.moveItemStackTo(stack, INV_SLOT_END, USE_ROW_SLOT_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, INV_SLOT_START, INV_SLOT_END, false)) {
				return ItemStack.EMPTY;
			}

			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}

			if (stack.getCount() == clicked.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(player, stack);
		}

		return clicked;
	}

	@Override
	public void removed(final Player player) {
		super.removed(player);
		this.access.execute((level, pos) -> this.clearContainer(player, this.inputs));
	}
}
