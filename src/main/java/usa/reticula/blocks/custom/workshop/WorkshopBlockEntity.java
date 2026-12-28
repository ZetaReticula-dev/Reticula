package usa.reticula.blocks.custom.workshop;

import usa.reticula.Reticula;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.resources.ResourceKey;
import usa.reticula.sounds.ReticulaSounds;
import net.minecraft.sounds.SoundEvent;
import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.ReticulaItems;
import usa.reticula.blocks.custom.power.Surroundings;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.machine.MachineRecipe;
import usa.reticula.blocks.custom.motion.MotionMachineBlock;
import usa.reticula.blocks.custom.motion.ShaftNets;
import usa.reticula.blocks.custom.motion.ShownTurning;
import usa.reticula.blocks.custom.motion.Turning;
import usa.reticula.blocks.custom.pipes.FluidLine;
import usa.reticula.blocks.custom.pipes.PumpBlock;
import usa.reticula.blocks.custom.power.PowerNets;

/**
 * Holds up to a stack and works on one item of it at a time, with every kJ its shaft gives. A weak shaft only makes it slower.
 * Players are told what's in it and how fast it goes, and their game works out the rest, see {@link #progress(float)}.
 */
public final class WorkshopBlockEntity extends BlockEntity implements WorldlyContainer, ShownTurning {
	public static final ResourceKey<DamageType> CRUSHED = ResourceKey.create(Registries.DAMAGE_TYPE, Reticula.id("crusher"));
	private static final int TICKS_BETWEEN_STEPS = 5;
	private static final double SECONDS_PER_STEP = TICKS_BETWEEN_STEPS / 20.0;
	/** Requests last a little longer than a step, so that there's no gap. */
	private static final int TICKS_ASKED = 2 * TICKS_BETWEEN_STEPS;
	private static final int TICKS_BETWEEN_BITES = 10;
	private static final float BITE = 2.0F;
	/** Of its work, between two sounds. On one water wheel that's one a second. */
	private static final double KILOJOULES_PER_SOUND = 4.0;
	private static final int LEAST_TICKS_BETWEEN_SOUNDS = 10;
	private static final double QUIET_POWER = 1.0;
	private static final double FULL_POWER = 16.0;
	/** In turns a minute. Anything slower counts as standing still. */
	private static final double LEAST_SPEED = 0.5;
	/** Players only hear about a change of power if it's more than this part of it. */
	private static final double WORTH_TELLING = 0.1;
	/** What washing an item uses up, in droplets: a bucket is good for 8 (user, 2026-12-28). */
	private static final long WATER = FluidConstants.BUCKET / 8L;
	/** Enough for a full stack. */
	private static final long MOST_WATER = 8L * FluidConstants.BUCKET;

	/** In kJ, for any tool or piece of armor. */
	private static final double SCRAPPING = 40.0;

	private static final int INPUT = 0;
	/** The rest are for what's finished. Two metals and what comes with each of them fit in. */
	private static final int SLOTS = 5;
	private static final int[] ALL_SLOTS = {0, 1, 2, 3, 4};
	private static final double DEGREES_PER_TICK = 360.0 / 60.0 / 20.0;
	private static final String MESSAGE = "message.reticula.workshop.";

	/** What it's doing, or what keeps it from it. */
	private enum Status {
		EMPTY, WORKING, FULL, NO_WATER, NEEDS_PUMP, NO_SHAFT
	}

	/** What becomes of {@code count} of an item. @param energy in kJ. @param outputs everything that can come out */
	private record Job(ItemStack input, int count, double energy, List<MachineRecipe.Output> outputs) {
	}

	private final MachineKind kind;
	private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
	private @Nullable Job job;
	/** In kJ, on the item it's working on. */
	private double progress;
	/** Only in a washer, in droplets. */
	private long water;
	private Status status = Status.EMPTY;
	private int ticks;
	private double sinceSound;
	private int ticksSinceSound;

	// What players see. Speed in turns a minute, angle in degrees at the game time `turnedAt`, power in kW from the game time `workedAt` on.
	private double speed;
	private double angle;
	private long turnedAt;
	private double power;
	private double needs = 1.0;
	private long workedAt;
	private boolean changed;

