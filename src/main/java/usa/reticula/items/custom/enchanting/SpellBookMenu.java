package usa.reticula.items.custom.enchanting;

import java.util.Comparator;
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.enchanting.InfuserOptions;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.enchanting.SpellTrial.Trial;
import usa.reticula.menus.ReticulaMenus;

/**
 * The spell book's menu: no slots, just a server-run game. The list of learned enchantments comes in as opening data and is
 * sorted the same way on both sides, so a button index means the same entry. Everything the screen shows is synced through
 * vanilla {@link DataSlot}s and every move is a menu button ({@code clickMenuButton}), so there's no networking of our own;
 * the server picks the trial at random, holds its secrets (hidden runes, the pairs' layout, round timers) and judges every
 * move ({@link SpellTrial}). Timed parts run from {@link #broadcastChanges()}, which the server calls every tick for the
 * open menu. The echo's run of runes is synced up front so the screen can play it; a hacked client could read it, which
 * isn't worth guarding against for a single-player-first mod.
 * <p>
 * Buttons: {@code 0..n-1} pick an enchantment, {@link #START} pays and starts a random trial, {@link #AGAIN} goes back to the
 * list; each trial has its own range ({@link #STOP}, {@link #GUESS_BASE}, {@link #ECHO_BASE}, {@link #PAIRS_BASE},
 * {@link #SPARKS_BASE}). Closing mid-trial forfeits it (the experience is already spent).
 * <p>
 * Shared data slots are reused per trial: {@code round} (needle round, rune guesses made, echo round, sparks shown),
 * {@code hits} (needle hits, pairs found, sparks caught), {@code outcomes} (one bit per needle round / spark: hit),
 * {@code target} (needle arc start, lit spark cell), {@code aux} (echo input position, pairs mistakes, last spark cell) and
 * {@code cells} (rune guesses 0-7 + their feedback 8-15, the echo run, the pairs' face-up runes or -1).
 */
public class SpellBookMenu extends AbstractContainerMenu {
	public static final int STATE_PICK = 0;
	public static final int STATE_PLAYING = 1;
	public static final int STATE_RESULT = 2;
	public static final int START = 1000;
	public static final int STOP = 1002;
	public static final int AGAIN = 1003;
	public static final int ECHO_BASE = 1100;
	public static final int PAIRS_BASE = 1200;
	public static final int SPARKS_BASE = 1300;
	public static final int GUESS_BASE = 2000;
	public static final int CELLS = 16;

	public record Entry(Holder<Enchantment> enchantment, int maxLevel) {
	}

	private final Player player;
	private final @Nullable InteractionHand hand;
	private final List<Entry> entries;
	private final DataSlot state = DataSlot.standalone();
	private final DataSlot selected = DataSlot.standalone();
	private final DataSlot result = DataSlot.standalone();
	private final DataSlot trial = DataSlot.standalone();
	private final DataSlot round = DataSlot.standalone();
	private final DataSlot hits = DataSlot.standalone();
	private final DataSlot outcomes = DataSlot.standalone();
	private final DataSlot target = DataSlot.standalone();
	/** Bumped whenever something the screen animates restarts (a needle round, an echo replay, a new spark). */
	private final DataSlot serial = DataSlot.standalone();
	private final DataSlot aux = DataSlot.standalone();
	private final DataSlot[] cells = new DataSlot[CELLS];

	private final int[] code = new int[SpellTrial.CODE_LENGTH];
	private final int[] echo = new int[SpellTrial.ECHO_MAX];
	private final int[] layout = new int[SpellTrial.PAIR_CARDS];
	private long roundStart;
	private int bestExact;
	private int firstPick = -1;
	private int hideA = -1;
	private int hideB = -1;
	private long nextSparkAt;

	public SpellBookMenu(final int containerId, final Inventory inventory, final ItemEnchantments learned) {
		this(containerId, inventory, learned, null);
	}

	public SpellBookMenu(final int containerId, final Inventory inventory, final ItemEnchantments learned, final @Nullable InteractionHand hand) {
		super(ReticulaMenus.SPELL_BOOK, containerId);
		this.player = inventory.player;
		this.hand = hand;
		this.entries = learned.entrySet().stream()
				.map(entry -> new Entry(entry.getKey(), entry.getIntValue()))
				.sorted(Comparator.comparing((final Entry entry) -> InfuserOptions.enchantmentId(entry.enchantment())))
				.toList();
		for (final DataSlot slot : List.of(this.state, this.selected, this.result, this.trial, this.round, this.hits, this.outcomes, this.target,
				this.serial, this.aux)) {
			this.addDataSlot(slot);
		}
		for (int i = 0; i < CELLS; i++) {
			this.cells[i] = this.addDataSlot(DataSlot.standalone());
		}
		this.state.set(STATE_PICK);
		this.selected.set(this.entries.isEmpty() ? -1 : 0);
		this.result.set(-1);
	}

