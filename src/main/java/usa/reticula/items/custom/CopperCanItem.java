package usa.reticula.items.custom;

import java.util.function.Consumer;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.MoltenMetalFluid;
import usa.reticula.components.ReticulaDataComponents;

/**
 * Tinkers' Construct's copper can: holds exactly one ingot's worth ({@link #MB}) of any one fluid. It fills and empties
 * whole, at anything that takes a bucket through Fabric's transfer API, at a smelter's drain and fuel tank, and on a
 * casting table under a faucet. It can't place its fluid in the world. An empty can has no
 * {@link ReticulaDataComponents#CAN_FLUID}, so empty cans stack together and so do cans of the same fluid.
 */
public class CopperCanItem extends Item {
	public static final int MB = MoltenMetal.INGOT;
	public static final long DROPLETS = MB * (FluidConstants.BUCKET / 1000);

	public CopperCanItem(final Item.Properties properties) {
		super(properties);
	}

	/** Blank for an empty can. */
	public static FluidVariant fluid(final ItemStack stack) {
		return stack.getOrDefault(ReticulaDataComponents.CAN_FLUID, FluidVariant.blank());
	}

	/** One can like {@code can} holding {@code fluid}, or an empty one if that is blank. */
	public static ItemStack with(final ItemStack can, final FluidVariant fluid) {
		final ItemStack result = can.copyWithCount(1);
		if (fluid.isBlank()) {
			result.remove(ReticulaDataComponents.CAN_FLUID);
		} else {
			result.set(ReticulaDataComponents.CAN_FLUID, fluid);
		}
		return result;
	}

	/** The fluid a molten metal is in a can; blank for another mod's metal that has no fluid. */
	public static FluidVariant fluidOf(final MoltenMetal metal) {
		final Fluid fluid = metal.liquidBlock().defaultBlockState().getFluidState().getType();
		return fluid == Fluids.EMPTY ? FluidVariant.blank() : FluidVariant.of(fluid);
	}

	/** The molten metal in the can, if that's what it holds. */
	public static @Nullable MoltenMetal metal(final ItemStack stack) {
		return fluid(stack).getFluid() instanceof final MoltenMetalFluid molten ? molten.metal() : null;
	}

	public static Component fluidName(final FluidVariant fluid) {
		return fluid.getFluid() instanceof final MoltenMetalFluid molten ? molten.metal().displayName() : FluidVariantAttributes.getName(fluid);
	}

	@SuppressWarnings("deprecation")
	@Override
	public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final TooltipDisplay display, final Consumer<Component> consumer,
			final TooltipFlag flag) {
		final FluidVariant fluid = fluid(stack);
		consumer.accept((fluid.isBlank()
				? Component.translatable("item.reticula.copper_can.empty", MB)
				: Component.translatable("item.reticula.copper_can.contents", fluidName(fluid), MB)).withStyle(ChatFormatting.GRAY));
	}

	public static void registerStorage(final Item can) {
		FluidStorage.ITEM.registerForItems((stack, context) -> new Storage(context, can), can);
	}

	private record Storage(ContainerItemContext context, Item can) implements SingleSlotStorage<FluidVariant> {
		@Override
		public long insert(final FluidVariant resource, final long maxAmount, final TransactionContext transaction) {
			StoragePreconditions.notBlankNotNegative(resource, maxAmount);
			return this.isResourceBlank() && maxAmount >= DROPLETS && this.swap(resource, transaction) ? DROPLETS : 0;
		}

		@Override
		public long extract(final FluidVariant resource, final long maxAmount, final TransactionContext transaction) {
			StoragePreconditions.notBlankNotNegative(resource, maxAmount);
			return resource.equals(this.getResource()) && maxAmount >= DROPLETS && this.swap(FluidVariant.blank(), transaction) ? DROPLETS : 0;
		}

		/** Turns one of the held cans into one holding {@code fluid}. */
		private boolean swap(final FluidVariant fluid, final TransactionContext transaction) {
			final ItemVariant held = this.context.getItemVariant();
			return held.getItem() == this.can && this.context.exchange(ItemVariant.of(with(held.toStack(), fluid)), 1, transaction) == 1;
		}

		@Override
		public boolean isResourceBlank() {
			return this.getResource().isBlank();
		}

		@Override
		public FluidVariant getResource() {
			final ItemVariant held = this.context.getItemVariant();
			return held.getItem() == this.can ? fluid(held.toStack()) : FluidVariant.blank();
		}

		@Override
		public long getAmount() {
			return this.isResourceBlank() ? 0 : DROPLETS;
		}

		@Override
		public long getCapacity() {
			return DROPLETS;
		}
	}
}
