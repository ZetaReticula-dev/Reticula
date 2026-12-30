package usa.reticula.blocks.custom.smelting;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

/**
 * A smelter's molten contents: one entry per metal, in pour order - index 0 is the bottom layer, the one drains pour
 * out first. Saved as a list of metals and amounts.
 */
public final class MoltenTank {
	private final List<Entry> entries = new ArrayList<>();

	public List<Entry> entries() {
		return this.entries;
	}

	public int total() {
		int total = 0;
		for (final Entry entry : this.entries) {
			total += entry.amount;
		}
		return total;
	}

	public int amountOf(final MoltenMetal metal) {
		final Entry entry = this.find(metal);
		return entry == null ? 0 : entry.amount;
	}

	public @Nullable MoltenMetal bottom() {
		return this.entries.isEmpty() ? null : this.entries.getFirst().metal;
	}

	public void add(final MoltenMetal metal, final int amount) {
		if (amount <= 0) {
			return;
		}
		final Entry entry = this.find(metal);
		if (entry != null) {
			entry.amount += amount;
		} else {
			this.entries.add(new Entry(metal, amount));
		}
	}

	/** Removes up to {@code amount}, returns how much was actually removed. */
	public int remove(final MoltenMetal metal, final int amount) {
		final Entry entry = this.find(metal);
		if (entry == null) {
			return 0;
		}
		final int removed = Math.min(amount, entry.amount);
		entry.amount -= removed;
		if (entry.amount <= 0) {
			this.entries.remove(entry);
		}
		return removed;
	}

	public void moveToBottom(final MoltenMetal metal) {
		final Entry entry = this.find(metal);
		if (entry != null) {
			this.entries.remove(entry);
			this.entries.addFirst(entry);
		}
	}

	public int indexOf(final MoltenMetal metal) {
		for (int i = 0; i < this.entries.size(); i++) {
			if (this.entries.get(i).metal == metal) {
				return i;
			}
		}
		return -1;
	}

	private @Nullable Entry find(final MoltenMetal metal) {
		for (final Entry entry : this.entries) {
			if (entry.metal == metal) {
				return entry;
			}
		}
		return null;
	}

	public void save(final ValueOutput output, final String key) {
		final ValueOutput.TypedOutputList<Entry> list = output.list(key, Entry.CODEC);
		this.entries.forEach(list::add);
	}

	public void load(final ValueInput input, final String key) {
		this.entries.clear();
		input.listOrEmpty(key, Entry.CODEC).stream().filter(entry -> entry.amount > 0)
				.forEach(entry -> this.entries.add(new Entry(entry.metal, MoltenMetal.wholeNuggets(entry.amount))));
		// Until 2026-12-27 it was a flat int array of (number, amount) pairs.
		input.getIntArray(key).ifPresent(packed -> {
			for (int i = 0; i + 1 < packed.length; i += 2) {
				final MoltenMetal metal = MoltenMetal.byOldNumber(packed[i]);
				if (metal != null && packed[i + 1] > 0) {
					this.entries.add(new Entry(metal, MoltenMetal.wholeNuggets(packed[i + 1])));
				}
			}
		});
	}

	public static final class Entry {
		private static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
				MoltenMetal.CODEC.fieldOf("metal").forGetter(Entry::metal),
				Codec.INT.fieldOf("amount").forGetter(Entry::amount)
		).apply(i, Entry::new));

		private final MoltenMetal metal;
		private int amount;

		private Entry(final MoltenMetal metal, final int amount) {
			this.metal = metal;
			this.amount = amount;
		}

		public MoltenMetal metal() {
			return this.metal;
		}

		public int amount() {
			return this.amount;
		}
	}
}
