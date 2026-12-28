package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.entities.custom.CoreBurner;

/**
 * An atomic charge that burns a shaft straight down into the rock. Primed like vanilla's {@code TntBlock} (flint and
 * steel, fire charge, redstone, burning projectile, another explosion), whose methods these are copied from. The
 * burning itself is {@link CoreBurner}.
 */
public class CoreBurnerBlock extends Block {
	public CoreBurnerBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
		if (!oldState.is(state.getBlock()) && level.hasNeighborSignal(pos) && prime(level, pos, null, 0)) {
			level.removeBlock(pos, false);
		}
	}

	@Override
	protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block,
			final @Nullable Orientation orientation, final boolean movedByPiston) {
		if (level.hasNeighborSignal(pos) && prime(level, pos, null, 0)) {
			level.removeBlock(pos, false);
		}
	}

	@Override
	public void wasExploded(final ServerLevel level, final BlockPos pos, final Explosion explosion) {
		// Chained burners go off quickly but not all at once, like vanilla TNT's random short fuse.
		prime(level, pos, explosion.getIndirectSourceEntity(), 10 + level.getRandom().nextInt(20));
	}

	/**
	 * @param fuse ticks until ignition, or 0 for the full {@link CoreBurner#ARMING_TICKS}.
	 */
	public static boolean prime(final Level level, final BlockPos pos, final @Nullable LivingEntity source, final int fuse) {
		if (!(level instanceof ServerLevel serverLevel) || !serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
			return false;
		}
		final CoreBurner burner = new CoreBurner(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, source);
		if (fuse > 0) {
			burner.setTimer(CoreBurner.ARMING_TICKS - fuse);
		}
		level.addFreshEntity(burner);
		level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 0.6F);
		level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0F, 0.5F);
		level.gameEvent(source, GameEvent.PRIME_FUSE, pos);
		return true;
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack itemStack, final BlockState state, final Level level, final BlockPos pos,
			final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
		if (!itemStack.is(Items.FLINT_AND_STEEL) && !itemStack.is(Items.FIRE_CHARGE)) {
			return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
		}
		if (prime(level, pos, player, 0)) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE);
			final Item item = itemStack.getItem();
			if (itemStack.is(Items.FLINT_AND_STEEL)) {
				FlintAndSteelItem.playSound(level, pos, player.getSoundSource());
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			} else {
				FireChargeItem.playSound(level, pos);
				itemStack.consume(1, player);
			}
			player.awardStat(Stats.ITEM_USED.get(item));
		} else if (level instanceof ServerLevel serverLevel && !serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
			player.sendOverlayMessage(Component.translatable("block.minecraft.tnt.disabled"));
			return InteractionResult.PASS;
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult blockHit, final Projectile projectile) {
		if (level instanceof ServerLevel serverLevel) {
			final BlockPos pos = blockHit.getBlockPos();
			final Entity owner = projectile.getOwner();
			if (projectile.isOnFire() && projectile.mayInteract(serverLevel, pos)
					&& prime(level, pos, owner instanceof LivingEntity living ? living : null, 0)) {
				level.removeBlock(pos, false);
			}
		}
	}

	@Override
	public boolean dropFromExplosion(final Explosion explosion) {
		return false;
	}
}
