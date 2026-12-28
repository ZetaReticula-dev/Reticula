package usa.reticula.blocks.custom.client;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

import usa.reticula.blocks.custom.CraftingBenchBlockEntity;

/** See {@link CraftingBenchRenderer}. */
public class CraftingBenchRenderState extends BlockEntityRenderState {
	public final ItemStackRenderState[] items = new ItemStackRenderState[CraftingBenchBlockEntity.SIZE];
	public final boolean[] block = new boolean[CraftingBenchBlockEntity.SIZE];

	public CraftingBenchRenderState() {
		for (int i = 0; i < this.items.length; i++) {
			this.items[i] = new ItemStackRenderState();
		}
	}
}
