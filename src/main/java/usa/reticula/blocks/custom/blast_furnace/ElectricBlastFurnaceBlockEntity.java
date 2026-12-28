package usa.reticula.blocks.custom.blast_furnace;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.recipes.ReticulaRecipes;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

/**
 * Runs an electric blast furnace. Every second it re-checks its {@link ElectricBlastFurnaceStructure}; while that is
 * complete it takes a recipe's ingredients out of the input hatches all at once, spends the recipe's power every tick from
 * the energy hatches, and puts the result in the output hatches. A run keeps its progress whenever it has to wait: for
 * power, for room in the output hatches, or for a broken structure to be repaired. The items of a run in progress exist
 * only here, so breaking the controller loses them.
 */
public class ElectricBlastFurnaceBlockEntity extends BlockEntity implements MenuProvider {
	private static final int SCAN_INTERVAL = 20;
	private static final int SEARCH_INTERVAL = 10;
	/** Ticks without work before the front goes dark, so a short power supply doesn't make it flicker every tick. */
	private static final int LIT_LINGER = 20;

	/** What the screen says a complete furnace is doing. */
	public enum Status {
		IDLE, WORKING, NO_POWER, OUTPUT_FULL, TOO_COLD
	}

	/** 0 while the structure is complete, otherwise 1 + the {@link ElectricBlastFurnaceStructure.Problem}'s ordinal. */
	public static final int DATA_PROBLEM = 0;
	public static final int DATA_PROBLEM_SPOT = 1;
	public static final int DATA_STATUS = 2;
	public static final int DATA_TEMPERATURE = 3;
	/** 0-100. */
	public static final int DATA_PROGRESS = 4;
	/** In tenths of a kW, because only whole numbers go to the screen. */
	public static final int DATA_USAGE = 5;
	/** In kJ, like everything stored. */
	public static final int DATA_ENERGY = 6;
	public static final int DATA_ENERGY_CAPACITY = 7;
	/** Its place in {@link FurnaceTier#all}. */
	public static final int DATA_TIER = 8;
	public static final int DATA_SIZE = 9;
	private static final double TICKS_PER_SECOND = 20.0;

	private final FurnaceTier tier;
	private ElectricBlastFurnaceStructure.@Nullable Scan scan;
	private Status status = Status.IDLE;
	/** The run in progress; empty when there is none. */
	private ItemStack result = ItemStack.EMPTY;
	private int progress;
	private int time;
	private double kilowatts;
	private int scanCooldown;
	private int searchCooldown;
	private int litTicks;
	/** Whether its blocks were last made to look joined up. Null when that isn't known, as after loading. */
	private @Nullable Boolean joined;

	private final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(final int index) {
			final ElectricBlastFurnaceBlockEntity be = ElectricBlastFurnaceBlockEntity.this;
			final ElectricBlastFurnaceStructure structure = be.structure();
			return switch (index) {
				case DATA_PROBLEM -> be.scan == null || be.scan.problem() == null ? 0 : 1 + be.scan.problem().ordinal();
				case DATA_PROBLEM_SPOT -> be.scan == null ? 0 : be.scan.spot();
				case DATA_STATUS -> be.status.ordinal();
				case DATA_TEMPERATURE -> structure == null ? 0 : structure.temperature();
				case DATA_PROGRESS -> be.time <= 0 ? 0 : (int) (100L * be.progress / be.time);
				case DATA_USAGE -> (int) Math.round(be.kilowatts * 10.0);
				case DATA_ENERGY -> (int) be.storedPower();
				case DATA_ENERGY_CAPACITY -> (int) (be.energyHatches().size() * EnergyHatchBlockEntity.CAPACITY);
				case DATA_TIER -> FurnaceTier.all().indexOf(be.tier);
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

	public ElectricBlastFurnaceBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.ELECTRIC_BLAST_FURNACE, pos, state);
		this.tier = FurnaceTier.of(state.getBlock());
	}

