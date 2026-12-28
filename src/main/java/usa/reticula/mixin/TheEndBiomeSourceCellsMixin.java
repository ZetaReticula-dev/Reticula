package usa.reticula.mixin;

import java.util.List;
import java.util.stream.Stream;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.biome.TheEndBiomeSource;

import usa.reticula.worldgen.EndBiomeCells;
import usa.reticula.worldgen.ReticulaBiomes;

/**
 * Extends {@code TheEndBiomeSource#createResolver} so the alien outer-End biomes are laid out in independent cells
 * ({@link EndBiomeCells}) instead of Fabric's nested bands: wherever vanilla's own pick is end highlands, midlands or
 * barrens, the cell's biome replaces it. The central island and small end islands are left alone, and so is anything
 * another mod's Fabric replacement put there. Also extends {@code TheEndBiomeSource#create}, the one place the source
 * is built (vanilla's codec and Fabric's both call it), to look up our three biome holders from the same registry.
 *
 * <p>Also extends {@code TheEndBiomeSource#collectPossibleBiomes} to add our three biomes to the source's
 * possible-biome set, which {@code /locate} filters by before searching and the feature sorter reads to order every
 * biome's features. Fabric adds biomes registered through {@code TheEndBiomes} to that set as well, but it decides
 * whether to once, from per-source fields that aren't thread-safe. In dev-server tests the set sometimes lacked our
 * biomes for the whole session, depending on what first read it, so {@code /locate} found nothing. Vanilla's own
 * collection is computed once and memoised, so adding to it is reliable.
 *
 * <p>A mixin because nothing else can change how the End picks biomes: Fabric's {@code TheEndBiomes} only offers its
 * single-noise weighted picker, and the End's biome source type is not data-driven. The biomes stay registered with
 * Fabric as midlands and barrens of themselves, which Fabric never picks, so its own set and maps agree with ours.
 *
 * <p>The resolver is wrapped rather than injecting into {@code getNoiseBiome}, because Fabric's own hook at that method's
 * return always cancels: whichever mixin is applied first wins, and Fabric Loader shuffles the mod order on every
 * dev launch, so our biomes were missing from the whole session about half the time. Everything that asks for a biome
 * (chunk generation, {@code /locate}, structures) goes through {@code createResolver}, which Fabric doesn't touch, so the
 * wrapper always sees the final vanilla/Fabric pick.
 */
@Mixin(TheEndBiomeSource.class)
public abstract class TheEndBiomeSourceCellsMixin {
	@Unique
	private List<Holder<Biome>> reticula$cellBiomes;

	@Inject(method = "create", at = @At("RETURN"))
	private static void reticula$lookUpCellBiomes(final HolderGetter<Biome> biomes, final CallbackInfoReturnable<TheEndBiomeSource> cir) {
		((TheEndBiomeSourceCellsMixin) (Object) cir.getReturnValue()).reticula$cellBiomes = List.of(
				biomes.getOrThrow(ReticulaBiomes.QUELLMIRE),
				biomes.getOrThrow(ReticulaBiomes.HALO_EXPANSE),
				biomes.getOrThrow(ReticulaBiomes.VESH_COILS));
	}

	@Inject(method = "collectPossibleBiomes", at = @At("RETURN"), cancellable = true)
	private void reticula$addCellBiomes(final CallbackInfoReturnable<Stream<Holder<Biome>>> cir) {
		if (this.reticula$cellBiomes != null) {
			cir.setReturnValue(Stream.concat(cir.getReturnValue(), this.reticula$cellBiomes.stream()));
		}
	}

	@Inject(method = "createResolver", at = @At("RETURN"), cancellable = true)
	private void reticula$pickCellBiomes(final Climate.Sampler sampler, final CallbackInfoReturnable<NoiseBiomeResolver> cir) {
		final List<Holder<Biome>> cellBiomes = this.reticula$cellBiomes;
		if (cellBiomes == null) {
			return;
		}
		final NoiseBiomeResolver original = cir.getReturnValue();
		cir.setReturnValue((quartX, quartY, quartZ) -> {
			final Holder<Biome> picked = original.getNoiseBiome(quartX, quartY, quartZ);
			if (!picked.is(Biomes.END_HIGHLANDS) && !picked.is(Biomes.END_MIDLANDS) && !picked.is(Biomes.END_BARRENS)) {
				return picked;
			}
			final int cell = EndBiomeCells.pick(quartX, quartZ);
			return cell == EndBiomeCells.VANILLA ? picked : cellBiomes.get(cell);
		});
	}
}
