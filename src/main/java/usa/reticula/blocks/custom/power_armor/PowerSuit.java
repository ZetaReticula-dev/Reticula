package usa.reticula.blocks.custom.power_armor;

import usa.reticula.Reticula;
import java.util.Comparator;
import java.util.Map;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import usa.reticula.blocks.custom.power.BatteryBlockEntity;

/**
 * What sets one kind of power armor apart from another. All numbers are first guesses.
 *
 * @param appetite how much power it uses compared to the copper one
 * @param powered what it does for whoever wears it
 * @param empty the same without power
 */
public record PowerSuit(int capacity, double appetite, ItemAttributeModifiers powered, ItemAttributeModifiers empty) {
	private static final Identifier MODIFIER = Reticula.id("power_armor");

	/** Holds as much as a battery. Empty, it's still a lot of copper to get through, but you're carrying all of it yourself. */
	public static final PowerSuit COPPER = new PowerSuit(BatteryBlockEntity.CAPACITY, 1.0, modifiers(Map.ofEntries(
			add(Attributes.ARMOR, 20.0),
			add(Attributes.ARMOR_TOUGHNESS, 12.0),
			add(Attributes.KNOCKBACK_RESISTANCE, 0.8),
			add(Attributes.ATTACK_DAMAGE, 6.0),
			add(Attributes.ATTACK_KNOCKBACK, 1.0),
			add(Attributes.STEP_HEIGHT, 0.5),
			add(Attributes.JUMP_STRENGTH, 0.16),
			times(Attributes.BLOCK_BREAK_SPEED, 0.5),
			times(Attributes.MOVEMENT_SPEED, 0.25),
			times(Attributes.FALL_DAMAGE_MULTIPLIER, -1.0))), modifiers(Map.ofEntries(
			add(Attributes.ARMOR, 10.0),
			times(Attributes.MOVEMENT_SPEED, -0.45))));

	public static Map.Entry<Holder<Attribute>, AttributeModifier> add(final Holder<Attribute> attribute, final double amount) {
		return Map.entry(attribute, new AttributeModifier(MODIFIER, amount, AttributeModifier.Operation.ADD_VALUE));
	}

	public static Map.Entry<Holder<Attribute>, AttributeModifier> times(final Holder<Attribute> attribute, final double more) {
		return Map.entry(attribute, new AttributeModifier(MODIFIER, more, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}

	public static ItemAttributeModifiers modifiers(final Map<Holder<Attribute>, AttributeModifier> all) {
		final ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
		// By name, so that the tooltip lists them in the same order every time.
		all.entrySet().stream().sorted(Map.Entry.comparingByKey(Comparator.comparing(Holder::getRegisteredName)))
				.forEach(entry -> builder.add(entry.getKey(), entry.getValue(), EquipmentSlotGroup.CHEST));
		return builder.build();
	}
}
