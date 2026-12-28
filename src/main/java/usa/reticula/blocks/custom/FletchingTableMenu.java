package usa.reticula.blocks.custom;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

import usa.reticula.menus.ReticulaMenus;

/**
 * Gives the vanilla fletching table (a job-site block with no menu of its own) a smithing-table-style
 * head/shaft/fletching menu, built on the same {@link ItemCombinerMenu} base as {@code SmithingMenu}. Recipes are
 * hardcoded rather than datapack-driven: there are only three, and each one's yield depends on the input stack size,
 * which the vanilla {@code Recipe} API has no way to express.
 *
 * <ul>
 *   <li>flint + stick + feather: 6 arrows (the crafting table's recipe gives 4)</li>
 *   <li>any potion with effects + up to 8 arrows: that many tipped arrows - vanilla only tips with lingering potions,
 *       which gates tipped arrows behind dragon's breath</li>
 *   <li>1 glowstone dust + up to 2 arrows: that many spectral arrows (vanilla: 4 dust + 1 arrow for 2)</li>
 * </ul>
 */
public class FletchingTableMenu extends ItemCombinerMenu {
	public static final int HEAD_SLOT = 0;
	public static final int SHAFT_SLOT = 1;
	public static final int FLETCHING_SLOT = 2;
	public static final int RESULT_SLOT = 3;
	public static final int ARROW_YIELD = 6;
	public static final int MAX_TIPPED_PER_POTION = 8;
	public static final int MAX_SPECTRAL_PER_DUST = 2;

	private @Nullable Fletch current;

	public FletchingTableMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public FletchingTableMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access) {
		super(ReticulaMenus.FLETCHING_TABLE, containerId, inventory, access, ItemCombinerMenuSlotDefinition.create()
				.withSlot(HEAD_SLOT, 48, 17, FletchingTableMenu::isHead)
				.withSlot(SHAFT_SLOT, 48, 35, stack -> stack.is(Items.STICK) || stack.is(Items.ARROW))
				.withSlot(FLETCHING_SLOT, 48, 53, stack -> stack.is(Items.FEATHER))
				.withResultSlot(RESULT_SLOT, 116, 35)
				.build());
	}

	private static boolean isHead(final ItemStack stack) {
		return stack.is(Items.FLINT) || stack.is(Items.GLOWSTONE_DUST) || isTippingPotion(stack);
	}

	public static boolean isTippingPotion(final ItemStack stack) {
		if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION) && !stack.is(Items.LINGERING_POTION)) {
			return false;
		}
		return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects();
	}

	@Override
	protected boolean isValidBlock(final BlockState state) {
		return state.is(FletchingTableEvents.FLETCHING_TABLES);
	}

	@Override
	protected boolean mayPickup(final Player player, final boolean hasItem) {
		return hasItem && this.current != null;
	}

	@Override
	public void createResult() {
		this.current = this.findFletch();
		this.resultSlots.setItem(0, this.current == null ? ItemStack.EMPTY : this.current.result().copy());
	}

	private @Nullable Fletch findFletch() {
		final ItemStack head = this.inputSlots.getItem(HEAD_SLOT);
		final ItemStack shaft = this.inputSlots.getItem(SHAFT_SLOT);
		final ItemStack fletching = this.inputSlots.getItem(FLETCHING_SLOT);

		if (head.is(Items.FLINT) && shaft.is(Items.STICK) && fletching.is(Items.FEATHER)) {
			return new Fletch(new ItemStack(Items.ARROW, ARROW_YIELD), 1, 1, 1);
		}
		if (isTippingPotion(head) && shaft.is(Items.ARROW)) {
			final int count = Math.min(MAX_TIPPED_PER_POTION, shaft.getCount());
			final ItemStack tipped = new ItemStack(Items.TIPPED_ARROW, count);
			tipped.set(DataComponents.POTION_CONTENTS, head.get(DataComponents.POTION_CONTENTS));
			return new Fletch(tipped, 1, count, 0);
		}
		if (head.is(Items.GLOWSTONE_DUST) && shaft.is(Items.ARROW)) {
			final int count = Math.min(MAX_SPECTRAL_PER_DUST, shaft.getCount());
			return new Fletch(new ItemStack(Items.SPECTRAL_ARROW, count), 1, count, 0);
		}
		return null;
	}

	@Override
	protected void onTake(final Player player, final ItemStack carried) {
		final Fletch fletch = this.current;
		if (fletch == null) {
			return;
		}
		carried.onCraftedBy(player, carried.getCount());
		this.shrinkStackInSlot(FLETCHING_SLOT, fletch.fletchingCost());
		this.shrinkStackInSlot(SHAFT_SLOT, fletch.shaftCost());
		this.shrinkStackInSlot(HEAD_SLOT, fletch.headCost());
		this.access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.VILLAGER_WORK_FLETCHER, SoundSource.BLOCKS, 1.0F, 1.0F));
	}

	private void shrinkStackInSlot(final int slot, final int amount) {
		final ItemStack stack = this.inputSlots.getItem(slot);
		if (amount > 0 && !stack.isEmpty()) {
			stack.shrink(amount);
			this.inputSlots.setItem(slot, stack);
		}
	}

	private record Fletch(ItemStack result, int headCost, int shaftCost, int fletchingCost) {
	}
}
