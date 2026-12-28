package usa.reticula.blocks.custom.smelting.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;

import net.minecraft.resources.Identifier;

import usa.reticula.blocks.custom.smelting.MoltenMetal;

/**
 * Draws molten metal as a flat-shaded, full-bright box - the smelter interior, casting fills and faucet streams all
 * share it. Each metal has its own lava-style texture ({@code block/molten_<metal>}, see blockbench/molten_textures.py);
 * those live in the block atlas rather than being bound directly, because only atlas sprites animate. Faces are cut
 * at block boundaries so the texture tiles once per block like lava instead of stretching across a wide smelter.
 * Submitted as custom geometry the way {@code BeaconRenderer} draws its beam; each face goes out in both windings so
 * it shows from inside the smelter as well as from outside.
 */
public final class MoltenGeometry {
	private static final RenderType RENDER_TYPE = RenderTypes.entitySolid(TextureAtlas.LOCATION_BLOCKS);
	private static final int FULL_BRIGHT = 0xF000F0;
	private static final RenderType TRANSLUCENT_RENDER_TYPE = RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);

	/** Maps a point on a face, given in the face's two in-plane axes, to x/y/z. */
	@FunctionalInterface
	private interface Plane {
		void put(float a, float b, float[] out);
	}

	/** The metal's animated texture in the block atlas; {@code SmelterScreen} tiles it into its gauge too. */
	public static SpriteId spriteId(final MoltenMetal metal) {
		return new SpriteId(TextureAtlas.LOCATION_BLOCKS, textureId(metal));
	}

	/** As above, without the atlas. */
	public static Identifier textureId(final MoltenMetal metal) {
		return metal.texture();
	}

	public static void box(final SubmitNodeCollector collector, final PoseStack poseStack, final SpriteGetter sprites, final MoltenMetal metal,
			final float x0, final float y0, final float z0, final float x1, final float y1, final float z1, final boolean sides) {
		box(collector, poseStack, sprites, metal, x0, y0, z0, x1, y1, z1, sides, 1.0F);
	}

	/**
	 * As above, at {@code opacity} (0-1): casting fades its pour out as the result cools in underneath. Below 1 it draws
	 * with {@link #TRANSLUCENT_RENDER_TYPE} so the alpha takes effect; it stays full bright throughout.
	 */
	public static void box(final SubmitNodeCollector collector, final PoseStack poseStack, final SpriteGetter sprites, final MoltenMetal metal,
			final float x0, final float y0, final float z0, final float x1, final float y1, final float z1, final boolean sides, final float opacity) {
		box(collector, poseStack, sprites.get(spriteId(metal)), x0, y0, z0, x1, y1, z1, sides, opacity);
	}

	/** As above with any block-atlas sprite: {@code SmelterTankRenderer} draws vanilla lava with it. */
	public static void box(final SubmitNodeCollector collector, final PoseStack poseStack, final TextureAtlasSprite sprite,
			final float x0, final float y0, final float z0, final float x1, final float y1, final float z1, final boolean sides, final float opacity) {
		final int color = Math.round(255 * Math.clamp(opacity, 0.0F, 1.0F)) << 24 | 0xFFFFFF;
		collector.submitCustomGeometry(poseStack, opacity < 1.0F ? TRANSLUCENT_RENDER_TYPE : RENDER_TYPE, (pose, buffer) -> {
			face(pose, buffer, sprite, x0, x1, z0, z1, (a, b, out) -> set(out, a, y1, b), 0.0F, 1.0F, 0.0F, color);
			if (sides) {
				face(pose, buffer, sprite, x0, x1, y0, y1, (a, b, out) -> set(out, a, b, z0), 0.0F, 0.0F, -1.0F, color);
				face(pose, buffer, sprite, x0, x1, y0, y1, (a, b, out) -> set(out, a, b, z1), 0.0F, 0.0F, 1.0F, color);
				face(pose, buffer, sprite, z0, z1, y0, y1, (a, b, out) -> set(out, x0, b, a), -1.0F, 0.0F, 0.0F, color);
				face(pose, buffer, sprite, z0, z1, y0, y1, (a, b, out) -> set(out, x1, b, a), 1.0F, 0.0F, 0.0F, color);
			}
		});
	}

	private static void set(final float[] out, final float x, final float y, final float z) {
		out[0] = x;
		out[1] = y;
		out[2] = z;
	}

	/** Splits the face into per-block cells; each cell samples the part of the sprite its block position covers. */
	private static void face(final PoseStack.Pose pose, final VertexConsumer buffer, final TextureAtlasSprite sprite, final float a0, final float a1,
			final float b0, final float b1, final Plane plane, final float nx, final float ny, final float nz, final int color) {
		final float[] p = new float[3];
		for (float ca = a0; ca < a1; ca = nextCell(ca)) {
			final float ca1 = Math.min(a1, nextCell(ca));
			final float baseA = (float) Math.floor(ca);
			for (float cb = b0; cb < b1; cb = nextCell(cb)) {
				final float cb1 = Math.min(b1, nextCell(cb));
				final float baseB = (float) Math.floor(cb);
				final float u0 = sprite.getU(ca - baseA);
				final float u1 = sprite.getU(ca1 - baseA);
				// V grows downward in the texture, so the higher edge of the cell takes the smaller V.
				final float v0 = sprite.getV(1.0F - (cb1 - baseB));
				final float v1 = sprite.getV(1.0F - (cb - baseB));
				final float[][] corners = new float[4][];
				plane.put(ca, cb, p);
				corners[0] = p.clone();
				plane.put(ca, cb1, p);
				corners[1] = p.clone();
				plane.put(ca1, cb1, p);
				corners[2] = p.clone();
				plane.put(ca1, cb, p);
				corners[3] = p.clone();
				final float[][] uvs = {{u0, v1}, {u0, v0}, {u1, v0}, {u1, v1}};
				for (int i = 0; i < 4; i++) {
					vertex(pose, buffer, corners[i], uvs[i], nx, ny, nz, color);
				}
				for (int i = 3; i >= 0; i--) {
					vertex(pose, buffer, corners[i], uvs[i], -nx, -ny, -nz, color);
				}
			}
		}
	}

	private static float nextCell(final float value) {
		return (float) Math.floor(value) + 1.0F;
	}

	private static void vertex(final PoseStack.Pose pose, final VertexConsumer buffer, final float[] position, final float[] uv, final float nx,
			final float ny, final float nz, final int color) {
		buffer.addVertex(pose, position[0], position[1], position[2]).setColor(color).setUv(uv[0], uv[1]).setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(FULL_BRIGHT).setNormal(pose, nx, ny, nz);
	}

	private MoltenGeometry() {
	}
}
