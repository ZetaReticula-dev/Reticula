package usa.reticula.blocks.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.network.chat.Component;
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
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.smelting.Molds;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.forging.AssemblyTool;
import usa.reticula.items.custom.forging.ForgePartShape;
import usa.reticula.menus.ReticulaMenus;

/**
 * The tool bench, this mod's take on Tinkers' Construct's part builder and tinker station in one. It has
 * a tab for each ({@link Page}). <b>Molds:</b> pick a shape ({@link ForgePartShape}) and a clay ball becomes its clay mold,
 * or a fireclay brick its fireclay mold if a part of that shape lies next to it to copy. The part isn't used up ({@link Molds#shaped}).
 * <b>Tools:</b> pick a tool ({@link AssemblyTool}), its part slots appear, and the parts become that tool
 * ({@link AssemblyTool#assemble}), using up one of each.
 *
 * <p>The three input slots are shared by every tool: slot {@code i} is the tool's {@code i}-th part and is only active
 * while the tool has one. Their positions here are only a fallback, since {@code ToolBenchScreen} stacks the
 * widgets of the ones in use ({@link #inputY}). Picking another tool hands back any part that doesn't fit its new slot, so
 * a slot is never left hidden with something in it. Built on the stonecutter's menu: the tab and choice are one
 * {@link DataSlot} holding the button id last clicked, set through {@link #clickMenuButton}, so no custom networking is needed.
 */
public class ToolBenchMenu extends AbstractContainerMenu {
	/** The bench's tabs, in order. */
	public enum Page {
		TOOLS,
		MOLDS
	}

	/** Button ids: a tool is its own id, a mold is this plus its shape's. */
	public static final int MOLD_BUTTON = 32;
	/** The stonecutter's input slot; more than one input stack up centred on it ({@link #inputY}). */
	public static final int INPUT_X = 20;
	public static final int INPUT_Y = 33;
	/** The molds page's slots: the clay or fireclay brick, and the part a fireclay mold copies. */
	private static final int BLANK = 0;
	private static final int PATTERN = 1;
	public static final int INPUT_SLOTS = 3;
	public static final int RESULT_SLOT = INPUT_SLOTS;
	public static final int RESULT_X = 143;
	public static final int RESULT_Y = 33;
	private static final int INV_SLOT_START = RESULT_SLOT + 1;
	private static final int INV_SLOT_END = INV_SLOT_START + 27;
	private static final int USE_ROW_SLOT_END = INV_SLOT_END + 9;

