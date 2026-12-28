package usa.reticula.blocks.custom.client;

import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.resources.Identifier;

/** Adds the wood-specific chest sprite id on top of vanilla's {@link ChestRenderState} - see {@link ReticulaChestRenderer}. */
public class ReticulaChestRenderState extends ChestRenderState {
	public Identifier texture = Identifier.withDefaultNamespace("normal");
}
