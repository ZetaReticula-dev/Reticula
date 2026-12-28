package usa.reticula.blocks.custom.power;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import usa.reticula.blocks.custom.power.PowerNets;

/** Switches itself off when more goes through it than it's set to, before the cable behind it burns. Someone has to switch it on again. */
public final class BreakerBlock extends PowerCutBlock {
	/** Two for branches, one just under what copper cable can carry, and one just under heavy cable. */
	private static final int[] AMPS = {100, 250, 550, 2200};
	public static final IntegerProperty SETTING = IntegerProperty.create("setting", 0, AMPS.length - 1);
	private static final int FOR_COPPER = 2;
	private static final int STRONGEST_SIGNAL = 15;

	public BreakerBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(ON, true).setValue(SETTING, FOR_COPPER));
	}

	@Override
	public boolean measuresPower() {
		return true;
	}

	public static int mostAmps(final BlockState state) {
		return AMPS[state.getValue(SETTING)];
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SETTING);
	}

	/** Sneaking changes the setting, and otherwise it goes on or off. */
	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		if (player.isSecondaryUseActive()) {
			final BlockState next = state.cycle(SETTING);
			level.setBlock(pos, next, Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, 1.2F);
			final int amps = Math.round((float) PowerNets.of(serverLevel).read(pos).amps());
			player.sendOverlayMessage(Component.translatable("message.reticula.breaker.setting", mostAmps(next), amps));
		} else {
			final BlockState next = state.cycle(ON);
			turn(next, level, pos);
			player.sendOverlayMessage(Component.translatable("message.reticula.breaker." + (next.getValue(ON) ? "on" : "off"), mostAmps(next)));
		}
		return InteractionResult.SUCCESS;
	}

	/** Called when too much goes through it. */
	public static void trip(final BlockState state, final ServerLevel level, final BlockPos pos) {
		level.setBlock(pos, state.setValue(ON, false), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, 1.6F);
		final Component text = Component.translatable("message.reticula.breaker.tripped", mostAmps(state)).withStyle(ChatFormatting.GOLD);
		PowerNets.tellNearby(level, pos, text);
	}

	/** So that something can sound an alarm, or start a generator. */
	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return state.getValue(ON) ? 0 : STRONGEST_SIGNAL;
	}
}
