package usa.reticula.blocks.custom.enchanting;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * The enchanting infuser: an enchanting table that applies the enchantments shelved around it on purpose instead of rolling
 * random ones. It
 * extends {@link EnchantingTableBlock} for the bookshelf particles, and its {@link EnchantingInfuserBlockEntity} is vanilla's
 * under another type, so it gets the floating, page-flipping book with its own texture. It stays a valid block for vanilla's
 * {@code BlockEntityTypes.ENCHANTING_TABLE} (added in {@code ReticulaBlockEntities}) so infusers saved before that type existed
 * still load, with vanilla's book, until they're placed again. The menu differs: {@link EnchantingInfuserMenu}, opened with
 * the enchantments on the books in the surrounding chiseled bookshelves as Fabric menu-opening data, since chiseled
 * bookshelves don't sync their books to clients.
 */
public class EnchantingInfuserBlock extends EnchantingTableBlock {
	private static final Component CONTAINER_TITLE = Component.translatable("container.reticula.enchanting_infuser");

	public EnchantingInfuserBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		return new EnchantingInfuserBlockEntity(worldPosition, blockState);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState blockState, final BlockEntityType<T> type) {
		if (level.isClientSide() && type == ReticulaBlockEntities.ENCHANTING_INFUSER) {
			return createTickerHelper(type, ReticulaBlockEntities.ENCHANTING_INFUSER, EnchantingTableBlockEntity::bookAnimationTick);
		}

		return super.getTicker(level, blockState, type);
	}

	@Override
	protected @Nullable MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
		return new ExtendedMenuProvider<ItemEnchantments>() {
			@Override
			public ItemEnchantments getScreenOpeningData(final ServerPlayer player) {
				return InfuserOptions.shelfEnchantments(level, pos);
			}

			@Override
			public Component getDisplayName() {
				return CONTAINER_TITLE;
			}

			@Override
			public AbstractContainerMenu createMenu(final int containerId, final Inventory inventory, final Player player) {
				return new EnchantingInfuserMenu(containerId, inventory, InfuserOptions.shelfEnchantments(level, pos), ContainerLevelAccess.create(level, pos));
			}
		};
	}
}