	public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final ElectricBlastFurnaceBlockEntity be) {
		final boolean scanned = --be.scanCooldown <= 0;
		if (scanned) {
			be.scanCooldown = SCAN_INTERVAL;
			be.scan = ElectricBlastFurnaceStructure.scan(level, be.tier, pos, state.getValue(ElectricBlastFurnaceBlock.FACING));
		}
		final ElectricBlastFurnaceStructure structure = be.structure();
		if (structure == null) {
			be.status = Status.IDLE;
		} else {
			if (be.result.isEmpty() && --be.searchCooldown <= 0) {
				be.searchCooldown = SEARCH_INTERVAL;
				be.status = be.startRecipe(level, structure);
			}
			if (!be.result.isEmpty()) {
				be.status = be.work(level, structure);
			}
		}

		be.litTicks = be.status == Status.WORKING && structure != null ? LIT_LINGER : Math.max(0, be.litTicks - 1);
		final boolean lit = be.litTicks > 0;
		final boolean changed = state.getValue(ElectricBlastFurnaceBlock.LIT) != lit;
		if (changed) {
			level.setBlock(pos, state.setValue(ElectricBlastFurnaceBlock.LIT, lit), 3);
		}
		if (scanned || changed) {
			be.updateLook(level, pos, state.getValue(ElectricBlastFurnaceBlock.FACING), lit, changed);
		}
	}

	/** Also after every check, because casing and coils may have been replaced since the last one. */
	private void updateLook(final Level level, final BlockPos pos, final Direction facing, final boolean lit, final boolean litChanged) {
		if (this.structure() != null) {
			FurnaceLook.join(level, this.tier, pos, facing, lit, litChanged || !Boolean.TRUE.equals(this.joined));
			this.joined = true;
		} else if (this.scan != null && this.scan.problem() == ElectricBlastFurnaceStructure.Problem.UNLOADED) {
			// It may still be whole, so it keeps its look until all of it can be seen.
			this.joined = null;
		} else if (!Boolean.FALSE.equals(this.joined)) {
			FurnaceLook.separate(level, this.tier, pos, facing);
			this.joined = false;
		}
	}

	private @Nullable ElectricBlastFurnaceStructure structure() {
		return this.scan == null ? null : this.scan.structure();
	}

	/** Takes the ingredients of the first recipe the input hatches hold and the coils are hot enough for. */
	private Status startRecipe(final Level level, final ElectricBlastFurnaceStructure structure) {
		final List<FurnaceHatchBlockEntity> hatches = itemHatches(level, structure.inputs());
		final List<ItemStack> stacks = new ArrayList<>();
		for (final FurnaceHatchBlockEntity hatch : hatches) {
			stacks.addAll(hatch.stacks());
		}
		final ElectricBlastingRecipe.Input input = new ElectricBlastingRecipe.Input(stacks);
		final List<ElectricBlastingRecipe> matches = level.recipeAccess().getSynchronizedRecipes()
				.getAllMatches(ReticulaRecipes.ELECTRIC_BLASTING, input, level).map(RecipeHolder::value).toList();
		for (final ElectricBlastingRecipe recipe : matches) {
			if (recipe.temperature() <= structure.temperature()) {
				this.result = recipe.assemble(input);
				this.time = recipe.time();
				this.kilowatts = recipe.kilowatts();
				this.progress = 0;
				recipe.consume(input);
				hatches.forEach(BlockEntity::setChanged);
				this.setChanged();
				return Status.WORKING;
			}
		}
		return matches.isEmpty() ? Status.IDLE : Status.TOO_COLD;
	}

	private Status work(final Level level, final ElectricBlastFurnaceStructure structure) {
		if (this.progress < this.time) {
			if (!this.usePower()) {
				return Status.NO_POWER;
			}
			this.progress++;
			this.setChanged();
		}
		if (this.progress >= this.time) {
			if (!this.outputResult(level, structure)) {
				return Status.OUTPUT_FULL;
			}
			this.progress = 0;
			this.time = 0;
			this.kilowatts = 0.0;
			this.searchCooldown = 0;
			this.setChanged();
		}
		return Status.WORKING;
	}

	/** Spends one tick's power, or none at all if the energy hatches don't hold enough together. */
	private boolean usePower() {
		double left = this.kilowatts / TICKS_PER_SECOND;
		if (this.storedPower() < left) {
			return false;
		}
		for (final EnergyHatchBlockEntity hatch : this.energyHatches()) {
			left -= hatch.take(left);
		}
		return true;
	}

	/** Puts the whole result into the output hatches, or nothing if it doesn't all fit. */
	private boolean outputResult(final Level level, final ElectricBlastFurnaceStructure structure) {
		final List<FurnaceHatchBlockEntity> hatches = itemHatches(level, structure.outputs());
		int room = 0;
		for (final FurnaceHatchBlockEntity hatch : hatches) {
			room += hatch.roomFor(this.result);
		}
		if (room < this.result.getCount()) {
			return false;
		}
		for (final FurnaceHatchBlockEntity hatch : hatches) {
			if (!this.result.isEmpty()) {
				hatch.insert(this.result);
			}
		}
		this.result = ItemStack.EMPTY;
		return true;
	}

	private static List<FurnaceHatchBlockEntity> itemHatches(final Level level, final List<BlockPos> positions) {
		final List<FurnaceHatchBlockEntity> hatches = new ArrayList<>();
		for (final BlockPos pos : positions) {
			if (level.getBlockEntity(pos) instanceof final FurnaceHatchBlockEntity hatch) {
				hatches.add(hatch);
			}
		}
		return hatches;
	}

	private double storedPower() {
		double stored = 0.0;
		for (final EnergyHatchBlockEntity hatch : this.energyHatches()) {
			stored += hatch.power();
		}
		return stored;
	}

	private List<EnergyHatchBlockEntity> energyHatches() {
		final ElectricBlastFurnaceStructure structure = this.structure();
		final List<EnergyHatchBlockEntity> hatches = new ArrayList<>();
		if (structure != null && this.level != null) {
			for (final BlockPos pos : structure.energyHatches()) {
				if (this.level.getBlockEntity(pos) instanceof final EnergyHatchBlockEntity hatch) {
					hatches.add(hatch);
				}
			}
		}
		return hatches;
	}

	@Override
	public Component getDisplayName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Player player) {
		return new ElectricBlastFurnaceMenu(containerId, ContainerLevelAccess.create(player.level(), this.worldPosition), this.dataAccess);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.result = input.read("Result", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.progress = input.getIntOr("Progress", 0);
		this.time = input.getIntOr("Time", 0);
		// Furnaces from when they were in Espresso Flavored counted in EU a tick, and 256 EU are a kJ.
		this.kilowatts = input.getDoubleOr("Kilowatts", input.getIntOr("EnergyPerTick", 0) * TICKS_PER_SECOND / EnergyHatchBlockEntity.OLD_ENERGY);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.result.isEmpty()) {
			output.store("Result", ItemStack.CODEC, this.result);
			output.putInt("Progress", this.progress);
			output.putInt("Time", this.time);
			output.putDouble("Kilowatts", this.kilowatts);
		}
	}
}
