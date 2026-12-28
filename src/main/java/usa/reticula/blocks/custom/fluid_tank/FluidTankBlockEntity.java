package usa.reticula.blocks.custom.fluid_tank;

import usa.reticula.blocks.custom.pipes.PipedTank;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.components.ReticulaDataComponents;

/**
 * A fluid tank block's share in its tank. The lowest north-west block is the <i>controller</i>: it holds the size, the
 * window setting and all of the fluid, and every other part only remembers where it is. A lone block is its own
 * controller. The position is kept as an offset so a cloned or structure-placed tank still points at itself.
 *
 * <p>The joining rules follow Create's {@code ConnectivityHandler}: a tank grows from a controller towards +x/+z and up,
 * takes the width that holds the most blocks, swallows narrower tanks but never wider ones, and never mixes fluids.
 */
public class FluidTankBlockEntity extends BlockEntity implements PipedTank {
	public static final int MAX_WIDTH = 3;
	public static final int MAX_HEIGHT = 32;
	public static final long CAPACITY_PER_BLOCK = 8 * FluidConstants.BUCKET;
	/** Far more than any real tank needs; whatever is left over then joins a tick later. */
	private static final int MAX_FORMED_AT_ONCE = 256;
	private static final float LEVEL_CHASE_SPEED = 0.5F;
	private static final int UPDATE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	private static final Direction[] TOWARDS_CONTROLLER = {Direction.DOWN, Direction.NORTH, Direction.WEST};

	private record Size(int width, int height) {
		private int volume() {
			return this.width * this.width * this.height;
		}
	}

	/** A block as it was before a change, with the comparator signal its neighbours were last told. */
	record Snapshot(BlockPos controllerOffset, int width, int height, boolean windows, FluidVariant fluid, long amount, int signal, BlockState state) {
	}

	private record Candidate(FluidTankBlockEntity tank, int volume) {
	}

	private final SingleFluidStorage storage = new SingleFluidStorage() {
		@Override
		protected long getCapacity(final FluidVariant variant) {
			return FluidTankBlockEntity.this.volume() * CAPACITY_PER_BLOCK;
		}

		@Override
		protected void onFinalCommit() {
			FluidTankBlockEntity.this.contentsChanged();
		}
	};

	private BlockPos controllerOffset = BlockPos.ZERO;
	private int width = 1;
	private int height = 1;
	private boolean windows = true;
	/** Set once this block is being broken: it is still in the world then, but no longer part of any tank. */
	private boolean leaving;
	private int lastSignal = -1;
	private int lastLitLayers = -1;

	/** Client only, while the server hasn't confirmed what the player's own click did to this block. */
	@Nullable FluidTankPrediction prediction;
	@Nullable BlockState predictedState;
	private boolean levelKnown;
	private float shownLevel;
	private float previousShownLevel;

