package usa.reticula.blocks.custom;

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
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.smelting.Casts;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.forging.ForgeMaterial;
import usa.reticula.items.custom.forging.ForgePartShape;
import usa.reticula.menus.ReticulaMenus;

/**
 * The tool bench, this mod's take on Tinkers' Construct's part builder: the pattern slot decides which shapes are on
 * offer ({@link #makes}), the player picks one from the button grid, then
 * <ul>
 *   <li>a blank sand cast in the pattern slot: it becomes the sand cast of that shape (the eight tool part shapes, the
 *       four armor shapes, ingot and nugget; armor casts can also be pressed from worn armor on a casting table)</li>
 * </ul>
 * The material slot is left over from the stone parts, which were cut in the progression rework; it takes nothing that
 * makes a result.
 * Built on {@code StonecutterMenu}: shape selection is a {@link DataSlot} set through {@link #clickMenuButton}, so no
 * custom networking is needed. Unlike the stonecutter the selection survives input changes, so a player can keep
 * feeding blank casts without re-picking the shape. Recipes are hardcoded for now (see {@link #findResult}).
 */
public class ToolBenchMenu extends AbstractContainerMenu {
	public static final int PATTERN_SLOT = 0;
	public static final int MATERIAL_SLOT = 1;
	public static final int RESULT_SLOT = 2;
	private static final int INV_SLOT_START = 3;
	private static final int INV_SLOT_END = 30;
	private static final int USE_ROW_SLOT_END = 39;

	private final ContainerLevelAccess access;
	private final DataSlot selectedShape = DataSlot.standalone();
	private final Slot patternSlot;
	private final Slot materialSlot;
	private final Slot resultSlot;
	private final ResultContainer resultContainer = new ResultContainer();
	private @Nullable Forging current;
	private long lastSoundTime;
	public final Container container = new SimpleContainer(2) {
		@Override
		public void setChanged() {
			super.setChanged();
			ToolBenchMenu.this.slotsChanged(this);
		}
	};

	public ToolBenchMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public ToolBenchMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
		super(ReticulaMenus.TOOL_BENCH, containerId);
		this.access = access;
		this.selectedShape.set(-1);
		this.patternSlot = this.addSlot(new Slot(this.container, PATTERN_SLOT, 20, 23, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return isPattern(stack);
			}
		});
		this.materialSlot = this.addSlot(new Slot(this.container, MATERIAL_SLOT, 20, 47, Slot.Section.INPUT));
		this.resultSlot = this.addSlot(new Slot(this.resultContainer, 0, 143, 33, Slot.Section.RESULT) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return false;
			}

			@Override
			public boolean mayPickup(final Player player) {
				return ToolBenchMenu.this.current != null;
			}

			@Override
			public void onTake(final Player player, final ItemStack carried) {
				ToolBenchMenu.this.consumeInputs(player, carried);
				super.onTake(player, carried);
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlot(this.selectedShape);
	}

	public static boolean isPattern(final ItemStack stack) {
		return Casts.isBlankCast(stack);
	}

	/** Whether {@code pattern} can become {@code shape}: blank casts take the tool parts, armor, ingot and nugget. */
	public static boolean makes(final ItemStack pattern, final ForgePartShape shape) {
		if (shape.ironCastOnly()) {
			return false;
		}
		return Casts.isBlankCast(pattern);
	}

	public int getSelectedShapeId() {
		return this.selectedShape.get();
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, ReticulaBlocks.TOOL_BENCH);
	}

	@Override
	public boolean clickMenuButton(final Player player, final int buttonId) {
		if (this.selectedShape.get() == buttonId || ForgePartShape.byId(buttonId) == null) {
			return false;
		}
		this.selectedShape.set(buttonId);
		this.setupResultSlot();
		return true;
	}

	@Override
	public void slotsChanged(final Container container) {
		super.slotsChanged(container);
		if (container == this.container) {
			this.setupResultSlot();
		}
	}

	private void setupResultSlot() {
		this.current = this.findResult();
		this.resultSlot.set(this.current == null ? ItemStack.EMPTY : this.current.result().copy());
		this.broadcastChanges();
	}

	private @Nullable Forging findResult() {
		final ForgePartShape shape = ForgePartShape.byId(this.selectedShape.get());
		final ItemStack pattern = this.patternSlot.getItem();
		if (shape == null || !makes(pattern, shape)) {
			return null;
		}

		return new Forging(Casts.imprint(pattern, shape), 0);
	}

	private void consumeInputs(final Player player, final ItemStack carried) {
		final Forging forging = this.current;
		if (forging == null) {
			return;
		}
		carried.onCraftedBy(player, carried.getCount());
		if (forging.materialCost() > 0) {
			this.materialSlot.remove(forging.materialCost());
		}
		this.patternSlot.remove(1);
		this.access.execute((level, pos) -> {
			final long gameTime = level.getGameTime();
			if (this.lastSoundTime != gameTime) {
				level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS);
				this.lastSoundTime = gameTime;
			}
		});
	}

	@Override
	public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
		return target.container != this.resultContainer && super.canTakeItemForPickAll(carried, target);
	}

	/** Copied from {@code StonecutterMenu.quickMoveStack}, with a second input slot. */
	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			if (slotIndex == RESULT_SLOT) {
				stack.getItem().onCraftedBy(stack, player);
				if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
					return ItemStack.EMPTY;
				}
				slot.onQuickCraft(stack, clicked);
			} else if (slotIndex == PATTERN_SLOT || slotIndex == MATERIAL_SLOT) {
				if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (isPattern(stack)) {
				if (!this.moveItemStackTo(stack, PATTERN_SLOT, PATTERN_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (ForgeMaterial.isBenchMaterial(stack)) {
				if (!this.moveItemStackTo(stack, MATERIAL_SLOT, MATERIAL_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex >= INV_SLOT_START && slotIndex < INV_SLOT_END) {
				if (!this.moveItemStackTo(stack, INV_SLOT_END, USE_ROW_SLOT_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (slotIndex >= INV_SLOT_END && slotIndex < USE_ROW_SLOT_END && !this.moveItemStackTo(stack, INV_SLOT_START, INV_SLOT_END, false)) {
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
		this.resultContainer.removeItemNoUpdate(0);
		this.access.execute((level, pos) -> this.clearContainer(player, this.container));
	}

	private record Forging(ItemStack result, int materialCost) {
	}
}
