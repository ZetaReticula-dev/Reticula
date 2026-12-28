package usa.reticula.items.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.RedstoneSparkBlock;

/**
 * Strikes a single button-length redstone pulse into the clicked face of any block, by placing a
 * {@link RedstoneSparkBlock} where a button mounted on that face would sit. It powers the same things a button there
 * would: the struck block (strongly) and anything touching that spot, including redstone dust (weakly).
 * <p>
 * Like flint and steel placing fire ({@code BaseFireBlock.canBePlacedAt}), the spot has to be air - or still water, so
 * it works underwater. A spark already there means that spot is mid-pulse, and like a pressed button it can't be struck
 * again until it pops back. Durability use follows {@code FlintAndSteelItem.useOn}.
 */
public class RedstoneStrikerItem extends Item {
	public RedstoneStrikerItem(final Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(final UseOnContext context) {
		final Level level = context.getLevel();
		final Player player = context.getPlayer();
		final Direction face = context.getClickedFace();
		final BlockPos sparkPos = context.getClickedPos().relative(face);
		final BlockState existing = level.getBlockState(sparkPos);
		final boolean inWater = existing.is(Blocks.WATER) && existing.getFluidState().isSource();

		if (!existing.isAir() && !inWater) {
			return InteractionResult.FAIL;
		}
		if (!(level instanceof final ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}

		level.setBlock(sparkPos, ReticulaBlocks.REDSTONE_SPARK.defaultBlockState()
				.setValue(RedstoneSparkBlock.FACING, face)
				.setValue(RedstoneSparkBlock.WATERLOGGED, inWater), Block.UPDATE_ALL_IMMEDIATE);

		final SoundSource source = player != null ? player.getSoundSource() : SoundSource.BLOCKS;
		level.playSound(null, sparkPos, SoundEvents.FLINTANDSTEEL_USE, source, 1.0F, level.getRandom().nextFloat() * 0.4F + 1.2F);
		level.playSound(null, sparkPos, SoundEvents.STONE_BUTTON_CLICK_ON, source, 0.3F, 0.6F);
		final Vec3 hit = context.getClickLocation();
		serverLevel.sendParticles(DustParticleOptions.REDSTONE, hit.x, hit.y, hit.z, 6, 0.08, 0.08, 0.08, 0.0);
		level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, sparkPos);

		if (player != null) {
			context.getItemInHand().hurtAndBreak(1, player, context.getHand().asEquipmentSlot());
		}
		return InteractionResult.SUCCESS;
	}
}
