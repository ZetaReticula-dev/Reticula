package usa.reticula.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import usa.reticula.entities.WornHat;

/**
 * Swaps a player's head slot for their hat in {@link HumanoidMobRenderer}'s {@code getEquipmentIfRenderable}, which
 * fills {@code HumanoidRenderState.headEquipment} for {@code HumanoidArmorLayer}. {@code AvatarRenderer} reuses this
 * static helper via {@code extractHumanoidRenderState}, so this one wrap covers players. With a hat on, a helmet in
 * the real head slot is never handed to the armor layer, and a hat that is itself a helmet renders as armor.
 * Companion to {@code LivingEntityRendererWornHatMixin}, which handles skulls and plain items on the head.
 */
@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererWornHatMixin {
	@WrapOperation(
		method = "getEquipmentIfRenderable(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;")
	)
	private static ItemStack reticula$showHat(final LivingEntity entity, final EquipmentSlot slot, final Operation<ItemStack> original) {
		return WornHat.displayedHeadItem(entity, slot, original.call(entity, slot));
	}
}
