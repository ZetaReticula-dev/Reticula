package usa.reticula.items;

import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;

import usa.reticula.Reticula;

public class ReticulaItemProperties extends Item.Properties {
	private static final Identifier HALBERD_REACH_ID = Reticula.id("halberd_reach");

	private static final float HAMMER_SPEED_FACTOR = 1.0F / 3.0F;
	private static final float DOLABRA_SPEED_FACTOR = 2.0F / 3.0F;

	public Item.Properties meal(final int nutrition, final float saturation, final MobEffectInstance... effects) {
		final FoodProperties food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
		if (effects.length == 0) {
			return this.food(food);
		}
		return this.food(food, Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effects))).build());
	}

	public Item.Properties drink(final int nutrition, final float saturation, final MobEffectInstance... effects) {
		final FoodProperties food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).alwaysEdible().build();
		return this.food(food, Consumables.defaultDrink().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(effects))).build());
	}

	public Item.Properties flowerCrown() {
		return this.stacksTo(1).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD)
				.setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
				.setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Reticula.id("flower_crown")))
				.build());
	}

	public Item.Properties hammer(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
		final ToolMaterial slowed = new ToolMaterial(material.incorrectBlocksForDrops(), material.durability(), material.speed() * HAMMER_SPEED_FACTOR,
				material.attackDamageBonus(), material.enchantmentValue(), material.repairItems());
		return this.pickaxe(slowed, attackDamageBaseline, attackSpeedBaseline);
	}

	public Item.Properties dolabra(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
		ItemAttributeModifiers attributes = ItemAttributeModifiers.builder()
				.add(Attributes.ATTACK_DAMAGE,
						new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamageBaseline + material.attackDamageBonus(), Operation.ADD_VALUE),
						EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED,
						new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeedBaseline, Operation.ADD_VALUE),
						EquipmentSlotGroup.MAINHAND)
				.build();
		return this.durability(material.durability())
				.repairable(material.repairItems())
				.enchantable(material.enchantmentValue())
				.delayedComponent(DataComponents.TOOL, context -> new Tool(
						List.of(
								Tool.Rule.deniesDrops(context.getOrThrow(material.incorrectBlocksForDrops())),
								Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), material.speed() * DOLABRA_SPEED_FACTOR),
								Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_AXE), material.speed() * DOLABRA_SPEED_FACTOR)),
						1.0F, 1, true))
				.component(DataComponents.WEAPON, new Weapon(2, 0.0F))
				.attributes(attributes);
	}

	public Item.Properties halberd(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline) {
		ItemAttributeModifiers attributes = ItemAttributeModifiers.builder()
				.add(Attributes.ATTACK_DAMAGE,
						new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, attackDamageBaseline + material.attackDamageBonus(), Operation.ADD_VALUE),
						EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED,
						new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, attackSpeedBaseline, Operation.ADD_VALUE),
						EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ENTITY_INTERACTION_RANGE,
						new AttributeModifier(HALBERD_REACH_ID, 3.0, Operation.ADD_VALUE),
						EquipmentSlotGroup.MAINHAND)
				.build();
		return this.durability(material.durability())
				.repairable(material.repairItems())
				.enchantable(material.enchantmentValue())
				.delayedComponent(DataComponents.TOOL, context -> new Tool(
						List.of(
								Tool.Rule.deniesDrops(context.getOrThrow(material.incorrectBlocksForDrops())),
								Tool.Rule.minesAndDrops(context.getOrThrow(BlockTags.MINEABLE_WITH_AXE), material.speed())),
						1.0F, 1, true))
				.component(DataComponents.WEAPON, new Weapon(2, 5.0F))
				.attributes(attributes);
	}
}