	// ---------------------------------------------------------------- what the screen reads

	public List<Entry> getEntries() {
		return this.entries;
	}

	public int getState() {
		return this.state.get();
	}

	public Trial getTrial() {
		return Trial.byId(this.trial.get());
	}

	public @Nullable Entry getSelectedEntry() {
		final int index = this.selected.get();
		return index >= 0 && index < this.entries.size() ? this.entries.get(index) : null;
	}

	public int getSelected() {
		return this.selected.get();
	}

	public int getResult() {
		return this.result.get();
	}

	public int getRound() {
		return this.round.get();
	}

	public int getHits() {
		return this.hits.get();
	}

	public boolean wasHit(final int index) {
		return (this.outcomes.get() & (1 << index)) != 0;
	}

	public int getTarget() {
		return this.target.get();
	}

	public int getSerial() {
		return this.serial.get();
	}

	public int getAux() {
		return this.aux.get();
	}

	public int getCell(final int index) {
		return this.cells[index].get();
	}

	public int[] getGuess(final int index) {
		return SpellTrial.decode(this.cells[index].get());
	}

	public int getFeedback(final int index) {
		return this.cells[SpellTrial.MAX_GUESSES + index].get();
	}

	public boolean canAfford(final Entry entry) {
		return this.player.hasInfiniteMaterials() || this.player.experienceLevel >= SpellTrial.cost(entry.maxLevel());
	}

	// ---------------------------------------------------------------- moves

	@Override
	public boolean clickMenuButton(final Player player, final int buttonId) {
		// The server runs the game; the client only forwards the click and waits for the synced data slots.
		if (!(player instanceof final ServerPlayer serverPlayer)) {
			return true;
		}
		final int current = this.state.get();
		if (current == STATE_PICK) {
			if (buttonId >= 0 && buttonId < this.entries.size()) {
				this.selected.set(buttonId);
				return true;
			}
			return buttonId == START && this.start(serverPlayer);
		}
		if (current == STATE_RESULT) {
			if (buttonId == AGAIN && this.holdsSpellBook()) {
				this.state.set(STATE_PICK);
				this.result.set(-1);
				return true;
			}
			return false;
		}
		switch (this.getTrial()) {
			case NEEDLE -> {
				if (buttonId == STOP) {
					this.stopNeedle(serverPlayer);
				}
			}
			case RUNES -> {
				if (buttonId >= GUESS_BASE && buttonId <= GUESS_BASE + SpellTrial.maxEncoded()) {
					this.guess(serverPlayer, buttonId - GUESS_BASE);
				}
			}
			case ECHO -> {
				if (buttonId >= ECHO_BASE && buttonId < ECHO_BASE + SpellTrial.GLYPHS) {
					this.echoInput(serverPlayer, buttonId - ECHO_BASE);
				}
			}
			case PAIRS -> {
				if (buttonId >= PAIRS_BASE && buttonId < PAIRS_BASE + SpellTrial.PAIR_CARDS) {
					this.turnCard(serverPlayer, buttonId - PAIRS_BASE);
				}
			}
			case SPARKS -> {
				if (buttonId >= SPARKS_BASE && buttonId < SPARKS_BASE + SpellTrial.SPARK_CELLS) {
					this.catchSpark(serverPlayer, buttonId - SPARKS_BASE);
				}
			}
		}
		return true;
	}

