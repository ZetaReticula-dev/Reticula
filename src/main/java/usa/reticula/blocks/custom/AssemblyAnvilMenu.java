package usa.reticula.blocks.custom;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerPlayer;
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

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.items.custom.forging.AssemblyTool;
import usa.reticula.menus.ReticulaMenus;

/**
 * The assembly anvil, this mod's take on Tinkers' Construct's tinker station: the player picks a tool from the button
 * grid ({@link AssemblyTool}), its part slots appear, and the parts become that tool (see {@link AssemblyTool#assemble}).
 * Taking the result uses up one of each part.
 *
 * <p>The three input slots are shared by every tool: slot {@code i} is the tool's {@code i}-th part and is only active
 * while the tool has one. Their positions here are only a fallback, since {@code AssemblyAnvilScreen} moves each slot's
 * widget to where the selected tool puts it. Picking another tool hands back any part that doesn't fit its new slot, so
 * a slot is never left hidden with something in it. Built on {@link ToolBenchMenu} (itself the stonecutter's menu):
 * the tool choice is a {@link DataSlot} set through {@link #clickMenuButton}, so no custom networking is needed.
 */
public class AssemblyAnvilMenu extends AbstractContainerMenu {
	public static final int INPUT_SLOTS = 3;
	public static final int RESULT_SLOT = INPUT_SLOTS;
	public static final int RESULT_X = 146;
	public static final int RESULT_Y = 35;
	private static final int INV_SLOT_START = RESULT_SLOT + 1;
	private static final int INV_SLOT_END = INV_SLOT_START + 27;
	private static final int USE_ROW_SLOT_END = INV_SLOT_END + 9;

	private final ContainerLevelAccess access;
	private final DataSlot selectedTool = DataSlot.standalone();
	private final Slot resultSlot;
	private final ResultContainer resultContainer = new ResultContainer();
	private @Nullable AssemblyTool current;
	private long lastSoundTime;
	public final Container container = new SimpleContainer(INPUT_SLOTS) {
		@Override
		public void setChanged() {
			super.setChanged();
			AssemblyAnvilMenu.this.slotsChanged(this);
		}
	};

	public AssemblyAnvilMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public AssemblyAnvilMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
		super(ReticulaMenus.ASSEMBLY_ANVIL, containerId);
		this.access = access;
		this.selectedTool.set(AssemblyTool.PICKAXE.id());
		final List<AssemblyTool.Part> fallback = AssemblyTool.SWORD.parts();
		for (int i = 0; i < INPUT_SLOTS; i++) {
			final int index = i;
			this.addSlot(new Slot(this.container, i, fallback.get(i).x(), fallback.get(i).y(), Slot.Section.INPUT) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					final AssemblyTool.Part part = AssemblyAnvilMenu.this.part(index);
					return part != null && part.accepts(stack);
				}

				@Override
				public boolean isActive() {
					return AssemblyAnvilMenu.this.part(index) != null || this.hasItem();
				}
			});
		}
		this.resultSlot = this.addSlot(new Slot(this.resultContainer, 0, RESULT_X, RESULT_Y, Slot.Section.RESULT) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return false;
			}

			@Override
			public boolean mayPickup(final Player player) {
				return AssemblyAnvilMenu.this.current != null;
			}

			@Override
			public void onTake(final Player player, final ItemStack carried) {
				AssemblyAnvilMenu.this.consumeInputs(player, carried);
				super.onTake(player, carried);
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlot(this.selectedTool);
	}

	public @Nullable AssemblyTool selectedTool() {
		return AssemblyTool.byId(this.selectedTool.get());
	}

	/** The selected tool's {@code index}-th part, or null if it has no such part. */
	public AssemblyTool.@Nullable Part part(final int index) {
		final AssemblyTool tool = this.selectedTool();
		return tool == null || index >= tool.parts().size() ? null : tool.parts().get(index);
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, ReticulaBlocks.ASSEMBLY_ANVIL);
	}

	@Override
	public boolean clickMenuButton(final Player player, final int buttonId) {
		if (this.selectedTool.get() == buttonId || AssemblyTool.byId(buttonId) == null) {
			return false;
		}
		this.selectedTool.set(buttonId);
		// Only the server hands parts back; the client hears about it through the normal slot sync.
		if (player instanceof final ServerPlayer serverPlayer) {
			for (int i = 0; i < INPUT_SLOTS; i++) {
				final ItemStack stack = this.container.getItem(i);
				final AssemblyTool.Part part = this.part(i);
				if (!stack.isEmpty() && (part == null || !part.accepts(stack))) {
					this.container.removeItemNoUpdate(i);
					serverPlayer.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
				}
			}
		}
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
		final AssemblyTool tool = this.selectedTool();
		final ItemStack result = tool == null ? ItemStack.EMPTY : tool.assemble(this.inputs()).orElse(ItemStack.EMPTY);
		this.current = result.isEmpty() ? null : tool;
		this.resultSlot.set(result);
		this.broadcastChanges();
	}

	private List<ItemStack> inputs() {
		final List<ItemStack> inputs = new ArrayList<>(INPUT_SLOTS);
		for (int i = 0; i < INPUT_SLOTS; i++) {
			inputs.add(this.container.getItem(i));
		}
		return inputs;
	}

	private void consumeInputs(final Player player, final ItemStack carried) {
		final AssemblyTool tool = this.current;
		if (tool == null) {
			return;
		}
		carried.onCraftedBy(player, carried.getCount());
		for (int i = 0; i < tool.parts().size(); i++) {
			this.container.removeItem(i, 1);
		}
		this.access.execute((level, pos) -> {
			final long gameTime = level.getGameTime();
			if (this.lastSoundTime != gameTime) {
				level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.5F, level.getRandom().nextFloat() * 0.1F + 0.9F);
				this.lastSoundTime = gameTime;
			}
		});
	}

	@Override
	public boolean canTakeItemForPickAll(final ItemStack carried, final Slot target) {
		return target.container != this.resultContainer && super.canTakeItemForPickAll(carried, target);
	}

	/** Copied from {@code StonecutterMenu.quickMoveStack}, with three input slots that each take what their part allows. */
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
			} else if (slotIndex < INPUT_SLOTS) {
				if (!this.moveItemStackTo(stack, INV_SLOT_START, USE_ROW_SLOT_END, false)) {
					return ItemStack.EMPTY;
				}
			} else if (this.moveItemStackTo(stack, 0, INPUT_SLOTS, false)) {
				// Went into the part slot that takes it (moveItemStackTo checks each slot's mayPlace).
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
}
