package usa.reticula.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import usa.reticula.entities.WornHat;

/**
 * Swaps a player's head slot for their hat in {@link LivingEntityRenderer}'s two head-slot reads:
 * {@code extractRenderState}, which decides between a worn skull ({@code wornHeadType}/{@code wornHeadProfile}) and
 * a plain item on the head ({@code headItem}, drawn by {@code CustomHeadLayer}), and {@code getBoundingBoxForCulling},
 * which grows the box for a dragon head. Wrapping the read rather than overwriting the result keeps vanilla's
 * skull-vs-item-vs-armor branching, so a hat renders exactly as the same item would in the head slot. The armor side
 * of the same swap is {@code HumanoidMobRendererWornHatMixin}.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererWornHatMixin {
	@WrapOperation(
		method = {
			"extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
			"getBoundingBoxForCulling(Lnet/minecraft/world/entity/LivingEntity;F)Lnet/minecraft/world/phys/AABB;"
		},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"),
		require = 2
	)
	private ItemStack reticula$showHat(final LivingEntity entity, final EquipmentSlot slot, final Operation<ItemStack> original) {
		return WornHat.displayedHeadItem(entity, slot, original.call(entity, slot));
	}
}