	public FluidTankBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.FLUID_TANK, pos, state);
	}

	/** The block that holds this tank's contents. A part whose controller is missing counts as a tank of its own. */
	public FluidTankBlockEntity controller() {
		if (this.level == null || this.controllerOffset.equals(BlockPos.ZERO)) {
			return this;
		}
		return this.level.getBlockEntity(this.getBlockPos().offset(this.controllerOffset)) instanceof final FluidTankBlockEntity tank
				&& tank.controllerOffset.equals(BlockPos.ZERO) && tank.contains(this.getBlockPos()) ? tank : this;
	}

	public boolean isController() {
		return this.controller() == this;
	}

	private boolean contains(final BlockPos pos) {
		final BlockPos origin = this.getBlockPos();
		return pos.getX() >= origin.getX() && pos.getX() < origin.getX() + this.width
				&& pos.getY() >= origin.getY() && pos.getY() < origin.getY() + this.height
				&& pos.getZ() >= origin.getZ() && pos.getZ() < origin.getZ() + this.width;
	}

	public int width() {
		return this.width;
	}

	public int height() {
		return this.height;
	}

	private int volume() {
		return this.width * this.width * this.height;
	}

	public boolean hasWindows() {
		return this.windows;
	}

	/** Only meaningful on the {@link #controller()}; the other parts' own storages stay empty. */
	public SingleFluidStorage fluidStorage() {
		return this.storage;
	}

	@Override
	public PipedTank piped() {
		return this.controller();
	}

	@Override
	public FluidVariant fluid() {
		return this.storage.getResource();
	}

	@Override
	public long amount() {
		return this.storage.getAmount();
	}

	@Override
	public long add(final FluidVariant fluid, final long amount) {
		try (Transaction transaction = Transaction.openOuter()) {
			final long added = this.storage.insert(fluid, amount, transaction);
			transaction.commit();
			return added;
		}
	}

	@Override
	public long take(final long amount) {
		if (this.storage.isResourceBlank()) {
			return 0L;
		}
		try (Transaction transaction = Transaction.openOuter()) {
			final long taken = this.storage.extract(this.storage.getResource(), amount, transaction);
			transaction.commit();
			return taken;
		}
	}

	public float fillFraction() {
		return Math.clamp((float) this.storage.getAmount() / this.storage.getCapacity(), 0.0F, 1.0F);
	}

	public int signal() {
		return StorageUtil.getRedstoneSignal(this.storage);
	}

	public void toggleWindows() {
		this.windows = !this.windows;
		this.updateStates();
		this.sync();
	}

	/** Joins this block with its neighbours. */
	public void connect() {
		connect(List.of(this));
	}

	/**
	 * Joins these blocks with each other and their neighbours, all at once: every change is worked out first and only the
	 * end result is written to the world, so nobody ever sees the tank in pieces. The client runs this too when its own
	 * player places or breaks a tank, instead of showing the wrong shape until the server answers.
	 */
	public static void connect(final Collection<FluidTankBlockEntity> tanks) {
		for (final FluidTankBlockEntity tank : tanks) {
			tank.levelKnown = true;
			tank.snapLevel();
		}
		settle(new ArrayDeque<>(tanks), new LinkedHashMap<>());
	}

	/** Takes this block out of its tank because it is being broken, and joins what is left. */
	public void leave() {
		if (this.level == null || this.leaving) {
			return;
		}
		final Map<FluidTankBlockEntity, Snapshot> changed = new LinkedHashMap<>();
		this.remember(changed);
		final List<FluidTankBlockEntity> rest = this.controller().dissolve(this, changed);
		this.leaving = true;
		settle(new ArrayDeque<>(rest), changed);
	}

	private static void settle(final Deque<FluidTankBlockEntity> open, final Map<FluidTankBlockEntity, Snapshot> changed) {
		int formed = 0;
		while (!open.isEmpty() && formed < MAX_FORMED_AT_ONCE) {
			final FluidTankBlockEntity tank = open.remove();
			if (tank.level != null && !tank.leaving && tank.isController()) {
				formed += tank.join(open, changed);
			}
		}
		for (final FluidTankBlockEntity tank : open) {
			tank.level.scheduleTick(tank.getBlockPos(), tank.getBlockState().getBlock(), 1);
		}
		for (final FluidTankBlockEntity tank : changed.keySet()) {
			if (!tank.leaving && tank.isController()) {
				tank.updateStates();
				tank.lastSignal = tank.signal();
			}
		}
		Level level = null;
		for (final Map.Entry<FluidTankBlockEntity, Snapshot> entry : changed.entrySet()) {
			final FluidTankBlockEntity tank = entry.getKey();
			level = tank.level;
			if (tank.leaving) {
				continue;
			}
			// Most blocks of a big tank end up just as they were: those aren't saved or sent again.
			if (tank.differsFrom(entry.getValue())) {
				tank.snapLevel();
				tank.sync();
			}
			if (tank.controller().signal() != entry.getValue().signal) {
				tank.updateComparators();
			}
		}
		if (level != null && level.isClientSide()) {
			FluidTankPrediction.record(level, changed);
		}
	}

	private void remember(final Map<FluidTankBlockEntity, Snapshot> changed) {
		if (!changed.containsKey(this)) {
			changed.put(this, new Snapshot(this.controllerOffset, this.width, this.height, this.windows, this.storage.getResource(), this.storage.getAmount(),
					this.controller().lastSignal, this.getBlockState()));
		}
	}

	boolean differsFrom(final Snapshot snapshot) {
		return !this.controllerOffset.equals(snapshot.controllerOffset) || this.width != snapshot.width || this.height != snapshot.height
				|| this.windows != snapshot.windows || this.storage.getAmount() != snapshot.amount || !this.storage.getResource().equals(snapshot.fluid);
	}

	void restore(final Snapshot snapshot) {
		this.controllerOffset = snapshot.controllerOffset;
		this.width = snapshot.width;
		this.height = snapshot.height;
		this.windows = snapshot.windows;
		this.setContents(snapshot.fluid, snapshot.amount);
		this.prediction = null;
		this.levelKnown = true;
		this.snapLevel();
	}

	boolean isLeaving() {
		return this.leaving;
	}

	/** Returns how many tanks were formed. */
	private int join(final Deque<FluidTankBlockEntity> open, final Map<FluidTankBlockEntity, Snapshot> changed) {
		this.repair(open, changed);
		if (!this.isController()) {
			return 0;
		}
		final List<Candidate> candidates = new ArrayList<>();
		for (final FluidTankBlockEntity tank : this.possibleControllers()) {
			final int volume = tank.bestSize().volume();
			if (volume > 1) {
				candidates.add(new Candidate(tank, volume));
			}
		}
		candidates.sort(Comparator.comparingInt(Candidate::volume).reversed());
		int formed = 0;
		for (final Candidate candidate : candidates) {
			if (candidate.tank.isController() && candidate.tank.form(candidate.tank.bestSize(), open, changed)) {
				formed++;
			}
		}
		// A lone tank placed with fluid in it is never formed, so its glow and comparators are still an empty one's.
		if (this.isController() && (this.litLayers() != this.lastLitLayers || this.signal() != this.lastSignal)) {
			this.remember(changed);
		}
		return formed;
	}

	/** Mends what a structure leaves behind: a turned tank, or a partly copied one with a link to nothing or a size it doesn't fill. */
	private void repair(final Deque<FluidTankBlockEntity> open, final Map<FluidTankBlockEntity, Snapshot> changed) {
		final boolean lost = !this.controllerOffset.equals(BlockPos.ZERO);
		if (!lost && this.parts().size() == this.volume() || this.restoreTurned(open, changed)) {
			return;
		}
		if (lost) {
			this.remember(changed);
			this.controllerOffset = BlockPos.ZERO;
			this.width = 1;
			this.height = 1;
		} else {
			open.addAll(this.dissolve(null, changed));
		}
	}

	/**
	 * Turning or mirroring a tank turns its blockstates, but not the stored links, and moves the controller to another corner.
	 * The blockstates still say which blocks belong together, so the tank is read back from them, fluid and all.
	 */
	private boolean restoreTurned(final Deque<FluidTankBlockEntity> open, final Map<FluidTankBlockEntity, Snapshot> changed) {
		BlockPos origin = this.getBlockPos();
		for (final Direction direction : TOWARDS_CONTROLLER) {
			origin = origin.relative(direction, this.joinedBlocks(origin, direction));
		}
		final Size size = new Size(this.joinedBlocks(origin, Direction.EAST) + 1, this.joinedBlocks(origin, Direction.UP) + 1);
		if (size.volume() == 1 || size.width > MAX_WIDTH || size.height > MAX_HEIGHT) {
			return false;
		}
		final List<FluidTankBlockEntity> parts = new ArrayList<>();
		FluidTankBlockEntity oldController = null;
		for (final BlockPos pos : cells(origin, size)) {
			final FluidTankBlockEntity part = this.tankAt(pos);
			if (part == null || joined(part.getBlockState(), pos.subtract(origin), size) != part.getBlockState()) {
				return false;
			}
			if (part.controllerOffset.equals(BlockPos.ZERO) && part.width == size.width && part.height == size.height) {
				oldController = part;
			}
			parts.add(part);
		}
		if (oldController == null) {
			return false;
		}
		for (final FluidTankBlockEntity part : parts) {
			part.remember(changed);
		}
		final FluidVariant fluid = oldController.storage.getResource();
		final long amount = oldController.storage.getAmount();
		final boolean keepWindows = oldController.windows;
		for (final FluidTankBlockEntity part : parts) {
			part.controllerOffset = origin.subtract(part.getBlockPos());
			part.width = 1;
			part.height = 1;
			part.setContents(FluidVariant.blank(), 0);
		}
		final FluidTankBlockEntity controller = parts.getFirst();
		controller.width = size.width;
		controller.height = size.height;
		controller.windows = keepWindows;
		controller.setContents(fluid, amount);
		open.add(controller);
		return true;
	}

	/** How many blocks in a row are joined on this side, going by the blockstates. */
	private int joinedBlocks(final BlockPos start, final Direction direction) {
		int blocks = 0;
		FluidTankBlockEntity tank = this.tankAt(start);
		while (tank != null && blocks < MAX_HEIGHT && tank.getBlockState().getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction))) {
			blocks++;
			tank = this.tankAt(start.relative(direction, blocks));
		}
		return blocks;
	}

	/**
	 * Runs once shortly after this block is loaded or pasted in: mends turned tanks, and brings blockstates from before
	 * {@code wide} existed up to date.
	 */
	public void checkAfterLoad() {
		if (!(this.level instanceof ServerLevel) || !this.level.hasChunkAt(this.getBlockPos()) || this.level.getBlockEntity(this.getBlockPos()) != this) {
			return;
		}
		// Not all there yet if the tank crosses into a chunk that isn't loaded: that chunk's blocks do this when they come.
		if (!this.level.hasChunkAt(this.getBlockPos().offset(this.controllerOffset))) {
			return;
		}
		final FluidTankBlockEntity tank = this.controller();
		final BlockPos origin = tank.getBlockPos();
		if (!this.level.hasChunksAt(origin, origin.offset(tank.width - 1, 0, tank.width - 1))) {
			return;
		}
		if (tank == this && (!this.controllerOffset.equals(BlockPos.ZERO) || this.parts().size() != this.volume())) {
			this.connect();
		} else if (this.getBlockState().getValue(FluidTankBlock.WIDE) != (tank.width == MAX_WIDTH)) {
			tank.updateStates();
		}
	}

	/** Every controller this block could end up under: the ones reachable through tanks to its north, west and below. */
	private List<FluidTankBlockEntity> possibleControllers() {
		final BlockPos start = this.getBlockPos();
		final List<FluidTankBlockEntity> found = new ArrayList<>();
		final Set<BlockPos> visited = new HashSet<>();
		final Deque<BlockPos> open = new ArrayDeque<>();
		open.add(start);
		visited.add(start);
		while (!open.isEmpty()) {
			final BlockPos pos = open.remove();
			final FluidTankBlockEntity tank = this.tankAt(pos);
			if (tank == null) {
				continue;
			}
			if (tank.isController()) {
				found.add(tank);
			}
			for (final Direction direction : TOWARDS_CONTROLLER) {
				final BlockPos next = pos.relative(direction);
				if (start.getX() - next.getX() < MAX_WIDTH && start.getZ() - next.getZ() < MAX_WIDTH && start.getY() - next.getY() < MAX_HEIGHT
						&& visited.add(next)) {
					open.add(next);
				}
			}
		}
		return found;
	}

	private @Nullable FluidTankBlockEntity tankAt(final BlockPos pos) {
		return this.level != null && this.level.getBlockEntity(pos) instanceof final FluidTankBlockEntity tank && !tank.isRemoved() && !tank.leaving ? tank : null;
	}

	private Size bestSize() {
		Size best = new Size(1, 0);
		for (int candidateWidth = 1; candidateWidth <= MAX_WIDTH; candidateWidth++) {
			final Size size = new Size(candidateWidth, this.heightAt(candidateWidth));
			if (size.volume() >= best.volume()) {
				best = size;
			}
		}
		return best;
	}

	/** How many full layers a tank of this width could have with this block as its controller. */
	private int heightAt(final int candidateWidth) {
		FluidVariant fluid = FluidVariant.blank();
		for (int y = 0; y < MAX_HEIGHT; y++) {
			for (int x = 0; x < candidateWidth; x++) {
				for (int z = 0; z < candidateWidth; z++) {
					final FluidTankBlockEntity part = this.tankAt(this.getBlockPos().offset(x, y, z));
					if (part == null) {
						return y;
					}
					final FluidTankBlockEntity tank = part.controller();
					if (!tank.fitsInto(this.getBlockPos(), candidateWidth)) {
						return y;
					}
					final FluidVariant contents = tank.storage.getResource();
					if (fluid.isBlank()) {
						fluid = contents;
					} else if (!contents.isBlank() && !contents.equals(fluid)) {
						return y;
					}
				}
			}
		}
		return MAX_HEIGHT;
	}

	private boolean fitsInto(final BlockPos origin, final int newWidth) {
		if (this.width > newWidth || this.width == newWidth && this.height == MAX_HEIGHT) {
			return false;
		}
		final BlockPos pos = this.getBlockPos();
		return pos.getX() >= origin.getX() && pos.getX() + this.width <= origin.getX() + newWidth
				&& pos.getZ() >= origin.getZ() && pos.getZ() + this.width <= origin.getZ() + newWidth;
	}

	private boolean form(final Size size, final Deque<FluidTankBlockEntity> open, final Map<FluidTankBlockEntity, Snapshot> changed) {
		if (size.volume() <= 1 || size.width == this.width && size.height == this.height) {
			return false;
		}
		final List<FluidTankBlockEntity> parts = new ArrayList<>();
		FluidTankBlockEntity largest = this;
		for (final BlockPos pos : cells(this.getBlockPos(), size)) {
			final FluidTankBlockEntity part = this.tankAt(pos);
			if (part == null) {
				return false;
			}
			parts.add(part);
			if (part.controller().volume() > largest.volume()) {
				largest = part.controller();
			}
		}
		final boolean keepWindows = largest.windows;
		for (final FluidTankBlockEntity part : parts) {
			part.remember(changed);
		}
		for (final FluidTankBlockEntity part : parts) {
			// What sticks out of the new tank has to find a new place too.
			open.addAll(part.controller().dissolve(null, changed));
		}

		FluidVariant fluid = FluidVariant.blank();
		long amount = 0;
		for (final FluidTankBlockEntity part : parts) {
			if (!part.storage.isResourceBlank()) {
				fluid = part.storage.getResource();
				amount += part.storage.getAmount();
			}
			part.setContents(FluidVariant.blank(), 0);
			part.controllerOffset = this.getBlockPos().subtract(part.getBlockPos());
		}
		this.width = size.width;
		this.height = size.height;
		this.windows = keepWindows;
		this.setContents(fluid, amount);
		return true;
	}

	/**
	 * Splits the tank back into single blocks, each keeping up to its own 8 buckets from the bottom up, and returns them.
	 * {@code broken} is the block being broken: it isn't returned and only gets what the others have no room for, and its
	 * item takes that along. So no fluid is lost, and the items stay empty and stackable for as long as the tank isn't full.
	 */
	private List<FluidTankBlockEntity> dissolve(final @Nullable FluidTankBlockEntity broken, final Map<FluidTankBlockEntity, Snapshot> changed) {
		if (this.volume() == 1) {
			return List.of();
		}
		final List<FluidTankBlockEntity> parts = this.parts();
		parts.remove(broken);
		for (final FluidTankBlockEntity part : parts) {
			part.remember(changed);
		}
		final FluidVariant fluid = this.storage.getResource();
		long left = this.storage.getAmount();
		this.setContents(FluidVariant.blank(), 0);
		this.width = 1;
		this.height = 1;
		for (final FluidTankBlockEntity part : parts) {
			final long share = Math.min(left, CAPACITY_PER_BLOCK);
			left -= share;
			part.controllerOffset = BlockPos.ZERO;
			part.windows = this.windows;
			part.setContents(share == 0 ? FluidVariant.blank() : fluid, share);
		}
		if (broken != null) {
			broken.controllerOffset = BlockPos.ZERO;
			broken.setContents(left == 0 ? FluidVariant.blank() : fluid, Math.min(left, CAPACITY_PER_BLOCK));
		}
		return parts;
	}

	/**
	 * What this block's item takes along if it is broken. A player's mining rolls the loot after {@link #leave}, explosions
	 * and {@code /setblock destroy} before it, so this has to give the same answer while the tank is still whole.
	 */
	private @Nullable FluidTankContents carriedContents() {
		final FluidTankBlockEntity tank = this.controller();
		final long amount = tank.storage.getAmount() - (tank.volume() - 1) * CAPACITY_PER_BLOCK;
		return tank.storage.isResourceBlank() || amount <= 0 ? null : new FluidTankContents(tank.storage.getResource(), amount);
	}

	@Override
	protected void applyImplicitComponents(final DataComponentGetter components) {
		super.applyImplicitComponents(components);
		final FluidTankContents contents = components.get(ReticulaDataComponents.FLUID_TANK_CONTENTS);
		if (contents != null && !contents.fluid().isBlank() && contents.amount() > 0) {
			this.setContents(contents.fluid(), Math.min(contents.amount(), CAPACITY_PER_BLOCK));
		}
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		components.set(ReticulaDataComponents.FLUID_TANK_CONTENTS, this.carriedContents());
	}

	/** Pick-block with data copies both the components and this: without it, one block would carry the whole tank. */
	@Override
	@SuppressWarnings("deprecation")
	public void removeComponentsFromTag(final ValueOutput output) {
		super.removeComponentsFromTag(output);
		output.discard("ControllerOffset");
		output.discard("Width");
		output.discard("Height");
		output.discard("Fluid");
	}

	private List<FluidTankBlockEntity> parts() {
		final List<FluidTankBlockEntity> parts = new ArrayList<>();
		for (final BlockPos pos : cells(this.getBlockPos(), new Size(this.width, this.height))) {
			final FluidTankBlockEntity part = this.tankAt(pos);
			if (part != null && part.controller() == this) {
				parts.add(part);
			}
		}
		return parts;
	}

	/** Bottom layer first. */
	private static List<BlockPos> cells(final BlockPos origin, final Size size) {
		final List<BlockPos> cells = new ArrayList<>(size.volume());
		for (int y = 0; y < size.height; y++) {
			for (int x = 0; x < size.width; x++) {
				for (int z = 0; z < size.width; z++) {
					cells.add(origin.offset(x, y, z));
				}
			}
		}
		return cells;
	}

	private void setContents(final FluidVariant fluid, final long amount) {
		this.storage.variant = fluid;
		this.storage.amount = amount;
	}

	private void contentsChanged() {
		if (!(this.level instanceof ServerLevel)) {
			return;
		}
		this.sync();
		if (this.litLayers() != this.lastLitLayers) {
			this.updateStates();
		}
		if (this.signal() != this.lastSignal) {
			this.lastSignal = this.signal();
			for (final FluidTankBlockEntity part : this.parts()) {
				part.updateComparators();
			}
		}
	}

	private void updateComparators() {
		if (this.level instanceof ServerLevel) {
			this.level.updateNeighbourForOutputSignal(this.getBlockPos(), this.getBlockState().getBlock());
		}
	}

	/** Layers that glow, counted from the bottom: those the fluid reaches, if it gives light at all. */
	private int litLayers() {
		if (!this.windows || this.storage.isResourceBlank() || FluidVariantAttributes.getLuminance(this.storage.getResource()) <= 0) {
			return 0;
		}
		return Mth.ceil(this.fillFraction() * this.height);
	}

	private static BlockState joined(final BlockState state, final BlockPos local, final Size size) {
		return state
				.setValue(FluidTankBlock.WEST, local.getX() > 0)
				.setValue(FluidTankBlock.EAST, local.getX() < size.width - 1)
				.setValue(FluidTankBlock.NORTH, local.getZ() > 0)
				.setValue(FluidTankBlock.SOUTH, local.getZ() < size.width - 1)
				.setValue(FluidTankBlock.DOWN, local.getY() > 0)
				.setValue(FluidTankBlock.UP, local.getY() < size.height - 1);
	}

	private void updateStates() {
		if (this.level == null) {
			return;
		}
		this.lastLitLayers = this.litLayers();
		for (final FluidTankBlockEntity part : this.parts()) {
			final BlockPos local = part.getBlockPos().subtract(this.getBlockPos());
			// A 3-wide tank only has windows in the middle of each side; 1 and 2 wide ones have them everywhere.
			final boolean window = this.windows && (this.width < MAX_WIDTH || local.getX() == 1 != (local.getZ() == 1));
			final BlockState state = part.getBlockState();
			final BlockState updated = joined(state, local, new Size(this.width, this.height))
					.setValue(FluidTankBlock.WINDOW, window)
					.setValue(FluidTankBlock.WIDE, this.width == MAX_WIDTH)
					.setValue(FluidTankBlock.LIT, local.getY() < this.lastLitLayers);
			if (updated != state) {
				this.level.setBlock(part.getBlockPos(), updated, UPDATE_FLAGS);
			}
		}
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		super.preRemoveSideEffects(pos, state);
		this.leave();
	}

	private void sync() {
		this.setChanged();
		if (this.level instanceof ServerLevel) {
			this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	/** Eases the drawn fluid level towards the real one, like Create's. */
	public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final FluidTankBlockEntity tank) {
		final FluidTankPrediction prediction = tank.prediction != null ? tank.prediction : tank.levelKnown ? null : FluidTankPrediction.refusedBreak(level, pos);
		if (prediction != null && (tank.prediction == null || prediction.refused(level, pos, state, tank.predictedState))) {
			prediction.undo(level);
			tank.prediction = null;
		}
		tank.previousShownLevel = tank.shownLevel;
		tank.shownLevel += (tank.fillFraction() - tank.shownLevel) * LEVEL_CHASE_SPEED;
	}

	/** Only pouring and draining should be animated, not the tank changing size. */
	private void snapLevel() {
		this.shownLevel = this.fillFraction();
		this.previousShownLevel = this.shownLevel;
	}

	public float shownLevel(final float partialTicks) {
		return Mth.lerp(partialTicks, this.previousShownLevel, this.shownLevel);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		if (this.prediction != null) {
			this.prediction.confirm(this.getBlockPos());
			this.prediction = null;
		}
		final int oldVolume = this.volume();
		final BlockPos oldOffset = this.controllerOffset;
		this.controllerOffset = input.getIntArray("ControllerOffset").filter(a -> a.length == 3).map(a -> new BlockPos(a[0], a[1], a[2])).orElse(BlockPos.ZERO);
		this.width = Math.clamp(input.getIntOr("Width", 1), 1, MAX_WIDTH);
		this.height = Math.clamp(input.getIntOr("Height", 1), 1, MAX_HEIGHT);
		this.windows = input.getBooleanOr("Windows", true);
		this.storage.readValue(input.childOrEmpty("Fluid"));
		if (!this.levelKnown || oldVolume != this.volume() || !oldOffset.equals(this.controllerOffset)) {
			this.levelKnown = true;
			this.snapLevel();
		}
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.controllerOffset.equals(BlockPos.ZERO)) {
			output.putIntArray("ControllerOffset", new int[] {this.controllerOffset.getX(), this.controllerOffset.getY(), this.controllerOffset.getZ()});
		}
		output.putInt("Width", this.width);
		output.putInt("Height", this.height);
		output.putBoolean("Windows", this.windows);
		if (!this.storage.isResourceBlank()) {
			this.storage.writeValue(output.child("Fluid"));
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
