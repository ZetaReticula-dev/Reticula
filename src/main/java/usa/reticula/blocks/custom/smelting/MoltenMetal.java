package usa.reticula.blocks.custom.smelting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import io.netty.buffer.ByteBuf;

import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * A metal (or glass, which melts and pours the same way) as it exists inside a smelter, casting block or faucet stream:
 * an amount in millibuckets, 90 per ingot, 10 per nugget, 810 per block and 1000 per bucket; glass counts 90 per pane
 * and 360 per block, so every amount stays a multiple of an ingot's. Smelters, casting blocks and faucet streams only ever hold amounts; what a
 * pour makes is data ({@link CastingTableRecipe}, {@link CastingBasinRecipe}). The one way out into the world is a
 * molten bucket filled on a casting table; emptied, it places the metal's liquid block, which can't be scooped back up. Its {@code pouringTemperature} decides which smelter
 * tiers can melt it and how fast ({@link SmelterTier#canMelt}, {@link SmelterTier#speed}), and its recipes' default
 * melt time ({@link MeltingRecipe#defaultTime}).
 *
 * <p>Other mods add their own with {@link #register} while they start up.
 */
public final class MoltenMetal {
	private static final List<MoltenMetal> METALS = new ArrayList<>();

	public static final MoltenMetal COPPER = register("copper", 0xC44912, 1175, () -> ReticulaBlocks.MOLTEN_COPPER);
	public static final MoltenMetal GOLD = register("gold", 0xE5932A, 1125, () -> ReticulaBlocks.MOLTEN_GOLD);
	public static final MoltenMetal IRON = register("iron", 0xA22312, 1625, () -> ReticulaBlocks.MOLTEN_IRON);
	public static final MoltenMetal DEBRIS = register("debris", 0x823D1D, 1750, () -> ReticulaBlocks.MOLTEN_DEBRIS);
	public static final MoltenMetal NETHERITE = register("netherite", 0x402421, 1850, () -> ReticulaBlocks.MOLTEN_NETHERITE);
	public static final MoltenMetal STEEL = register("steel", 0xD9935C, 1600, () -> ReticulaBlocks.MOLTEN_STEEL);
	/** Until it has a texture of its own, molten glass borrows vanilla's lava (same size and frames). */
	public static final MoltenMetal GLASS = register(Reticula.id("glass"), 0xEDB45A, 1100, () -> ReticulaBlocks.MOLTEN_GLASS,
			Identifier.withDefaultNamespace("block/lava_still"));
	// Tin and zinc melt at 232 and 420, nickel at 1455; their copper alloys pour somewhere in between. Until they have textures of their own, all but
	// brass borrow those of the closest metal.
	public static final MoltenMetal TIN = register(Reticula.id("tin"), 0xD0ACA1, 300, () -> ReticulaBlocks.MOLTEN_TIN,
			Reticula.id("block/molten_steel"));
	public static final MoltenMetal ZINC = register(Reticula.id("zinc"), 0xD4B685, 480, () -> ReticulaBlocks.MOLTEN_ZINC,
			Reticula.id("block/molten_steel"));
	public static final MoltenMetal NICKEL = register(Reticula.id("nickel"), 0xC55829, 1550, () -> ReticulaBlocks.MOLTEN_NICKEL,
			Reticula.id("block/molten_iron"));
	public static final MoltenMetal BRONZE = register(Reticula.id("bronze"), 0xB86418, 1100, () -> ReticulaBlocks.MOLTEN_BRONZE,
			Reticula.id("block/molten_copper"));
	public static final MoltenMetal BRASS = register(Reticula.id("brass"), 0xDCA24B, 1050, () -> ReticulaBlocks.MOLTEN_BRASS,
			Reticula.id("block/molten_brass"));
	public static final MoltenMetal CUPRONICKEL = register(Reticula.id("cupronickel"), 0xDC8056, 1300, () -> ReticulaBlocks.MOLTEN_CUPRONICKEL,
			Reticula.id("block/molten_copper"));

	/**
	 * What the numbers in worlds saved before 2026-12-27 mean: until then this was an enum, and saves held the ordinal. The metals after
	 * glass moved to Mostly Airtight for a day; chrome and stainless steel still live there.
	 */
	private static final List<String> OLD_ORDER = List.of("copper", "gold", "iron", "debris", "netherite", "steel", "glass", "tin", "zinc", "nickel",
			"bronze", "brass", "cupronickel", "chrome", "stainless_steel");

	/** By id, as casting recipes write it. Ours go without their namespace ("copper"), other mods' with it ("mostly_airtight:tin"). */
	public static final Codec<MoltenMetal> CODEC = Codec.STRING.comapFlatMap(name -> {
		final MoltenMetal metal = byName(name);
		return metal == null ? DataResult.error(() -> "Unknown molten metal: " + name) : DataResult.success(metal);
	}, MoltenMetal::getSerializedName);
	public static final StreamCodec<ByteBuf, MoltenMetal> STREAM_CODEC = Identifier.STREAM_CODEC.map(MoltenMetal::byId, MoltenMetal::id);

	public static final int NUGGET = 10;
	public static final int INGOT = 90;
	public static final int BLOCK = 810;
	public static final int BUCKET = 1000;
	public static final int GLASS_PANE = 90;
	public static final int GLASS_BLOCK = 360;

	private final Identifier id;
	private final int index;
	private final int color;
	private final int pouringTemperature;
	private final Supplier<Block> liquidBlock;
	private final Identifier texture;

	private MoltenMetal(final Identifier id, final int index, final int color, final int pouringTemperature, final Supplier<Block> liquidBlock,
			final Identifier texture) {
		this.id = id;
		this.index = index;
		this.color = color;
		this.pouringTemperature = pouringTemperature;
		this.liquidBlock = liquidBlock;
		this.texture = texture;
	}

	private static MoltenMetal register(final String name, final int color, final int pouringTemperature, final Supplier<Block> liquidBlock) {
		return register(Reticula.id(name), color, pouringTemperature, liquidBlock, Reticula.id("block/molten_" + name));
	}

	/**
	 * Has to be called while mods start up, before any smelter exists.
	 *
	 * @param color RGB, see {@link #color}
	 * @param pouringTemperature in °C, see {@link #pouringTemperature}
	 * @param liquidBlock the block its bucket places; only asked for later, so it may not exist yet
	 * @param texture an animated texture in the block atlas, without {@code textures/} and {@code .png}
	 */
	public static MoltenMetal register(final Identifier id, final int color, final int pouringTemperature, final Supplier<Block> liquidBlock,
			final Identifier texture) {
		if (byId(id) != null) {
			throw new IllegalStateException("Molten metal registered twice: " + id);
		}
		final MoltenMetal metal = new MoltenMetal(id, METALS.size(), color, pouringTemperature, liquidBlock, texture);
		METALS.add(metal);
		return metal;
	}

	/** Every metal, ours first. */
	public static List<MoltenMetal> all() {
		return Collections.unmodifiableList(METALS);
	}

	public Identifier id() {
		return this.id;
	}

	/** Its place in {@link #all}, for menus. It isn't saved, because it depends on which mods are installed. */
	public int index() {
		return this.index;
	}

	public String getName() {
		return this.id.getPath();
	}

	public String getSerializedName() {
		return this.id.getNamespace().equals(Reticula.MOD_ID) ? this.id.getPath() : this.id.toString();
	}

	public Identifier texture() {
		return this.texture;
	}

	/** RGB, no alpha: the average of its red-hot molten texture (the guide book draws it as a swatch). */
	public int color() {
		return this.color;
	}

	/**
	 * In °C: how hot the metal has to get to be runny enough to pour, a little above its melting point (copper melts at
	 * 1085, gold 1064, iron 1538; these are typical foundry pouring temperatures). Made up for debris and netherite, kept
	 * at or under the cinder smelter's maximum so it can melt them. Steel
	 * pours at about 1600 (carbon lowers iron's melting point), so a fireclay smelter, which makes it, can melt it back.
	 * Glass has no melting point; it is worked and poured at around 1100.
	 */
	public int pouringTemperature() {
		return this.pouringTemperature;
	}

	public Component displayName() {
		return Component.translatable("molten_metal." + this.id.getNamespace() + "." + this.id.getPath());
	}

	public Block liquidBlock() {
		return this.liquidBlock.get();
	}

	@Override
	public String toString() {
		return this.id.toString();
	}

	public static @Nullable MoltenMetal byIndex(final int index) {
		return index >= 0 && index < METALS.size() ? METALS.get(index) : null;
	}

	public static @Nullable MoltenMetal byId(final Identifier id) {
		for (final MoltenMetal metal : METALS) {
			if (metal.id.equals(id)) {
				return metal;
			}
		}
		return null;
	}

	/** The other way round from {@link #getSerializedName}. */
	public static @Nullable MoltenMetal byName(final String name) {
		final Identifier id = name.indexOf(':') < 0 ? Identifier.tryBuild(Reticula.MOD_ID, name) : Identifier.tryParse(name);
		return id == null ? null : byId(id);
	}

	/** See {@link #OLD_ORDER}. */
	static @Nullable MoltenMetal byOldNumber(final int number) {
		if (number < 0 || number >= OLD_ORDER.size()) {
			return null;
		}
		final String name = OLD_ORDER.get(number);
		return METALS.stream().filter(metal -> metal.getName().equals(name)).findFirst().orElse(null);
	}

	static void save(final ValueOutput output, final String key, final @Nullable MoltenMetal metal) {
		if (metal != null) {
			output.putString(key, metal.getSerializedName());
		}
	}

	static @Nullable MoltenMetal load(final ValueInput input, final String key) {
		return input.getString(key).map(MoltenMetal::byName).orElseGet(() -> byOldNumber(input.getIntOr(key, -1)));
	}
}
