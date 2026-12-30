package usa.reticula.blocks.custom.smelting;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * One menu class for every smelter. Each tier has its own {@link MenuType} so the client knows the container size without
 * extra opening data. A bloomery lays out like a furnace: a row of three melt slots above a fuel slot, then the molten
 * tank and the list of metals in it. Tiers 2 and 3 have one bigger screen: from the left, a lava bucket slot over the lava
 * gauge over the slot its empty bucket goes to, the melt slots (one per interior block, see
 * {@link SmelterControlBlockEntity}) four to a row with a scroll bar, the molten tank and the metal list; the player inventory is below. How many melt slots
 * are in use arrives through the menu data; the screen places and hides those slots' widgets as the grid scrolls, so
 * their own {@link Slot#x}/{@link Slot#y} are unused. Clicking a molten metal in the screen sends its index as a menu
 * button, which moves that metal to the bottom so drains pour it first.
 */
public class SmelterMenu extends AbstractContainerMenu {
	public static final int FURNACE_SCREEN_WIDTH = 176;
	public static final int FURNACE_SCREEN_HEIGHT = 168;
	public static final int FURNACE_SLOTS_X = 8;
	public static final int FURNACE_SLOTS_Y = 17;
	public static final int FURNACE_FUEL_X = 26;
	public static final int FURNACE_FUEL_Y = 55;
	public static final int FURNACE_INVENTORY_X = 8;
	public static final int FURNACE_INVENTORY_Y = 86;
	/** Tank tiers' screen: as wide as vanilla's beacon, and tall enough for six rows of melt slots above the inventory. */
	public static final int TANK_SCREEN_WIDTH = 230;
	public static final int TANK_SCREEN_HEIGHT = 220;
	public static final int BUCKET_X = 8;
	public static final int BUCKET_INPUT_Y = 17;
	public static final int BUCKET_OUTPUT_Y = 107;
	public static final int TANK_INVENTORY_X = (TANK_SCREEN_WIDTH - 9 * 18) / 2 + 1;
	public static final int TANK_INVENTORY_Y = TANK_SCREEN_HEIGHT - 82;

	private final Container container;
	private final ContainerData data;
	private final SmelterTier tier;

	public SmelterMenu(final int containerId, final Inventory inventory, final SmelterTier tier) {
		this(tier.menuType(), containerId, inventory, new SimpleContainer(tier.containerSize()),
				new SimpleContainerData(SmelterControlBlockEntity.dataSize(tier)), tier);
	}

	/** {@code container} is the control block entity on the server, a stand-in on the client. */
	public SmelterMenu(final MenuType<SmelterMenu> type, final int containerId, final Inventory inventory, final Container container, final ContainerData data,
			final SmelterTier tier) {
		super(type, containerId);
		checkContainerSize(container, tier.containerSize());
		checkContainerDataCount(data, SmelterControlBlockEntity.dataSize(tier));
		this.container = container;
		this.data = data;
		this.tier = tier;
		container.startOpen(inventory.player);

		for (int slot = 0; slot < tier.maxMeltSlots(); slot++) {
			final int slotIndex = slot;
			final int x = tier.usesFuelTanks() ? 0 : FURNACE_SLOTS_X + slot * 18;
			final int y = tier.usesFuelTanks() ? 0 : FURNACE_SLOTS_Y;
			this.addSlot(new Slot(container, slot, x, y, Slot.Section.INPUT) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					return slotIndex < SmelterMenu.this.slotCount() && SmelterControlBlockEntity.accepts(inventory.player.level(), tier, slotIndex, stack);
				}

				@Override
				public int getMaxStackSize(final ItemStack stack) {
					return SmelterControlBlockEntity.slotLimit(inventory.player.level(), tier, stack);
				}

				/** Unused slots are hidden, unless an item was left in one when the smelter shrank: that one shows so it can be taken out. */
				@Override
				public boolean isActive() {
					return !tier.usesFuelTanks() || slotIndex < SmelterMenu.this.slotCount() || this.hasItem();
				}
			});
		}
		if (tier.usesFuelTanks()) {
			this.addSlot(new Slot(container, tier.bucketInputSlot(), BUCKET_X, BUCKET_INPUT_Y, Slot.Section.FUEL) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					return stack.is(Items.LAVA_BUCKET);
				}
			});
			this.addSlot(new Slot(container, tier.bucketOutputSlot(), BUCKET_X, BUCKET_OUTPUT_Y, Slot.Section.RESULT) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					return false;
				}
			});
			this.addStandardInventorySlots(inventory, TANK_INVENTORY_X, TANK_INVENTORY_Y);
		} else {
			this.addSlot(new Slot(container, tier.fuelSlot(), FURNACE_FUEL_X, FURNACE_FUEL_Y, Slot.Section.FUEL) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					return SmelterControlBlockEntity.isFuel(inventory.player.level(), stack);
				}
			});
			this.addStandardInventorySlots(inventory, FURNACE_INVENTORY_X, FURNACE_INVENTORY_Y);
		}
		this.addDataSlots(data);
	}

	public SmelterTier tier() {
		return this.tier;
	}

	public int capacity() {
		return SmelterControlBlockEntity.join(this.data.get(SmelterControlBlockEntity.DATA_CAPACITY), this.data.get(SmelterControlBlockEntity.DATA_CAPACITY + 1));
	}

	/** Lava left in mB, or for a bloomery the ticks its heater still burns. */
	public int fuel() {
		return SmelterControlBlockEntity.join(this.data.get(SmelterControlBlockEntity.DATA_FUEL), this.data.get(SmelterControlBlockEntity.DATA_FUEL + 1));
	}

	/** Lava the fuel tanks hold when full, or for a bloomery how many ticks the fuel now burning lasts in all. */
	public int fuelCapacity() {
		return SmelterControlBlockEntity.join(this.data.get(SmelterControlBlockEntity.DATA_FUEL_CAPACITY),
				this.data.get(SmelterControlBlockEntity.DATA_FUEL_CAPACITY + 1));
	}

	public boolean isStructureValid() {
		return this.capacity() > 0;
	}

	/** Melt slots in use: a bloomery's three, otherwise the smelter's interior volume. */
	public int slotCount() {
		return Math.clamp(this.data.get(SmelterControlBlockEntity.DATA_SLOT_COUNT), 0, this.tier.maxMeltSlots());
	}

	/** Interior blocks across the control block's face; 0 while the structure is incomplete. */
	public int interiorAcross() {
		return this.data.get(SmelterControlBlockEntity.DATA_INTERIOR_ACROSS);
	}

	/** Interior blocks from front to back; 0 while the structure is incomplete. */
	public int interiorDepth() {
		return this.data.get(SmelterControlBlockEntity.DATA_INTERIOR_DEPTH);
	}

	/** Interior layers; 0 while the structure is incomplete. */
	public int interiorHeight() {
		return this.data.get(SmelterControlBlockEntity.DATA_INTERIOR_HEIGHT);
	}

	public boolean isLit() {
		return this.data.get(SmelterControlBlockEntity.DATA_LIT) != 0;
	}

	public int amount(final MoltenMetal metal) {
		final int base = SmelterControlBlockEntity.DATA_METALS + metal.index() * SmelterControlBlockEntity.DATA_PER_METAL;
		return SmelterControlBlockEntity.join(this.data.get(base), this.data.get(base + 1));
	}

	/** Pour order, 0 = bottom; negative when absent. Arrives sign-extended from a short, which keeps -1 as -1. */
	public int order(final MoltenMetal metal) {
		return (short) this.data.get(SmelterControlBlockEntity.DATA_METALS + metal.index() * SmelterControlBlockEntity.DATA_PER_METAL + 2);
	}

	/** 0 while idle, 1-{@value SmelterControlBlockEntity#PROGRESS_STEPS} as the slot melts, or the {@code STATUS_*} it is stalled on. */
	public int progressStep(final int slot) {
		final int packed = this.data.get(SmelterControlBlockEntity.DATA_PROGRESS + slot / SmelterControlBlockEntity.PROGRESS_SLOTS_PER_VALUE);
		return packed >>> slot % SmelterControlBlockEntity.PROGRESS_SLOTS_PER_VALUE * 4 & 0xF;
	}

	@Override
	public boolean clickMenuButton(final Player player, final int buttonId) {
		final MoltenMetal metal = MoltenMetal.byIndex(buttonId);
		if (metal == null) {
			return false;
		}
		if (this.container instanceof final SmelterControlBlockEntity controlBlock) {
			controlBlock.moveToBottom(metal);
		}
		return true;
	}

	@Override
	public boolean stillValid(final Player player) {
		return this.container.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			final int machineSlots = this.tier.containerSize();
			if (slotIndex < machineSlots) {
				if (!this.moveItemStackTo(stack, machineSlots, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, machineSlots, false)) {
				return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return clicked;
	}

	@Override
	public void removed(final Player player) {
		super.removed(player);
		this.container.stopOpen(player);
	}
}
