package usa.reticula.generator;

import java.util.Locale;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import usa.reticula.blocks.custom.fluid_tank.FluidTankBlock;

final class FluidTankModels {
	private static final int CAP = 4;
	private static final int WALL = 1;
	private static final double GLASS = 0.9;
	private static final double SHEET_UV = 0.25;
	private static final double WINDOW_UV = 0.5;
	private static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
	private static final BooleanProperty[] JOINED = {FluidTankBlock.NORTH, FluidTankBlock.EAST, FluidTankBlock.SOUTH, FluidTankBlock.WEST};

	private enum Place {
		SINGLE(false, false),
		FIRST(false, true),
		MIDDLE(true, true),
		LAST(true, false);

		private final boolean joinedBefore;
		private final boolean joinedAfter;

		Place(final boolean joinedBefore, final boolean joinedAfter) {
			this.joinedBefore = joinedBefore;
			this.joinedAfter = joinedAfter;
		}

		private String id() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	private enum Lid {
		ONE(Place.SINGLE),
		TWO(Place.FIRST, Place.LAST),
		THREE(Place.FIRST, Place.MIDDLE, Place.LAST);

		private final Place[] places;

		Lid(final Place... places) {
			this.places = places;
		}
	}

	static void create(final BlockModelGenerators generators, final Block tank) {
		final MultiPartGenerator parts = MultiPartGenerator.multiPart(tank);
		for (final Place column : Place.values()) {
			for (final Place row : Place.values()) {
				for (final boolean window : new boolean[] {false, true}) {
					final JsonArray elements = new JsonArray();
					addSide(elements, column, row, window, 0);
					final Identifier model = save(generators, tank, "_side_" + column.id() + "_" + row.id() + (window ? "_window" : ""), window, Lid.ONE, elements);
					for (int turns = 0; turns < SIDES.length; turns++) {
						parts.with(BlockModelGenerators.condition()
								.term(JOINED[turns], false)
								.term(JOINED[(turns + 1) % 4], column.joinedBefore)
								.term(JOINED[(turns + 3) % 4], column.joinedAfter)
								.term(FluidTankBlock.UP, row.joinedBefore)
								.term(FluidTankBlock.DOWN, row.joinedAfter)
								.term(FluidTankBlock.WINDOW, window), turned(model, turns));
					}
				}
			}
		}
		for (final Lid lid : Lid.values()) {
			for (int column = 0; column < lid.places.length; column++) {
				for (int row = 0; row < lid.places.length; row++) {
					final Place x = lid.places[column];
					final Place z = lid.places[row];
					for (final boolean top : new boolean[] {true, false}) {
						final JsonArray elements = new JsonArray();
						addCap(elements, lid, column, row, top);
						final String suffix = (top ? "_top_" : "_bottom_") + lid.places.length + "_" + x.id() + "_" + z.id();
						final ConditionBuilder condition = BlockModelGenerators.condition()
								.term(top ? FluidTankBlock.UP : FluidTankBlock.DOWN, false)
								.term(FluidTankBlock.WEST, x.joinedBefore)
								.term(FluidTankBlock.EAST, x.joinedAfter)
								.term(FluidTankBlock.NORTH, z.joinedBefore)
								.term(FluidTankBlock.SOUTH, z.joinedAfter)
								.term(FluidTankBlock.WIDE, lid == Lid.THREE);
						parts.with(condition, BlockModelGenerators.plainVariant(save(generators, tank, suffix, false, lid, elements)));
					}
				}
			}
		}
		generators.blockStateOutput.accept(parts);

		final JsonArray inventory = new JsonArray();
		for (int turns = 0; turns < SIDES.length; turns++) {
			addSide(inventory, Place.SINGLE, Place.SINGLE, true, turns);
		}
		addCap(inventory, Lid.ONE, 0, 0, true);
		addCap(inventory, Lid.ONE, 0, 0, false);
		generators.registerSimpleItemModel(tank, save(generators, tank, "_inventory", true, Lid.ONE, inventory));
	}

	private static MultiVariant turned(final Identifier model, final int turns) {
		final MultiVariant variant = BlockModelGenerators.plainVariant(model);
		return switch (turns) {
			case 1 -> variant.with(BlockModelGenerators.Y_ROT_90);
			case 2 -> variant.with(BlockModelGenerators.Y_ROT_180);
			case 3 -> variant.with(BlockModelGenerators.Y_ROT_270);
			default -> variant;
		};
	}

