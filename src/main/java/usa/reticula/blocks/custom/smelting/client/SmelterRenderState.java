package usa.reticula.blocks.custom.smelting.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

import usa.reticula.blocks.custom.smelting.MoltenMetal;

/** See {@link SmelterRenderer}. Boxes are relative to the control block, bottom layer first. */
public class SmelterRenderState extends BlockEntityRenderState {
	public final List<Layer> layers = new ArrayList<>();

	public record Layer(float x0, float y0, float z0, float x1, float y1, float z1, MoltenMetal metal) {
	}
}