	private boolean start(final ServerPlayer player) {
		final Entry entry = this.getSelectedEntry();
		if (entry == null || !this.holdsSpellBook() || !this.canAfford(entry)) {
			return false;
		}
		if (!player.hasInfiniteMaterials()) {
			player.giveExperienceLevels(-SpellTrial.cost(entry.maxLevel()));
		}
		final RandomSource random = player.getRandom();
		final Trial picked = Trial.values()[random.nextInt(Trial.values().length)];
		this.trial.set(picked.ordinal());
		this.result.set(-1);
		this.round.set(0);
		this.hits.set(0);
		this.outcomes.set(0);
		this.target.set(-1);
		this.aux.set(0);
		for (final DataSlot cell : this.cells) {
			cell.set(-1);
		}
		switch (picked) {
			case NEEDLE -> this.nextNeedleRound(player);
			case RUNES -> {
				for (int i = 0; i < SpellTrial.CODE_LENGTH; i++) {
					this.code[i] = random.nextInt(SpellTrial.GLYPHS);
				}
				this.bestExact = 0;
			}
			case ECHO -> {
				for (int i = 0; i < SpellTrial.ECHO_MAX; i++) {
					// No rune twice in a row: a repeat is hard to see when the book plays it.
					int rune;
					do {
						rune = random.nextInt(SpellTrial.GLYPHS);
					} while (i > 0 && rune == this.echo[i - 1]);
					this.echo[i] = rune;
					this.cells[i].set(rune);
				}
				this.bump();
			}
			case PAIRS -> {
				for (int i = 0; i < SpellTrial.PAIR_CARDS; i++) {
					this.layout[i] = i / 2;
				}
				for (int i = SpellTrial.PAIR_CARDS - 1; i > 0; i--) {
					final int j = random.nextInt(i + 1);
					final int swap = this.layout[i];
					this.layout[i] = this.layout[j];
					this.layout[j] = swap;
				}
				this.firstPick = -1;
				this.hideA = -1;
				this.hideB = -1;
			}
			case SPARKS -> {
				this.aux.set(-1);
				this.nextSparkAt = player.level().getGameTime() + SpellTrial.SPARK_GAP_TICKS * 2;
			}
		}
		this.state.set(STATE_PLAYING);
		this.play(player, SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F);
		return true;
	}

	private void bump() {
		this.serial.set((this.serial.get() + 1) & 0x3FFF);
	}