	private final ContainerLevelAccess access;
	private final DataSlot selected = DataSlot.standalone();
	private final Slot resultSlot;
	private final ResultContainer resultContainer = new ResultContainer();
	private long lastSoundTime;
	public final Container container = new SimpleContainer(INPUT_SLOTS) {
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
		this.selected.set(AssemblyTool.PICKAXE.id());
		for (int i = 0; i < INPUT_SLOTS; i++) {
			final int index = i;
			this.addSlot(new Slot(this.container, i, INPUT_X, INPUT_Y + (i - 1) * 18, Slot.Section.INPUT) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					final Input input = ToolBenchMenu.this.input(index);
					return input != null && input.accepts().test(stack);
				}

				@Override
				public boolean isActive() {
					return ToolBenchMenu.this.input(index) != null || this.hasItem();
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
				return this.hasItem();
			}

			@Override
			public void onTake(final Player player, final ItemStack carried) {
				ToolBenchMenu.this.consumeInputs(player, carried);
				super.onTake(player, carried);
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlot(this.selected);
	}

	public Page page() {
		return this.selectedMold() != null ? Page.MOLDS : Page.TOOLS;
	}

	public @Nullable AssemblyTool selectedTool() {
		return AssemblyTool.byId(this.selected.get());
	}

	public @Nullable ForgePartShape selectedMold() {
		return moldOf(this.selected.get());
	}

	private static @Nullable ForgePartShape moldOf(final int buttonId) {
		return ForgePartShape.byId(buttonId - MOLD_BUTTON);
	}

	/** Where the {@code index}-th slot sits on the screen for the current choice. */
	public int inputY(final int index) {
		final AssemblyTool tool = this.selectedTool();
		final int slots = tool == null ? 2 : tool.parts().size();
		return INPUT_Y - 9 * (slots - 1) + 18 * index;
	}

	/**
	 * What the {@code index}-th slot is for right now, or null if it's unused. A mold's pattern slot goes away while there
	 * is clay in the first one, which doesn't need it, unless a part is still lying in it.
	 */
	public @Nullable Input input(final int index) {
		final ForgePartShape mold = this.selectedMold();
		if (mold != null) {
			return switch (index) {
				case BLANK -> blankFor(mold);
				case PATTERN -> Molds.isClay(this.container.getItem(BLANK)) && this.container.getItem(PATTERN).isEmpty() ? null
						: new Input(stack -> Molds.patternShape(stack) == mold, List.of(mold.icon()),
								Component.translatable("container.reticula.tool_bench.pattern", mold.displayName()));
				default -> null;
			};
		}
		final AssemblyTool tool = this.selectedTool();
		if (tool == null || index >= tool.parts().size()) {
			return null;
		}
		final AssemblyTool.Part part = tool.parts().get(index);
		return new Input(part::accepts, List.of(part.ghost()), part.displayName());
	}

	private static Input blankFor(final ForgePartShape mold) {
		final ItemStack fireclay = new ItemStack(ReticulaItems.FIRECLAY_BRICK);
		return mold.noClayMold()
				? new Input(Molds::isFireclay, List.of(fireclay), fireclay.getHoverName())
				: new Input(stack -> Molds.isClay(stack) || Molds.isFireclay(stack), List.of(new ItemStack(Items.CLAY_BALL), fireclay),
						Component.translatable("container.reticula.tool_bench.blank"));
	}

	/** One slot in use: what it takes, the faded items shown in turn while it's empty, and its name. */
	public record Input(Predicate<ItemStack> accepts, List<ItemStack> ghosts, Component name) {
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, ReticulaBlocks.TOOL_BENCH);
	}

	@Override
	public boolean clickMenuButton(final Player player, final int buttonId) {
		if (this.selected.get() == buttonId || AssemblyTool.byId(buttonId) == null && moldOf(buttonId) == null) {
			return false;
		}
		this.selected.set(buttonId);
		// Only the server hands parts back; the client hears about it through the normal slot sync.
		if (player instanceof final ServerPlayer serverPlayer) {
			for (int i = 0; i < INPUT_SLOTS; i++) {
				final ItemStack stack = this.container.getItem(i);
				final Input input = this.input(i);
				if (!stack.isEmpty() && (input == null || !input.accepts().test(stack))) {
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
		final ForgePartShape mold = this.selectedMold();
		final AssemblyTool tool = this.selectedTool();
		final ItemStack result;
		if (mold != null) {
			result = Molds.shaped(this.container.getItem(BLANK), this.container.getItem(PATTERN), mold);
		} else {
			result = tool == null ? ItemStack.EMPTY : tool.assemble(this.inputs()).orElse(ItemStack.EMPTY);
		}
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
		carried.onCraftedBy(player, carried.getCount());
		final boolean mold = this.selectedMold() != null;
		for (int i = 0; i < INPUT_SLOTS; i++) {
			// A mold only uses up its clay or brick: the part it copied stays.
			if (mold ? i == BLANK : this.input(i) != null) {
				this.container.removeItem(i, 1);
			}
		}
		this.access.execute((level, pos) -> {
			final long gameTime = level.getGameTime();
			if (this.lastSoundTime != gameTime) {
				level.playSound(null, pos, mold ? SoundEvents.UI_STONECUTTER_TAKE_RESULT : SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS);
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
