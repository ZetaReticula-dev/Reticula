package usa.reticula.blocks.custom;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Holds one music disc like vanilla's {@code JukeboxBlockEntity} (same {@code RecordItem} key, same pop-out), but
 * instead of {@code JukeboxSongPlayer}'s always-advancing clock, {@link #ticksPlayed} only advances while the player
 * keeps cranking ({@link #crank}) or the block is powered - so the song pauses in place and resumes from the same spot.
 * The server owns the clock and the {@link CrankRecordPlayerBlock#PLAYING} state; the client only mirrors it to drive
 * the spinning disc and the pausable sound (see {@code client/CrankRecordPlayerSounds}).
 */
public class CrankRecordPlayerBlockEntity extends BlockEntity {
	/** Each crank (right-click, repeated every 4 ticks while held) keeps the song going this many more ticks. */
	private static final int TICKS_PER_CRANK = 6;
	/** Cap on stored crank so letting go pauses quickly instead of coasting. */
	private static final int MAX_CRANK_TICKS = 10;

	private ItemStack item = ItemStack.EMPTY;
	private long ticksPlayed;
	private int crankTicks;
	/**
	 * Bumped whenever a disc goes in or a song finishes, so the client can tell "same disc, new playthrough" apart from
	 * "same playthrough, resumed" and restart its sound instead of resuming a finished one.
	 */
	private int playthrough;
	/** Set when a song finishes while powered, so steady power doesn't loop it - power has to go off and on again. */
	private boolean waitingForPowerOff;

	public CrankRecordPlayerBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.CRANK_RECORD_PLAYER, worldPosition, blockState);
	}

	public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final CrankRecordPlayerBlockEntity entity) {
		Optional<Holder<JukeboxSong>> song = JukeboxSong.fromStack(entity.item);
		boolean powered = state.getValue(CrankRecordPlayerBlock.POWERED);
		if (!powered) {
			entity.waitingForPowerOff = false;
		}

		boolean playing = false;
		if (song.isPresent()) {
			boolean cranked = entity.crankTicks > 0;
			if (cranked) {
				entity.crankTicks--;
			}

			if (cranked || (powered && !entity.waitingForPowerOff)) {
				entity.ticksPlayed++;
				playing = true;
				// Same end-of-song test JukeboxSongPlayer.tick uses.
				if (song.get().value().hasFinished(entity.ticksPlayed)) {
					entity.ticksPlayed = 0L;
					entity.crankTicks = 0;
					entity.playthrough++;
					entity.waitingForPowerOff = powered;
					playing = false;
					level.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, pos, GameEvent.Context.of(state));
				}

				entity.setChanged();
			}
		} else {
			entity.crankTicks = 0;
		}

		if (state.getValue(CrankRecordPlayerBlock.PLAYING) != playing) {
			if (playing) {
				level.gameEvent(GameEvent.JUKEBOX_PLAY, pos, GameEvent.Context.of(state));
			}

			// Flag 3 also resends this block entity's update tag (ChunkHolder broadcasts block entity data for changed
			// positions), which is what re-syncs the client's copy of ticksPlayed on every pause/resume.
			level.setBlock(pos, state.setValue(CrankRecordPlayerBlock.PLAYING, playing), 3);
		}
	}

	/** Only ticks client-side while {@link CrankRecordPlayerBlock#PLAYING}, keeping the disc spin and sound position in step between syncs. */
	public static void clientTick(final Level level, final BlockPos pos, final BlockState state, final CrankRecordPlayerBlockEntity entity) {
		entity.ticksPlayed++;
	}

	public void crank() {
		this.crankTicks = Math.min(this.crankTicks + TICKS_PER_CRANK, MAX_CRANK_TICKS);
	}

	public ItemStack getTheItem() {
		return this.item;
	}

	public long getTicksPlayed() {
		return this.ticksPlayed;
	}

	public int getPlaythrough() {
		return this.playthrough;
	}

	public int getComparatorOutput() {
		return JukeboxSong.fromStack(this.item).map(Holder::value).map(JukeboxSong::comparatorOutput).orElse(0);
	}

	public void insertDisc(final ItemStack disc) {
		this.item = disc;
		this.ticksPlayed = 0L;
		this.crankTicks = 0;
		this.playthrough++;
		this.notifyItemChanged(true);
	}

	/** Copies {@code JukeboxBlockEntity.popOutTheItem}'s non-playlist branch. */
	public void popOutTheItem() {
		if (this.level != null && !this.level.isClientSide() && !this.item.isEmpty()) {
			BlockPos pos = this.getBlockPos();
			ItemStack itemStack = this.item.copy();
			this.item = ItemStack.EMPTY;
			this.ticksPlayed = 0L;
			this.crankTicks = 0;
			this.playthrough++;
			Vec3 itemPos = Vec3.atLowerCornerWithOffset(pos, 0.5, 1.01, 0.5).offsetRandomXZ(this.level.getRandom(), 0.7F);
			ItemEntity entity = new ItemEntity(this.level, itemPos.x(), itemPos.y(), itemPos.z(), itemStack);
			entity.setDefaultPickUpDelay();
			this.level.addFreshEntity(entity);
			this.notifyItemChanged(false);
		}
	}

	private void notifyItemChanged(final boolean wasInserted) {
		this.setChanged();
		if (this.level != null && this.level.getBlockState(this.getBlockPos()) == this.getBlockState()) {
			BlockState newState = this.getBlockState().setValue(CrankRecordPlayerBlock.HAS_RECORD, wasInserted).setValue(CrankRecordPlayerBlock.PLAYING, false);
			this.level.setBlock(this.getBlockPos(), newState, 3);
			// The state may not change (e.g. swapping discs is never done in one step, but HAS_RECORD can already
			// match after a reload), so force the block entity data out too.
			this.level.sendBlockUpdated(this.getBlockPos(), newState, newState, 3);
			this.level.gameEvent(GameEvent.BLOCK_CHANGE, this.getBlockPos(), GameEvent.Context.of(newState));
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.item = input.read("RecordItem", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.ticksPlayed = input.getLongOr("ticks_played", 0L);
		this.playthrough = input.getIntOr("playthrough", 0);
		this.waitingForPowerOff = input.getBooleanOr("waiting_for_power_off", false);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.item.isEmpty()) {
			output.store("RecordItem", ItemStack.CODEC, this.item);
		}

		output.putLong("ticks_played", this.ticksPlayed);
		output.putInt("playthrough", this.playthrough);
		output.putBoolean("waiting_for_power_off", this.waitingForPowerOff);
	}

	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		this.popOutTheItem();
	}

	@Override
	public void removeComponentsFromTag(final ValueOutput output) {
		output.discard("RecordItem");
	}

	public static boolean isMusicDisc(final ItemStack item) {
		return item.has(DataComponents.JUKEBOX_PLAYABLE);
	}
}
