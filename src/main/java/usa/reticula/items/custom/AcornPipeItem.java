package usa.reticula.items.custom;

import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.components.ReticulaDataComponents;

/**
 * A pipe that goes empty -> packed -> lit -> empty, all driven by what the other hand holds when it is used. Packing
 * keeps the filling in vanilla's {@code CONTAINER} component (as the stove item does), which also gives the packed
 * pipe vanilla's container tooltip. "Lit" has no vanilla component, so it is {@code PIPE_PUFFS}: puffs left before the
 * bowl burns out. Both drive the item model's {@code has_component} conditions.
 * <p>
 * Lighting mirrors each lighter's own cost: durable lighters (flint and steel, flint striker) take one durability,
 * anything else (fire charge) is used up. The flint striker keeps its 1-in-4 roll, missing exactly as it does on a
 * block. Smoking is a hold-to-use like the goat horn, so the pipe is raised to the mouth while drawing.
 */
public class AcornPipeItem extends Item {
	public static final TagKey<Item> PIPE_FILLINGS = TagKey.create(Registries.ITEM, Reticula.id("pipe_fillings"));
	public static final TagKey<Item> LIGHTS_PIPES = TagKey.create(Registries.ITEM, Reticula.id("lights_pipes"));
	private static final int PUFFS_PER_FILL = 8;
	private static final int DRAW_TICKS = 32;
	private static final int PUFF_COOLDOWN = 10;
	private static final double PUFF_SPREAD = 0.015;

	public AcornPipeItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		final ItemStack pipe = player.getItemInHand(hand);
		final InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
		final ItemStack other = player.getItemInHand(otherHand);

		if (isLit(pipe)) {
			return ItemUtils.startUsingInstantly(level, player, hand);
		}
		if (!isPacked(pipe)) {
			if (!other.is(PIPE_FILLINGS)) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				pipe.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(other.copyWithCount(1))));
				other.consume(1, player);
				level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUNDLE_INSERT, player.getSoundSource(), 0.8F,
						0.8F + level.getRandom().nextFloat() * 0.4F);
			}
			return InteractionResult.SUCCESS;
		}
		if (!other.is(LIGHTS_PIPES)) {
			return InteractionResult.PASS;
		}
		if (!(level instanceof final ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		if (other.getItem() instanceof FlintStrikerItem && !FlintStrikerItem.catches(level)) {
			FlintStrikerItem.fizzle(serverLevel, bowlPosition(player), player, other, otherHand);
			return InteractionResult.SUCCESS;
		}

		final boolean durable = other.isDamageableItem();
		level.playSound(null, player.getX(), player.getY(), player.getZ(), durable ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE,
				player.getSoundSource(), 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
		if (durable) {
			other.hurtAndBreak(1, player, otherHand.asEquipmentSlot());
		} else {
			other.consume(1, player);
		}
		pipe.set(ReticulaDataComponents.PIPE_PUFFS, PUFFS_PER_FILL);
		player.awardStat(Stats.ITEM_USED.get(this));
		return InteractionResult.SUCCESS;
	}

	@Override
	public int getUseDuration(final ItemStack itemStack, final LivingEntity user) {
		return isLit(itemStack) ? DRAW_TICKS : 0;
	}

	@Override
	public ItemUseAnimation getUseAnimation(final ItemStack itemStack) {
		return ItemUseAnimation.TOOT_HORN;
	}

	@Override
	public ItemStack finishUsingItem(final ItemStack itemStack, final Level level, final LivingEntity entity) {
		final Integer puffs = itemStack.get(ReticulaDataComponents.PIPE_PUFFS);
		if (puffs == null || !(level instanceof final ServerLevel serverLevel)) {
			return itemStack;
		}

		exhale(serverLevel, entity);
		if (puffs > 1) {
			itemStack.set(ReticulaDataComponents.PIPE_PUFFS, puffs - 1);
		} else {
			itemStack.remove(ReticulaDataComponents.PIPE_PUFFS);
			itemStack.remove(DataComponents.CONTAINER);
			level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.FIRE_EXTINGUISH, entity.getSoundSource(), 0.3F, 1.6F);
		}
		if (entity instanceof final Player player) {
			player.getCooldowns().addCooldown(itemStack, PUFF_COOLDOWN);
		}
		return itemStack;
	}

	private static void exhale(final ServerLevel level, final LivingEntity entity) {
		final Vec3 look = entity.getLookAngle();
		final Vec3 mouth = entity.getEyePosition().add(look.scale(0.4)).add(0.0, -0.15, 0.0);
		for (int i = 0; i < 6; i++) {
			// count 0 makes sendParticles read the offsets as one particle's velocity, so the puff drifts out along the look.
			level.sendParticles(ParticleTypes.WHITE_SMOKE, mouth.x, mouth.y, mouth.z, 0,
					look.x * 0.06 + level.getRandom().nextGaussian() * PUFF_SPREAD,
					look.y * 0.06 + 0.02 + level.getRandom().nextGaussian() * PUFF_SPREAD,
					look.z * 0.06 + level.getRandom().nextGaussian() * PUFF_SPREAD, 1.0);
		}
		level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.CANDLE_EXTINGUISH, entity.getSoundSource(), 0.8F,
				0.7F + level.getRandom().nextFloat() * 0.2F);
	}

	private static Vec3 bowlPosition(final Player player) {
		return player.getEyePosition().add(player.getLookAngle().scale(0.6)).add(0.0, -0.3, 0.0);
	}

	private static boolean isPacked(final ItemStack pipe) {
		return pipe.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().findAny().isPresent();
	}

	private static boolean isLit(final ItemStack pipe) {
		return pipe.has(ReticulaDataComponents.PIPE_PUFFS);
	}
}
