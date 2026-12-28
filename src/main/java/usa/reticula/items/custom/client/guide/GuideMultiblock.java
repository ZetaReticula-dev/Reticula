package usa.reticula.items.custom.client.guide;

import net.minecraft.world.level.block.Blocks;
import usa.reticula.blocks.custom.power.LineBlock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A structure for a multiblock page, written like Patchouli's: {@code pattern} is a list of layers from the top down, each a list
 * of rows (north to south) of characters (west to east); {@code mapping} maps each character to a block state string as the
 * {@code /setblock} command takes it ({@code "reticula:brick_furnace[facing=south,lit=true]"}). Space and {@code _} are air.
 */
public record GuideMultiblock(List<Placed> blocks, int sizeX, int sizeY, int sizeZ, boolean turns) {
	public record Placed(BlockPos pos, BlockState state) {
	}

	public static GuideMultiblock parse(final JsonObject json) {
		final Map<Character, BlockState> mapping = new HashMap<>();
		for (final Map.Entry<String, JsonElement> entry : json.getAsJsonObject("mapping").entrySet()) {
			if (entry.getKey().length() != 1) {
				throw new JsonParseException("Multiblock mapping keys must be one character: '" + entry.getKey() + "'");
			}
			try {
				mapping.put(entry.getKey().charAt(0), BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, entry.getValue().getAsString(), false).blockState());
			} catch (final CommandSyntaxException exception) {
				throw new JsonParseException("Bad block state '" + entry.getValue().getAsString() + "': " + exception.getMessage());
			}
		}
		final JsonArray layers = json.getAsJsonArray("pattern");
		final int sizeY = layers.size();
		int sizeX = 0;
		int sizeZ = 0;
		final List<Placed> blocks = new ArrayList<>();
		for (int layer = 0; layer < sizeY; layer++) {
			final int y = sizeY - 1 - layer;
			final JsonArray rows = layers.get(layer).getAsJsonArray();
			sizeZ = Math.max(sizeZ, rows.size());
			for (int z = 0; z < rows.size(); z++) {
				final String row = rows.get(z).getAsString();
				sizeX = Math.max(sizeX, row.length());
				for (int x = 0; x < row.length(); x++) {
					final char symbol = row.charAt(x);
					if (symbol == ' ' || symbol == '_') {
						continue;
					}
					final BlockState state = mapping.get(symbol);
					if (state == null) {
						throw new JsonParseException("Multiblock pattern uses '" + symbol + "', which isn't in its mapping");
					}
					blocks.add(new Placed(new BlockPos(x, y, z), state));
				}
			}
		}
		return new GuideMultiblock(joinedUp(blocks), sizeX, sizeY, sizeZ, json.has("turns") && json.get("turns").getAsBoolean());
	}

	/** Cables and pipes are written without their arms, and get them from what's next to them, as they would in the world. */
	private static List<Placed> joinedUp(final List<Placed> blocks) {
		final Map<BlockPos, BlockState> at = new HashMap<>();
		blocks.forEach(placed -> at.put(placed.pos(), placed.state()));
		return blocks.stream().map(placed -> placed.state().getBlock() instanceof LineBlock line
				? new Placed(placed.pos(), line.joinedUp(placed.state(), side -> at.getOrDefault(placed.pos().relative(side), Blocks.AIR.defaultBlockState())))
				: placed).toList();
	}
}
