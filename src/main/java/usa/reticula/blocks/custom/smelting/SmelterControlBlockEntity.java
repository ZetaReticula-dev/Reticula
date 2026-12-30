package usa.reticula.blocks.custom.smelting;

import java.util.Arrays;
import java.util.Objects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * The smelter's brain, in its control block. Every second it re-scans its {@link SmelterStructure}; while the
 * structure is valid, each melt slot melts its item into {@link #tank} (stalling if the metal is too hot for this
 * tier, the tank is full, or there's no fuel). Fuel is lava pulled 10 mB at a time from the structure's fuel tanks,
 * each pull burning for 20 active ticks (a bucket lasts 100 seconds of melting). A bloomery has no fuel tanks: its
 * {@link SmelterHeaterBlockEntity}, under the control block, burns furnace fuel like a vanilla furnace (lit when
 * there's something to melt, then burning down regardless), and its slot is shown here as the fuel slot. Metals that form an {@link Alloy} mix by themselves as soon
 * as all of them are in the tank. Tiers 2 and up make steel: a carburizer ({@link #STEEL_CARBURIZERS}, coal or charcoal) in a melt slot isn't melted
 * but dissolved into the molten iron already in the tank, turning an ingot's worth of it into steel ({@link #carburize}). Steel
 * has no melting recipe of its own from iron for that reason: the carbon has to come from somewhere.
 *
 * <p>The {@link #tank} is the only record of the molten contents. {@code SmelterRenderer} draws them as per-metal layers
 * filling the interior, and the interior is filled up to the same surface with invisible {@link SmelterMoltenMetalBlock}s
 * so anything inside burns and is slowed like in lava; those blocks hold no metal and come and go with the tank. The
 * tank is saved with the block entity and is left alone when the structure breaks - nothing is drawn or placed while
 * the smelter is incomplete, and a rebuilt smelter shows the same amounts again - but breaking the control block itself
 * loses it.
 *
 * <p>Items are a normal {@link BaseContainerBlockEntity} container so hoppers and {@code Containers.dropContents} work
 * with no extra code. A melt slot holds one item ({@link #slotLimit}) and only takes one while empty, so a hopper can't
 * stack a second item onto it. A bloomery has three melt slots and holds at most two blocks of metal. Tiers with fuel
 * tanks work like Tinkers' Construct's smeltery: one melt slot per interior block - the container is sized for the
 * tier's biggest interior, and only the first {@link #slotCount} slots (the interior volume at the last complete scan,
 * kept while the structure is broken) take items and melt; items left past that after the smelter shrinks stay put and
 * can still be taken out - plus a lava bucket slot whose bucket is poured into a fuel tank with room for it, the empty
 * bucket going to the slot after it. Molten contents, fuel and progress reach the menu through {@link #dataAccess}; the
 * interior bounds and tank reach the client renderer through the block entity update packet, which is why they are
 * kept apart from the server-only {@link #structure}.
 */
public class SmelterControlBlockEntity extends BaseContainerBlockEntity {
	private static final int SCAN_INTERVAL = 20;
	private static final int SYNC_INTERVAL = 10;
	private static final int FUEL_PER_PULL = 10;
	private static final int TICKS_PER_PULL = 20;
	private static final int LAYERS_PER_BLOCK = 16;
	/** mB of molten iron one carburizer turns into steel: an ingot per piece of coal. */
	public static final int CARBURIZE_AMOUNT = MoltenMetal.INGOT;

	public static final TagKey<Item> STEEL_CARBURIZERS = TagKey.create(Registries.ITEM, Reticula.id("steel_carburizers"));

	// ContainerData layout. Packets carry each value as a short, so ints are split into two 16-bit halves. Capacity is 0
	// while the structure is incomplete.
	public static final int DATA_CAPACITY = 0;
	public static final int DATA_FUEL = 2;
	public static final int DATA_FUEL_CAPACITY = 4;
	public static final int DATA_METALS = 6;
	public static final int DATA_PER_METAL = 3;
	/** Enough for every metal of ours and other mods'. A fixed number, because they may still be adding some when this class loads. */
	private static final int MOST_METALS = 64;
	public static final int DATA_SLOT_COUNT = DATA_METALS + MOST_METALS * DATA_PER_METAL;
	/** The interior as seen from the control block (across its face, front to back, layers), 0 while incomplete; then whether it is lit. */
	public static final int DATA_INTERIOR_ACROSS = DATA_SLOT_COUNT + 1;
	public static final int DATA_INTERIOR_DEPTH = DATA_SLOT_COUNT + 2;
	public static final int DATA_INTERIOR_HEIGHT = DATA_SLOT_COUNT + 3;
	public static final int DATA_LIT = DATA_SLOT_COUNT + 4;
	public static final int DATA_PROGRESS = DATA_SLOT_COUNT + 5;
	/**
	 * Each melt slot's state is synced in 4 bits, four slots to a 16-bit value, so a cinder smelter's 441 slots cost 111
	 * values rather than 441 and a value is only resent when one of its slots changes: 0 idle, 1-{@value #PROGRESS_STEPS}
	 * melting, or one of the stall states below.
	 */
	public static final int PROGRESS_SLOTS_PER_VALUE = 4;
	public static final int PROGRESS_STEPS = 12;
	/** The tank is too full for this item's metal. */
	public static final int STATUS_NO_SPACE = 13;
	/** No fuel, or the metal is too hot for this tier. */
	public static final int STATUS_NO_HEAT = 14;
	/** Nothing melts this item. */
	public static final int STATUS_UNMELTABLE = 15;

	public static int dataSize(final SmelterTier tier) {
		return DATA_PROGRESS + (tier.maxMeltSlots() + PROGRESS_SLOTS_PER_VALUE - 1) / PROGRESS_SLOTS_PER_VALUE;
	}

	private final SmelterTier tier;
	private NonNullList<ItemStack> items;
	private final int[] progress;
	private final int[] meltTime;
	/** Per melt slot: 0, or the {@code STATUS_*} it is stalled on as of the last tick. */
	private final int[] status;
	/** A tank tier's melt slots in use: the interior volume at the last complete scan. See {@link #activeSlots}. */
	private int slotCount;
	private final MoltenTank tank = new MoltenTank();
	private @Nullable SmelterStructure structure;
	private @Nullable BlockPos interiorMin;
	private @Nullable BlockPos interiorMax;
	private int fuelTicks;
	/** Set while the block is being broken, so dropping its contents doesn't also drop (and duplicate) the heater's fuel. */
	private boolean dropping;
	/** mB of lava left in the fuel tanks, as of the last scan. */
	private int displayedFuel;
	/** mB of lava the fuel tanks hold when full, as of the last scan. */
	private int fuelCapacity;
	private int scanCooldown;
	/** Layers of {@link SmelterMoltenMetalBlock} last placed, or -1 to recheck every block (after loading or a rescan). */
	private int placedSurface = -1;
	private int syncCooldown;
	private boolean needsSync;

	private final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(final int index) {
			final SmelterControlBlockEntity be = SmelterControlBlockEntity.this;
			if (index < DATA_FUEL) {
				return half(be.capacity(), index - DATA_CAPACITY);
			}
			if (index < DATA_FUEL_CAPACITY) {
				return half(be.displayedFuel(), index - DATA_FUEL);
			}
			if (index < DATA_METALS) {
				return half(be.displayedFuelCapacity(), index - DATA_FUEL_CAPACITY);
			}
			if (index < DATA_SLOT_COUNT) {
				final MoltenMetal metal = MoltenMetal.byIndex((index - DATA_METALS) / DATA_PER_METAL);
				final int part = (index - DATA_METALS) % DATA_PER_METAL;
				if (metal == null) {
					return part == 2 ? -1 : 0;
				}
				return part == 2 ? be.tank.indexOf(metal) : half(be.tank.amountOf(metal), part);
			}
			if (index == DATA_SLOT_COUNT) {
				return be.activeSlots();
			}
			if (index < DATA_PROGRESS) {
				return be.interiorData(index);
			}
			final int first = (index - DATA_PROGRESS) * PROGRESS_SLOTS_PER_VALUE;
			int packed = 0;
			for (int i = 0; i < PROGRESS_SLOTS_PER_VALUE && first + i < be.progress.length; i++) {
				packed |= be.progressStep(first + i) << i * 4;
			}
			return packed;
		}

		@Override
		public void set(final int index, final int value) {
		}

		@Override
		public int getCount() {
			return dataSize(SmelterControlBlockEntity.this.tier);
		}
	};

	public SmelterControlBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.SMELTER_CONTROL_BLOCK, pos, state);
		this.tier = state.getBlock() instanceof final SmelterControlBlock block ? block.tier() : SmelterTier.BRICK;
		this.items = NonNullList.withSize(this.tier.containerSize(), ItemStack.EMPTY);
		this.progress = new int[this.tier.maxMeltSlots()];
		this.meltTime = new int[this.tier.maxMeltSlots()];
		this.status = new int[this.tier.maxMeltSlots()];
	}

	/** 0 while idle, 1-{@value #PROGRESS_STEPS} as the slot melts, or the {@code STATUS_*} the slot is stalled on. */
	private int progressStep(final int slot) {
		if (this.status[slot] != 0) {
			return this.status[slot];
		}
		return this.meltTime[slot] <= 0 ? 0 : 1 + Math.min(PROGRESS_STEPS - 1, this.progress[slot] * (PROGRESS_STEPS - 1) / this.meltTime[slot]);
	}

	private static int half(final int value, final int which) {
		return which == 0 ? value & 0xFFFF : value >>> 16;
	}

	/** Reassembles a value split by {@link #half}; client-side the halves arrive sign-extended from shorts. */
	public static int join(final int low, final int high) {
		return (high & 0xFFFF) << 16 | (low & 0xFFFF);
	}

	public SmelterTier tier() {
		return this.tier;
	}

	public MoltenTank tank() {
		return this.tank;
	}

	public @Nullable SmelterStructure structure() {
		return this.structure;
	}

	public @Nullable BlockPos interiorMin() {
		return this.interiorMin;
	}

	public @Nullable BlockPos interiorMax() {
		return this.interiorMax;
	}

	/** A bloomery's heater: the block entity under the control block, if it is a heater of this tier. */
	public @Nullable SmelterHeaterBlockEntity heater() {
		if (this.level == null || this.tier.usesFuelTanks() || this.dropping) {
			return null;
		}
		final BlockPos below = this.worldPosition.below();
		return this.level.getBlockState(below).getBlock() instanceof final SmelterHeaterBlock block && block.tier() == this.tier
				&& this.level.getBlockEntity(below) instanceof final SmelterHeaterBlockEntity heater ? heater : null;
	}

	/** Lava left in the fuel tanks in mB, or for a bloomery ticks of burn left in its heater. */
	private int displayedFuel() {
		if (this.tier.usesFuelTanks()) {
			return this.displayedFuel;
		}
		final SmelterHeaterBlockEntity heater = this.heater();
		return heater == null ? 0 : heater.litTime();
	}

	/** What {@link #displayedFuel} was when full: the tanks' capacity, or for a bloomery how long the fuel now burning lasts in all. */
	private int displayedFuelCapacity() {
		if (this.tier.usesFuelTanks()) {
			return this.fuelCapacity;
		}
		final SmelterHeaterBlockEntity heater = this.heater();
		return heater == null ? 0 : heater.litDuration();
	}

	public int capacity() {
		if (this.structure == null) {
			return 0;
		}
		// The guidebook's bloomery has a one-block interior (810 mB), but a bloomery is documented as holding 2 blocks, so it
		// doesn't scale with its interior; tank tiers still do.
		return this.tier.usesFuelTanks() ? this.structure.capacity() : this.tier.maxCapacity();
	}

	/** {@link #DATA_INTERIOR_ACROSS} to {@link #DATA_LIT}, for the screen's vat and flame. */
	private int interiorData(final int index) {
		final SmelterStructure current = this.structure;
		final BlockState state = this.getBlockState();
		if (index == DATA_LIT) {
			return state.hasProperty(SmelterControlBlock.LIT) && state.getValue(SmelterControlBlock.LIT) ? 1 : 0;
		}
		if (current == null) {
			return 0;
		}
		final int sizeX = current.interiorMax().getX() - current.interiorMin().getX() + 1;
		final int sizeZ = current.interiorMax().getZ() - current.interiorMin().getZ() + 1;
		final boolean facesAlongZ = state.hasProperty(SmelterControlBlock.FACING) && state.getValue(SmelterControlBlock.FACING).getAxis() == Direction.Axis.Z;
		if (index == DATA_INTERIOR_ACROSS) {
			return facesAlongZ ? sizeX : sizeZ;
		}
		if (index == DATA_INTERIOR_DEPTH) {
			return facesAlongZ ? sizeZ : sizeX;
		}
		return current.interiorMax().getY() - current.interiorMin().getY() + 1;
	}

	/** Melt slots that take items and melt: always all three of a bloomery's, otherwise one per interior block. */
	public int activeSlots() {
		return this.tier.usesFuelTanks() ? this.slotCount : this.tier.maxMeltSlots();
	}

	public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final SmelterControlBlockEntity be) {
		if (--be.scanCooldown <= 0) {
			be.scanCooldown = SCAN_INTERVAL;
			be.rescan(level, pos, state);
		}

		boolean active = false;
		if (be.structure != null) {
			be.alloy();
			active = be.meltItems(level);
			if (be.tier.usesFuelTanks()) {
				be.emptyLavaBucket(level);
			}
			be.updateMoltenBlocks(level);
		}
		final boolean lit;
		if (be.tier.usesFuelTanks()) {
			// Melting this tick means fuel was burning (or was just pulled), so it is lit. Checking fuelTicks after the
			// decrement instead blinked the block (and the screen's flame) off for one tick every time a pull ran out.
			if (active && be.fuelTicks > 0) {
				be.fuelTicks--;
			}
			lit = active;
		} else {
			// The heater burns its fuel down on its own, like a furnace, so the bloomery is lit for as long as it is.
			final SmelterHeaterBlockEntity heater = be.heater();
			lit = heater != null && heater.isLit();
		}
		if (state.getValue(SmelterControlBlock.LIT) != lit) {
			level.setBlock(pos, state.setValue(SmelterControlBlock.LIT, lit), 3);
		}

		if (be.needsSync && --be.syncCooldown <= 0) {
			be.syncCooldown = SYNC_INTERVAL;
			be.needsSync = false;
			be.setChanged();
			level.sendBlockUpdated(pos, state, state, 3);
		}
	}

	private void rescan(final Level level, final BlockPos pos, final BlockState state) {
		final SmelterStructure scanned = SmelterStructure.scan(level, pos, state.getValue(SmelterControlBlock.FACING), this.tier);
		final BlockPos newMin = scanned == null ? null : scanned.interiorMin();
		final BlockPos newMax = scanned == null ? null : scanned.interiorMax();
		if (!Objects.equals(newMin, this.interiorMin) || !Objects.equals(newMax, this.interiorMax)) {
			// Clear the old box; updateMoltenBlocks refills the new one this tick.
			if (this.interiorMin != null && this.interiorMax != null) {
				fillMoltenBlocks(level, this.interiorMin, this.interiorMax, 0);
			}
			this.placedSurface = -1;
			this.markForSync();
		}
		this.structure = scanned;
		if (scanned == null) {
			Arrays.fill(this.status, 0);
		} else {
			final int count = Math.min(scanned.interiorVolume(), this.tier.maxMeltSlots());
			if (count != this.slotCount) {
				this.slotCount = count;
				this.setChanged();
			}
		}
		this.interiorMin = newMin;
		this.interiorMax = newMax;

		int fuel = 0;
		int fuelCapacity = 0;
		if (scanned != null) {
			for (final BlockPos tankPos : scanned.tanks()) {
				if (level.getBlockEntity(tankPos) instanceof final SmelterTankBlockEntity tankEntity) {
					fuel += tankEntity.lava();
					fuelCapacity += SmelterTankBlockEntity.CAPACITY;
				}
			}
		}
		this.displayedFuel = fuel;
		this.fuelCapacity = fuelCapacity;
	}

	/**
	 * Keeps the interior's {@link SmelterMoltenMetalBlock}s level with the tank: the metal's surface, rounded up to the
	 * next pixel so even a nugget's worth covers the floor. Only blocks whose layer count changes are set, which in
	 * practice is the top block of each column.
	 */
	private void updateMoltenBlocks(final Level level) {
		final BlockPos min = this.interiorMin;
		final BlockPos max = this.interiorMax;
		if (min == null || max == null) {
			return;
		}
		final int area = (max.getX() - min.getX() + 1) * (max.getZ() - min.getZ() + 1);
		final int maxLayers = (max.getY() - min.getY() + 1) * LAYERS_PER_BLOCK;
		final int total = this.tank.total();
		final int surface = total <= 0 ? 0 : (int) Math.min(maxLayers,
				Mth.ceil(total * (double) LAYERS_PER_BLOCK * heightScale(max.getY() - min.getY() + 1) / (area * MoltenMetal.BLOCK)));
		if (surface != this.placedSurface) {
			this.placedSurface = surface;
			fillMoltenBlocks(level, min, max, surface);
		}
	}

	/**
	 * How much the metal's height is squashed so a completely full interior tops out where a lava source's surface does
	 * (8/9 of a block in vanilla's {@code FluidRenderer}) rather than at the ceiling. Both {@code SmelterRenderer} and the
	 * hazard blocks use it, so what burns you matches what you see.
	 */
	public static float heightScale(final int interiorHeight) {
		return (interiorHeight - 1.0F / 9.0F) / interiorHeight;
	}

	/** Sets every interior block to {@code surface} layers' worth of molten blocks, leaving anything that isn't air or ours. */
	private static void fillMoltenBlocks(final Level level, final BlockPos min, final BlockPos max, final int surface) {
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int y = min.getY(); y <= max.getY(); y++) {
			final int layers = Math.clamp(surface - (y - min.getY()) * LAYERS_PER_BLOCK, 0, LAYERS_PER_BLOCK);
			final BlockState wanted = layers > 0
					? ReticulaBlocks.SMELTER_MOLTEN_METAL.defaultBlockState().setValue(SmelterMoltenMetalBlock.LAYERS, layers)
					: Blocks.AIR.defaultBlockState();
			for (int x = min.getX(); x <= max.getX(); x++) {
				for (int z = min.getZ(); z <= max.getZ(); z++) {
					final BlockState current = level.getBlockState(pos.set(x, y, z));
					if (current != wanted && (current.isAir() || current.is(ReticulaBlocks.SMELTER_MOLTEN_METAL))) {
						level.setBlock(pos, wanted, Block.UPDATE_ALL);
					}
				}
			}
		}
	}

	/** Takes the molten blocks with the control block; the tank (and so the metal) is lost with it. The heater keeps its fuel. */
	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		this.dropping = true;
		super.preRemoveSideEffects(pos, state);
		if (this.level != null && this.interiorMin != null && this.interiorMax != null) {
			fillMoltenBlocks(this.level, this.interiorMin, this.interiorMax, 0);
		}
	}

	private boolean meltItems(final Level level) {
		boolean active = false;
		for (int slot = 0; slot < this.progress.length; slot++) {
			final ItemStack stack = this.items.get(slot);
			this.status[slot] = 0;
			if (slot >= this.activeSlots()) {
				this.progress[slot] = 0;
				this.meltTime[slot] = 0;
				continue;
			}
			final MeltingRecipe melting = MeltingRecipes.find(level, stack);
			if (melting == null && carburizes(this.tier, stack)) {
				active |= this.carburize(level, slot);
				continue;
			}
			if (melting == null || !this.tier.canMelt(melting.metal())) {
				this.progress[slot] = 0;
				this.meltTime[slot] = 0;
				if (!stack.isEmpty()) {
					this.status[slot] = melting == null ? STATUS_UNMELTABLE : STATUS_NO_HEAT;
				}
				continue;
			}
			final int amount = MeltingRecipes.yield(melting, this.tier);
			if (this.tank.total() + amount > this.capacity()) {
				this.status[slot] = STATUS_NO_SPACE;
				continue;
			}
			if (!this.burning(level)) {
				this.status[slot] = STATUS_NO_HEAT;
				continue;
			}

			active = true;
			this.meltTime[slot] = MeltingRecipes.meltTime(melting, this.tier);
			if (++this.progress[slot] >= this.meltTime[slot]) {
				this.tank.add(melting.metal(), amount);
				this.items.set(slot, ItemStack.EMPTY);
				this.progress[slot] = 0;
				this.meltTime[slot] = 0;
				this.markForSync();
			}
		}
		return active;
	}

	/**
	 * One tick of a carburizer in {@code slot}: like melting an ingot of steel (same time, same heat check), except that it
	 * needs an ingot's worth of molten iron in the tank and turns that into steel instead of adding metal, so the tank never
	 * gets fuller. Without the iron it stalls as unmeltable and keeps no progress.
	 */
	private boolean carburize(final Level level, final int slot) {
		if (this.tank.amountOf(MoltenMetal.IRON) < CARBURIZE_AMOUNT) {
			this.progress[slot] = 0;
			this.meltTime[slot] = 0;
			this.status[slot] = STATUS_UNMELTABLE;
			return false;
		}
		if (!this.burning(level)) {
			this.status[slot] = STATUS_NO_HEAT;
			return false;
		}
		this.meltTime[slot] = Math.max(1, Math.round(MeltingRecipe.defaultTime(MoltenMetal.STEEL, CARBURIZE_AMOUNT) / this.tier.speed(MoltenMetal.STEEL)));
		if (++this.progress[slot] >= this.meltTime[slot]) {
			this.tank.remove(MoltenMetal.IRON, CARBURIZE_AMOUNT);
			this.tank.add(MoltenMetal.STEEL, CARBURIZE_AMOUNT);
			this.items.set(slot, ItemStack.EMPTY);
			this.progress[slot] = 0;
			this.meltTime[slot] = 0;
			this.markForSync();
		}
		return true;
	}

	/** Whether {@code stack} makes steel in this tier's melt slots: a carburizer, in a smelter hot enough to melt steel (fireclay and up). */
	public static boolean carburizes(final SmelterTier tier, final ItemStack stack) {
		return tier.usesFuelTanks() && tier.canMelt(MoltenMetal.STEEL) && stack.is(STEEL_CARBURIZERS);
	}

	/** Whether there is heat to melt with, lighting the heater's next fuel or pulling lava if the fire is out. */
	private boolean burning(final Level level) {
		if (!this.tier.usesFuelTanks()) {
			final SmelterHeaterBlockEntity heater = this.heater();
			return heater != null && level instanceof final ServerLevel serverLevel && heater.ignite(serverLevel);
		}
		return this.fuelTicks > 0 || this.pullFuel(level);
	}

	private boolean pullFuel(final Level level) {
		final SmelterStructure current = this.structure;
		if (current == null) {
			return false;
		}
		for (final BlockPos tankPos : current.tanks()) {
			if (level.getBlockEntity(tankPos) instanceof final SmelterTankBlockEntity tankEntity && tankEntity.drainLava(FUEL_PER_PULL)) {
				this.fuelTicks += TICKS_PER_PULL;
				this.displayedFuel = Math.max(0, this.displayedFuel - FUEL_PER_PULL);
				return true;
			}
		}
		return false;
	}

	/**
	 * Pours the lava bucket slot's bucket into the first fuel tank with a bucket's worth of room, like right-clicking the
	 * tank with it, once the empty bucket has somewhere to go.
	 */
	private void emptyLavaBucket(final Level level) {
		final SmelterStructure current = this.structure;
		final int input = this.tier.bucketInputSlot();
		final int output = this.tier.bucketOutputSlot();
		if (current == null || !this.items.get(input).is(Items.LAVA_BUCKET)) {
			return;
		}
		final ItemStack emptied = this.items.get(output);
		if (!emptied.isEmpty() && (!emptied.is(Items.BUCKET) || emptied.getCount() >= emptied.getMaxStackSize())) {
			return;
		}
		for (final BlockPos tankPos : current.tanks()) {
			if (level.getBlockEntity(tankPos) instanceof final SmelterTankBlockEntity tankEntity && tankEntity.fill(SmelterTankBlockEntity.BUCKET)) {
				this.items.set(input, ItemStack.EMPTY);
				if (emptied.isEmpty()) {
					this.items.set(output, new ItemStack(Items.BUCKET));
				} else {
					emptied.grow(1);
				}
				this.displayedFuel += SmelterTankBlockEntity.BUCKET;
				level.playSound(null, this.worldPosition, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 1.0F);
				this.setChanged();
				return;
			}
		}
	}

	/**
	 * What a slot takes: melt slots take anything meltable; a bloomery's fuel slot takes furnace fuel; a tank tier's
	 * bucket slot takes lava buckets, and nothing can be put in the slot its empty buckets come out of.
	 */
	public static boolean accepts(final Level level, final SmelterTier tier, final int slot, final ItemStack stack) {
		if (tier.isFuelSlot(slot)) {
			return isFuel(level, stack);
		}
		if (slot == tier.bucketInputSlot()) {
			return stack.is(Items.LAVA_BUCKET);
		}
		if (slot == tier.bucketOutputSlot()) {
			return false;
		}
		return MeltingRecipes.find(level, stack) != null || carburizes(tier, stack);
	}

	/** What a bloomery's fuel slot (and so its heater) takes: furnace fuel that isn't itself meltable. */
	public static boolean isFuel(final Level level, final ItemStack stack) {
		return stack.has(DataComponents.COOKING_FUEL) && MeltingRecipes.find(level, stack) == null;
	}

	private void alloy() {
		boolean mixed = false;
		for (final Alloy alloy : Alloy.all()) {
			mixed |= alloy.mixesIn(this.tier) && alloy.mix(this.tank);
		}
		if (mixed) {
			this.markForSync();
		}
	}

	/** Drains for a faucet. Returns how much was actually drained. */
	public int drain(final MoltenMetal metal, final int amount) {
		final int drained = this.tank.remove(metal, amount);
		if (drained > 0) {
			this.markForSync();
		}
		return drained;
	}

	/** Pours a copper can's worth in by hand, if all of it fits. */
	public boolean pourIn(final MoltenMetal metal, final int amount) {
		if (this.tank.total() + amount > this.capacity()) {
			return false;
		}
		this.tank.add(metal, amount);
		this.markForSync();
		return true;
	}

	public void moveToBottom(final MoltenMetal metal) {
		this.tank.moveToBottom(metal);
		this.markForSync();
	}

	private void markForSync() {
		this.needsSync = true;
		this.setChanged();
	}

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(final NonNullList<ItemStack> items) {
		this.items = items;
	}

	/** A bloomery's fuel slot is its heater's slot whenever there is one; otherwise it falls back to its own (empty) slot. */
	private @Nullable SmelterHeaterBlockEntity fuelSlotHeater(final int slot) {
		return this.tier.isFuelSlot(slot) ? this.heater() : null;
	}

	@Override
	public ItemStack getItem(final int slot) {
		final SmelterHeaterBlockEntity heater = this.fuelSlotHeater(slot);
		return heater != null ? heater.getItem(0) : super.getItem(slot);
	}

	@Override
	public ItemStack removeItem(final int slot, final int count) {
		final SmelterHeaterBlockEntity heater = this.fuelSlotHeater(slot);
		return heater != null ? heater.removeItem(0, count) : super.removeItem(slot, count);
	}

	@Override
	public ItemStack removeItemNoUpdate(final int slot) {
		final SmelterHeaterBlockEntity heater = this.fuelSlotHeater(slot);
		return heater != null ? heater.removeItemNoUpdate(0) : super.removeItemNoUpdate(slot);
	}

	@Override
	public void setItem(final int slot, final ItemStack stack) {
		final SmelterHeaterBlockEntity heater = this.fuelSlotHeater(slot);
		if (heater != null) {
			heater.setItem(0, stack);
			return;
		}
		if (slot < this.progress.length && !ItemStack.isSameItemSameComponents(stack, this.items.get(slot))) {
			this.progress[slot] = 0;
		}
		super.setItem(slot, stack);
	}

	/** The one stack-size rule, shared with {@code SmelterMenu}'s slots: meltables and carburizers one at a time, fuel as normal. */
	public static int slotLimit(final Level level, final SmelterTier tier, final ItemStack stack) {
		return MeltingRecipes.find(level, stack) != null || carburizes(tier, stack) ? 1 : stack.getMaxStackSize();
	}

	@Override
	public int getMaxStackSize(final ItemStack stack) {
		return this.level == null ? stack.getMaxStackSize() : slotLimit(this.level, this.tier, stack);
	}

	@Override
	public boolean canPlaceItem(final int slot, final ItemStack stack) {
		return this.level != null && accepts(this.level, this.tier, slot, stack)
				&& (!this.tier.isMeltSlot(slot) || slot < this.activeSlots() && this.items.get(slot).isEmpty());
	}

	@Override
	protected Component getDefaultName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new SmelterMenu(this.tier.menuType(), containerId, inventory, this, this.dataAccess, this.tier);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(this.tier.containerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
		this.slotCount = Math.min(input.getIntOr("SlotCount", 0), this.tier.maxMeltSlots());
		Arrays.fill(this.progress, 0);
		input.getIntArray("MeltProgress").ifPresent(saved -> System.arraycopy(saved, 0, this.progress, 0, Math.min(saved.length, this.progress.length)));
		this.tank.load(input, "Molten");
		this.fuelTicks = input.getIntOr("FuelTicks", 0);
		this.interiorMin = input.getIntArray("InteriorMin").filter(a -> a.length == 3).map(a -> new BlockPos(a[0], a[1], a[2])).orElse(null);
		this.interiorMax = input.getIntArray("InteriorMax").filter(a -> a.length == 3).map(a -> new BlockPos(a[0], a[1], a[2])).orElse(null);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putIntArray("MeltProgress", this.progress);
		output.putInt("SlotCount", this.slotCount);
		this.tank.save(output, "Molten");
		output.putInt("FuelTicks", this.fuelTicks);
		if (this.interiorMin != null && this.interiorMax != null) {
			output.putIntArray("InteriorMin", new int[] {this.interiorMin.getX(), this.interiorMin.getY(), this.interiorMin.getZ()});
			output.putIntArray("InteriorMax", new int[] {this.interiorMax.getX(), this.interiorMax.getY(), this.interiorMax.getZ()});
		}
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
