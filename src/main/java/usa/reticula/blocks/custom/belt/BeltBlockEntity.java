package usa.reticula.blocks.custom.belt;

import usa.reticula.blocks.ReticulaBlockEntities;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.custom.motion.ShaftNets;

/** Everything that lies on a belt. Only its first piece has one. */
public final class BeltBlockEntity extends BlockEntity {
	/** A belt starts this far before the middle of its first piece and ends as far after the middle of its last, which is as far as it reaches round its shafts. */
	static final double BEFORE_MIDDLE = 0.25;
	private static final int TICKS_BETWEEN_LOOKS = 10;
	private static final int TICKS_BETWEEN_PICKUPS = 2;
	/** Before something that doesn't fit is tried again. */
	private static final int TICKS_BETWEEN_TRIES = 4;
	/** Players only hear about changes this often. In between their game moves everything on by itself. */
	private static final int TICKS_BETWEEN_NEWS = 4;
	/** Players only hear about a new speed if it's more than this part of it. */
	private static final double WORTH_TELLING = 0.02;
	/** The most that a player's game catches up with what's old by the time it gets there. */
	private static final long MOST_CATCHING_UP = 10L;
	/** How far from a click something can be to be taken, in blocks. */
	private static final double REACH = 0.5;

	private static final Codec<BeltLine.Load<ItemStack>> LOAD = RecordCodecBuilder.create(instance -> instance.group(
			ItemStack.CODEC.fieldOf("item").forGetter(BeltLine.Load::what),
			Codec.DOUBLE.fieldOf("at").forGetter(BeltLine.Load::at)
	).apply(instance, BeltLine.Load::new));
	private static final Codec<List<BeltLine.Load<ItemStack>>> LOADS = LOAD.listOf();

	private final BeltLine<ItemStack> line = new BeltLine<>(BeltBlock.LONGEST);
	/** 0 until all of them are there. */
	private int pieces;
	private int ticks;
	/** In blocks a tick. */
	private double speed;
	/** The first thing has nowhere to go. */
	private boolean waits;
	private int triesAt;

	private double toldSpeed;
	private boolean changed;
	private int toldAt;

