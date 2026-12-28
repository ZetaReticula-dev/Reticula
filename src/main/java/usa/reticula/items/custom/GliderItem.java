package usa.reticula.items.custom;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import usa.reticula.items.ReticulaItems;

/**
 * Hold use in the air to glide, let go to drop. Gliding is just vanilla's "using item" state, which is already synced
 * to every client, so the overhead pose and canopy ({@code GliderLayer}) need no networking of their own. Stamina is
 * spent and refilled by {@link GliderStamina}.
 */
public class GliderItem extends Item {
	private static final int USE_DURATION = 72000;
	/** Blocks per tick. Must stay above 0.03125, or servers without allow-flight kick gliders for floating. */
	private static final double FALL_SPEED = 0.12;
	/** Share of a faster fall kept each tick, so opening the glider mid-plunge brakes over a few ticks instead of instantly. */
	private static final double BRAKING = 0.5;
	/** Added to vanilla's 0.02 air control; with its 0.91 air drag this tops out around 8 blocks per second. */
	private static final float AIR_CONTROL = 0.015F;

	public GliderItem(final Properties properties) {
		super(properties);
	}

	public static boolean isGliding(final LivingEntity entity) {
		return entity.isUsingItem() && entity.getUseItem().is(ReticulaItems.GLIDER);
	}

	private static boolean canGlide(final Player player) {
		return !player.onGround() && !player.isInWater() && !player.isInLava() && !player.isPassenger() && !player.isFallFlying()
				&& !player.getAbilities().flying && !GliderStamina.of(player).exhausted();
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		if (!canGlide(player)) {
			return InteractionResult.PASS;
		}
		level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
		player.awardStat(Stats.ITEM_USED.get(this));
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(final ItemStack itemStack, final LivingEntity user) {
		return USE_DURATION;
	}

	@Override
	public void onUseTick(final Level level, final LivingEntity entity, final ItemStack itemStack, final int ticksRemaining) {
		if (!(entity instanceof final Player player)) {
			return;
		}
		// Other players' clients only know what the server tells them, so they don't get to decide when to stop.
		final boolean controlled = player.isLocalInstanceAuthoritative();
		if (!level.isClientSide() || controlled) {
			if (!canGlide(player)) {
				player.stopUsingItem();
				return;
			}
			player.resetFallDistance();
		}
		// Players move themselves client-side; this runs just before travel(), so FALL_SPEED is exactly what they sink by.
		if (controlled) {
			player.moveRelative(AIR_CONTROL, new Vec3(player.xxa, 0.0, player.zza));
			final Vec3 movement = player.getDeltaMovement();
			if (movement.y < -FALL_SPEED) {
				player.setDeltaMovement(movement.x, Math.min(-FALL_SPEED, movement.y * BRAKING), movement.z);
			}
		}
	}
}
