package usa.reticula.blocks.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * The crafting table's menu, except the grid is kept on the bench: it is copied in from {@link CraftingBenchBlockEntity}
 * when the menu opens and written back on every change, and {@code CraftingMenu#removed} (which would hand the grid back
 * to the player) is stopped by emptying the menu's copy first. {@code AbstractCraftingMenu} builds its own grid
 * container, so a copy is the only way to back it with the block entity.
 */
public class CraftingBenchMenu extends ReticulaCraftingMenu {
	private final ContainerLevelAccess access;
	private CraftingBenchBlockEntity bench;
	private boolean loading;

	public CraftingBenchMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
		super(containerId, inventory, access, ReticulaBlocks.CRAFTING_BENCH);
		this.access = access;
		this.access.execute((level, pos) -> {
			if (level.getBlockEntity(pos) instanceof final CraftingBenchBlockEntity entity) {
				this.bench = entity;
			}
		});
		if (this.bench != null) {
			this.loading = true;
			for (int i = 0; i < CraftingBenchBlockEntity.SIZE; i++) {
				this.craftSlots.setItem(i, this.bench.items().get(i).copy());
			}
			this.loading = false;
			this.bench.open(this);
			this.slotsChanged(this.craftSlots);
		}
	}

	@Override
	public void slotsChanged(final Container container) {
		super.slotsChanged(container);
		this.save();
	}

	@Override
	public void finishPlacingRecipe(final ServerLevel level, final RecipeHolder<CraftingRecipe> recipe) {
		super.finishPlacingRecipe(level, recipe);
		this.save();
	}

	@Override
	public void removed(final Player player) {
		if (this.bench != null) {
			this.save();
			this.bench.close(this);
			this.craftSlots.clearContent();
		}
		super.removed(player);
	}

	private void save() {
		if (this.bench == null || this.loading) {
			return;
		}
		this.bench.setItems(this.craftSlots.getItems());
	}
}
