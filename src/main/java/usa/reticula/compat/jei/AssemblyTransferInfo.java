package usa.reticula.compat.jei;

import java.util.List;
import java.util.Optional;

import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import mezz.jei.api.recipe.types.IRecipeType;

import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

import usa.reticula.blocks.custom.AssemblyAnvilMenu;
import usa.reticula.menus.ReticulaMenus;

/** The anvil's part slots only take the selected tool's parts, so the + button asks for that tool to be picked first. */
record AssemblyTransferInfo(IRecipeTransferHandlerHelper helper) implements IRecipeTransferInfo<AssemblyAnvilMenu, AssemblyCategory.Entry> {
	@Override
	public Class<? extends AssemblyAnvilMenu> getContainerClass() {
		return AssemblyAnvilMenu.class;
	}

	@Override
	public Optional<MenuType<AssemblyAnvilMenu>> getMenuType() {
		return Optional.of(ReticulaMenus.ASSEMBLY_ANVIL);
	}

	@Override
	public IRecipeType<AssemblyCategory.Entry> getRecipeType() {
		return JeiTypes.ASSEMBLY;
	}

	@Override
	public boolean canHandle(final AssemblyAnvilMenu menu, final AssemblyCategory.Entry entry) {
		return menu.selectedTool() == entry.tool();
	}

	@Override
	public IRecipeTransferError getHandlingError(final AssemblyAnvilMenu menu, final AssemblyCategory.Entry entry) {
		return this.helper.createUserErrorWithTooltip(JeiLayout.text("assembly.select", entry.tool().displayName()));
	}

	@Override
	public List<Slot> getRecipeSlots(final AssemblyAnvilMenu menu, final AssemblyCategory.Entry entry) {
		return menu.slots.subList(0, entry.tool().parts().size());
	}

	@Override
	public List<Slot> getInventorySlots(final AssemblyAnvilMenu menu, final AssemblyCategory.Entry entry) {
		return menu.slots.subList(AssemblyAnvilMenu.RESULT_SLOT + 1, menu.slots.size());
	}
}