	public WorkshopBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.WORKSHOP, pos, state);
		this.kind = ((WorkshopBlock) state.getBlock()).kind();
	}

	public MachineKind kind() {
		return this.kind;
	}

	void tick(final ServerLevel level, final BlockPos pos, final BlockState state) {
		this.ticks++;
		this.ticksSinceSound++;
		if (this.kind == MachineKind.CRUSHER && this.ticks % TICKS_BETWEEN_BITES == 0) {
			this.bite(level, pos);
		}
		if (this.ticks % TICKS_BETWEEN_STEPS == 0) {
			this.step(level, pos, state);
		}
		if (this.changed) {
			this.changed = false;
			this.tellPlayers(level, pos, state);
		}
	}

	private void step(final ServerLevel level, final BlockPos pos, final BlockState state) {
		final ShaftNets shafts = ShaftNets.of(level);
		final double energy = shafts.collect(pos);
		final Job next = this.job(level);
		this.status = this.look(level, pos, next);
		final boolean ready = this.status == Status.WORKING;
		shafts.share(pos, ready ? this.kind.kilowatts(1) : 0.0, TICKS_ASKED);
		if (ready && energy > 0.0) {
			this.progress += energy;
			this.workedOn(level, pos, state, energy);
			if (this.progress >= next.energy) {
				// Anything left over goes into the next one.
				this.progress = Math.min(this.progress - next.energy, next.energy);
				this.finish(level, pos, next);
			}
			this.setChanged();
		} else if (ready) {
			this.status = Status.NO_SHAFT;
		}
		this.show(ready ? energy / SECONDS_PER_STEP : 0.0, next == null ? 1.0 : next.energy);
	}

	private Status look(final ServerLevel level, final BlockPos pos, final @Nullable Job next) {
		if (next == null) {
			return Status.EMPTY;
		}
		if (!this.store(next.outputs, false)) {
			return Status.FULL;
		}
		return this.kind == MachineKind.WASHER ? this.fetchWater(level, pos) : Status.WORKING;
	}

	/** What to do with the item that's waiting, or null if there's none, or too few of it. */
	private @Nullable Job job(final Level level) {
		final ItemStack input = this.items.get(INPUT);
		if (this.job == null || !ItemStack.isSameItemSameComponents(this.job.input, input)) {
			// Whatever was done to another item is lost. After loading there was no other one.
			if (this.job != null) {
				this.progress = 0.0;
			}
			this.job = input.isEmpty() ? null : this.job(level, input);
		}
		return this.job != null && input.getCount() >= this.job.count ? this.job : null;
	}

	private @Nullable Job job(final Level level, final ItemStack stack) {
		for (final MachineRecipe recipe : MachineRecipe.all(level, this.kind)) {
			if (recipe.inputs().size() == 1 && stack.is(recipe.inputs().getFirst().items())) {
				return new Job(stack.copyWithCount(1), recipe.inputs().getFirst().count(), recipe.energy(), recipe.outputs());
			}
		}
		final ItemStack scrap = this.kind == MachineKind.CRUSHER ? Scrap.of(stack) : ItemStack.EMPTY;
		return scrap.isEmpty() ? null : new Job(stack.copyWithCount(1), 1, SCRAPPING, List.of(new MachineRecipe.Output(scrap.getItem(), scrap.getCount(), 1.0)));
	}

	/** Whether it can do anything with this. Players' games ask it too. */
	boolean accepts(final ItemStack stack) {
		return this.level != null && !stack.isEmpty() && this.job(this.level, stack) != null;
	}

	/** @return how many of them fitted in */
	int insert(final ItemStack stack) {
		final ItemStack inside = this.items.get(INPUT);
		if (!inside.isEmpty() && !ItemStack.isSameItemSameComponents(inside, stack)) {
			return 0;
		}
		final int moved = Math.min(stack.getCount(), stack.getMaxStackSize() - inside.getCount());
		if (moved > 0) {
			this.setItem(INPUT, stack.copyWithCount(inside.getCount() + moved));
		}
		return moved;
	}

	/** Puts in what the player holds. If something else is waiting, they get that back in their hand, and what's finished too. */
	void takeFrom(final Player player, final InteractionHand hand, final ItemStack stack) {
		final ItemStack inside = this.items.get(INPUT);
		if (inside.isEmpty() || ItemStack.isSameItemSameComponents(inside, stack)) {
			stack.consume(this.insert(stack), player);
			return;
		}
		// The finished things go first, while the hand is still full, so that they don't end up in it.
		for (int slot = INPUT + 1; slot < SLOTS; slot++) {
			this.give(player, slot);
		}
		final ItemStack before = this.removeItemNoUpdate(INPUT);
		stack.consume(this.insert(stack), player);
		if (player.getItemInHand(hand).isEmpty()) {
			player.setItemInHand(hand, before);
		} else {
			// In creative mode the hand stays full.
			player.getInventory().placeItemBackInInventory(before, Prediction.SERVER_ONLY);
		}
	}

	/** What's finished, or what's waiting if nothing is. @return false if it's empty */
	boolean giveTo(final Player player) {
		boolean gave = false;
		for (int slot = INPUT + 1; slot < SLOTS; slot++) {
			gave |= this.give(player, slot);
		}
		return gave || this.give(player, INPUT);
	}

	private boolean give(final Player player, final int slot) {
		final ItemStack stack = this.removeItemNoUpdate(slot);
		if (stack.isEmpty()) {
			return false;
		}
		player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
		this.setChanged();
		return true;
	}

	/** Puts everything where there's room, or nothing at all if it doesn't fit. @param really false to only try */
	private boolean store(final List<MachineRecipe.Output> outputs, final boolean really) {
		final List<ItemStack> slots = new ArrayList<>(this.items.stream().map(ItemStack::copy).toList());
		for (final MachineRecipe.Output output : outputs) {
			final ItemStack left = output.stack();
			for (final boolean empty : new boolean[]{false, true}) {
				for (int slot = INPUT + 1; slot < SLOTS && !left.isEmpty(); slot++) {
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
			for (int slot = INPUT + 1; slot < SLOTS; slot++) {
				this.items.set(slot, slots.get(slot));
			}
		}
		return true;
	}

	private void finish(final ServerLevel level, final BlockPos pos, final Job done) {
		// There was room for all of it, so there is for part of it.
		this.store(done.outputs.stream().filter(output -> output.comes(level.getRandom())).toList(), true);
		this.items.get(INPUT).shrink(done.count);
		if (this.kind == MachineKind.WASHER) {
			this.water -= WATER;
		}
		if (this.kind == MachineKind.PRESS) {
			this.slam(level, pos, done);
		}
		this.changed = true;
	}

	/** Pours in a bucket of water. @return false if it doesn't all fit */
	boolean fill() {
		if (this.kind != MachineKind.WASHER || this.water + FluidConstants.BUCKET > MOST_WATER) {
			return false;
		}
		this.water += FluidConstants.BUCKET;
		this.changed = true;
		this.setChanged();
		return true;
	}

	/** How many items its water is good for. */
	int washes() {
		return (int) (this.water / WATER);
	}

	/** How full of water it is, from 0 to 1. */
	public float fullness() {
		return (float) this.water / MOST_WATER;
	}

	/** Once the buckets poured into it are used up, it takes as much as one item needs out of its pipe. Water next to it doesn't count. */
	private Status fetchWater(final ServerLevel level, final BlockPos pos) {
		if (this.water >= WATER) {
			return Status.WORKING;
		}
		final FluidLine line = FluidLine.of(level, pos, level::isLoaded);
		final PowerNets power = PowerNets.of(level);
		final BlockPos pump = line.below().isEmpty() ? null : line.pumps().stream().filter(at -> power.strength(at) > 0.0).findFirst().orElse(null);
		final long taken = line.take(level, Fluids.WATER, WATER - this.water, pump != null);
		if (taken > 0L) {
			this.water += taken;
			this.changed = true;
		}
		if (pump != null) {
			power.run(pump, PumpBlock.POWER_USE, TICKS_ASKED);
		}
		return this.water >= WATER ? Status.WORKING : pump == null && !line.below().isEmpty() ? Status.NEEDS_PUMP : Status.NO_WATER;
	}

	/** Pulls in whatever was dropped on the rollers, and hurts whoever stands on them while they turn. */
	private void bite(final ServerLevel level, final BlockPos pos) {
		final AABB rollers = new AABB(pos.getX() + 0.1, pos.getY() + 0.5, pos.getZ() + 0.1, pos.getX() + 0.9, pos.getY() + 1.05, pos.getZ() + 0.9);
		for (final ItemEntity dropped : level.getEntitiesOfClass(ItemEntity.class, rollers)) {
			final ItemStack stack = dropped.getItem();
			if (this.accepts(stack)) {
				final ItemStack left = stack.copy();
				left.shrink(this.insert(stack));
				if (left.isEmpty()) {
					dropped.discard();
				} else if (left.getCount() < stack.getCount()) {
					dropped.setItem(left);
				}
			}
		}
		if (ShaftNets.of(level).read(pos).speed() > LEAST_SPEED) {
			final DamageSource source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(CRUSHED));
			for (final LivingEntity caught : level.getEntitiesOfClass(LivingEntity.class, rollers)) {
				caught.hurtServer(level, source, BITE);
			}
		}
	}

	/** Its sound and what flies off it, more often and higher the more power it gets. */
	private void workedOn(final ServerLevel level, final BlockPos pos, final BlockState state, final double energy) {
		this.sinceSound += energy;
		// The press only makes a noise when it hits.
		if (this.kind == MachineKind.PRESS || this.sinceSound < KILOJOULES_PER_SOUND || this.ticksSinceSound < LEAST_TICKS_BETWEEN_SOUNDS) {
			return;
		}
		this.sinceSound = 0.0;
		this.ticksSinceSound = 0;
		level.playSound(null, pos, this.sound(), SoundSource.BLOCKS, 0.5F, pitch(energy / SECONDS_PER_STEP));
		final double x = pos.getX() + 0.5;
		final double y = pos.getY();
		final double z = pos.getZ() + 0.5;
		final Direction front = state.getValue(MotionMachineBlock.FACING).getOpposite();
		final ItemStack input = this.items.get(INPUT);
		if (this.kind == MachineKind.CRUSHER) {
			level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, input.getItem()), x, y + 0.9, z, 8, 0.15, 0.05, 0.15, 0.05);
		} else if (this.kind == MachineKind.WASHER) {
			level.sendParticles(ParticleTypes.SPLASH, x + front.getStepX() * 0.55, y + 0.6, z + front.getStepZ() * 0.55, 10, 0.2, 0.15, 0.2, 0.1);
		} else if (this.kind == MachineKind.LATHE) {
			level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, input.getItem()), x, y + 0.85, z, 3, 0.2, 0.02, 0.2, 0.03);
		}
	}

	private void slam(final ServerLevel level, final BlockPos pos, final Job done) {
		final boolean steel = done.outputs.getFirst().item() == ReticulaItems.STEEL_PLATE;
		level.playSound(null, pos, this.sound(), SoundSource.BLOCKS, 0.4F, steel ? 0.8F : 1.0F);
		if (steel) {
			level.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 10, 0.3, 0.05, 0.3, 0.2);
		}
	}

	private static float pitch(final double kilowatts) {
		return (float) Math.clamp(0.7 + 0.8 * Math.log(Math.max(1.0, kilowatts / QUIET_POWER)) / Math.log(FULL_POWER / QUIET_POWER), 0.7, 1.5);
	}

	/** One line on what it does or on what's keeping it, and how fast its shaft turns. */
	Component status(final ServerLevel level) {
		final ShaftNets.Reading reading = ShaftNets.of(level).read(this.worldPosition);
		final Component shaft = Turning.work(reading, "uses");
		if (reading.jammed()) {
			return shaft;
		}
		final Job now = this.job(level);
		final Component doing = this.status == Status.WORKING && now != null
				? Component.translatable(MESSAGE + "working", product(now), (int) (100.0 * this.progress / now.energy))
				: Component.translatable(MESSAGE + this.status.name().toLowerCase(Locale.ROOT));
		final Component all = Component.translatable(MESSAGE + "status", this.kind.title(), doing, shaft);
		return this.kind == MachineKind.WASHER ? Component.translatable(MESSAGE + "water", all, this.washes()) : all;
	}

	private static Component product(final Job job) {
		return job.outputs.getFirst().stack().getHoverName();
	}

	// What players see.

	private void show(final double kilowatts, final double energy) {
		if (Math.abs(kilowatts - this.power) > WORTH_TELLING * Math.max(this.power, kilowatts) || energy != this.needs) {
			this.power = kilowatts;
			this.needs = energy;
			this.changed = true;
		}
	}

	@Override
	public void show(final double speed, final double angle, final long time) {
		if (this.speed == 0.0 && speed == 0.0) {
			return;
		}
		this.speed = speed;
		this.angle = angle;
		this.turnedAt = time;
		this.changed = true;
	}

	/** Nobody sees any of it on a flying ship, which is drawn from its block models alone, and would have to be drawn again each time. */
	private void tellPlayers(final ServerLevel level, final BlockPos pos, final BlockState state) {
		if (!Surroundings.get().isMoving(level)) {
			this.workedAt = level.getGameTime();
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
		}
	}

	/** How far its shaft has turned, in degrees. */
	public float angle(final float partialTicks) {
		return this.level == null ? 0.0F : (float) ((this.angle + this.speed * DEGREES_PER_TICK * (this.level.getGameTime() - this.turnedAt + partialTicks)) % 360.0);
	}

	/** How far along the item is, from 0 to 1. */
	public float progress(final float partialTicks) {
		if (this.level == null || this.items.get(INPUT).isEmpty()) {
			return 0.0F;
		}
		final double since = Math.max(0.0, this.level.getGameTime() - this.workedAt + partialTicks) / 20.0;
		return (float) Math.clamp((this.progress + this.power * since) / this.needs, 0.0, 1.0);
	}

	/** What it's working on, or what's next. */
	public ItemStack input() {
		return this.items.get(INPUT);
	}

	/** One of the things it has finished, or an empty stack. */
	public ItemStack finished() {
		for (int slot = INPUT + 1; slot < SLOTS; slot++) {
			if (!this.items.get(slot).isEmpty()) {
				return this.items.get(slot);
			}
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		final CompoundTag tag = this.saveCustomOnly(registries);
		tag.putDouble("speed", this.speed);
		tag.putDouble("angle", this.angle);
		tag.putLong("turned_at", this.turnedAt);
		tag.putDouble("power", this.power);
		tag.putDouble("needs", this.needs);
		tag.putLong("worked_at", this.workedAt);
		return tag;
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putDouble("progress", this.progress);
		output.putLong("water", this.water);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items.clear();
		ContainerHelper.loadAllItems(input, this.items);
		this.progress = input.getDoubleOr("progress", 0.0);
		this.water = Math.clamp(input.getLongOr("water", 0L), 0L, MOST_WATER);
		this.speed = input.getDoubleOr("speed", 0.0);
		this.angle = input.getDoubleOr("angle", 0.0);
		this.turnedAt = input.getLongOr("turned_at", 0L);
		this.power = input.getDoubleOr("power", 0.0);
		this.needs = Math.max(1.0, input.getDoubleOr("needs", 1.0));
		this.workedAt = input.getLongOr("worked_at", 0L);
	}

	// For hoppers.

	@Override
	public int[] getSlotsForFace(final Direction side) {
		return ALL_SLOTS;
	}

	@Override
	public boolean canPlaceItem(final int slot, final ItemStack stack) {
		return slot == INPUT && this.accepts(stack);
	}

	@Override
	public boolean canPlaceItemThroughFace(final int slot, final ItemStack stack, final @Nullable Direction side) {
		return side != this.getBlockState().getValue(MotionMachineBlock.FACING) && this.canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(final int slot, final ItemStack stack, final Direction side) {
		return slot != INPUT && side == Direction.DOWN;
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
			this.changed = true;
			this.setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(final int slot) {
		this.changed = true;
		return ContainerHelper.takeItem(this.items, slot);
	}

	@Override
	public void setItem(final int slot, final ItemStack stack) {
		this.items.set(slot, stack);
		this.changed = true;
		this.setChanged();
	}

	@Override
	public boolean stillValid(final Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		this.items.clear();
		this.changed = true;
		this.setChanged();
	}

	private SoundEvent sound() {
		return this.kind == MachineKind.CRUSHER ? ReticulaSounds.WORKSHOP_CRUSHER
				: this.kind == MachineKind.WASHER ? ReticulaSounds.WORKSHOP_WASHER
				: this.kind == MachineKind.PRESS ? ReticulaSounds.WORKSHOP_PRESS
				: this.kind == MachineKind.LATHE ? ReticulaSounds.WORKSHOP_LATHE : ReticulaSounds.WORKSHOP_WIRE_MILL;
	}
}
