package usa.reticula.blocks.custom.farming;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * A plant that can share its block with a trellis, the way a waterlogged block shares its with water. The block adds
 * {@link #TRELLIS} to its state; {@link TrellisBlock} handles planting into a trellis and putting one behind a plant.
 */
public interface TrellisLoggable {
	EnumProperty<Trellis> TRELLIS = EnumProperty.create("trellis", Trellis.class);

	static boolean isLogged(final BlockState state) {
		return state.getValue(TRELLIS) != Trellis.NONE;
	}

	/** The bare trellis left standing when the plant goes. */
	static BlockState trellisLeftBy(final BlockState state) {
		return ReticulaBlocks.TRELLIS.defaultBlockState().setValue(TrellisBlock.AXIS, state.getValue(TRELLIS).axis());
	}

	/** {@code plant} holding the trellis that {@code existing} is or holds, if any. */
	static BlockState withTrellisFrom(final BlockState plant, final BlockState existing) {
		if (existing.is(ReticulaBlocks.TRELLIS)) {
			return plant.setValue(TRELLIS, Trellis.of(existing.getValue(TrellisBlock.AXIS)));
		}
		return existing.getBlock() instanceof TrellisLoggable ? plant.setValue(TRELLIS, existing.getValue(TRELLIS)) : plant;
	}

	static boolean isPlantItem(final ItemStack stack) {
		return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof TrellisLoggable;
	}

	enum Trellis implements StringRepresentable {
		NONE("none", null),
		X("x", Direction.Axis.X),
		Z("z", Direction.Axis.Z);

		private final String name;
		private final Direction.@Nullable Axis axis;

		Trellis(final String name, final Direction.@Nullable Axis axis) {
			this.name = name;
			this.axis = axis;
		}

		public static Trellis of(final Direction.Axis axis) {
			return axis == Direction.Axis.X ? X : Z;
		}

		public Direction.Axis axis() {
			return this.axis == null ? Direction.Axis.X : this.axis;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}
}
