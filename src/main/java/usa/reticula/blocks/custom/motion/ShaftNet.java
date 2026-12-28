package usa.reticula.blocks.custom.motion;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.motion.LargeBlock;
import usa.reticula.blocks.custom.power.Drive;

/** Real blocks as a {@link Drive}: everything that turns together. Stays right until one of its blocks changes. */
final class ShaftNet {
	/** From a small gear to the middle of the large one it meshes with, and the other way round. */
	private static final int GEAR_REACH = 2;
	private static final int LARGE_REACH = 3;
	private static final double TEETH = 3.0;
	private static final double SAME = 1.0E-6;

	/** A part that something turns with, and how fast compared with it. */
	private record Mesh(BlockPos pos, double ratio) {
	}

	private final Drive drive = new Drive();
	/** Every block, with large wheels as all of theirs. Values are what they were when it was followed. */
	private final Map<BlockPos, BlockState> blocks = new HashMap<>();
	/** How fast each part turns compared with the first. Below zero if it goes the other way round. Only the middles of large wheels. */
	private final Map<BlockPos, Double> ratios = new LinkedHashMap<>();
	private final Map<BlockPos, Drive.Source> sources = new LinkedHashMap<>();
	private final List<BlockPos> dynamos = new ArrayList<>();
	/** With what they add to {@link Drive#best}. What they really push comes from the power grid. */
	private final Map<BlockPos, Drive.Source> motors = new LinkedHashMap<>();
	/** Bearings of large machines, and the machines of a workshop. */
	private final List<BlockPos> workers = new ArrayList<>();
	private final Set<Long> chunks = new HashSet<>();
	private final Set<Long> missing = new HashSet<>();
	private boolean jammed;
	/** How far the first part has turned, in degrees. */
	private double turned;
	/** The speed that players were last told. Not a number until they were told anything. */
	double shown = Double.NaN;

	private ShaftNet() {
	}

	static @Nullable ShaftNet of(final BlockGetter level, final BlockPos start, final Predicate<BlockPos> aboard) {
		if (!aboard.test(start)) {
			return null;
		}
		final BlockPos first = middle(level, start);
		if (!aboard.test(first) || part(level.getBlockState(first)) == null) {
			return null;
		}
		final ShaftNet net = new ShaftNet();
		net.follow(level, first, aboard);
		return net;
	}

	private static BlockPos middle(final BlockGetter level, final BlockPos pos) {
		return LargeBlock.middle(pos, level.getBlockState(pos)).immutable();
	}

	private static @Nullable MotionPart part(final BlockState state) {
		return state.getBlock() instanceof MotionPart part && part.passesMotion(state) ? part : null;
	}

	private void follow(final BlockGetter level, final BlockPos start, final Predicate<BlockPos> aboard) {
		final Deque<BlockPos> queue = new ArrayDeque<>();
		this.add(level, start, 1.0);
		queue.add(start);
		while (!queue.isEmpty()) {
			final BlockPos pos = queue.remove();
			final double ratio = this.ratios.get(pos);
			for (final Mesh mesh : this.meshes(level, pos, aboard)) {
				final double there = ratio * mesh.ratio;
				final Double known = this.ratios.get(mesh.pos);
				if (known == null) {
					this.add(level, mesh.pos, there);
					queue.add(mesh.pos);
				} else if (Math.abs(Math.abs(known / there) - 1.0) > SAME) {
					// Two ways round that want different speeds. Real gears would lock up, or lose their teeth.
					this.jammed = true;
				}
			}
		}
	}

	private void add(final BlockGetter level, final BlockPos pos, final double ratio) {
		final BlockState state = level.getBlockState(pos);
		final MotionPart part = (MotionPart) state.getBlock();
		this.ratios.put(pos, ratio);
		final Iterable<BlockPos> blocks = state.getBlock() instanceof LargeBlock wheel ? wheel.blocks(pos, state.getValue(LargeBlock.FACING)) : List.of(pos);
		for (final BlockPos block : blocks) {
			this.blocks.put(block.immutable(), MotionPart.still(level.getBlockState(block)));
			this.chunks.add(ChunkPos.pack(block));
		}
		final double faster = Math.abs(ratio);
		this.drive.part(faster, part.inertia(), part.drag());
		final MotionPart.Push push = part.push(state);
		if (push != null) {
			this.sources.put(pos, this.drive.source(faster, push.most(), push.best()));
		}
		if (part instanceof DynamoBlock) {
			this.dynamos.add(pos);
		} else if (part instanceof MotorBlock) {
			this.motors.put(pos, Drive.Source.motor(faster, MotorBlock.POWER_USE * Drive.EFFICIENCY));
		} else if (part.takesWork()) {
			this.workers.add(pos);
		}
	}

