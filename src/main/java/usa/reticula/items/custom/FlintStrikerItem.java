package usa.reticula.items.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Flint and steel that only catches one strike in two. Extends {@link FlintAndSteelItem} so everything keyed off that
 * class (the stove's relight branch, dispenser/tag checks) still recognises it; a successful strike is just
 * {@code super.useOn}. A miss is free (only a lit strike costs durability, as with flint and steel), and is only rolled
 * once something could actually be lit. The roll is server-side only: the client just reports
 * success so the swing plays, and the real block change arrives from the server.
 */
public class FlintStrikerItem extends FlintAndSteelItem {
	private static final float LIGHT_CHANCE = 0.5F;

	public FlintStrikerItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		final Level level = context.getLevel();
		final BlockPos pos = context.getClickedPos();
		final BlockState state = level.getBlockState(pos);
		final boolean lightable = CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state);

		if (!lightable && !BaseFireBlock.canBePlacedAt(level, pos.relative(context.getClickedFace()), context.getHorizontalDirection())) {
			return InteractionResult.FAIL;
		}
		if (!(level instanceof final ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		if (catches(level)) {
			return super.useOn(context);
		}

		fizzle(serverLevel, context.getClickLocation(), context.getPlayer(), context.getItemInHand(), context.getHand());
		return InteractionResult.SUCCESS;
	}

	public static boolean catches(final Level level) {
		return level.getRandom().nextFloat() < LIGHT_CHANCE;
	}

	public static void fizzle(final ServerLevel level, final Vec3 at, final @Nullable Player player, final ItemStack stack, final InteractionHand hand) {
		final SoundSource source = player != null ? player.getSoundSource() : SoundSource.BLOCKS;
		level.playSound(null, BlockPos.containing(at), SoundEvents.FLINTANDSTEEL_USE, source, 0.8F, level.getRandom().nextFloat() * 0.4F + 1.2F);
		level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 3, 0.05, 0.05, 0.05, 0.01);
	}
}
