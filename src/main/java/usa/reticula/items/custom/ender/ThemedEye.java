package usa.reticula.items.custom.ender;

import net.minecraft.util.StringRepresentable;

/**
 * The twelve themed eyes. A stronghold portal opens only with one of each, so this is also the value of the
 * {@code eye} property on {@code ThemedEndPortalFrameBlock}: the frame remembers which eye went in.
 */
public enum ThemedEye implements StringRepresentable {
	DESERT("desert"),
	JUNGLE("jungle"),
	FROST("frost"),
	MARINER("mariner"),
	TIDAL("tidal"),
	DELVER("delver"),
	RAIDER("raider"),
	MANSION("mansion"),
	INFERNAL("infernal"),
	PIGLIN("piglin"),
	SCULK("sculk"),
	TRIAL("trial");

	private final String name;

	ThemedEye(final String name) {
		this.name = name;
	}

	@Override
	public String getSerializedName() {
		return this.name;
	}
}