	/** Everything that touches this part in a way that turns it. */
	private List<Mesh> meshes(final BlockGetter level, final BlockPos pos, final Predicate<BlockPos> aboard) {
		final List<Mesh> meshes = new ArrayList<>();
		final BlockState state = level.getBlockState(pos);
		final MotionPart part = (MotionPart) state.getBlock();
		for (final Direction side : Direction.values()) {
			if (part.joinsShaft(state, side)) {
				final BlockPos there = pos.relative(side);
				final BlockState next = this.look(level, there, aboard);
				final MotionPart other = next == null ? null : part(next);
				// Shafts only fit in the middle of a large wheel.
				if (other != null && LargeBlock.middle(there, next).equals(there) && other.joinsShaft(next, side.getOpposite())) {
					meshes.add(new Mesh(there, 1.0));
				}
			}
			if (part.gear() != MotionPart.Gear.NONE && part.axis(state) != side.getAxis()) {
				final boolean large = part.gear() == MotionPart.Gear.LARGE;
				this.meshWith(level, pos, side, part.axis(state), MotionPart.Gear.SMALL, large ? GEAR_REACH : 1, large ? -TEETH : -1.0, aboard, meshes);
				this.meshWith(level, pos, side, part.axis(state), MotionPart.Gear.LARGE, large ? LARGE_REACH : GEAR_REACH, large ? -1.0 : -1.0 / TEETH, aboard, meshes);
			}
		}
		for (final BlockPos there : part.turnsWith(state, pos)) {
			final BlockState next = this.look(level, there, aboard);
			final MotionPart other = next == null ? null : part(next);
			if (other != null && other.turnsWith(next, there).contains(pos)) {
				meshes.add(new Mesh(there, 1.0));
			}
		}
		return meshes;
	}

	/** Teeth only meet in line with the middles of both gears. */
	private void meshWith(final BlockGetter level, final BlockPos pos, final Direction side, final Direction.Axis axis, final MotionPart.Gear gear, final int away,
			final double ratio, final Predicate<BlockPos> aboard, final List<Mesh> meshes) {
		final BlockPos there = pos.relative(side, away);
		final BlockState next = this.look(level, there, aboard);
		final MotionPart other = next == null ? null : part(next);
		if (other != null && other.gear() == gear && other.axis(next) == axis && LargeBlock.middle(there, next).equals(there)) {
			meshes.add(new Mesh(there, ratio));
		}
	}

	private @Nullable BlockState look(final BlockGetter level, final BlockPos pos, final Predicate<BlockPos> aboard) {
		if (aboard.test(pos)) {
			return level.getBlockState(pos);
		}
		this.missing.add(ChunkPos.pack(pos));
		return null;
	}

	Drive drive() {
		return this.drive;
	}

	/** @param given and {@code taken} in kJ since the last step */
	void step(final double seconds, final double given, final double taken) {
		if (this.jammed) {
			this.drive.setEnergy(0.0);
			return;
		}
		final double before = this.drive.turnsPerMinute();
		this.drive.step(seconds, given, taken);
		this.turned += (before + this.drive.turnsPerMinute()) / 2.0 * seconds * 360.0 / 60.0;
	}

	/** @return whether a change to this block makes it wrong */
	boolean isOutdated(final BlockPos pos, final BlockState now) {
		return !MotionPart.still(now).equals(this.blocks.get(pos));
	}

	Set<BlockPos> blocks() {
		return this.blocks.keySet();
	}

	Set<BlockPos> parts() {
		return this.ratios.keySet();
	}

	Map<BlockPos, Drive.Source> sources() {
		return this.sources;
	}

	List<BlockPos> dynamos() {
		return this.dynamos;
	}

	Map<BlockPos, Drive.Source> motors() {
		return this.motors;
	}

	List<BlockPos> workers() {
		return this.workers;
	}

	boolean jammed() {
		return this.jammed;
	}

	/** In turns a minute. Below zero if it goes the other way round than the first part. */
	double speed(final BlockPos part) {
		return this.drive.turnsPerMinute() * this.ratios.getOrDefault(part, 0.0);
	}

	/** In degrees. Large ones stay large: only the same number for every part keeps their teeth between each other's. */
	double angle(final BlockPos part) {
		return this.turned * this.ratios.getOrDefault(part, 0.0);
	}

	boolean isIn(final long chunk) {
		return this.chunks.contains(chunk);
	}

	/** Whether it was cut off because this chunk wasn't there. */
	boolean endsAt(final long chunk) {
		return this.missing.contains(chunk);
	}
}
