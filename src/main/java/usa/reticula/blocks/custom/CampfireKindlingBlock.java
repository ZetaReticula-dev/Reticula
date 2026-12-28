package usa.reticula.blocks.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A campfire that burns down like a tool. Everything (cooking, smoke, fire damage, lighting, water) is inherited from
 * {@link CampfireBlock}; {@code #minecraft:campfires} lists it so the tag-keyed checks treat it as a campfire, and it
 * shares vanilla's {@code CampfireBlockEntity} (registered as a valid block in {@code ReticulaBlockEntities}).
 * <p>
 * The item's durability rides along as a {@code DAMAGE} component: placing copies it into the block entity's extra
 * components (vanilla's {@code BlockEntity.applyComponents} keeps every component the entity doesn't consume), and the
 * loot table copies it back out when the block is broken. While lit, one durability is spent every
 * {@link #TICKS_PER_DURABILITY} ticks, via a ticker chained after the inherited one. Placed unlit, like Raspberry
 * Flavoured's.
 */
public class CampfireKindlingBlock extends CampfireBlock {
	public static final int DURABILITY = 240;
	private static final int TICKS_PER_DURABILITY = 80;

	public CampfireKindlingBlock(final BlockBehaviour.Properties properties) {
		super(true, 1, properties);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		final BlockState state = super.getStateForPlacement(context);
		return state == null ? null : state.setValue(LIT, false);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		final BlockEntityTicker<T> inherited = super.getTicker(level, state, type);

		if (level.isClientSide() || !state.getValue(LIT)) {
			return inherited;
		}

		final BlockEntityTicker<T> burn = createTickerHelper(type, BlockEntityTypes.CAMPFIRE, CampfireKindlingBlock::burnTick);

		if (inherited == null || burn == null) {
			return inherited == null ? burn : inherited;
		}

		return (tickLevel, pos, tickState, blockEntity) -> {
			inherited.tick(tickLevel, pos, tickState, blockEntity);
			burn.tick(tickLevel, pos, tickState, blockEntity);
		};
	}

	private static void burnTick(final Level level, final BlockPos pos, final BlockState state, final CampfireBlockEntity campfire) {
		if (level.getGameTime() % TICKS_PER_DURABILITY != 0) {
			return;
		}

		final int damage = campfire.components().getOrDefault(DataComponents.DAMAGE, 0) + 1;

		if (damage >= DURABILITY) {
			level.levelEvent(1009, pos, 0);
			level.removeBlock(pos, false);
			return;
		}

		final DataComponentMap.Builder components = DataComponentMap.builder();
		components.addAll(campfire.components());
		components.set(DataComponents.DAMAGE, damage);
		campfire.setComponents(components.build());
		campfire.setChanged();
	}
}
