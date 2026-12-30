package usa.reticula.compat.jei;

import java.util.List;
import java.util.Optional;

import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.recipe.types.IRecipeType;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

import usa.reticula.blocks.custom.ToolBenchMenu;
import usa.reticula.menus.ReticulaMenus;

/** Puts the clay, or the fireclay brick and a part to copy, in the bench; like {@link AssemblyTransferInfo}, only once that mold is picked. */
record MoldTransferInfo(IRecipeTransferHandlerHelper helper) implements IRecipeTransferInfo<ToolBenchMenu, MoldShapingCategory.Entry> {
	@Override
	public Class<? extends ToolBenchMenu> getContainerClass() {
		return ToolBenchMenu.class;
	}

	@Override
	public Optional<MenuType<ToolBenchMenu>> getMenuType() {
		return Optional.of(ReticulaMenus.TOOL_BENCH);
	}

	@Override
	public IRecipeType<MoldShapingCategory.Entry> getRecipeType() {
		return JeiTypes.TOOL_BENCH;
	}

	@Override
	public boolean canHandle(final ToolBenchMenu menu, final MoldShapingCategory.Entry entry) {
		return menu.selectedMold() == entry.shape();
	}

	@Override
	public IRecipeTransferError getHandlingError(final ToolBenchMenu menu, final MoldShapingCategory.Entry entry) {
		return this.helper.createUserErrorWithTooltip(JeiLayout.text("assembly.select", entry.shape().displayName()));
	}

	@Override
	public List<Slot> getRecipeSlots(final ToolBenchMenu menu, final MoldShapingCategory.Entry entry) {
		return menu.slots.subList(0, entry.pattern().isEmpty() ? 1 : 2);
	}

	@Override
	public List<Slot> getInventorySlots(final ToolBenchMenu menu, final MoldShapingCategory.Entry entry) {
		return menu.slots.subList(ToolBenchMenu.RESULT_SLOT + 1, menu.slots.size());
	}
}
