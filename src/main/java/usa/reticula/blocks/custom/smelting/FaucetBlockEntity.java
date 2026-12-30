package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Pours {@link #RATE} mB a tick from the smelter behind its drain into the casting block below, or into every casting
 * block a run of {@link CastingChannelBlock}s below leads to ({@link ChannelPour}). The control block is
 * found once per pour by searching around the drain for a control block whose structure includes it, then cached;
 * every tick re-checks that it still does. {@link #pouring} is synced so the renderer can draw the stream.
 */
public class FaucetBlockEntity extends BlockEntity {
	/** One nugget, so stopping a pour at any moment leaves only whole nuggets behind. */
	public static final int RATE = MoltenMetal.NUGGET;
	private static final int SEARCH_HORIZONTAL = 9;
	private static final int SEARCH_VERTICAL = 10;

	private @Nullable MoltenMetal pouring;
	private @Nullable BlockPos controlBlockPos;

	public FaucetBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.FAUCET, pos, state);
	}

	public @Nullable MoltenMetal pouring() {
		return this.pouring;
	}

	private BlockPos drainPos() {
		return this.getBlockPos().relative(this.getBlockState().getValue(FaucetBlock.FACING).getOpposite());
	}

	public void toggle(final ServerLevel level, final Player player) {
		if (this.pouring != null) {
			this.stop();
			return;
		}
		final BlockPos drain = this.drainPos();
		if (!isDrain(level.getBlockState(drain))) {
			player.sendOverlayMessage(Component.translatable("block.reticula.faucet.no_drain"));
			return;
		}
		final SmelterControlBlockEntity controlBlock = findControlBlock(level, drain);
		if (controlBlock == null) {
			player.sendOverlayMessage(Component.translatable("block.reticula.faucet.no_smelter"));
			return;
		}
		final BlockEntity below = level.getBlockEntity(this.getBlockPos().below());
		if (!(below instanceof CastingBlockEntity) && !(below instanceof CastingChannelBlockEntity)) {
			player.sendOverlayMessage(Component.translatable("block.reticula.faucet.no_casting"));
			return;
		}
		this.controlBlockPos = controlBlock.getBlockPos();
		if (!this.pourTick(level)) {
			player.sendOverlayMessage(Component.translatable("block.reticula.faucet.nothing_to_pour"));
		}
	}

	private static boolean isDrain(final BlockState state) {
		for (final SmelterTier tier : SmelterTier.values()) {
			if (state.is(tier.drain())) {
				return true;
			}
		}
		return false;
	}

	private static @Nullable SmelterControlBlockEntity findControlBlock(final Level level, final BlockPos drain) {
		for (final BlockPos pos : BlockPos.betweenClosed(drain.offset(-SEARCH_HORIZONTAL, -SEARCH_VERTICAL, -SEARCH_HORIZONTAL),
				drain.offset(SEARCH_HORIZONTAL, SEARCH_VERTICAL, SEARCH_HORIZONTAL))) {
			if (level.getBlockState(pos).getBlock() instanceof SmelterControlBlock
					&& level.getBlockEntity(pos) instanceof final SmelterControlBlockEntity controlBlock
					&& controlBlock.structure() != null && controlBlock.structure().drains().contains(drain)) {
				return controlBlock;
			}
		}
		return null;
	}

	public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final FaucetBlockEntity be) {
		if (be.pouring != null && !be.pourTick(level)) {
			be.stop();
		}
	}

	/** Moves one tick's worth. Returns false (without changing anything) when there's nothing left to pour. */
	private boolean pourTick(final Level level) {
		if (this.controlBlockPos == null || !(level.getBlockEntity(this.controlBlockPos) instanceof final SmelterControlBlockEntity controlBlock)
				|| controlBlock.structure() == null || !controlBlock.structure().drains().contains(this.drainPos())) {
			return false;
		}
		final MoltenMetal metal = controlBlock.tank().bottom();
		if (metal == null) {
			return false;
		}
		final BlockPos below = this.getBlockPos().below();
		final boolean poured = level.getBlockEntity(below) instanceof final CastingBlockEntity casting ? pourInto(casting, controlBlock, metal)
				: pourAlongChannels(level, below, controlBlock, metal);
		if (!poured) {
			return false;
		}
		if (this.pouring != metal) {
			this.pouring = metal;
			this.markUpdated();
		}
		return true;
	}

	private static boolean pourInto(final CastingBlockEntity casting, final SmelterControlBlockEntity controlBlock, final MoltenMetal metal) {
		final int space = casting.space(metal);
		if (space <= 0) {
			return false;
		}
		final int drained = controlBlock.drain(metal, Math.min(RATE, space));
		if (drained <= 0) {
			return false;
		}
		casting.fill(metal, drained);
		return true;
	}

	private static boolean pourAlongChannels(final Level level, final BlockPos start, final SmelterControlBlockEntity controlBlock, final MoltenMetal metal) {
		final ChannelPour pour = ChannelPour.plan(level, start, metal, controlBlock.tank().amountOf(metal), RATE);
		if (pour == null) {
			return false;
		}
		controlBlock.drain(metal, pour.total());
		pour.pour(metal, level.getGameTime());
		return true;
	}

	private void stop() {
		this.pouring = null;
		this.controlBlockPos = null;
		this.markUpdated();
	}

	private void markUpdated() {
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.pouring = MoltenMetal.load(input, "Pouring");
		this.controlBlockPos = input.getIntArray("ControlBlock").filter(a -> a.length == 3).map(a -> new BlockPos(a[0], a[1], a[2])).orElse(null);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		MoltenMetal.save(output, "Pouring", this.pouring);
		if (this.controlBlockPos != null) {
			output.putIntArray("ControlBlock", new int[] {this.controlBlockPos.getX(), this.controlBlockPos.getY(), this.controlBlockPos.getZ()});
		}
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