	private static void addSide(final JsonArray elements, final Place column, final Place row, final boolean window, final int turns) {
		final int left = column.ordinal() * 16;
		final int top = row.ordinal() * 16;
		if (!window) {
			addWall(elements, left, top, 0, 16, 0, 16, false, false, turns);
			return;
		}
		final int start = column == Place.LAST ? 0 : column == Place.FIRST ? 12 : 4;
		final int end = column == Place.LAST ? 4 : column == Place.FIRST ? 16 : 12;
		final int low = row.joinedAfter ? 0 : CAP;
		final int high = row.joinedBefore ? 16 : 16 - CAP;
		if (start > 0) {
			addWall(elements, left, top, 0, start, 0, 16, false, true, turns);
		}
		if (end < 16) {
			addWall(elements, left, top, end, 16, 0, 16, true, false, turns);
		}
		if (low > 0) {
			addWall(elements, left, top, start, end, 0, low, false, false, turns);
		}
		if (high < 16) {
			addWall(elements, left, top, start, end, high, 16, false, false, turns);
		}
		final int glassLeft = row.ordinal() * 8 + (column == Place.LAST ? 4 : 0);
		final JsonObject faces = new JsonObject();
		faces.add(side(0, turns), face("#window", null, WINDOW_UV, glassLeft, 16 - high, glassLeft + end - start, 16 - low));
		faces.add(side(2, turns), face("#window", null, WINDOW_UV, glassLeft + end - start, 16 - high, glassLeft, 16 - low));
		elements.add(element(16 - end, low, GLASS, 16 - start, high, GLASS, turns, faces));
	}

	private static void addWall(final JsonArray elements, final int left, final int top, final int start, final int end, final int low, final int high,
			final boolean openBefore, final boolean openAfter, final int turns) {
		final JsonObject faces = new JsonObject();
		faces.add(side(0, turns), face("#side", side(0, turns), SHEET_UV, left + start, top + 16 - high, left + end, top + 16 - low));
		faces.add(side(2, turns), face("#side", null, SHEET_UV, left + end, top + 16 - high, left + start, top + 16 - low));
		if (openBefore) {
			faces.add(side(1, turns), face("#side", null, SHEET_UV, left + start, top + 16 - high, left + start + WALL, top + 16 - low));
		}
		if (openAfter) {
			faces.add(side(3, turns), face("#side", null, SHEET_UV, left + end - WALL, top + 16 - high, left + end, top + 16 - low));
		}
		elements.add(element(16 - end, low, 0, 16 - start, high, WALL, turns, faces));
	}

	private static void addCap(final JsonArray elements, final Lid lid, final int column, final int row, final boolean top) {
		final int left = column * 16;
		final int upper = row * 16;
		final double scale = 1.0 / lid.places.length;
		final JsonObject faces = new JsonObject();
		if (top) {
			faces.add("up", face("#top", "up", scale, left, upper, left + 16, upper + 16));
			faces.add("down", face("#inside", null, 1, 0, 0, 16, 16));
		} else {
			faces.add("down", face("#top", "down", scale, left, upper + 16, left + 16, upper));
			faces.add("up", face("#inside", null, 1, 0, 0, 16, 16));
		}
		elements.add(element(0, top ? 16 - CAP : 0, 0, 16, top ? 16 : CAP, 16, 0, faces));
	}

	private static String side(final int side, final int turns) {
		return SIDES[(side + turns) % 4].getSerializedName();
	}

	private static JsonObject element(final double x0, final double y0, final double z0, final double x1, final double y1, final double z1, final int turns,
			final JsonObject faces) {
		double[] from = {x0, z0};
		double[] to = {x1, z1};
		for (int turn = 0; turn < turns; turn++) {
			final double[] turnedFrom = {16 - to[1], from[0]};
			final double[] turnedTo = {16 - from[1], to[0]};
			from = turnedFrom;
			to = turnedTo;
		}
		final JsonObject element = new JsonObject();
		element.add("from", numbers(from[0], y0, from[1]));
		element.add("to", numbers(to[0], y1, to[1]));
		element.add("faces", faces);
		return element;
	}

	private static JsonObject face(final String texture, final String cullface, final double scale, final int u0, final int v0, final int u1, final int v1) {
		final JsonObject face = new JsonObject();
		face.add("uv", numbers(u0 * scale, v0 * scale, u1 * scale, v1 * scale));
		face.addProperty("texture", texture);
		if (cullface != null) {
			face.addProperty("cullface", cullface);
		}
		return face;
	}

	private static JsonArray numbers(final double... values) {
		final JsonArray array = new JsonArray();
		for (final double value : values) {
			if (value == Math.rint(value)) {
				array.add((int) value);
			} else {
				array.add(value);
			}
		}
		return array;
	}

	private static Identifier save(final BlockModelGenerators generators, final Block tank, final String suffix, final boolean window, final Lid lid,
			final JsonArray elements) {
		final Identifier id = ModelLocationUtils.getModelLocation(tank, suffix);
		final Identifier base = ModelLocationUtils.getModelLocation(tank);
		final JsonObject textures = new JsonObject();
		textures.addProperty("particle", "#inside");
		textures.addProperty("side", base + (window ? "_side_window" : "_side"));
		textures.addProperty("top", switch (lid) {
			case ONE -> "minecraft:block/chiseled_copper";
			case TWO -> base + "_top_2x2";
			case THREE -> base + "_top_3x3";
		});
		textures.addProperty("window", base + "_window");
		textures.addProperty("inside", "minecraft:block/copper_block");
		final JsonObject model = new JsonObject();
		model.addProperty("parent", "minecraft:block/block");
		model.add("textures", textures);
		model.add("elements", elements);
		generators.modelOutput.accept(id, () -> model);
		return id;
	}

	private FluidTankModels() {
	}
}
