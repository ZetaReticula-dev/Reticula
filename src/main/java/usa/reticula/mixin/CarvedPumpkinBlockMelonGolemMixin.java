package usa.reticula.mixin;

import java.util.function.Predicate;

import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * Widens {@code CarvedPumpkinBlock.PUMPKINS_PREDICATE} - the "head" check shared by the snow, iron and copper golem
 * patterns - to also accept {@link ReticulaBlocks#CARVED_MELON} and {@link ReticulaBlocks#JACK_O_MELON}.
 *
 * <p>Both melon blocks already are {@code CarvedPumpkinBlock}s, so their {@code onPlace} runs the golem check; only
 * this predicate hard-codes the two vanilla blocks. It's a private static lambda, so the field is reassigned at the
 * end of {@code <clinit>} rather than duplicating the whole pattern/spawn logic. The added lambda only reads
 * {@code ReticulaBlocks} when a golem check runs, long after this mod's blocks are registered.
 */
@Mixin(CarvedPumpkinBlock.class)
public abstract class CarvedPumpkinBlockMelonGolemMixin {
	@Shadow
	@Final
	@Mutable
	private static Predicate<BlockState> PUMPKINS_PREDICATE;

	@Inject(method = "<clinit>", at = @At("TAIL"))
	private static void reticula$acceptCarvedMelons(final CallbackInfo ci) {
		PUMPKINS_PREDICATE = PUMPKINS_PREDICATE.or(state -> state.is(ReticulaBlocks.CARVED_MELON) || state.is(ReticulaBlocks.JACK_O_MELON));
	}
}
