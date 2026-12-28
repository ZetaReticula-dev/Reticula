package usa.reticula.items.custom;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A hammer: breaking a block with it also breaks the surrounding 3x3 area, in the plane facing
 * whichever axis the player is looking along. It's registered with the same {@code Tool} data
 * component a pickaxe of its material would get, so it mines pickaxe-tagged blocks fastest and
 * only *drops* blocks its tier is rated for - satellite blocks still break even if the tier check
 * fails (matching {@link Item#canDestroyBlock}'s default of "any block, any tool" in survival),
 * they just won't drop anything, exactly like mining them with an actual under-tier pickaxe would.
 *
 * <p>The price for the 3x3: it mines at a third of a pickaxe's speed (see {@code ReticulaItemProperties.hammer}), like
 * Tinkers' hammer, and every extra block costs durability. Sneaking breaks just the one block, for careful digging.
 */
public class HammerItem extends Item {
	/** Only breaking one of these blocks triggers the 3x3 - e.g. wood only ever breaks the single targeted block. */
	private static final List<Predicate<BlockState>> BREAKABLE_BLOCKS = List.of(
			state -> state.is(BlockTags.MINEABLE_WITH_PICKAXE),
			state -> state.is(BlockTags.MINEABLE_WITH_SHOVEL));

	/** Guards against the satellite blocks' own destroyBlock call re-entering this method and cascading outward. */
	private static final ThreadLocal<Boolean> BREAKING_EXTRA_BLOCKS = ThreadLocal.withInitial(() -> false);

	public HammerItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public boolean mineBlock(final ItemStack stack, final Level level, final BlockState state, final BlockPos pos, final LivingEntity user) {
		boolean result = super.mineBlock(stack, level, state, pos, user);
		if (!level.isClientSide() && !BREAKING_EXTRA_BLOCKS.get() && isBreakable(state) && user instanceof ServerPlayer player
				&& !player.isShiftKeyDown()) {
			BREAKING_EXTRA_BLOCKS.set(true);
			try {
				breakSurroundingBlocks(pos, player);
			} finally {
				BREAKING_EXTRA_BLOCKS.set(false);
			}
		}
		return result;
	}

	private static boolean isBreakable(final BlockState state) {
		return BREAKABLE_BLOCKS.stream().anyMatch(predicate -> predicate.test(state));
	}

	private static void breakSurroundingBlocks(final BlockPos center, final ServerPlayer player) {
		ServerLevel level = player.level();
		Direction.Axis axis = Direction.getApproximateNearest(player.getLookAngle()).getAxis();
		for (BlockPos pos : plane(center, axis)) {
			if (!(player.getMainHandItem().getItem() instanceof HammerItem)) {
				return;
			}

			BlockState state = level.getBlockState(pos);
			if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
				continue;
			}
			if (!level.mayInteract(player, pos) || level.getServer().isUnderSpawnProtection(level, pos, player)) {
				continue;
			}

			player.gameMode.destroyBlock(pos);
		}
	}

	/** The 8 blocks surrounding {@code center} in the plane perpendicular to {@code axis}. */
	private static List<BlockPos> plane(final BlockPos center, final Direction.Axis axis) {
		List<BlockPos> positions = new ArrayList<>(8);
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				if (a == 0 && b == 0) {
					continue;
				}
				positions.add(switch (axis) {
					case X -> center.offset(0, a, b);
					case Y -> center.offset(a, 0, b);
					case Z -> center.offset(a, b, 0);
				});
			}
		}
		return positions;
	}
}
