package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

/**
 * A carpet-height cloth with a skirt hanging over the edges of the block it lies on (the skirt is only in the model).
 * Right-click opens the shop ({@link TableClothMenu}). Only its owner can break it by hand, and it ignores supports
 * being removed, so nobody can get at the stock by breaking the block underneath.
 */
public class TableClothBlock extends BaseEntityBlock {
	private static final VoxelShape SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

	public TableClothBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final net.minecraft.world.phys.shapes.CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack itemStack) {
		super.setPlacedBy(level, pos, state, by, itemStack);
		if (by instanceof final Player player && level.getBlockEntity(pos) instanceof final TableClothBlockEntity shop) {
			shop.claim(player);
		}
	}

	@Override
	protected float getDestroyProgress(final BlockState state, final Player player, final BlockGetter level, final BlockPos pos) {
		if (!player.getAbilities().instabuild && level.getBlockEntity(pos) instanceof final TableClothBlockEntity shop && !shop.isOwner(player)) {
			return 0.0F;
		}
		return super.getDestroyProgress(state, player, level, pos);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final TableClothBlockEntity shop) {
			if (!shop.hasOwner()) {
				shop.claim(player);
			}
			final boolean owner = shop.isOwner(player);
			final Component title = owner
					? Component.translatable("container.reticula.table_cloth.yours")
					: Component.translatable("container.reticula.table_cloth.owned", shop.ownerName());
			player.openMenu(new SimpleMenuProvider((containerId, inventory, ignored) -> new TableClothMenu(containerId, inventory, shop, owner), title));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new TableClothBlockEntity(pos, state);
	}
}
