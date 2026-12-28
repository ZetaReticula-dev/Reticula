package usa.reticula.items;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import usa.reticula.Reticula;

public final class ReticulaArmorMaterials {
	public static final ArmorMaterial STEEL = new ArmorMaterial(24, defense(2, 6, 7, 2, 8), 10, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.0F,
			TagKey.create(Registries.ITEM, Reticula.id("repairs_steel_armor")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, Reticula.id("steel")));

	public static final ArmorMaterial CLOTH = new ArmorMaterial(5, defense(1, 2, 3, 1, 3), 15, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F,
			TagKey.create(Registries.ITEM, Reticula.id("repairs_cloth_armor")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, Reticula.id("cloth")));

	private static Map<ArmorType, Integer> defense(final int boots, final int legs, final int chest, final int helm, final int body) {
		return new EnumMap<>(Map.of(ArmorType.BOOTS, boots, ArmorType.LEGGINGS, legs, ArmorType.CHESTPLATE, chest, ArmorType.HELMET, helm, ArmorType.BODY, body));
	}

	private ReticulaArmorMaterials() {
	}
}