	public BeltBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.BELT, pos, state);
	}

	/** In blocks a tick. */
	public double speed() {
		return this.speed;
	}

	public BeltLine<ItemStack> line() {
		return this.line;
	}

	private Direction facing() {
		return this.getBlockState().getValue(BeltBlock.FACING);
	}

	private int rise() {
		return this.getBlockState().getValue(BeltBlock.SLOPE).rise();
	}

	void tick(final ServerLevel level, final BlockPos pos, final BlockState state) {
		if (this.pieces == 0 || this.ticks % TICKS_BETWEEN_LOOKS == 0) {
			this.pieces = BeltBlock.count(level, pos, state);
			if (this.pieces > 0) {
				this.line.setLength(this.pieces - 1.0 + 2.0 * BEFORE_MIDDLE);
			}
		}
		this.ticks++;
		if (this.pieces == 0) {
			// Part of it isn't loaded, so everything stays where it is.
			this.setSpeed(0.0);
		} else {
			final double turns = ShaftNets.of(level).read(pos).speed();
			this.setSpeed(BeltSpeed.of(turns));
			final int look = BeltSpeed.look(turns);
			if (this.ticks % TICKS_BETWEEN_LOOKS == 0 && look != state.getValue(BeltBlock.SPEED)) {
				BeltBlock.show(level, pos, state, this.pieces, look);
			}
			if (this.ticks % TICKS_BETWEEN_PICKUPS == 0) {
				this.pickUp(level);
			}
			if (this.speed > 0.0 && !this.line.loads().isEmpty()) {
				final boolean waited = this.waits;
				this.waits = this.line.move(this.speed, (stack, over) -> this.handOver(level, stack, over));
				this.changed |= waited != this.waits;
				this.setChanged();
			}
		}
		if (this.changed && this.ticks - this.toldAt >= TICKS_BETWEEN_NEWS) {
			this.changed = false;
			this.toldAt = this.ticks;
			this.toldSpeed = this.speed;
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
		}
	}

	private void setSpeed(final double speed) {
		this.speed = speed;
		this.changed |= Math.abs(speed - this.toldSpeed) > WORTH_TELLING * Math.max(speed, this.toldSpeed);
	}

	/** What a player's game does each tick. */
	void moveOn() {
		if (this.speed > 0.0) {
			this.line.move(this.speed, (stack, over) -> !this.waits);
		}
	}

	private boolean handOver(final ServerLevel level, final ItemStack stack, final double over) {
		if (this.waits && this.ticks < this.triesAt) {
			return false;
		}
		this.triesAt = this.ticks + TICKS_BETWEEN_TRIES;
		final Direction facing = this.facing();
		final BlockPos end = BeltBlock.along(this.worldPosition, this.getBlockState(), this.pieces - 1);
		final BlockPos there = end.relative(facing);
		if (!level.isLoaded(there)) {
			return false;
		}
		if (Feeding.give(level, there, facing, stack, over, true)) {
			return true;
		}
		if (!level.getBlockState(there).getCollisionShape(level, there).isEmpty()) {
			return false;
		}
		// Nothing's there, so it falls off.
		final Vec3 at = this.place(this.line.length()).add(facing.getStepX() * 0.4, 0.1, facing.getStepZ() * 0.4);
		final ItemEntity dropped = new ItemEntity(level, at.x, at.y, at.z, stack.copy(), facing.getStepX() * this.speed, 0.0, facing.getStepZ() * this.speed);
		dropped.setDefaultPickUpDelay();
		level.addFreshEntity(dropped);
		return true;
	}

	/** Takes whatever was dropped on it, one at a time wherever there's room. */
	private void pickUp(final ServerLevel level) {
		final Vec3 from = this.place(0.0);
		final Vec3 to = this.place(this.line.length());
		final AABB all = new AABB(from, to).inflate(0.45, 0.6, 0.45);
		for (final ItemEntity dropped : level.getEntitiesOfClass(ItemEntity.class, all)) {
			final double at = this.along(dropped.position());
			final Vec3 place = this.place(at);
			final Vec3 off = dropped.position().subtract(place);
			if (dropped.onGround() && Math.abs(off.x) < 0.45 && Math.abs(off.z) < 0.45 && Math.abs(off.y) < 0.4 && this.put(dropped.getItem().copyWithCount(1), at)) {
				final ItemStack left = dropped.getItem().copy();
				left.shrink(1);
				if (left.isEmpty()) {
					dropped.discard();
				} else {
					dropped.setItem(left);
				}
			}
		}
	}

	public boolean hasRoom(final double at) {
		return this.pieces > 0 && this.line.hasRoom(at);
	}

	/** @param at how far along, in blocks. @return false if there's no room */
	public boolean put(final ItemStack stack, final double at) {
		if (this.pieces == 0 || !this.line.put(stack, at)) {
			return false;
		}
		this.changed = true;
		this.setChanged();
		return true;
	}

	/** For what can't be told no any more, like when two pipes wanted the same place at once. */
	void putOrDrop(final ItemStack stack, final double at) {
		if (!this.put(stack, at) && this.level != null) {
			final Vec3 place = this.place(at);
			this.level.addFreshEntity(new ItemEntity(this.level, place.x, place.y + 0.3, place.z, stack));
		}
	}

	/** The nearest thing to where someone clicked. @return false if there's none */
	boolean giveTo(final Player player, final double at) {
		BeltLine.Load<ItemStack> nearest = null;
		for (final BeltLine.Load<ItemStack> load : this.line.loads()) {
			if (Math.abs(load.at() - at) <= (nearest == null ? REACH : Math.abs(nearest.at() - at))) {
				nearest = load;
			}
		}
		if (nearest == null) {
			return false;
		}
		this.line.remove(nearest);
		this.changed = true;
		this.setChanged();
		player.getInventory().placeItemBackInInventory(nearest.what(), Prediction.SERVER_ONLY);
		player.level().playSound(null, this.worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F);
		return true;
	}

	/** The point on its surface that's this far along, in the world. */
	public Vec3 place(final double at) {
		final Direction facing = this.facing();
		final double on = at - BEFORE_MIDDLE;
		return new Vec3(this.worldPosition.getX() + 0.5 + facing.getStepX() * on, this.worldPosition.getY() + BeltBlock.surface(this.getBlockState()) + this.rise() * on,
				this.worldPosition.getZ() + 0.5 + facing.getStepZ() * on);
	}

	/** The other way round: how far along the belt a point is. Always on it. */
	double along(final Vec3 point) {
		final Direction facing = this.facing();
		final double on = (point.x - this.worldPosition.getX() - 0.5) * facing.getStepX() + (point.z - this.worldPosition.getZ() - 0.5) * facing.getStepZ();
		return Math.clamp(on + BEFORE_MIDDLE, 0.0, this.line.length());
	}

	/** Also when some other piece was broken, because then all of them go. */
	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (this.level != null) {
			for (final BeltLine.Load<ItemStack> load : this.line.loads()) {
				final Vec3 at = this.place(load.at());
				this.level.addFreshEntity(new ItemEntity(this.level, at.x, at.y, at.z, load.what(), 0.0, 0.1, 0.0));
			}
		}
		this.line.replace(List.of());
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		final CompoundTag tag = this.saveCustomOnly(registries);
		tag.putDouble("speed", this.speed);
		tag.putBoolean("waits", this.waits);
		tag.putDouble("length", this.line.length());
		tag.putLong("time", this.level == null ? 0L : this.level.getGameTime());
		return tag;
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.store("loads", LOADS, this.line.loads());
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.line.replace(input.read("loads", LOADS).orElse(List.of()));
		this.speed = input.getDoubleOr("speed", 0.0);
		this.waits = input.getBooleanOr("waits", false);
		this.line.setLength(input.getDoubleOr("length", BeltBlock.LONGEST));
		if (this.level != null && this.level.isClientSide()) {
			// The news is a little old already.
			final long late = Math.clamp(this.level.getGameTime() - input.getLongOr("time", 0L), 0L, MOST_CATCHING_UP);
			for (long tick = 0L; tick < late; tick++) {
				this.moveOn();
			}
		}
	}
}
