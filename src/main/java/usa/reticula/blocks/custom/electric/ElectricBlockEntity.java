package usa.reticula.blocks.custom.electric;

import usa.reticula.sounds.ReticulaSounds;
import usa.reticula.blocks.ReticulaBlockEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.machine.MachineRecipe;
import usa.reticula.blocks.custom.machine.WorkingBlock;
import usa.reticula.blocks.custom.power.PowerNets;

/**
 * Makes the one thing it was told to, over and over, with every kJ its cable gives. Little power only makes it slower.
 * Each input of the recipe has a slot of its own, so a hopper can never fill it up with the wrong things.
 */
public final class ElectricBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
	/** The most different things a recipe can take. */
	public static final int INPUTS = 6;
	public static final int OUTPUTS = 2;
	static final int SLOTS = INPUTS + OUTPUTS;
	private static final int[] INPUT_SLOTS = IntStream.range(0, INPUTS).toArray();
	private static final int[] OUTPUT_SLOTS = IntStream.range(INPUTS, SLOTS).toArray();

	private static final int TICKS_BETWEEN_STEPS = 5;
	private static final double SECONDS_PER_STEP = TICKS_BETWEEN_STEPS / 20.0;
	/** Requests last a little longer than a step, so that there's no gap. */
	private static final int TICKS_ASKED = 2 * TICKS_BETWEEN_STEPS;
	/** Its window stays lit this long after the last bit of work, so that a weak supply doesn't make it flicker. */
	private static final int LIT_STEPS = 4;

	/** How long its moving parts take to get back to where they were. */
	private static final int TICKS_PER_ROUND = 40;
	/** When in a round the arm is down, or the guide at one of its ends. */
	private static final int SOUND_AT = TICKS_PER_ROUND / 2;

	/** What it's doing, or what keeps it from it. */
	public enum Status {
		NOTHING_CHOSEN, MISSING, FULL, NO_POWER, WORKING
	}

	// What goes to the screen.
	/** In {@link MachineRecipe#choices}, or -1. */
	static final int DATA_CHOSEN = 0;
	/** In thousandths. */
	static final int DATA_PROGRESS = 1;
	/** In tenths of a kW, because only whole numbers go to the screen. */
	static final int DATA_POWER = 2;
	static final int DATA_STATUS = 3;
	static final int DATA_SIZE = 4;

	private final MachineKind kind;
	private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	private @Nullable ResourceKey<MachineRecipe> chosen;
	/** In kJ. */
	private double progress;
	/** In kW. */
	private double power;
	private Status status = Status.NOTHING_CHOSEN;
	private boolean asked;
	private int litSteps;
	private int ticks;

	private final ContainerData data = new ContainerData() {
		@Override
		public int get(final int index) {
			final ElectricBlockEntity machine = ElectricBlockEntity.this;
			final MachineRecipe recipe = machine.recipe();
			return switch (index) {
				case DATA_CHOSEN -> machine.chosenIndex();
				case DATA_PROGRESS -> recipe == null ? 0 : (int) (1000.0 * Math.min(1.0, machine.progress / recipe.energy()));
				case DATA_POWER -> (int) Math.round(10.0 * machine.power);
				case DATA_STATUS -> machine.status.ordinal();
				default -> 0;
			};
		}

		@Override
		public void set(final int index, final int value) {
		}

		@Override
		public int getCount() {
			return DATA_SIZE;
		}
	};

	public ElectricBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.ELECTRIC, pos, state);
		this.kind = ((ElectricBlock) state.getBlock()).kind();
	}

	public Status status() {
		return this.status;
	}

	/** What it was told to make, or null if that was nothing yet, or something a data pack has taken away since. */
	@Nullable MachineRecipe recipe() {
		if (this.chosen == null || this.level == null) {
			return null;
		}
		final MachineRecipe recipe = this.level.registryAccess().lookupOrThrow(MachineRecipe.REGISTRY).get(this.chosen).map(Holder.Reference::value).orElse(null);
		return recipe != null && recipe.isFor(this.kind) ? recipe : null;
	}

	private int chosenIndex() {
		if (this.chosen != null && this.level != null) {
			final List<Holder.Reference<MachineRecipe>> choices = MachineRecipe.choices(this.level, this.kind);
			for (int i = 0; i < choices.size(); i++) {
				if (choices.get(i).key() == this.chosen) {
					return i;
				}
			}
		}
		return -1;
	}

	/**
	 * Tells it what to make. Work on something else is lost, but no items: they were only going to be used up at the end.
	 *
	 * @param player who gets back what the new recipe has no use for
	 */
	void choose(final ResourceKey<MachineRecipe> recipe, final Player player) {
		if (recipe == this.chosen) {
			return;
		}
		final List<ItemStack> before = new ArrayList<>();
		for (final int slot : INPUT_SLOTS) {
			before.add(ContainerHelper.takeItem(this.items, slot));
		}
		this.chosen = recipe;
		this.progress = 0.0;
		for (final ItemStack stack : before) {
			for (int slot = 0; slot < INPUTS && !stack.isEmpty(); slot++) {
				if (this.items.get(slot).isEmpty() && this.canPlaceItem(slot, stack)) {
					this.items.set(slot, stack.split(stack.getMaxStackSize()));
				}
			}
			if (!stack.isEmpty()) {
				player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
			}
		}
		this.setChanged();
	}

	void tick(final ServerLevel level, final BlockPos pos, final BlockState state) {
		if (++this.ticks % TICKS_BETWEEN_STEPS == 0) {
			this.step(level, pos, state);
		}
		if (this.litSteps > 0 && Math.floorMod(level.getGameTime() + late(pos), TICKS_PER_ROUND) == SOUND_AT) {
			level.playSound(null, pos, this.kind == MachineKind.WINDER ? ReticulaSounds.ELECTRIC_WINDER : ReticulaSounds.ELECTRIC_ASSEMBLER, SoundSource.BLOCKS, 0.4F, 0.95F + 0.1F * level.getRandom().nextFloat());
		}
	}

	private void step(final ServerLevel level, final BlockPos pos, final BlockState state) {
		final PowerNets nets = PowerNets.of(level);
		final double energy = nets.collect(pos);
		final MachineRecipe recipe = this.recipe();
		final Status now = this.look(recipe);
		final boolean ready = now == Status.WORKING;
		nets.run(pos, ready ? this.kind.kilowatts(1) : 0.0, TICKS_ASKED);
		if (ready && energy > 0.0) {
			this.progress += energy;
			if (this.progress >= recipe.energy()) {
				// Anything left over goes into the next one.
				this.progress = Math.min(this.progress - recipe.energy(), recipe.energy());
				this.finish(level, recipe);
			}
			this.setChanged();
		}
		this.power = ready ? energy / SECONDS_PER_STEP : 0.0;
		// What it asks for only comes a step later, so the first one says nothing.
		this.status = ready && energy <= 0.0 && this.asked ? Status.NO_POWER : now;
		this.asked = ready;
		this.litSteps = ready && energy > 0.0 ? LIT_STEPS : Math.max(0, this.litSteps - 1);
		if (state.getValue(WorkingBlock.LIT) != this.litSteps > 0) {
			level.setBlock(pos, state.setValue(WorkingBlock.LIT, this.litSteps > 0), Block.UPDATE_CLIENTS);
		}
	}

	/** So that a row of machines doesn't move in step. */
	private static int late(final BlockPos pos) {
		return Math.floorMod(pos.hashCode(), TICKS_PER_ROUND);
	}

	/**
	 * How far its parts are through their round, from 0 to 1. It only goes by the game time, so players needn't be told anything, and the sound
	 * comes at the right moment.
	 */
	public float round(final float partialTicks) {
		return this.level == null ? 0.0F : (Math.floorMod(this.level.getGameTime() + late(this.worldPosition), TICKS_PER_ROUND) + partialTicks) / TICKS_PER_ROUND;
	}

	public MachineKind kind() {
		return this.kind;
	}

	private Status look(final @Nullable MachineRecipe recipe) {
		if (recipe == null) {
			return Status.NOTHING_CHOSEN;
		}
		for (int slot = 0; slot < recipe.inputs().size(); slot++) {
			final ItemStack there = this.items.get(slot);
			if (there.getCount() < recipe.inputs().get(slot).count() || !this.canPlaceItem(slot, there)) {
				return Status.MISSING;
			}
		}
		return this.store(recipe.outputs(), false) ? Status.WORKING : Status.FULL;
	}

	private void finish(final ServerLevel level, final MachineRecipe recipe) {
		// There was room for all of it, so there is for part of it.
		this.store(recipe.outputs().stream().filter(output -> output.comes(level.getRandom())).toList(), true);
		for (int slot = 0; slot < recipe.inputs().size(); slot++) {
			this.items.get(slot).shrink(recipe.inputs().get(slot).count());
		}
	}

	/** Puts everything where there's room, or nothing at all if it doesn't fit. @param really false to only try */
	private boolean store(final List<MachineRecipe.Output> outputs, final boolean really) {
		final List<ItemStack> slots = new ArrayList<>(this.items.stream().map(ItemStack::copy).toList());
		for (final MachineRecipe.Output output : outputs) {
			final ItemStack left = output.stack();
			for (final boolean empty : new boolean[]{false, true}) {
				for (final int slot : OUTPUT_SLOTS) {
					final ItemStack there = slots.get(slot);
					if (empty && there.isEmpty()) {
						slots.set(slot, left.split(left.getMaxStackSize()));
					} else if (!empty && ItemStack.isSameItemSameComponents(there, left)) {
						final int moved = Math.min(left.getCount(), there.getMaxStackSize() - there.getCount());
						there.grow(moved);
						left.shrink(moved);
					}
				}
			}
			if (!left.isEmpty()) {
				return false;
			}
		}
		if (really) {
			for (final int slot : OUTPUT_SLOTS) {
				this.items.set(slot, slots.get(slot));
			}
		}
		return true;
	}

	@Override
	public Component getDisplayName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	public AbstractContainerMenu createMenu(final int id, final Inventory inventory, final Player player) {
		return new ElectricMenu(this.kind, id, inventory, this, this.data);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putDouble("progress", this.progress);
		if (this.chosen != null) {
			output.store("recipe", Identifier.CODEC, this.chosen.identifier());
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items.clear();
		ContainerHelper.loadAllItems(input, this.items);
		this.progress = Math.max(0.0, input.getDoubleOr("progress", 0.0));
		this.chosen = input.read("recipe", Identifier.CODEC).map(id -> ResourceKey.create(MachineRecipe.REGISTRY, id)).orElse(null);
	}

	// For hoppers: in from above and from the sides, out from below.

	@Override
	public int[] getSlotsForFace(final Direction side) {
		return side == Direction.DOWN ? OUTPUT_SLOTS : INPUT_SLOTS;
	}

	@Override
	public boolean canPlaceItem(final int slot, final ItemStack stack) {
		final MachineRecipe recipe = this.recipe();
		return recipe != null && slot < recipe.inputs().size() && stack.is(recipe.inputs().get(slot).items());
	}

	@Override
	public boolean canPlaceItemThroughFace(final int slot, final ItemStack stack, final @Nullable Direction side) {
		return side != Direction.DOWN && this.canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(final int slot, final ItemStack stack, final Direction side) {
		return slot >= INPUTS && side == Direction.DOWN;
	}

	@Override
	public int getContainerSize() {
		return SLOTS;
	}

	@Override
	public boolean isEmpty() {
		return this.items.stream().allMatch(ItemStack::isEmpty);
	}

	@Override
	public ItemStack getItem(final int slot) {
		return this.items.get(slot);
	}

	@Override
	public ItemStack removeItem(final int slot, final int count) {
		final ItemStack removed = ContainerHelper.removeItem(this.items, slot, count);
		if (!removed.isEmpty()) {
			this.setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(final int slot) {
		return ContainerHelper.takeItem(this.items, slot);
	}

	@Override
	public void setItem(final int slot, final ItemStack stack) {
		this.items.set(slot, stack);
		this.setChanged();
	}

	@Override
	public boolean stillValid(final Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		this.items.clear();
		this.setChanged();
	}
}
