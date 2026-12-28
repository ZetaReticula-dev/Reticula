package usa.reticula.blocks.custom.machine;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.ReticulaBlockEntities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.custom.motion.ShaftNets;
import usa.reticula.blocks.custom.pipes.FluidLine;
import usa.reticula.blocks.custom.pipes.StoredFluid;
import usa.reticula.blocks.custom.power.PowerNets;

/**
 * Runs the large machine around the controls. It asks for power, or for work from its shafts, and puts every kJ it gets into what it's making.
 * So a weak supply never stops a machine, it only makes it slower.
 */
public final class MachineBlockEntity extends BlockEntity {
	private static final int TICKS_BETWEEN_STEPS = 5;
	private static final double SECONDS_PER_STEP = TICKS_BETWEEN_STEPS / 20.0;
	private static final int TICKS_BETWEEN_CHECKS = 40;
	private static final int TICKS_BETWEEN_POURS = 20;
	private static final int TICKS_BETWEEN_SOUNDS = 20;
	/** Requests last a little longer than a step, so that there's no gap. */
	private static final int TICKS_ASKED = 2 * TICKS_BETWEEN_STEPS;
	/** Power only comes a moment after it was asked for, and nothing should flicker because of that. */
	private static final int STEPS_UNTIL_OFF = 5;
	/** Of each liquid it made and couldn't pour out yet. */
	private static final long MOST_FLUID = 4L * FluidConstants.BUCKET;
	private static final String MESSAGE = "message.reticula.machine.";
	private static final String PROGRESS = "progress";
	private static final String FLUIDS = "fluids";

	private @Nullable Structure structure;
	private @Nullable MachineRecipe making;
	/** In kJ, towards the next one. */
	private double progress;
	private final Map<Fluid, Long> fluids = new LinkedHashMap<>();
	private int ticks;
	private int idleSteps = STEPS_UNTIL_OFF;

