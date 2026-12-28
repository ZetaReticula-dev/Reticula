package usa.reticula.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.util.Mth;

import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Darkens and thickens underwater fog the further the camera sinks below sea level, extending
 * {@link WaterFogEnvironment#getBaseColor} and {@link WaterFogEnvironment#setupFog}. Biome attributes can only set one
 * fog color/distance per biome, and vanilla's only depth darkening is the void fade near the world bottom, so the
 * deepened ocean floors (see the {@code overworld/offset} override) would otherwise look as bright as the shallows.
 * Water vision (conduit, night vision) is applied by {@code FogRenderer} after this, so it still cuts through.
 */
@Mixin(WaterFogEnvironment.class)
public abstract class WaterFogEnvironmentAbyssMixin {
	@Unique
	private static final float reticula$DARKEN_START_DEPTH = 20.0F;
	@Unique
	private static final float reticula$DARKEN_FULL_DEPTH = 100.0F;
	@Unique
	private static final float reticula$MIN_BRIGHTNESS = 0.12F;
	@Unique
	private static final float reticula$MIN_FOG_END_SCALE = 0.45F;

	@Inject(method = "getBaseColor", at = @At("RETURN"), cancellable = true)
	private void reticula$darkenWithDepth(final ClientLevel level, final Camera camera, final int renderDistance, final float partialTicks, final CallbackInfoReturnable<Vector3fc> cir) {
		final float abyss = reticula$abyss(level, camera);
		if (abyss > 0.0F) {
			final float brightness = Mth.lerp(abyss, 1.0F, reticula$MIN_BRIGHTNESS);
			cir.setReturnValue(new Vector3f(cir.getReturnValue()).mul(brightness));
		}
	}

	@Inject(method = "setupFog", at = @At("TAIL"))
	private void reticula$thickenWithDepth(final FogData fog, final Camera camera, final ClientLevel level, final float renderDistance, final DeltaTracker deltaTracker, final CallbackInfo ci) {
		final float abyss = reticula$abyss(level, camera);
		if (abyss > 0.0F) {
			final float scale = Mth.lerp(abyss, 1.0F, reticula$MIN_FOG_END_SCALE);
			fog.environmentalEnd *= scale;
			fog.skyEnd = fog.environmentalEnd;
			fog.cloudEnd = fog.environmentalEnd;
		}
	}

	@Unique
	private static float reticula$abyss(final ClientLevel level, final Camera camera) {
		final float depth = level.getSeaLevel() - (float) camera.position().y;
		return Math.clamp((depth - reticula$DARKEN_START_DEPTH) / (reticula$DARKEN_FULL_DEPTH - reticula$DARKEN_START_DEPTH), 0.0F, 1.0F);
	}
}
