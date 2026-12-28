package usa.reticula.blocks.custom.belt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** What lies on a belt, one behind the other. Has no Minecraft in it. Players' games run the same thing, so that everything moves smoothly there. */
public final class BeltLine<T> {
	/** Between two things, in blocks. */
	public static final double SPACING = 0.25;
	private static final double CLOSE_ENOUGH = 1.0E-6;

	/** Something on the belt, and how far along it is, in blocks. */
	public static final class Load<T> {
		private final T what;
		private double at;

		public Load(final T what, final double at) {
			this.what = what;
			this.at = at;
		}

		public T what() {
			return this.what;
		}

		public double at() {
			return this.at;
		}
	}

	/** Where things go at the end. */
	@FunctionalInterface
	public interface End<T> {
		/** @param over how far past the end it already is, in blocks. @return false if there's no room, and it has to wait */
		boolean take(T what, double over);
	}

	/** The one that's furthest along comes first. */
	private final List<Load<T>> loads = new ArrayList<>();
	private double length;

	public BeltLine(final double length) {
		this.length = length;
	}

	public double length() {
		return this.length;
	}

	public void setLength(final double length) {
		this.length = length;
	}

	public List<Load<T>> loads() {
		return Collections.unmodifiableList(this.loads);
	}

	public boolean hasRoom(final double at) {
		return at >= 0.0 && at <= this.length && this.loads.stream().allMatch(load -> Math.abs(load.at - at) >= SPACING - CLOSE_ENOUGH);
	}

	/** @return false if something else lies there */
	public boolean put(final T what, final double at) {
		if (!this.hasRoom(at)) {
			return false;
		}
		int place = 0;
		while (place < this.loads.size() && this.loads.get(place).at > at) {
			place++;
		}
		this.loads.add(place, new Load<>(what, at));
		return true;
	}

	public void remove(final Load<T> load) {
		this.loads.remove(load);
	}

	/** Swaps everything on it. What's saved is trusted, even if it lies too close together. */
	public void replace(final List<Load<T>> loads) {
		this.loads.clear();
		loads.stream().sorted((a, b) -> Double.compare(b.at, a.at)).forEach(this.loads::add);
	}

	/** Moves everything on, but nothing into what lies ahead of it. @return whether something waits at the end */
	public boolean move(final double distance, final End<T> end) {
		double most = Double.MAX_VALUE;
		for (int i = 0; i < this.loads.size(); i++) {
			final Load<T> load = this.loads.get(i);
			// Never backwards, or things that were put down close together would jump.
			load.at = Math.max(load.at, Math.min(load.at + distance, most));
			if (i == 0 && load.at >= this.length) {
				if (distance > 0.0 && end.take(load.what, load.at - this.length)) {
					this.loads.removeFirst();
					i--;
					continue;
				}
				load.at = this.length;
			}
			most = load.at - SPACING;
		}
		return !this.loads.isEmpty() && this.loads.getFirst().at >= this.length;
	}

	/** Where something will be a part of a tick from now, for drawing it in between. */
	public double ahead(final int index, final double distance) {
		return Math.min(this.loads.get(index).at + distance, this.length - index * SPACING);
	}
}
