package usa.reticula.blocks.custom.power;

import usa.reticula.components.ReticulaDataComponents;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;


/** Stores power. Filled by hand with redstone, or by generators. */
public final class BatteryBlock extends BaseEntityBlock implements PowerPart {
	public static final int MOST_BARS = 4;
	public static final IntegerProperty BARS = IntegerProperty.create("bars", 0, MOST_BARS);
	/** Sixty redstone dust fill a battery. It's for a start or an emergency: a water wheel makes this much in half a minute. */
	public static final int POWER_PER_REDSTONE = 100;
	private static final int DUST_PER_BLOCK = 9;
	private static final int STRONGEST_SIGNAL = 15;

	public BatteryBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(BARS, 0));
	}

	@Override
	public boolean passesPower() {
		return true;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BARS);
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new BatteryBlockEntity(pos, state);
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack stack) {
		super.setPlacedBy(level, pos, state, by, stack);
		if (level.getBlockEntity(pos) instanceof BatteryBlockEntity battery) {
			battery.showCharge();
		}
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (stack.getItem() instanceof Chargeable chargeable) {
			return level.getBlockEntity(pos) instanceof BatteryBlockEntity battery ? this.charge(battery, stack, chargeable, player) : InteractionResult.PASS;
		}
		final int power = stack.is(Items.REDSTONE) ? POWER_PER_REDSTONE : stack.is(Items.REDSTONE_BLOCK) ? POWER_PER_REDSTONE * DUST_PER_BLOCK : 0;
		if (power == 0 || !(level.getBlockEntity(pos) instanceof BatteryBlockEntity battery)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		// Only takes what fits, so that a nearly full battery doesn't swallow a whole block of redstone.
		if (battery.power() + power > BatteryBlockEntity.CAPACITY) {
			return this.tellPower(battery, player);
		}
		battery.add(power);
		stack.consume(1, player);
		level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.5F, 1.5F);
		return this.tellPower(battery, player);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof BatteryBlockEntity battery) {
			return this.tellPower(battery, player);
		}
		return InteractionResult.SUCCESS;
	}

	private InteractionResult charge(final BatteryBlockEntity battery, final ItemStack stack, final Chargeable chargeable, final Player player) {
		if (player.level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		// Whole numbers only, because that's all an item can hold.
		final int held = stack.getOrDefault(ReticulaDataComponents.STORED_POWER, 0);
		final int moved = (int) Math.min(chargeable.capacity(stack) - held, battery.power());
		if (moved > 0) {
			battery.take(moved);
			stack.set(ReticulaDataComponents.STORED_POWER, held + moved);
			player.level().playSound(null, battery.getBlockPos(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.5F, 1.8F);
		}
		return this.tellPower(battery, player);
	}

	private InteractionResult tellPower(final BatteryBlockEntity battery, final Player player) {
		player.sendOverlayMessage(Component.translatable("message.reticula.battery", (int) battery.power(), BatteryBlockEntity.CAPACITY));
		return InteractionResult.SUCCESS;
	}

	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return level.getBlockEntity(pos) instanceof BatteryBlockEntity battery
				? (int) Math.ceil(battery.power() / BatteryBlockEntity.CAPACITY * STRONGEST_SIGNAL) : 0;
	}
}