	private void play(final ServerPlayer player, final SoundEvent sound, final float volume, final float pitch) {
		player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, volume, pitch);
	}

	private void play(final ServerPlayer player, final Holder<SoundEvent> sound, final float volume, final float pitch) {
		this.play(player, sound.value(), volume, pitch);
	}

	private void hitSound(final ServerPlayer player, final boolean hit, final int step) {
		this.play(player, hit ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.CANDLE_EXTINGUISH, 1.0F, hit ? 1.0F + step * 0.1F : 0.8F);
	}

	private void record(final boolean hit, final int index) {
		if (hit) {
			this.hits.set(this.hits.get() + 1);
			this.outcomes.set(this.outcomes.get() | (1 << index));
		}
	}

	// needle

	private void nextNeedleRound(final ServerPlayer player) {
		// The arc never starts under the needle (angle 0), so a round can't be won by clicking at once.
		this.target.set(90 + player.getRandom().nextInt(200));
		this.roundStart = player.level().getGameTime();
		this.bump();
	}

	private void stopNeedle(final ServerPlayer player) {
		final int current = this.round.get();
		final boolean hit = SpellTrial.judge(player.level().getGameTime() - this.roundStart, current, this.target.get());
		this.record(hit, current);
		this.hitSound(player, hit, current);
		this.round.set(current + 1);
		if (current + 1 >= SpellTrial.ROUNDS) {
			this.finish(player, this.hits.get() / (double) SpellTrial.ROUNDS);
		} else {
			this.nextNeedleRound(player);
		}
	}

	// runes

	private void guess(final ServerPlayer player, final int encoded) {
		final int index = this.round.get();
		if (index >= SpellTrial.MAX_GUESSES) {
			return;
		}
		final int feedback = SpellTrial.feedback(this.code, SpellTrial.decode(encoded));
		this.cells[index].set(encoded);
		this.cells[SpellTrial.MAX_GUESSES + index].set(feedback);
		this.round.set(index + 1);
		final int exact = SpellTrial.exact(feedback);
		this.bestExact = Math.max(this.bestExact, exact);
		this.play(player, SoundEvents.BOOK_PAGE_TURN, 0.8F, 0.9F + exact * 0.08F);
		if (exact == SpellTrial.CODE_LENGTH) {
			this.finish(player, 1.0);
		} else if (index + 1 >= SpellTrial.MAX_GUESSES) {
			this.finish(player, this.bestExact / (double) SpellTrial.CODE_LENGTH);
		}
	}

	// echo

	private void echoInput(final ServerPlayer player, final int rune) {
		final int current = this.round.get();
		final int position = this.aux.get();
		if (rune != this.echo[position]) {
			this.hitSound(player, false, 0);
			this.finish(player, current / (double) SpellTrial.ROUNDS);
			return;
		}
		this.play(player, SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F, 0.8F + rune * 0.12F);
		if (position + 1 < SpellTrial.echoLength(current)) {
			this.aux.set(position + 1);
			return;
		}
		this.hits.set(current + 1);
		this.round.set(current + 1);
		this.aux.set(0);
		if (current + 1 >= SpellTrial.ROUNDS) {
			this.finish(player, 1.0);
		} else {
			this.bump();
		}
	}

	// pairs

	private void turnCard(final ServerPlayer player, final int card) {
		if (this.hideA >= 0) {
			// The last two (a miss) stayed face up until now so the player could see them.
			this.cells[this.hideA].set(-1);
			this.cells[this.hideB].set(-1);
			this.hideA = -1;
			this.hideB = -1;
		}
		if (this.cells[card].get() >= 0) {
			return;
		}
		this.cells[card].set(this.layout[card]);
		if (this.firstPick < 0) {
			this.firstPick = card;
			this.play(player, SoundEvents.BOOK_PAGE_TURN, 0.6F, 1.2F);
			return;
		}
		final int first = this.firstPick;
		this.firstPick = -1;
		if (this.layout[first] == this.layout[card]) {
			this.hits.set(this.hits.get() + 1);
			this.hitSound(player, true, this.hits.get());
			if (this.hits.get() >= SpellTrial.PAIRS) {
				this.finish(player, 1.0);
			}
			return;
		}
		this.hideA = first;
		this.hideB = card;
		this.aux.set(this.aux.get() + 1);
		this.hitSound(player, false, 0);
		if (this.aux.get() > SpellTrial.PAIR_MISTAKES) {
			this.finish(player, this.hits.get() / (double) SpellTrial.PAIRS);
		}
	}

	// sparks

	private void catchSpark(final ServerPlayer player, final int cell) {
		if (this.target.get() < 0) {
			return;
		}
		final long elapsed = player.level().getGameTime() - this.roundStart;
		final boolean hit = cell == this.target.get() && elapsed <= SpellTrial.sparkWindow(this.round.get()) + SpellTrial.LAG_TICKS;
		this.endSpark(player, hit);
	}

	private void endSpark(final ServerPlayer player, final boolean hit) {
		final int index = this.round.get();
		this.record(hit, index);
		this.hitSound(player, hit, index / 2);
		this.target.set(-1);
		this.round.set(index + 1);
		if (index + 1 >= SpellTrial.SPARKS) {
			this.finish(player, this.hits.get() / (double) SpellTrial.SPARKS);
		} else {
			this.nextSparkAt = player.level().getGameTime() + SpellTrial.SPARK_GAP_TICKS;
		}
	}

	/** The server calls this every tick for the open menu: the sparks' timers live here. */
	@Override
	public void broadcastChanges() {
		if (this.player instanceof final ServerPlayer serverPlayer && this.state.get() == STATE_PLAYING && this.getTrial() == Trial.SPARKS) {
			final long now = serverPlayer.level().getGameTime();
			if (this.target.get() < 0 && now >= this.nextSparkAt) {
				int cell;
				do {
					cell = serverPlayer.getRandom().nextInt(SpellTrial.SPARK_CELLS);
				} while (cell == this.aux.get());
				this.aux.set(cell);
				this.target.set(cell);
				this.roundStart = now;
				this.bump();
			} else if (this.target.get() >= 0 && now - this.roundStart > SpellTrial.sparkWindow(this.round.get()) + SpellTrial.LAG_TICKS) {
				this.endSpark(serverPlayer, false);
			}
		}
		super.broadcastChanges();
	}

	// ---------------------------------------------------------------- result

	/** Turns one spell book into an enchanted book at the earned level, or fizzles at level 0 (the book is kept). */
	private void finish(final ServerPlayer player, final double score) {
		final Entry entry = this.getSelectedEntry();
		final int level = entry == null ? 0 : SpellTrial.levelFor(score, entry.maxLevel());
		this.result.set(level);
		this.state.set(STATE_RESULT);
		if (entry == null || level <= 0 || this.hand == null) {
			this.play(player, SoundEvents.FIRE_EXTINGUISH, 0.6F, 1.4F);
			return;
		}
		final ItemStack book = EnchantmentHelper.createBook(new EnchantmentInstance(entry.enchantment(), level));
		final ItemStack held = player.getItemInHand(this.hand);
		if (player.hasInfiniteMaterials()) {
			player.getInventory().placeItemBackInInventory(book, Prediction.SERVER_ONLY);
		} else if (held.getCount() == 1) {
			player.setItemInHand(this.hand, book);
		} else {
			held.shrink(1);
			player.getInventory().placeItemBackInInventory(book, Prediction.SERVER_ONLY);
		}
		player.awardStat(Stats.ENCHANT_ITEM);
		this.play(player, SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 1.0F);
	}

	private boolean holdsSpellBook() {
		return this.hand != null && this.player.getItemInHand(this.hand).is(ReticulaItems.SPELL_BOOK);
	}

	@Override
	public boolean stillValid(final Player player) {
		// The result page stays open even after the last spell book has become the enchanted book.
		return this.hand == null || this.state.get() == STATE_RESULT || this.holdsSpellBook();
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		return ItemStack.EMPTY;
	}
}