	public MachineBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.MACHINE_CONTROLS, pos, state);
	}

	void tick(final ServerLevel level, final BlockPos pos, final BlockState state) {
		this.ticks++;
		if (this.ticks % TICKS_BETWEEN_CHECKS == 1) {
			this.check(level, pos, state);
		}
		final Structure machine = this.structure;
		if (machine == null || this.ticks % TICKS_BETWEEN_STEPS != 0 || !machine.isLoaded(level)) {
			return;
		}
		double energy = this.collect(level, machine);
		final MachineRecipe next = level.hasNeighborSignal(pos) || !machine.kind().canRun(level, pos) ? null : this.choose(level, machine);
		if (next != this.making) {
			// If it wasn't making anything, this is what was saved, and it goes on from there.
			if (this.making != null) {
				this.progress = 0.0;
			}
			this.making = next;
		}
		this.ask(level, machine, next == null ? 0.0 : machine.kilowatts());
		if (next != null) {
			if (energy > 0.0) {
				energy *= machine.kind().boosted(level, machine, SECONDS_PER_STEP);
			}
			this.progress += energy;
			if (this.progress >= next.energy()) {
				// Anything left over goes into the next one. With what a machine can use, there's never enough for two in one step.
				this.progress = Math.min(this.progress - next.energy(), next.energy());
				this.make(level, machine, next);
			}
			this.setChanged();
		}
		this.idleSteps = next != null && energy > 0.0 ? 0 : Math.min(this.idleSteps + 1, STEPS_UNTIL_OFF);
		final boolean works = this.idleSteps < STEPS_UNTIL_OFF;
		if (state.getValue(WorkingBlock.LIT) != works) {
			this.light(level, machine, works);
		}
		if (this.ticks % TICKS_BETWEEN_POURS == 0) {
			this.pour(level, machine);
		}
		if (works && this.ticks % TICKS_BETWEEN_SOUNDS == 0) {
			machine.kind().showWork(level, pos, machine);
		}
	}

	/** @return what's keeping it from being a machine, if it isn't one */
	private Component check(final ServerLevel level, final BlockPos pos, final BlockState state) {
		final Structure before = this.structure;
		if (before != null && !before.isLoaded(level)) {
			return Component.empty();
		}
		final Structure.Search search = Structure.find(level, pos, state.getValue(WorkingBlock.FACING));
		if (before != null && (search.structure() == null || !before.blocks().equals(search.structure().blocks()))) {
			this.light(level, before, false);
			this.idleSteps = STEPS_UNTIL_OFF;
		}
		this.structure = search.structure();
		return search.problem();
	}

	/** What it got since the last step, in kJ. */
	private double collect(final ServerLevel level, final Structure machine) {
		return switch (machine.kind().energy()) {
			case POWER -> machine.all(level, ReticulaBlocks.POWER_HATCH).stream().mapToDouble(PowerNets.of(level)::collect).sum();
			case SHAFT -> machine.all(level, ReticulaBlocks.SHAFT_BEARING).stream().mapToDouble(ShaftNets.of(level)::collect).sum();
			// It burns some of what it's given. That's already taken off what comes out.
			case HEAT -> machine.kilowatts() * SECONDS_PER_STEP;
		};
	}

	/** Several hatches share the load, and so do the cables that go to them. */
	private void ask(final ServerLevel level, final Structure machine, final double kilowatts) {
		switch (machine.kind().energy()) {
			case POWER -> {
				final List<BlockPos> hatches = machine.all(level, ReticulaBlocks.POWER_HATCH);
				hatches.forEach(hatch -> PowerNets.of(level).run(hatch, kilowatts / hatches.size(), TICKS_ASKED));
			}
			case SHAFT -> {
				final List<BlockPos> bearings = machine.all(level, ReticulaBlocks.SHAFT_BEARING);
				bearings.forEach(bearing -> ShaftNets.of(level).load(bearing, kilowatts / bearings.size(), TICKS_ASKED));
			}
			case HEAT -> {
			}
		}
	}

	/** The scrap hatch comes last, so that steel ends up at the bottom, where hoppers can get to it. */
	private static List<ItemHatchBlockEntity> hatches(final ServerLevel level, final Structure machine) {
		final List<ItemHatchBlockEntity> hatches = new ArrayList<>();
		for (final Block kind : new Block[]{ReticulaBlocks.ITEM_HATCH, ReticulaBlocks.SCRAP_HATCH}) {
			for (final BlockPos pos : machine.all(level, kind)) {
				if (level.getBlockEntity(pos) instanceof ItemHatchBlockEntity hatch) {
					hatches.add(hatch);
				}
			}
		}
		return hatches;
	}

	/** It goes on with what it's making for as long as it can. */
	private @Nullable MachineRecipe choose(final ServerLevel level, final Structure machine) {
		final List<ItemHatchBlockEntity> hatches = hatches(level, machine);
		if (this.making != null && this.making.isFor(machine.kind()) && this.canMake(hatches, machine, this.making)) {
			return this.making;
		}
		for (final MachineRecipe recipe : MachineRecipe.all(level, machine.kind())) {
			if (this.canMake(hatches, machine, recipe)) {
				return recipe;
			}
		}
		return null;
	}

	private boolean canMake(final List<ItemHatchBlockEntity> hatches, final Structure machine, final MachineRecipe recipe) {
		return isLargeEnough(machine, recipe) && hasInputs(hatches, recipe) && this.hasRoom(hatches, machine, recipe);
	}

	private static boolean isLargeEnough(final Structure machine, final MachineRecipe recipe) {
		return machine.size() >= recipe.minSize();
	}

	private static boolean hasInputs(final List<ItemHatchBlockEntity> hatches, final MachineRecipe recipe) {
		return recipe.inputs().stream().allMatch(input -> hatches.stream().mapToInt(hatch -> hatch.count(input.items())).sum() >= input.count());
	}

	/** One liquid with some room left is enough. A tower burns off the others, or a full tar tank would stop all the kerosene. */
	private boolean hasRoom(final List<ItemHatchBlockEntity> hatches, final Structure machine, final MachineRecipe recipe) {
		return (recipe.outputs().isEmpty() || store(hatches, recipe.outputs(), false))
				&& (recipe.fluids().isEmpty() || recipe.fluids().stream().anyMatch(fluid -> collects(machine, fluid)
						&& this.fluids.getOrDefault(fluid.fluid(), 0L) + fluid.droplets() <= MOST_FLUID));
	}

	private static boolean collects(final Structure machine, final MachineRecipe.FluidOutput fluid) {
		return !machine.kind().byFloor() || fluid.floor() <= machine.size();
	}

	/** Puts everything into the lower rows of the hatches, or nothing at all if it doesn't fit. @param really false to only try */
	private static boolean store(final List<ItemHatchBlockEntity> hatches, final List<MachineRecipe.Output> outputs, final boolean really) {
		final List<ItemStack[]> rows = hatches.stream().map(ItemHatchBlockEntity::outputs).toList();
		for (final MachineRecipe.Output output : outputs) {
			final ItemStack left = output.stack();
			// First onto what's there already, then into empty slots.
			for (final boolean empty : new boolean[]{false, true}) {
				for (final ItemStack[] row : rows) {
					for (int i = 0; i < row.length && !left.isEmpty(); i++) {
						if (empty && row[i].isEmpty()) {
							row[i] = left.split(left.getMaxStackSize());
						} else if (!empty && ItemStack.isSameItemSameComponents(row[i], left)) {
							final int moved = Math.min(left.getCount(), row[i].getMaxStackSize() - row[i].getCount());
							row[i].grow(moved);
							left.shrink(moved);
						}
					}
				}
			}
			if (!left.isEmpty()) {
				return false;
			}
		}
		if (really) {
			for (int i = 0; i < rows.size(); i++) {
				hatches.get(i).setOutputs(rows.get(i));
			}
		}
		return true;
	}

	private void make(final ServerLevel level, final Structure machine, final MachineRecipe recipe) {
		final List<ItemHatchBlockEntity> hatches = hatches(level, machine);
		for (final MachineRecipe.Input input : recipe.inputs()) {
			int left = input.count();
			for (final ItemHatchBlockEntity hatch : hatches) {
				left -= hatch.take(input.items(), left);
			}
		}
		if (!recipe.outputs().isEmpty()) {
			// There was room for all of it, so there is for part of it.
			store(hatches, recipe.outputs().stream().filter(output -> output.comes(level.getRandom())).toList(), true);
		}
		for (final MachineRecipe.FluidOutput fluid : recipe.fluids()) {
			if (collects(machine, fluid)) {
				this.fluids.merge(fluid.fluid(), fluid.droplets(), (before, more) -> Math.min(MOST_FLUID, before + more));
			}
		}
	}

	/** Into whatever tanks are piped to its outlets. Where it goes by floor, an outlet only has what collects on its own. */
	private void pour(final ServerLevel level, final Structure machine) {
		final Block outletBlock = machine.kind().outletBlock();
		if (outletBlock == null) {
			return;
		}
		final boolean byFloor = machine.kind().byFloor();
		final Map<Fluid, Integer> floors = byFloor ? this.floors(level, machine) : Map.of();
		machine.kind().poured(level, this.getBlockPos(), machine);
		for (final BlockPos outlet : machine.all(level, outletBlock)) {
			for (final Map.Entry<Fluid, Long> fluid : List.copyOf(this.fluids.entrySet())) {
				if (byFloor && floors.getOrDefault(fluid.getKey(), 0) != outlet.getY() - machine.bottom()) {
					continue;
				}
				final long before = this.fluids.get(fluid.getKey());
				final long poured = FluidLine.of(level, outlet, level::isLoaded).fill(level, FluidVariant.of(fluid.getKey()), before);
				if (poured == before) {
					this.fluids.remove(fluid.getKey());
				} else {
					this.fluids.put(fluid.getKey(), before - poured);
				}
				if (this.fluids.isEmpty()) {
					break;
				}
			}
		}
		this.setChanged();
	}

	/** Which floor each of its fluids collects on. */
	private Map<Fluid, Integer> floors(final ServerLevel level, final Structure machine) {
		final Map<Fluid, Integer> floors = new HashMap<>();
		MachineRecipe.all(level, machine.kind()).forEach(recipe -> recipe.fluids().forEach(fluid -> floors.put(fluid.fluid(), fluid.floor())));
		return floors;
	}

	/** Which floors have something on them that hasn't been poured out. */
	public Set<Integer> fullFloors(final ServerLevel level, final Structure machine) {
		final Map<Fluid, Integer> floors = this.floors(level, machine);
		return this.fluids.keySet().stream().map(fluid -> floors.getOrDefault(fluid, 0)).collect(Collectors.toSet());
	}

	/** Only when it starts or stops, because a flying ship is drawn again for each change. */
	private void light(final ServerLevel level, final Structure machine, final boolean on) {
		for (final BlockPos pos : machine.blocks()) {
			final BlockState state = level.getBlockState(pos);
			if (state.getBlock() instanceof WorkingBlock && state.getValue(WorkingBlock.LIT) != on) {
				level.setBlock(pos, state.setValue(WorkingBlock.LIT, on), Block.UPDATE_CLIENTS);
			}
		}
	}

	/** One line on what it is and does, or on what's keeping it. */
	Component status(final ServerLevel level, final BlockPos pos, final BlockState state) {
		final Component problem = this.check(level, pos, state);
		final Structure machine = this.structure;
		if (machine == null) {
			return problem;
		}
		if (level.hasNeighborSignal(pos)) {
			return text("stopped", machine);
		}
		if (!machine.kind().canRun(level, pos)) {
			return text(machine.kind().refusal(), machine);
		}
		if (this.making != null) {
			return this.idleSteps < STEPS_UNTIL_OFF
					? Component.translatable(MESSAGE + "working", machine.kind().title(), this.making.product(), (int) (100.0 * this.progress / this.making.energy()))
					: text(machine.kind().energy() == MachineKind.Energy.SHAFT ? "no_shaft" : "no_power", machine);
		}
		final List<ItemHatchBlockEntity> hatches = hatches(level, machine);
		for (final MachineRecipe recipe : MachineRecipe.all(level, machine.kind())) {
			if (hasInputs(hatches, recipe)) {
				return isLargeEnough(machine, recipe) ? text("full", machine) : Component.translatable(MESSAGE + "too_small", machine.kind().title(), recipe.product());
			}
		}
		return text(hatches.stream().anyMatch(ItemHatchBlockEntity::hasInput) ? "wrong_items" : "ready", machine);
	}

	private static Component text(final String name, final Structure machine) {
		return Component.translatable(MESSAGE + name, machine.kind().title());
	}

	/** For the tests. */
	@Nullable Structure structure() {
		return this.structure;
	}

	/** In droplets. */
	long stored(final Fluid fluid) {
		return this.fluids.getOrDefault(fluid, 0L);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.putDouble(PROGRESS, this.progress);
		output.store(FLUIDS, StoredFluid.CODEC.listOf(), this.fluids.entrySet().stream().map(fluid -> new StoredFluid(FluidVariant.of(fluid.getKey()), fluid.getValue())).toList());
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.progress = input.getDoubleOr(PROGRESS, 0.0);
		this.fluids.clear();
		input.read(FLUIDS, StoredFluid.CODEC.listOf()).orElse(List.of()).forEach(stored -> this.fluids.put(stored.fluid().getFluid(), Math.clamp(stored.amount(), 0L, MOST_FLUID)));
	}
}
