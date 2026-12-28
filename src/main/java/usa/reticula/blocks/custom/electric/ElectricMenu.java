package usa.reticula.blocks.custom.electric;

import net.minecraft.world.inventory.MenuType;
import usa.reticula.menus.ReticulaMenus;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Holder;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.machine.MachineRecipe;

/** The slots of an electric machine and a list of what it can make. Which slot is for what depends on the recipe that's picked. */
public final class ElectricMenu extends AbstractContainerMenu {
	/** Where things are on the screen. */
	public static final int INPUT_X = 17;
	public static final int INPUT_Y = 44;
	public static final int OUTPUT_X = 125;
	public static final int OUTPUT_Y = 53;
	public static final int INVENTORY_Y = 116;
	private static final int INPUT_COLUMNS = 3;
	private static final int SLOT_SIZE = 18;

	private static final int INVENTORY_START = ElectricBlockEntity.SLOTS;
	private static final int HOTBAR_START = INVENTORY_START + 27;
	private static final int END = HOTBAR_START + 9;

	private final MachineKind kind;
	private final Container machine;
	private final ContainerData data;
	private final List<Holder.Reference<MachineRecipe>> choices;

	/** For the player's game, which is told the rest later. */
	public ElectricMenu(final MachineKind kind, final int id, final Inventory inventory) {
		this(kind, id, inventory, new SimpleContainer(ElectricBlockEntity.SLOTS), new SimpleContainerData(ElectricBlockEntity.DATA_SIZE));
		this.data.set(ElectricBlockEntity.DATA_CHOSEN, -1);
	}

	ElectricMenu(final MachineKind kind, final int id, final Inventory inventory, final Container machine, final ContainerData data) {
		super(menu(kind), id);
		checkContainerSize(machine, ElectricBlockEntity.SLOTS);
		checkContainerDataCount(data, ElectricBlockEntity.DATA_SIZE);
		this.kind = kind;
		this.machine = machine;
		this.data = data;
		this.choices = MachineRecipe.choices(inventory.player.level(), kind);
		for (int i = 0; i < ElectricBlockEntity.INPUTS; i++) {
			final int slot = i;
			this.addSlot(new Slot(machine, slot, INPUT_X + slot % INPUT_COLUMNS * SLOT_SIZE, INPUT_Y + slot / INPUT_COLUMNS * SLOT_SIZE, Slot.Section.INPUT) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					final MachineRecipe.Input input = ElectricMenu.this.input(slot);
					return input != null && stack.is(input.items());
				}
			});
		}
		for (int i = 0; i < ElectricBlockEntity.OUTPUTS; i++) {
			this.addSlot(new Slot(machine, ElectricBlockEntity.INPUTS + i, OUTPUT_X + i * SLOT_SIZE, OUTPUT_Y, Slot.Section.RESULT) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					return false;
				}
			});
		}
		this.addStandardInventorySlots(inventory, 8, INVENTORY_Y);
		this.addDataSlots(data);
	}

	public MachineKind kind() {
		return this.kind;
	}

	/** Everything it can be told to make. */
	public List<MachineRecipe> choices() {
		return this.choices.stream().map(Holder.Reference::value).toList();
	}

	/** Which one it was told, or -1. */
	public int chosen() {
		return this.data.get(ElectricBlockEntity.DATA_CHOSEN);
	}

	/** What the recipe wants in that slot, or null if it leaves it empty. */
	public MachineRecipe.@Nullable Input input(final int slot) {
		final int chosen = this.chosen();
		if (chosen < 0 || chosen >= this.choices.size()) {
			return null;
		}
		final List<MachineRecipe.Input> inputs = this.choices.get(chosen).value().inputs();
		return slot < inputs.size() ? inputs.get(slot) : null;
	}

	/** From 0 to 1. */
	public double progress() {
		return this.data.get(ElectricBlockEntity.DATA_PROGRESS) / 1000.0;
	}

	/** In kW. */
	public double power() {
		return this.data.get(ElectricBlockEntity.DATA_POWER) / 10.0;
	}

	public ElectricBlockEntity.Status status() {
		return ElectricBlockEntity.Status.values()[this.data.get(ElectricBlockEntity.DATA_STATUS)];
	}

	/** @param button which recipe to make from now on */
	@Override
	public boolean clickMenuButton(final Player player, final int button) {
		if (button < 0 || button >= this.choices.size() || button == this.chosen()) {
			return false;
		}
		// The player's game has no machine, and waits to be told that it worked.
		if (this.machine instanceof ElectricBlockEntity entity) {
			entity.choose(this.choices.get(button).key(), player);
			this.broadcastChanges();
		}
		return true;
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int index) {
		final Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		final ItemStack stack = slot.getItem();
		final ItemStack before = stack.copy();
		boolean moved;
		if (index < INVENTORY_START) {
			moved = this.moveItemStackTo(stack, INVENTORY_START, END, true);
		} else {
			moved = this.moveItemStackTo(stack, 0, ElectricBlockEntity.INPUTS, false);
			if (!moved && index < HOTBAR_START) {
				moved = this.moveItemStackTo(stack, HOTBAR_START, END, false);
			} else if (!moved) {
				moved = this.moveItemStackTo(stack, INVENTORY_START, HOTBAR_START, false);
			}
		}
		if (!moved) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY, before);
		} else {
			slot.setChanged();
		}
		slot.onTake(player, stack);
		return before;
	}

	@Override
	public boolean stillValid(final Player player) {
		return this.machine.stillValid(player);
	}

	/** One for each machine, because that's all a player's game is told about the block it opens. */
	private static MenuType<ElectricMenu> menu(final MachineKind kind) {
		return kind == MachineKind.WINDER ? ReticulaMenus.WINDER : ReticulaMenus.ASSEMBLER;
	}
}
