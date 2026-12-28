package usa.reticula.items.custom.knapping;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * Knapping, the first step of the progression: right-click a hard surface with flint in hand and, one strike in
 * {@link #CHANCE}, it splits a flint into {@link #SHARDS} flint shards (the flint tools' sharp part). Every strike
 * chips sparks and clicks, so a miss still reads as progress. Click-based rather than a knapping grid (TerraFirmaCraft)
 * by the user's call: it's quick and needs no screen. Surfaces are data-driven, {@code #reticula:knapping_surfaces}
 * (loose rocks on the ground, overworld stone, cobblestone). Done with Fabric's {@code UseBlockCallback} rather than a
 * flint item override, since vanilla flint is a plain item and stays untouched.
 */
public final class KnappingEvents {
	public static final TagKey<Block> KNAPPING_SURFACES = TagKey.create(Registries.BLOCK, Reticula.id("knapping_surfaces"));
	private static final float CHANCE = 1.0F / 3.0F;
	private static final int SHARDS = 2;
	/** Ticks between strikes, so holding right-click knaps at a steady tapping pace instead of every tick. */
	private static final int STRIKE_COOLDOWN = 6;

	public static void bootstrap() {
		UseBlockCallback.EVENT.register(KnappingEvents::onUseBlock);
	}

	private static InteractionResult onUseBlock(final Player player, final Level level, final InteractionHand hand, final BlockHitResult hit) {
		final ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.FLINT) || player.isSpectator() || !level.getBlockState(hit.getBlockPos()).is(KNAPPING_SURFACES)) {
			return InteractionResult.PASS;
		}
		if (player.getCooldowns().isOnCooldown(stack)) {
			return InteractionResult.FAIL;
		}
		player.getCooldowns().addCooldown(stack, STRIKE_COOLDOWN);
		if (level instanceof final ServerLevel serverLevel) {
			final Vec3 at = hit.getLocation();
			final boolean split = level.getRandom().nextFloat() < CHANCE;
			serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, Items.FLINT), at.x, at.y, at.z, split ? 8 : 3, 0.05, 0.05, 0.05, 0.08);
			serverLevel.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.1);
			final BlockSoundSet sounds = level.getBlockState(hit.getBlockPos()).getSounds(level);
			final float pitch = 1.4F + level.getRandom().nextFloat() * 0.3F;
			(split ? sounds.breakSound() : sounds.hitSound()).ifPresent(sound ->
					level.playSound(null, hit.getBlockPos(), sound, SoundSource.PLAYERS, split ? 0.8F : 0.6F, pitch));
			if (split) {
				stack.consume(1, player);
				final ItemStack shards = new ItemStack(ReticulaItems.FLINT_SHARD, SHARDS);
				player.getInventory().placeItemBackInInventory(shards, Prediction.SERVER_ONLY);
			}
		}
		return InteractionResult.SUCCESS;
	}

	private KnappingEvents() {
	}
}
