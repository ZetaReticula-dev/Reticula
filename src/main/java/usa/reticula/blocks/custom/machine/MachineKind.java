package usa.reticula.blocks.custom.machine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * Every kind of machine there is, the single blocks and the large ones. This used to be a list that nothing could add to. Another mod makes its
 * own with {@link #large}, and can change what one of these does with {@link #boost}, {@link #onlyIf} or {@link #outlet}.
 */
public final class MachineKind {
	private static final List<MachineKind> ALL = new ArrayList<>();

	/** Size: how high the rails are. The weight falls further and hits harder, which thick plates need. */
	public static final MachineKind DROP_HAMMER = large(Reticula.MOD_ID, "drop_hammer", Energy.SHAFT, 5, 10,
			() -> List.of(ReticulaBlocks.ITEM_HATCH, ReticulaBlocks.SHAFT_BEARING), MachineKind::hammer, size -> 4.0 + size)
			.work((level, pos, machine) -> show(level, machine, ReticulaBlocks.HAMMER_ANVIL, ParticleTypes.CRIT, 6, SoundEvents.ANVIL_LAND, 0.35F, 0.6F));
	/** Size: how long the drum is. */
	public static final MachineKind COIL_WINDER = large(Reticula.MOD_ID, "coil_winder", Energy.SHAFT, 1, 7,
			() -> List.of(ReticulaBlocks.ITEM_HATCH, ReticulaBlocks.SHAFT_BEARING), MachineKind::winder, size -> 2.0 + 2.0 * size)
			.work((level, pos, machine) -> level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.15F, 1.6F));
	/** Always the same size. More than a copper cable carries. */
	public static final MachineKind ARC_FURNACE = large(Reticula.MOD_ID, "arc_furnace", Energy.POWER, 1, 1,
			() -> List.of(ReticulaBlocks.POWER_HATCH), MachineKind::furnace, size -> 90.0)
			.work((level, pos, machine) -> show(level, machine, ReticulaBlocks.ROD_PORT, ParticleTypes.ELECTRIC_SPARK, 5, SoundEvents.BLASTFURNACE_FIRE_CRACKLE,
					1.0F, 0.6F));

	// These have no layouts, so controls never look for one, and only ever run recipes of their own kind.
	public static final MachineKind CRUSHER = single("crusher", Energy.SHAFT, 16.0);
	public static final MachineKind WASHER = single("washer", Energy.SHAFT, 16.0);
	public static final MachineKind PRESS = single("press", Energy.SHAFT, 16.0);
	public static final MachineKind LATHE = single("lathe", Energy.SHAFT, 16.0);
	public static final MachineKind WIRE_MILL = single("wire_mill", Energy.SHAFT, 16.0);
	/** Makes coils and magnets. */
	public static final MachineKind WINDER = single("winder", Energy.POWER, 8.0);
	/** Puts parts together. */
	public static final MachineKind ASSEMBLER = single("assembler", Energy.POWER, 12.0);

	public static final Codec<MachineKind> CODEC = Codec.STRING.comapFlatMap(name -> ALL.stream().filter(kind -> kind.name.equals(name)).findFirst()
			.map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown machine: " + name)), MachineKind::getSerializedName);

	/** What a machine works with. */
	public enum Energy {
		POWER, SHAFT, HEAT
	}

	/** @param slots from the bottom up, which is the order to build it in */
	public record Layout(MachineKind kind, int size, Map<BlockPos, Slot> slots) {
		BlockPos controls() {
			return this.slots.entrySet().stream().filter(slot -> slot.getValue() == Slot.CONTROLS).findFirst().orElseThrow().getKey();
		}
	}

	/** What a machine does besides turning its inputs into its outputs. */
	@FunctionalInterface
	public interface Work {
		void at(ServerLevel level, BlockPos controls, Structure machine);
	}

	/** Whether it can run here at all. */
	@FunctionalInterface
	public interface Condition {
		boolean met(ServerLevel level, BlockPos controls);
	}

	/** How much further the energy of one step goes, which may use something up. */
	@FunctionalInterface
	public interface Boost {
		double of(ServerLevel level, Structure machine, double seconds);
	}

	private final String namespace;
	private final String name;
	private final Energy energy;
	private final Supplier<List<Block>> needs;
	private final IntToDoubleFunction kilowatts;
	private final List<Layout> layouts = new ArrayList<>();
	private Work work = (level, pos, machine) -> { };
	private Work afterPouring = (level, pos, machine) -> { };
	private Condition condition = (level, pos) -> true;
	private String refusal = "";
	private Boost boost = (level, machine, seconds) -> 1.0;
	private Supplier<Block> outlet = () -> null;
	private boolean byFloor;

	private MachineKind(final String namespace, final String name, final Energy energy, final Supplier<List<Block>> needs, final IntToDoubleFunction kilowatts) {
		this.namespace = namespace;
		this.name = name;
		this.energy = energy;
		this.needs = needs;
		this.kilowatts = kilowatts;
	}

	/** A large machine that comes in the sizes from {@code smallest} to {@code largest}. With no sizes, it has to be found some other way. */
	public static MachineKind large(final String namespace, final String name, final Energy energy, final int smallest, final int largest,
			final Supplier<List<Block>> needs, final IntFunction<Map<BlockPos, Slot>> layout, final IntToDoubleFunction kilowatts) {
		final MachineKind kind = new MachineKind(namespace, name, energy, needs, kilowatts);
		for (int size = smallest; size <= largest && size > 0; size++) {
			kind.layouts.add(new Layout(kind, size, layout.apply(size)));
		}
		ALL.add(kind);
		return kind;
	}

	private static MachineKind single(final String name, final Energy energy, final double kilowatts) {
		return large(Reticula.MOD_ID, name, energy, 0, 0, List::of, size -> Map.of(), size -> kilowatts);
	}

	public static List<MachineKind> values() {
		return Collections.unmodifiableList(ALL);
	}

	public MachineKind work(final Work work) {
		this.work = work;
		return this;
	}

	public MachineKind onlyIf(final Condition condition, final String refusal) {
		this.condition = condition;
		this.refusal = refusal;
		return this;
	}

	public MachineKind boost(final Boost boost) {
		this.boost = boost;
		return this;
	}

	/** Where its fluids come out. @param byFloor whether each floor only gives what collects there */
	public MachineKind outlet(final Supplier<Block> outlet, final boolean byFloor, final Work afterPouring) {
		this.outlet = outlet;
		this.byFloor = byFloor;
		this.afterPouring = afterPouring;
		return this;
	}

	/** What it can use at most, which is also how fast it works. */
	public double kilowatts(final int size) {
		return this.kilowatts.applyAsDouble(size);
	}

	public Energy energy() {
		return this.energy;
	}

	/** Blocks that have to be somewhere in it, but may go in any place that takes them. */
	List<Block> needs() {
		return this.needs.get();
	}

	/** Every size, smallest first. */
	List<Layout> layouts() {
		return this.layouts;
	}

	void showWork(final ServerLevel level, final BlockPos pos, final Structure machine) {
		this.work.at(level, pos, machine);
	}

	void poured(final ServerLevel level, final BlockPos pos, final Structure machine) {
		this.afterPouring.at(level, pos, machine);
	}

	boolean canRun(final ServerLevel level, final BlockPos pos) {
		return this.condition.met(level, pos);
	}

	String refusal() {
		return this.refusal;
	}

	double boosted(final ServerLevel level, final Structure machine, final double seconds) {
		return this.boost.of(level, machine, seconds);
	}

	@org.jspecify.annotations.Nullable Block outletBlock() {
		return this.outlet.get();
	}

	boolean byFloor() {
		return this.byFloor;
	}

	public Component title() {
		return Component.translatable("machine." + this.namespace + "." + this.name);
	}

	public String getSerializedName() {
		return this.name;
	}

	@Override
	public String toString() {
		return this.name;
	}

	public static void show(final ServerLevel level, final Structure machine, final Block where, final ParticleOptions particle, final int count,
			final SoundEvent sound, final float volume, final float pitch) {
		final List<BlockPos> blocks = machine.all(level, where);
		for (final BlockPos block : blocks) {
			level.sendParticles(particle, block.getX() + 0.5, block.getY() + 1.1, block.getZ() + 0.5, count, 0.25, 0.05, 0.25, 0.02);
		}
		if (!blocks.isEmpty()) {
			level.playSound(null, blocks.getFirst(), sound, SoundSource.BLOCKS, volume, pitch);
		}
	}

	/** Both ends count. */
	public static void fill(final Map<BlockPos, Slot> slots, final int x0, final int x1, final int y0, final int y1, final int z0, final int z1, final Slot slot) {
		for (int y = y0; y <= y1; y++) {
			for (int z = z0; z <= z1; z++) {
				for (int x = x0; x <= x1; x++) {
					slots.put(new BlockPos(x, y, z), slot);
				}
			}
		}
	}

	public static void set(final Map<BlockPos, Slot> slots, final int x, final int y, final int z, final Slot slot) {
		slots.put(new BlockPos(x, y, z), slot);
	}

	private static Map<BlockPos, Slot> hammer(final int rails) {
		final Map<BlockPos, Slot> slots = new LinkedHashMap<>();
		fill(slots, 0, 4, 0, 0, 0, 2, Slot.CASING);
		set(slots, 1, 0, 2, Slot.CONTROLS);
		fill(slots, 1, 3, 1, 1, 1, 1, Slot.ANVIL);
		for (int y = 1; y <= rails; y++) {
			set(slots, 0, y, 1, Slot.GUIDE_RAIL);
			set(slots, 4, y, 1, Slot.GUIDE_RAIL);
		}
		fill(slots, 1, 3, 2, rails - 3, 1, 1, Slot.EMPTY);
		fill(slots, 1, 3, rails - 2, rails - 1, 1, 1, Slot.WEIGHT);
		set(slots, 1, rails, 1, Slot.CHAIN);
		set(slots, 3, rails, 1, Slot.CHAIN);
		fill(slots, 0, 4, rails + 1, rails + 1, 1, 1, Slot.BEAM_END);
		set(slots, 2, rails + 1, 1, Slot.LID);
		return slots;
	}

	private static Map<BlockPos, Slot> winder(final int drum) {
		final Map<BlockPos, Slot> slots = new LinkedHashMap<>();
		final int end = drum + 1;
		fill(slots, 0, end, 0, 0, 0, 1, Slot.CASING);
		set(slots, 1, 0, 1, Slot.CONTROLS);
		set(slots, 0, 1, 1, Slot.CASING);
		fill(slots, 1, drum, 1, 1, 1, 1, Slot.DRUM);
		set(slots, end, 1, 1, Slot.CASING);
		fill(slots, 0, end, 1, 2, 0, 0, Slot.GUIDE_RAIL);
		fill(slots, 1, drum, 1, 2, 0, 0, Slot.SPOOL);
		fill(slots, 0, end, 3, 3, 0, 0, Slot.RIBBED);
		set(slots, (end + 1) / 2, 3, 1, Slot.FEEDER);
		return slots;
	}

	/** Five blocks square without its corners. */
	private static Map<BlockPos, Slot> furnace(final int size) {
		final Map<BlockPos, Slot> slots = new LinkedHashMap<>();
		fill(slots, 0, 4, 0, 0, 0, 4, Slot.CASING);
		set(slots, 1, 0, 4, Slot.CONTROLS);
		fill(slots, 0, 4, 1, 2, 0, 4, Slot.BRICKS);
		fill(slots, 1, 3, 1, 2, 1, 3, Slot.EMPTY);
		set(slots, 2, 1, 4, Slot.TAP);
		set(slots, 4, 2, 2, Slot.DOOR);
		fill(slots, 0, 4, 3, 3, 0, 4, Slot.RIBBED);
		fill(slots, 1, 3, 3, 3, 1, 3, Slot.LID);
		set(slots, 2, 3, 2, Slot.SCRAP_HATCH);
		slots.keySet().removeIf(pos -> (pos.getX() == 0 || pos.getX() == 4) && (pos.getZ() == 0 || pos.getZ() == 4));
		for (final BlockPos rod : List.of(new BlockPos(1, 3, 3), new BlockPos(3, 3, 3), new BlockPos(2, 3, 1))) {
			slots.put(rod, Slot.ROD_PORT);
			slots.put(rod.above(), Slot.ROD);
			slots.put(rod.above(2), Slot.CLAMP);
		}
		fill(slots, 1, 1, 5, 5, 1, 2, Slot.COPPER_BAR);
		fill(slots, 3, 3, 5, 5, 1, 2, Slot.COPPER_BAR);
		return slots;
	}
}
