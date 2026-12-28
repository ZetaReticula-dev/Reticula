package usa.reticula.items.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/**
 * The bark basket: a bundle with three slots that each hold a full stack, which can also be placed as a block (it keeps
 * its contents through {@code BarkBasketBlockEntity}). Contents live in vanilla's {@code BUNDLE_CONTENTS}. It is kept out of
 * {@code #minecraft:bundles}: the bundle dye recipes take that tag and would turn it into a three-stack bundle, so vanilla's
 * scroll-to-select (client-gated on the tag) doesn't apply. The click, use and destroy behaviour is copied from
 * {@code BundleItem} (a {@code BlockItem} can't extend it) with only insertion changed, since vanilla's bundle caps the
 * total weight at one stack.
 */
public class BarkBasketItem extends BlockItem {
	public static final int SLOTS = 3;
	private static final int BAR_COLOR = 0xFF7088FF;
	private static final int FULL_BAR_COLOR = 0xFFFF5555;

	public BarkBasketItem(final Block block, final Properties properties) {
		super(block, properties);
	}

	private static List<ItemStack> stacks(final ItemStack basket) {
		final List<ItemStack> stacks = new ArrayList<>();
		for (final ItemStackTemplate template : basket.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).items()) {
			stacks.add(template.create());
		}
		return stacks;
	}

	private static void store(final ItemStack basket, final List<ItemStack> stacks) {
		basket.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(stacks.stream().filter(s -> !s.isEmpty()).map(ItemStackTemplate::fromNonEmptyStack).toList()));
	}

	/** Moves as much of {@code toAdd} as fits (topping up matching slots first, then a free slot) and returns how much moved. */
	/** What a basket takes, held or placed: anything a bundle takes except bundles (and baskets) themselves. */
	public static boolean canHold(final ItemStack stack) {
		return BundleContents.canItemBeInBundle(stack) && !stack.has(DataComponents.BUNDLE_CONTENTS);
	}

	private static int insert(final ItemStack basket, final ItemStack toAdd) {
		if (!canHold(toAdd)) {
			return 0;
		}
		final List<ItemStack> stacks = stacks(basket);
		int moved = 0;
		for (final ItemStack stack : stacks) {
			if (ItemStack.isSameItemSameComponents(stack, toAdd)) {
				final int add = Math.min(toAdd.getCount() - moved, stack.getMaxStackSize() - stack.getCount());
				stack.grow(add);
				moved += add;
			}
		}
		if (moved < toAdd.getCount() && stacks.size() < SLOTS) {
			stacks.add(0, toAdd.copyWithCount(toAdd.getCount() - moved));
			moved = toAdd.getCount();
		}
		if (moved > 0) {
			store(basket, stacks);
			toAdd.shrink(moved);
		}
		return moved;
	}

	private static ItemStack removeOne(final ItemStack basket) {
		final BundleContents contents = basket.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
		if (contents.isEmpty()) {
			return ItemStack.EMPTY;
		}
		final List<ItemStack> stacks = stacks(basket);
		final int index = Math.max(0, contents.getSelectedItemIndex());
		final ItemStack removed = stacks.remove(index);
		store(basket, stacks);
		return removed;
	}

	@Override
	public boolean overrideStackedOnOther(final ItemStack self, final Slot slot, final ClickAction clickAction, final Player player) {
		final ItemStack other = slot.getItem();
		if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
			final ItemStack taken = slot.safeTake(other.getCount(), other.getCount(), player);
			if (insert(self, taken) > 0) {
				playInsertSound(player);
			} else {
				playInsertFailSound(player);
			}
			if (!taken.isEmpty()) {
				slot.safeInsert(taken);
			}
			broadcastChanges(player);
			return true;
		}
		if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
			final ItemStack removed = removeOne(self);
			if (!removed.isEmpty()) {
				final ItemStack remainder = slot.safeInsert(removed);
				if (remainder.isEmpty()) {
					playRemoveOneSound(player);
				} else {
					insert(self, remainder);
				}
			}
			broadcastChanges(player);
			return true;
		}
		return false;
	}

	@Override
	public boolean overrideOtherStackedOnMe(final ItemStack self, final ItemStack other, final Slot slot, final ClickAction clickAction, final Player player,
			final SlotAccess carriedItem) {
		if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
			if (slot.allowModification(player) && insert(self, other) > 0) {
				playInsertSound(player);
			} else {
				playInsertFailSound(player);
			}
			broadcastChanges(player);
			return true;
		}
		if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
			if (slot.allowModification(player)) {
				final ItemStack removed = removeOne(self);
				if (!removed.isEmpty()) {
					playRemoveOneSound(player);
					carriedItem.set(removed);
				}
			}
			broadcastChanges(player);
			return true;
		}
		return false;
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		player.startUsingItem(hand);
		return InteractionResult.SUCCESS;
	}

	@Override
	public void onUseTick(final Level level, final LivingEntity livingEntity, final ItemStack itemStack, final int ticksRemaining) {
		// Same pacing as BundleItem: one stack straight away, then one every 2 ticks after a 10-tick pause.
		if (livingEntity instanceof final Player player) {
			final int useDuration = this.getUseDuration(itemStack, livingEntity);
			if (ticksRemaining == useDuration || ticksRemaining < useDuration - 10 && ticksRemaining % 2 == 0) {
				final ItemStack removed = removeOne(itemStack);
				if (!removed.isEmpty()) {
					playRemoveOneSound(player);
					player.drop(removed, true, Prediction.PREDICTED);
					level.playSound(null, player.blockPosition(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.PLAYERS, 0.8F,
							0.8F + level.getRandom().nextFloat() * 0.4F);
					player.awardStat(Stats.ITEM_USED.get(this));
				}
			}
		}
	}

	@Override
	public int getUseDuration(final ItemStack itemStack, final LivingEntity entity) {
		return 200;
	}

	@Override
	public ItemUseAnimation getUseAnimation(final ItemStack itemStack) {
		return ItemUseAnimation.BUNDLE;
	}

	private static float fullness(final ItemStack stack) {
		float total = 0.0F;
		for (final ItemStack inside : stacks(stack)) {
			total += (float) inside.getCount() / inside.getMaxStackSize();
		}
		return total / SLOTS;
	}

	@Override
	public boolean isBarVisible(final ItemStack stack) {
		return !stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).isEmpty();
	}

	@Override
	public int getBarWidth(final ItemStack stack) {
		return Math.min(1 + (int) (fullness(stack) * 12.0F), 13);
	}

	@Override
	public int getBarColor(final ItemStack stack) {
		return fullness(stack) >= 1.0F ? FULL_BAR_COLOR : BAR_COLOR;
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(final ItemStack stack) {
		final TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
		return display.shows(DataComponents.BUNDLE_CONTENTS)
				? Optional.of(new BarkBasketTooltip(stacks(stack), stack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).getSelectedItemIndex()))
				: Optional.empty();
	}

	@Override
	public void onDestroyed(final ItemEntity entity) {
		final BundleContents contents = entity.getItem().get(DataComponents.BUNDLE_CONTENTS);
		if (contents != null) {
			entity.getItem().set(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
			ItemUtils.onContainerDestroyed(entity, contents.itemCopies());
		}
	}

	private static void playRemoveOneSound(final Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
	}

	private static void playInsertSound(final Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
	}

	private static void playInsertFailSound(final Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL);
	}

	private static void broadcastChanges(final Player player) {
		if (player.containerMenu != null) {
			player.containerMenu.slotsChanged(player.getInventory());
		}
	}
}
